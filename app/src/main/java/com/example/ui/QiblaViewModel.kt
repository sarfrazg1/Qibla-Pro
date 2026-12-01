package com.example.ui

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ads.AdBannerPreparationState
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.CompassFeedbackMode
import com.example.data.DataStoreSettingsRepository
import com.example.data.SavedGpsFix
import com.example.data.SettingsRepository
import com.example.data.UserPreferences
import com.example.domain.AccuracyTier
import com.example.domain.CalibrationScreenUiState
import com.example.domain.CompassSensorSource
import com.example.domain.GpsStatusCode
import com.example.domain.InitializationPhase
import com.example.domain.LocationScreenUiState
import com.example.domain.QiblaAlignmentTracker
import com.example.domain.QiblaCompassUiState
import com.example.domain.QiblaMath
import com.example.haptics.AlignmentHapticPlayer
import com.example.haptics.AndroidAlignmentHapticPlayer
import com.example.location.AndroidGeomagneticDeclinationProvider
import com.example.location.DeclinationProvider
import com.example.location.GpsLocationEngine
import com.example.location.GpsLocationSnapshot
import com.example.sensors.CompassSensorEngine
import com.example.sensors.CompassSensorSnapshot
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QiblaAppUiState(
  val preferences: UserPreferences = UserPreferences(),
  val isPreferencesLoaded: Boolean = false,
  val compass: QiblaCompassUiState = QiblaCompassUiState(),
  val location: LocationScreenUiState = LocationScreenUiState(),
  val calibration: CalibrationScreenUiState = CalibrationScreenUiState(),
  val adBannerState: AdBannerPreparationState = AdBannerPreparationState(),
  val manualCityInput: String = "",
  val manualLatInput: String = "",
  val manualLonInput: String = "",
  val manualLatError: Boolean = false,
  val manualLonError: Boolean = false,
)

class QiblaViewModel(
  private val settingsRepository: SettingsRepository,
  private val compassEngine: CompassSensorEngine? = null,
  private val gpsEngine: GpsLocationEngine? = null,
  private val declinationProvider: DeclinationProvider = AndroidGeomagneticDeclinationProvider(),
  private val hapticPlayer: AlignmentHapticPlayer = AlignmentHapticPlayer {},
  private val alignmentTracker: QiblaAlignmentTracker = QiblaAlignmentTracker(),
) : ViewModel() {

  private val manualCityInput = MutableStateFlow("")
  private val manualLatInput = MutableStateFlow("")
  private val manualLonInput = MutableStateFlow("")
  private val manualLatError = MutableStateFlow(false)
  private val manualLonError = MutableStateFlow(false)
  private val fallbackCompassSnapshot = MutableStateFlow(CompassSensorSnapshot())
  private val fallbackGpsSnapshot = MutableStateFlow(GpsLocationSnapshot())

  private var hasSeededInputs = false
  private var lastPersistedGpsTimestamp = 0L
  private var isForegroundActive = false
  private var cachedDeclinationKey: String? = null
  private var cachedDeclinationValue: Double? = null

  private val _uiState = MutableStateFlow(QiblaAppUiState())
  val uiState: StateFlow<QiblaAppUiState> = _uiState.asStateFlow()

  private val compassFlow = compassEngine?.snapshot ?: fallbackCompassSnapshot
  private val gpsFlow = gpsEngine?.snapshot ?: fallbackGpsSnapshot

  init {
    viewModelScope.launch {
      combine(
        settingsRepository.preferences,
        compassFlow,
        gpsFlow,
        combine(manualCityInput, manualLatInput, manualLonInput) { city, lat, lon ->
          Triple(city, lat, lon)
        },
        combine(manualLatError, manualLonError) { latErr, lonErr -> latErr to lonErr },
      ) { prefs, sensorSnap, gpsSnap, inputs, errors ->
        buildAndEvaluateState(prefs, sensorSnap, gpsSnap, inputs, errors)
      }.collect { nextState ->
        _uiState.value = nextState
      }
    }
  }

  private fun buildAndEvaluateState(
    prefs: UserPreferences,
    sensorSnap: CompassSensorSnapshot,
    gpsSnap: GpsLocationSnapshot,
    inputs: Triple<String, String, String>,
    errors: Pair<Boolean, Boolean>,
  ): QiblaAppUiState {
    if (!hasSeededInputs && prefs.useManualLocation) {
      hasSeededInputs = true
      if (inputs.first.isEmpty()) manualCityInput.value = prefs.manualCityLabel
      if (inputs.second.isEmpty()) manualLatInput.value = prefs.manualLatitude
      if (inputs.third.isEmpty()) manualLonInput.value = prefs.manualLongitude
    }

    // Persist newly received valid live GPS fixes locally
    val liveFix = gpsSnap.currentFix
    if (liveFix != null && liveFix.timestampMillis > lastPersistedGpsTimestamp) {
      lastPersistedGpsTimestamp = liveFix.timestampMillis
      viewModelScope.launch {
        settingsRepository.saveLastValidGpsFix(
          SavedGpsFix(
            latitude = liveFix.latitude,
            longitude = liveFix.longitude,
            altitudeMeters = liveFix.altitudeMeters,
            accuracyMeters = liveFix.accuracyMeters,
            timestampMillis = liveFix.timestampMillis,
          ),
        )
      }
    }

    // Resolve active coordinates (manual override -> live GPS -> cached last valid GPS -> none)
    val manualLat = prefs.manualLatitude.toDoubleOrNull()
    val manualLon = prefs.manualLongitude.toDoubleOrNull()
    val manualValid =
      prefs.useManualLocation && QiblaMath.isValidCoordinate(manualLat, manualLon)

    val cachedFix = prefs.lastValidGpsFix

    val activeLat: Double?
    val activeLon: Double?
    val activeAlt: Double
    val activeAccuracyMeters: Float?
    val activeTimestamp: Long
    val activeCityLabel: String?
    val isUsingCachedGps: Boolean
    val gpsStatus: GpsStatusCode
    val locationAccuracyTier: AccuracyTier

    when {
      manualValid && manualLat != null && manualLon != null -> {
        activeLat = manualLat
        activeLon = manualLon
        activeAlt = 0.0
        activeAccuracyMeters = null
        activeTimestamp = prefs.manualUpdatedTimestamp
        activeCityLabel = prefs.manualCityLabel.ifBlank { null }
        isUsingCachedGps = false
        gpsStatus = GpsStatusCode.MANUAL_MODE
        locationAccuracyTier = AccuracyTier.GOOD
      }

      liveFix != null -> {
        activeLat = liveFix.latitude
        activeLon = liveFix.longitude
        activeAlt = liveFix.altitudeMeters
        activeAccuracyMeters = liveFix.accuracyMeters
        activeTimestamp = liveFix.timestampMillis
        activeCityLabel = null
        isUsingCachedGps = false
        gpsStatus = GpsStatusCode.FIX_ACTIVE
        locationAccuracyTier = GpsLocationEngine.classifyAccuracy(liveFix.accuracyMeters)
      }

      cachedFix != null && QiblaMath.isValidCoordinate(cachedFix.latitude, cachedFix.longitude) -> {
        activeLat = cachedFix.latitude
        activeLon = cachedFix.longitude
        activeAlt = cachedFix.altitudeMeters
        activeAccuracyMeters = cachedFix.accuracyMeters
        activeTimestamp = cachedFix.timestampMillis
        activeCityLabel = null
        isUsingCachedGps = true
        gpsStatus =
          when {
            !prefs.autoGpsEnabled -> GpsStatusCode.AUTO_GPS_DISABLED
            !gpsSnap.isGpsHardwareAvailable -> GpsStatusCode.GPS_UNAVAILABLE
            !gpsSnap.hasPermission -> GpsStatusCode.PERMISSION_DENIED
            !gpsSnap.isProviderEnabled -> GpsStatusCode.LOCATION_SERVICES_DISABLED
            else -> GpsStatusCode.CACHED_LAST_FIX
          }
        locationAccuracyTier = GpsLocationEngine.classifyAccuracy(cachedFix.accuracyMeters)
      }

      else -> {
        activeLat = null
        activeLon = null
        activeAlt = 0.0
        activeAccuracyMeters = null
        activeTimestamp = 0L
        activeCityLabel = null
        isUsingCachedGps = false
        gpsStatus =
          when {
            !prefs.autoGpsEnabled -> GpsStatusCode.AUTO_GPS_DISABLED
            !gpsSnap.isGpsHardwareAvailable -> GpsStatusCode.GPS_UNAVAILABLE
            !gpsSnap.hasPermission -> GpsStatusCode.PERMISSION_DENIED
            !gpsSnap.isProviderEnabled -> GpsStatusCode.LOCATION_SERVICES_DISABLED
            else -> GpsStatusCode.SEARCHING_FOR_FIX
          }
        locationAccuracyTier = AccuracyTier.UNAVAILABLE
      }
    }

    val hasValidLocation =
      activeLat != null && activeLon != null && QiblaMath.isValidCoordinate(activeLat, activeLon)

    val qiblaBearing =
      if (hasValidLocation && activeLat != null && activeLon != null) {
        QiblaMath.calculateQiblaBearing(activeLat, activeLon)
      } else {
        null
      }

    val distanceKm =
      if (hasValidLocation && activeLat != null && activeLon != null) {
        QiblaMath.calculateDistanceToKaabaKm(activeLat, activeLon)
      } else {
        null
      }

    // Compute magnetic declination once per coordinate & altitude snapshot
    val declinationDeg =
      if (hasValidLocation && activeLat != null && activeLon != null) {
        val key =
          String.format(Locale.US, "%.3f,%.3f,%.0f", activeLat, activeLon, activeAlt)
        if (cachedDeclinationKey == key && cachedDeclinationValue != null) {
          cachedDeclinationValue
        } else {
          val computed =
            declinationProvider.getDeclinationDegrees(
              latitude = activeLat,
              longitude = activeLon,
              altitudeMeters = activeAlt,
              timestampMillis = System.currentTimeMillis(),
            )
          cachedDeclinationKey = key
          cachedDeclinationValue = computed
          computed
        }
      } else {
        null
      }

    // Apply declination strictly once to convert Magnetic Heading -> True Heading
    val magneticHeading = sensorSnap.magneticHeadingDegrees
    val trueHeading =
      magneticHeading?.let { mag ->
        QiblaMath.applyMagneticDeclination(
          magneticHeadingDegrees = mag,
          declinationDegrees = declinationDeg,
          declinationEnabled = prefs.magneticDeclinationEnabled,
        )
      }

    val isHeadingReliable =
      sensorSnap.activeSource != CompassSensorSource.UNAVAILABLE &&
        trueHeading != null &&
        !sensorSnap.isSensorUnreliable

    val alignmentEval =
      alignmentTracker.evaluate(
        headingDegrees = trueHeading,
        qiblaBearingDegrees = qiblaBearing,
        isHeadingReliable = isHeadingReliable,
        isLocationValid = hasValidLocation && qiblaBearing != null,
        vibrationEnabled = prefs.vibrationEnabled,
        feedbackMode = prefs.compassFeedbackMode,
        activeToleranceDegrees = prefs.alignmentToleranceDegrees,
      )

    if (alignmentEval.shouldTriggerHaptic) {
      hapticPlayer.playAlignmentCue()
    }

    val initPhase =
      when {
        sensorSnap.activeSource == CompassSensorSource.UNAVAILABLE -> InitializationPhase.UNAVAILABLE
        trueHeading != null && hasValidLocation -> InitializationPhase.READY
        else -> InitializationPhase.INITIALIZING
      }

    return QiblaAppUiState(
      preferences = prefs,
      isPreferencesLoaded = true,
      compass =
        QiblaCompassUiState(
          initializationPhase = initPhase,
          gpsStatus = gpsStatus,
          locationAccuracyTier = locationAccuracyTier,
          compassAccuracyTier = sensorSnap.accuracyTier,
          sensorSource = sensorSnap.activeSource,
          isSensorUnreliable = sensorSnap.isSensorUnreliable,
          qiblaBearingDegrees = qiblaBearing,
          currentHeadingDegrees = trueHeading,
          magneticHeadingDegrees = magneticHeading,
          angularDifferenceSigned = alignmentEval.angularDifferenceSigned,
          angularDifferenceAbs = alignmentEval.angularDifferenceAbs,
          distanceToKaabaKm = distanceKm,
          isQiblaAligned = alignmentEval.isAligned,
          magneticDeclinationDegrees = declinationDeg,
          activeLocationLabel = activeCityLabel,
          isManualLocationActive = manualValid,
          hasValidLocation = hasValidLocation,
        ),
      location =
        LocationScreenUiState(
          gpsStatus = gpsStatus,
          locationAccuracyTier = locationAccuracyTier,
          autoGpsEnabled = prefs.autoGpsEnabled,
          hasLocationPermission = gpsSnap.hasPermission,
          isLocationProviderEnabled = gpsSnap.isProviderEnabled,
          isGpsHardwareAvailable = gpsSnap.isGpsHardwareAvailable,
          latitude = activeLat,
          longitude = activeLon,
          altitudeMeters = activeAlt.takeIf { hasValidLocation },
          gpsAccuracyMeters = activeAccuracyMeters,
          lastUpdatedMillis = activeTimestamp,
          cityLabel = activeCityLabel,
          isManualOverrideActive = manualValid,
          isCachedLastGpsFix = isUsingCachedGps,
        ),
      calibration =
        CalibrationScreenUiState(
          compassAccuracyTier = sensorSnap.accuracyTier,
          sensorSource = sensorSnap.activeSource,
          isSensorUnreliable = sensorSnap.isSensorUnreliable,
          hasRotationVector = sensorSnap.hasRotationVector,
          hasMagnetometer = sensorSnap.hasMagnetometer,
          hasAccelerometer = sensorSnap.hasAccelerometer,
          magneticFieldStrengthMicroTesla = sensorSnap.magneticFieldStrengthMicroTesla,
        ),
      adBannerState = AdBannerPreparationState(),
      manualCityInput = inputs.first,
      manualLatInput = inputs.second,
      manualLonInput = inputs.third,
      manualLatError = errors.first,
      manualLonError = errors.second,
    )
  }

  fun onAppForeground() {
    isForegroundActive = true
    compassEngine?.start()
    if (_uiState.value.preferences.autoGpsEnabled) {
      gpsEngine?.start()
    } else {
      gpsEngine?.refreshStatus()
    }
  }

  fun onAppBackground() {
    isForegroundActive = false
    compassEngine?.stop()
    gpsEngine?.stop()
    alignmentTracker.reset()
  }

  fun onLocationPermissionResult() {
    gpsEngine?.refreshStatus()
    if (isForegroundActive && _uiState.value.preferences.autoGpsEnabled) {
      gpsEngine?.start()
    }
  }

  fun refreshGpsLocation() {
    gpsEngine?.refreshStatus()
    if (_uiState.value.preferences.autoGpsEnabled) {
      gpsEngine?.start()
    }
  }

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch { settingsRepository.setLanguage(language) }
  }

  fun setThemeMode(themeMode: AppThemeMode) {
    viewModelScope.launch { settingsRepository.setThemeMode(themeMode) }
  }

  fun setVibrationEnabled(enabled: Boolean) {
    viewModelScope.launch { settingsRepository.setVibrationEnabled(enabled) }
  }

  fun setAutoGpsEnabled(enabled: Boolean) {
    viewModelScope.launch {
      settingsRepository.setAutoGpsEnabled(enabled)
      if (enabled && isForegroundActive) {
        gpsEngine?.start()
      } else if (!enabled) {
        gpsEngine?.stop()
        gpsEngine?.refreshStatus()
      }
    }
  }

  fun setCompassFeedbackMode(mode: CompassFeedbackMode) {
    viewModelScope.launch { settingsRepository.setCompassFeedbackMode(mode) }
  }

  fun setMagneticDeclinationEnabled(enabled: Boolean) {
    viewModelScope.launch { settingsRepository.setMagneticDeclinationEnabled(enabled) }
  }

  fun setAlignmentToleranceDegrees(toleranceDegrees: Double) {
    alignmentTracker.reset()
    viewModelScope.launch { settingsRepository.setAlignmentToleranceDegrees(toleranceDegrees) }
  }

  fun onManualCityChange(value: String) {
    manualCityInput.value = value
  }

  fun onManualLatChange(value: String) {
    manualLatInput.value = value
    manualLatError.value = false
  }

  fun onManualLonChange(value: String) {
    manualLonInput.value = value
    manualLonError.value = false
  }

  fun saveManualLocation(): Boolean {
    val latVal = manualLatInput.value.trim().toDoubleOrNull()
    val lonVal = manualLonInput.value.trim().toDoubleOrNull()
    val latValid = latVal != null && latVal in -90.0..90.0
    val lonValid = lonVal != null && lonVal in -180.0..180.0

    manualLatError.value = !latValid
    manualLonError.value = !lonValid

    if (!latValid || !lonValid) return false

    alignmentTracker.reset()
    viewModelScope.launch {
      settingsRepository.saveManualLocation(
        cityLabel = manualCityInput.value,
        latitude = String.format(Locale.US, "%.4f", latVal),
        longitude = String.format(Locale.US, "%.4f", lonVal),
        updatedAtMillis = System.currentTimeMillis(),
      )
    }
    return true
  }

  fun clearManualLocation() {
    manualCityInput.value = ""
    manualLatInput.value = ""
    manualLonInput.value = ""
    manualLatError.value = false
    manualLonError.value = false
    alignmentTracker.reset()
    viewModelScope.launch { settingsRepository.clearManualLocation() }
    if (isForegroundActive && _uiState.value.preferences.autoGpsEnabled) {
      gpsEngine?.start()
    }
  }

  fun resetAllSettings() {
    manualCityInput.value = ""
    manualLatInput.value = ""
    manualLonInput.value = ""
    manualLatError.value = false
    manualLonError.value = false
    alignmentTracker.reset()
    viewModelScope.launch {
      settingsRepository.resetToDefaults()
      if (isForegroundActive) {
        gpsEngine?.start()
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    compassEngine?.stop()
    gpsEngine?.stop()
  }

  class Factory(private val application: Application) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return QiblaViewModel(
        settingsRepository = DataStoreSettingsRepository(application),
        compassEngine = CompassSensorEngine(application),
        gpsEngine = GpsLocationEngine(application),
        declinationProvider = AndroidGeomagneticDeclinationProvider(),
        hapticPlayer = AndroidAlignmentHapticPlayer(application),
      ) as T
    }
  }
}
