package com.example.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.domain.AccuracyTier
import com.example.domain.QiblaMath
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class GpsFix(
  val latitude: Double,
  val longitude: Double,
  val altitudeMeters: Double,
  val accuracyMeters: Float,
  val timestampMillis: Long,
)

data class GpsLocationSnapshot(
  val hasPermission: Boolean = false,
  val isGpsHardwareAvailable: Boolean = true,
  val isProviderEnabled: Boolean = false,
  val isListening: Boolean = false,
  val currentFix: GpsFix? = null,
)

/**
 * Pure offline GPS location engine built on Android's LocationManager.GPS_PROVIDER.
 *
 * - Never fabricates coordinates or silently substitutes a default location.
 * - Works offline via satellite GPS without internet, Firebase, or Play Services.
 * - Cleans up listeners promptly when stopped.
 */
class GpsLocationEngine(
  context: Context,
) {
  private val appContext = context.applicationContext
  private val locationManager =
    appContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

  private var isRegistered = false

  private val _snapshot = MutableStateFlow(GpsLocationSnapshot())
  val snapshot: StateFlow<GpsLocationSnapshot> = _snapshot.asStateFlow()

  private val locationListener =
    object : LocationListener {
      override fun onLocationChanged(location: Location) {
        handleIncomingLocation(location)
      }

      override fun onProviderEnabled(provider: String) {
        if (provider == LocationManager.GPS_PROVIDER) {
          refreshStatus()
        }
      }

      override fun onProviderDisabled(provider: String) {
        if (provider == LocationManager.GPS_PROVIDER) {
          _snapshot.update { it.copy(isProviderEnabled = false) }
        }
      }

      @Deprecated("Required for API 24-28 LocationListener compatibility")
      override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
    }

  fun hasLocationPermission(): Boolean {
    val fine =
      ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    val coarse =
      ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    return fine || coarse
  }

  fun refreshStatus() {
    val permissionGranted = hasLocationPermission()
    val manager = locationManager
    val hardwareAvailable =
      manager != null &&
        (manager.allProviders.contains(LocationManager.GPS_PROVIDER) ||
          manager.getProvider(LocationManager.GPS_PROVIDER) != null)
    val providerEnabled =
      if (manager != null && hardwareAvailable) {
        runCatching { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
      } else {
        false
      }

    _snapshot.update {
      it.copy(
        hasPermission = permissionGranted,
        isGpsHardwareAvailable = hardwareAvailable,
        isProviderEnabled = providerEnabled,
      )
    }
  }

  @SuppressLint("MissingPermission")
  fun start() {
    refreshStatus()
    val state = _snapshot.value
    val manager = locationManager ?: return

    if (!state.hasPermission || !state.isGpsHardwareAvailable || !state.isProviderEnabled) {
      stop()
      return
    }

    // Seed with real OS lastKnownLocation if valid (never fabricated)
    if (_snapshot.value.currentFix == null) {
      runCatching { manager.getLastKnownLocation(LocationManager.GPS_PROVIDER) }
        .getOrNull()
        ?.let { lastKnown -> handleIncomingLocation(lastKnown) }
    }

    if (!isRegistered) {
      runCatching {
        manager.requestLocationUpdates(
          LocationManager.GPS_PROVIDER,
          MIN_UPDATE_INTERVAL_MS,
          MIN_UPDATE_DISTANCE_METERS,
          locationListener,
          Looper.getMainLooper(),
        )
        isRegistered = true
        _snapshot.update { it.copy(isListening = true) }
      }
    }
  }

  fun stop() {
    if (isRegistered) {
      runCatching { locationManager?.removeUpdates(locationListener) }
      isRegistered = false
    }
    _snapshot.update { it.copy(isListening = false) }
  }

  private fun handleIncomingLocation(location: Location) {
    val lat = location.latitude
    val lon = location.longitude
    // Reject invalid coordinates and uninitialized (0.0, 0.0) GPS placeholders
    if (!QiblaMath.isValidCoordinate(lat, lon) || (lat == 0.0 && lon == 0.0)) return

    val accuracy =
      if (location.hasAccuracy() && location.accuracy.isFinite() && location.accuracy > 0f) {
        location.accuracy
      } else {
        Float.MAX_VALUE
      }

    val fix =
      GpsFix(
        latitude = lat,
        longitude = lon,
        altitudeMeters = if (location.hasAltitude()) location.altitude else 0.0,
        accuracyMeters = accuracy,
        timestampMillis = if (location.time > 0L) location.time else System.currentTimeMillis(),
      )
    _snapshot.update { it.copy(currentFix = fix) }
  }

  companion object {
    private const val MIN_UPDATE_INTERVAL_MS = 4_000L
    private const val MIN_UPDATE_DISTANCE_METERS = 5f

    fun classifyAccuracy(accuracyMeters: Float?): AccuracyTier =
      when {
        accuracyMeters == null || !accuracyMeters.isFinite() || accuracyMeters == Float.MAX_VALUE ->
          AccuracyTier.UNAVAILABLE
        accuracyMeters <= 25f -> AccuracyTier.GOOD
        accuracyMeters <= 80f -> AccuracyTier.MODERATE
        else -> AccuracyTier.LOW
      }
  }
}
