package com.example.domain

/**
 * Standardized 4-tier accuracy system for both GPS and compass hardware sensors.
 */
enum class AccuracyTier {
  GOOD,
  MODERATE,
  LOW,
  UNAVAILABLE,
}

enum class CompassSensorSource {
  ROTATION_VECTOR,
  ACCEL_MAGNETOMETER,
  UNAVAILABLE,
}

enum class GpsStatusCode {
  PERMISSION_DENIED,
  LOCATION_SERVICES_DISABLED,
  GPS_UNAVAILABLE,
  SEARCHING_FOR_FIX,
  FIX_ACTIVE,
  CACHED_LAST_FIX,
  MANUAL_MODE,
  AUTO_GPS_DISABLED,
}

enum class InitializationPhase {
  INITIALIZING,
  READY,
  UNAVAILABLE,
}

data class QiblaCompassUiState(
  val initializationPhase: InitializationPhase = InitializationPhase.INITIALIZING,
  val gpsStatus: GpsStatusCode = GpsStatusCode.SEARCHING_FOR_FIX,
  val locationAccuracyTier: AccuracyTier = AccuracyTier.UNAVAILABLE,
  val compassAccuracyTier: AccuracyTier = AccuracyTier.UNAVAILABLE,
  val sensorSource: CompassSensorSource = CompassSensorSource.UNAVAILABLE,
  val isSensorUnreliable: Boolean = false,
  val qiblaBearingDegrees: Double? = null,
  val currentHeadingDegrees: Double? = null,
  val magneticHeadingDegrees: Double? = null,
  val angularDifferenceSigned: Double? = null,
  val angularDifferenceAbs: Double? = null,
  val distanceToKaabaKm: Double? = null,
  val isQiblaAligned: Boolean = false,
  val magneticDeclinationDegrees: Double? = null,
  val activeLocationLabel: String? = null,
  val isManualLocationActive: Boolean = false,
  val hasValidLocation: Boolean = false,
  val kaabaLatitude: Double = QiblaMath.KAABA_LATITUDE,
  val kaabaLongitude: Double = QiblaMath.KAABA_LONGITUDE,
)

data class LocationScreenUiState(
  val gpsStatus: GpsStatusCode = GpsStatusCode.SEARCHING_FOR_FIX,
  val locationAccuracyTier: AccuracyTier = AccuracyTier.UNAVAILABLE,
  val autoGpsEnabled: Boolean = true,
  val hasLocationPermission: Boolean = false,
  val isLocationProviderEnabled: Boolean = false,
  val isGpsHardwareAvailable: Boolean = true,
  val latitude: Double? = null,
  val longitude: Double? = null,
  val altitudeMeters: Double? = null,
  val gpsAccuracyMeters: Float? = null,
  val lastUpdatedMillis: Long = 0L,
  val cityLabel: String? = null,
  val isManualOverrideActive: Boolean = false,
  val isCachedLastGpsFix: Boolean = false,
)

data class CalibrationScreenUiState(
  val compassAccuracyTier: AccuracyTier = AccuracyTier.UNAVAILABLE,
  val sensorSource: CompassSensorSource = CompassSensorSource.UNAVAILABLE,
  val isSensorUnreliable: Boolean = false,
  val hasRotationVector: Boolean = false,
  val hasMagnetometer: Boolean = false,
  val hasAccelerometer: Boolean = false,
  val magneticFieldStrengthMicroTesla: Float? = null,
)
