package com.example.location

import android.hardware.GeomagneticField
import com.example.domain.QiblaMath

fun interface DeclinationProvider {
  fun getDeclinationDegrees(
    latitude: Double,
    longitude: Double,
    altitudeMeters: Double,
    timestampMillis: Long,
  ): Double?
}

/**
 * Computes magnetic declination offline using Android's GeomagneticField (WMM model).
 */
class AndroidGeomagneticDeclinationProvider : DeclinationProvider {
  override fun getDeclinationDegrees(
    latitude: Double,
    longitude: Double,
    altitudeMeters: Double,
    timestampMillis: Long,
  ): Double? {
    if (!QiblaMath.isValidCoordinate(latitude, longitude)) return null
    val safeAlt = if (altitudeMeters.isFinite()) altitudeMeters.toFloat() else 0f
    val field =
      GeomagneticField(
        latitude.toFloat(),
        longitude.toFloat(),
        safeAlt,
        timestampMillis,
      )
    return field.declination.toDouble().takeIf { it.isFinite() }
  }
}
