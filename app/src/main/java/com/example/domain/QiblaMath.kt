package com.example.domain

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure Double-precision spherical trigonometry & angular math engine for QIBLA PRO.
 * Operates completely offline with zero hardcoded city bearings.
 */
object QiblaMath {
  const val KAABA_LATITUDE: Double = 21.4225
  const val KAABA_LONGITUDE: Double = 39.8262
  private const val EARTH_RADIUS_KM: Double = 6371.0088
  private const val KAABA_PROXIMITY_THRESHOLD_KM: Double = 0.01

  fun isValidCoordinate(latitude: Double?, longitude: Double?): Boolean {
    if (latitude == null || longitude == null) return false
    if (!latitude.isFinite() || !longitude.isFinite()) return false
    return latitude in -90.0..90.0 && longitude in -180.0..180.0
  }

  /**
   * Normalizes any finite angle in degrees into [0.0, 360.0).
   */
  fun normalizeAngle(degrees: Double): Double {
    if (!degrees.isFinite()) return 0.0
    val mod = degrees % 360.0
    val positive = if (mod < 0.0) mod + 360.0 else mod
    return if (positive == 360.0 || positive == -0.0) 0.0 else positive
  }

  /**
   * Returns the shortest signed angular difference from [fromDegrees] to [toDegrees]
   * in the range (-180.0, 180.0].
   * Positive = clockwise rotation needed; Negative = counter-clockwise rotation needed.
   */
  fun shortestSignedAngleDiff(fromDegrees: Double, toDegrees: Double): Double {
    if (!fromDegrees.isFinite() || !toDegrees.isFinite()) return 0.0
    val diff = normalizeAngle(toDegrees - fromDegrees)
    return if (diff > 180.0) diff - 360.0 else diff
  }

  /**
   * Returns the shortest unsigned angular separation in [0.0, 180.0].
   */
  fun shortestAbsoluteAngleDiff(fromDegrees: Double, toDegrees: Double): Double =
    abs(shortestSignedAngleDiff(fromDegrees, toDegrees))

  /**
   * Applies magnetic declination once to convert Magnetic Heading -> True Heading.
   *
   * Convention (matching android.hardware.GeomagneticField.getDeclination()):
   * Positive declination means Magnetic North is East of True North, so:
   *   True Heading = normalizeAngle(Magnetic Heading + Declination)
   */
  fun applyMagneticDeclination(
    magneticHeadingDegrees: Double,
    declinationDegrees: Double?,
    declinationEnabled: Boolean,
  ): Double {
    if (!magneticHeadingDegrees.isFinite()) return 0.0
    val correction =
      if (declinationEnabled && declinationDegrees != null && declinationDegrees.isFinite()) {
        declinationDegrees
      } else {
        0.0
      }
    return normalizeAngle(magneticHeadingDegrees + correction)
  }

  /**
   * Smooths an angle update across the 0°/360° boundary using shortest-arc delta.
   */
  fun smoothAngle(previousDegrees: Double?, rawDegrees: Double, alpha: Double = 0.18): Double {
    val normalizedRaw = normalizeAngle(rawDegrees)
    if (previousDegrees == null || !previousDegrees.isFinite()) return normalizedRaw
    val clampedAlpha = alpha.coerceIn(0.01, 1.0)
    val delta = shortestSignedAngleDiff(previousDegrees, normalizedRaw)
    return normalizeAngle(previousDegrees + clampedAlpha * delta)
  }

  /**
   * Computes the initial great-circle bearing (forward azimuth) in degrees [0.0, 360.0)
   * from the user's coordinates to the Holy Kaaba (21.4225, 39.8262) relative to True North.
   *
   * Returns null if coordinates are invalid or the user is directly at the Kaaba (< 10m).
   */
  fun calculateQiblaBearing(userLatitude: Double, userLongitude: Double): Double? {
    if (!isValidCoordinate(userLatitude, userLongitude)) return null

    val distanceKm = calculateDistanceToKaabaKm(userLatitude, userLongitude) ?: return null
    if (distanceKm < KAABA_PROXIMITY_THRESHOLD_KM) return null

    val lat1 = Math.toRadians(userLatitude)
    val lon1 = Math.toRadians(userLongitude)
    val lat2 = Math.toRadians(KAABA_LATITUDE)
    val lon2 = Math.toRadians(KAABA_LONGITUDE)
    val deltaLon = lon2 - lon1

    val y = sin(deltaLon) * cos(lat2)
    val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(deltaLon)
    val theta = atan2(y, x)
    return normalizeAngle(theta * 180.0 / PI)
  }

  /**
   * Computes the great-circle Haversine distance in kilometers to the Holy Kaaba.
   */
  fun calculateDistanceToKaabaKm(userLatitude: Double, userLongitude: Double): Double? {
    if (!isValidCoordinate(userLatitude, userLongitude)) return null

    val lat1 = Math.toRadians(userLatitude)
    val lon1 = Math.toRadians(userLongitude)
    val lat2 = Math.toRadians(KAABA_LATITUDE)
    val lon2 = Math.toRadians(KAABA_LONGITUDE)

    val dLat = lat2 - lat1
    val dLon = lon2 - lon1
    val a = sin(dLat / 2.0).let { it * it } + cos(lat1) * cos(lat2) * sin(dLon / 2.0).let { it * it }
    val c = 2.0 * asin(sqrt(a.coerceIn(0.0, 1.0)))
    return EARTH_RADIUS_KM * c
  }
}
