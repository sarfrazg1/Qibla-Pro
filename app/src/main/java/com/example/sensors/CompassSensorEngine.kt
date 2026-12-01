package com.example.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.view.Surface
import android.view.WindowManager
import com.example.domain.AccuracyTier
import com.example.domain.CompassSensorSource
import com.example.domain.QiblaMath
import kotlin.math.sqrt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CompassSensorSnapshot(
  val hasRotationVector: Boolean = false,
  val hasMagnetometer: Boolean = false,
  val hasAccelerometer: Boolean = false,
  val activeSource: CompassSensorSource = CompassSensorSource.UNAVAILABLE,
  val magneticHeadingDegrees: Double? = null,
  val accuracyTier: AccuracyTier = AccuracyTier.UNAVAILABLE,
  val isSensorUnreliable: Boolean = false,
  val magneticFieldStrengthMicroTesla: Float? = null,
  val isListening: Boolean = false,
)

/**
 * Real Android hardware compass engine using SensorManager.
 *
 * - Prefers Sensor.TYPE_ROTATION_VECTOR when supported.
 * - Falls back to Sensor.TYPE_ACCELEROMETER + Sensor.TYPE_MAGNETIC_FIELD.
 * - Applies display rotation remapping and 0°/360° boundary smoothing.
 * - Registers sensors only while active in foreground and unregisters cleanly on stop().
 */
class CompassSensorEngine(
  context: Context,
) : SensorEventListener {

  private val appContext = context.applicationContext
  private val sensorManager =
    appContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager

  private val rotationVectorSensor: Sensor? =
    sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
  private val magnetometerSensor: Sensor? =
    sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
  private val accelerometerSensor: Sensor? =
    sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

  private val rotationMatrix = FloatArray(9)
  private val remappedRotationMatrix = FloatArray(9)
  private val orientationAngles = FloatArray(3)
  private val gravityValues = FloatArray(3)
  private val geomagneticValues = FloatArray(3)

  private var hasGravitySample = false
  private var hasMagneticSample = false
  private var smoothedMagneticHeading: Double? = null
  private var isRegistered = false

  private val activeSource: CompassSensorSource =
    when {
      rotationVectorSensor != null -> CompassSensorSource.ROTATION_VECTOR
      magnetometerSensor != null && accelerometerSensor != null ->
        CompassSensorSource.ACCEL_MAGNETOMETER
      else -> CompassSensorSource.UNAVAILABLE
    }

  private val _snapshot =
    MutableStateFlow(
      CompassSensorSnapshot(
        hasRotationVector = rotationVectorSensor != null,
        hasMagnetometer = magnetometerSensor != null,
        hasAccelerometer = accelerometerSensor != null,
        activeSource = activeSource,
        accuracyTier =
          if (activeSource == CompassSensorSource.UNAVAILABLE) {
            AccuracyTier.UNAVAILABLE
          } else {
            AccuracyTier.MODERATE
          },
      ),
    )
  val snapshot: StateFlow<CompassSensorSnapshot> = _snapshot.asStateFlow()

  fun start() {
    val manager = sensorManager ?: return
    if (isRegistered || activeSource == CompassSensorSource.UNAVAILABLE) return

    when (activeSource) {
      CompassSensorSource.ROTATION_VECTOR -> {
        rotationVectorSensor?.let {
          manager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        // Optional magnetometer listener solely for ambient µT field strength diagnostics
        magnetometerSensor?.let {
          manager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
      }
      CompassSensorSource.ACCEL_MAGNETOMETER -> {
        accelerometerSensor?.let {
          manager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        magnetometerSensor?.let {
          manager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
      }
      CompassSensorSource.UNAVAILABLE -> Unit
    }

    isRegistered = true
    _snapshot.update { it.copy(isListening = true) }
  }

  fun stop() {
    if (!isRegistered) return
    sensorManager?.unregisterListener(this)
    isRegistered = false
    hasGravitySample = false
    hasMagneticSample = false
    smoothedMagneticHeading = null
    _snapshot.update { it.copy(isListening = false) }
  }

  override fun onSensorChanged(event: SensorEvent?) {
    if (event == null) return

    when (event.sensor.type) {
      Sensor.TYPE_ROTATION_VECTOR -> {
        if (activeSource != CompassSensorSource.ROTATION_VECTOR) return
        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
        val rawAzimuth = computeRemappedAzimuthDegrees(rotationMatrix)
        publishHeading(rawAzimuth)
      }

      Sensor.TYPE_ACCELEROMETER -> {
        if (activeSource != CompassSensorSource.ACCEL_MAGNETOMETER) return
        lowPassVector(event.values, gravityValues, alpha = 0.20f)
        hasGravitySample = true
        if (hasMagneticSample) {
          computeFallbackHeading()
        }
      }

      Sensor.TYPE_MAGNETIC_FIELD -> {
        val bx = event.values[0]
        val by = event.values[1]
        val bz = event.values[2]
        val magnitude = sqrt(bx * bx + by * by + bz * bz)
        _snapshot.update { it.copy(magneticFieldStrengthMicroTesla = magnitude) }

        if (activeSource == CompassSensorSource.ACCEL_MAGNETOMETER) {
          lowPassVector(event.values, geomagneticValues, alpha = 0.20f)
          hasMagneticSample = true
          if (hasGravitySample) {
            computeFallbackHeading()
          }
        }
      }
    }
  }

  override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    if (sensor == null) return
    val isPrimarySensor =
      when (activeSource) {
        CompassSensorSource.ROTATION_VECTOR ->
          sensor.type == Sensor.TYPE_ROTATION_VECTOR || sensor.type == Sensor.TYPE_MAGNETIC_FIELD
        CompassSensorSource.ACCEL_MAGNETOMETER -> sensor.type == Sensor.TYPE_MAGNETIC_FIELD
        CompassSensorSource.UNAVAILABLE -> false
      }
    if (!isPrimarySensor) return

    val (tier, unreliable) = mapSensorAccuracy(accuracy)
    _snapshot.update {
      it.copy(
        accuracyTier = tier,
        isSensorUnreliable = unreliable,
      )
    }
  }

  private fun computeFallbackHeading() {
    val ok = SensorManager.getRotationMatrix(rotationMatrix, null, gravityValues, geomagneticValues)
    if (!ok) return
    val rawAzimuth = computeRemappedAzimuthDegrees(rotationMatrix)
    publishHeading(rawAzimuth)
  }

  private fun computeRemappedAzimuthDegrees(matrix: FloatArray): Double {
    val (axisX, axisY) =
      when (currentDisplayRotation()) {
        Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
        Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
        Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
        else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
      }
    SensorManager.remapCoordinateSystem(matrix, axisX, axisY, remappedRotationMatrix)
    SensorManager.getOrientation(remappedRotationMatrix, orientationAngles)
    val azimuthDeg = Math.toDegrees(orientationAngles[0].toDouble())
    return QiblaMath.normalizeAngle(azimuthDeg)
  }

  private fun publishHeading(rawAzimuthDegrees: Double) {
    val smoothed = QiblaMath.smoothAngle(smoothedMagneticHeading, rawAzimuthDegrees, alpha = 0.22)
    smoothedMagneticHeading = smoothed
    _snapshot.update { it.copy(magneticHeadingDegrees = smoothed) }
  }

  private fun currentDisplayRotation(): Int {
    return try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        appContext.display?.rotation ?: Surface.ROTATION_0
      } else {
        @Suppress("DEPRECATION")
        (appContext.getSystemService(Context.WINDOW_SERVICE) as? WindowManager)
          ?.defaultDisplay
          ?.rotation ?: Surface.ROTATION_0
      }
    } catch (_: UnsupportedOperationException) {
      // Application context on some devices/Robolectric configurations lacks an attached display
      Surface.ROTATION_0
    }
  }

  private fun lowPassVector(input: FloatArray, output: FloatArray, alpha: Float) {
    val count = minOf(input.size, output.size)
    for (i in 0 until count) {
      output[i] = output[i] + alpha * (input[i] - output[i])
    }
  }

  companion object {
    fun mapSensorAccuracy(sensorAccuracy: Int): Pair<AccuracyTier, Boolean> =
      when (sensorAccuracy) {
        SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> AccuracyTier.GOOD to false
        SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> AccuracyTier.MODERATE to false
        SensorManager.SENSOR_STATUS_ACCURACY_LOW -> AccuracyTier.LOW to false
        SensorManager.SENSOR_STATUS_UNRELIABLE -> AccuracyTier.LOW to true
        else -> AccuracyTier.LOW to true
      }
  }
}
