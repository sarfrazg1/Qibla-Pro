package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.QiblaMath
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.qiblaDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "qibla_pro_settings")

interface SettingsRepository {
  val preferences: Flow<UserPreferences>

  suspend fun setLanguage(language: AppLanguage)

  suspend fun setThemeMode(themeMode: AppThemeMode)

  suspend fun setVibrationEnabled(enabled: Boolean)

  suspend fun setAutoGpsEnabled(enabled: Boolean)

  suspend fun setCompassFeedbackMode(mode: CompassFeedbackMode)

  suspend fun setMagneticDeclinationEnabled(enabled: Boolean)

  suspend fun setAlignmentToleranceDegrees(toleranceDegrees: Double)

  suspend fun saveManualLocation(
    cityLabel: String,
    latitude: String,
    longitude: String,
    updatedAtMillis: Long,
  )

  suspend fun clearManualLocation()

  suspend fun saveLastValidGpsFix(fix: SavedGpsFix)

  suspend fun resetToDefaults()
}

class DataStoreSettingsRepository(private val dataStore: DataStore<Preferences>) : SettingsRepository {

  constructor(context: Context) : this(context.applicationContext.qiblaDataStore)

  private object Keys {
    val LANGUAGE = stringPreferencesKey("app_language")
    val THEME_MODE = stringPreferencesKey("app_theme_mode")
    val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
    val AUTO_GPS_ENABLED = booleanPreferencesKey("auto_gps_enabled")
    val COMPASS_FEEDBACK_MODE = stringPreferencesKey("compass_feedback_mode")
    val MAGNETIC_DECLINATION_ENABLED = booleanPreferencesKey("magnetic_declination_enabled")
    val ALIGNMENT_TOLERANCE_DEGREES = doublePreferencesKey("alignment_tolerance_degrees")
    val USE_MANUAL_LOCATION = booleanPreferencesKey("use_manual_location")
    val MANUAL_CITY_LABEL = stringPreferencesKey("manual_city_label")
    val MANUAL_LATITUDE = stringPreferencesKey("manual_latitude")
    val MANUAL_LONGITUDE = stringPreferencesKey("manual_longitude")
    val MANUAL_UPDATED_AT = longPreferencesKey("manual_updated_at")

    val LAST_GPS_LAT = doublePreferencesKey("last_gps_lat")
    val LAST_GPS_LON = doublePreferencesKey("last_gps_lon")
    val LAST_GPS_ALT = doublePreferencesKey("last_gps_alt")
    val LAST_GPS_ACCURACY = floatPreferencesKey("last_gps_accuracy")
    val LAST_GPS_TIME = longPreferencesKey("last_gps_time")
  }

  override val preferences: Flow<UserPreferences> =
    dataStore.data
      .catch { exception ->
        if (exception is IOException) {
          emit(emptyPreferences())
        } else {
          throw exception
        }
      }
      .map { prefs ->
        val lat = prefs[Keys.LAST_GPS_LAT]
        val lon = prefs[Keys.LAST_GPS_LON]
        val savedGps =
          if (QiblaMath.isValidCoordinate(lat, lon) && lat != null && lon != null) {
            SavedGpsFix(
              latitude = lat,
              longitude = lon,
              altitudeMeters = prefs[Keys.LAST_GPS_ALT] ?: 0.0,
              accuracyMeters = prefs[Keys.LAST_GPS_ACCURACY] ?: Float.MAX_VALUE,
              timestampMillis = prefs[Keys.LAST_GPS_TIME] ?: 0L,
            )
          } else {
            null
          }

        val rawTolerance = prefs[Keys.ALIGNMENT_TOLERANCE_DEGREES]
        val tolerance =
          if (rawTolerance != null && rawTolerance in 0.5..10.0) {
            rawTolerance
          } else {
            UserPreferences.DEFAULT_TOLERANCE_DEGREES
          }

        UserPreferences(
          language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
          themeMode = AppThemeMode.fromKey(prefs[Keys.THEME_MODE]),
          vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
          autoGpsEnabled = prefs[Keys.AUTO_GPS_ENABLED] ?: true,
          compassFeedbackMode = CompassFeedbackMode.fromKey(prefs[Keys.COMPASS_FEEDBACK_MODE]),
          magneticDeclinationEnabled = prefs[Keys.MAGNETIC_DECLINATION_ENABLED] ?: true,
          alignmentToleranceDegrees = tolerance,
          useManualLocation = prefs[Keys.USE_MANUAL_LOCATION] ?: false,
          manualCityLabel = prefs[Keys.MANUAL_CITY_LABEL] ?: "",
          manualLatitude = prefs[Keys.MANUAL_LATITUDE] ?: "",
          manualLongitude = prefs[Keys.MANUAL_LONGITUDE] ?: "",
          manualUpdatedTimestamp = prefs[Keys.MANUAL_UPDATED_AT] ?: 0L,
          lastValidGpsFix = savedGps,
        )
      }

  override suspend fun setLanguage(language: AppLanguage) {
    dataStore.edit { it[Keys.LANGUAGE] = language.code }
  }

  override suspend fun setThemeMode(themeMode: AppThemeMode) {
    dataStore.edit { it[Keys.THEME_MODE] = themeMode.key }
  }

  override suspend fun setVibrationEnabled(enabled: Boolean) {
    dataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
  }

  override suspend fun setAutoGpsEnabled(enabled: Boolean) {
    dataStore.edit { it[Keys.AUTO_GPS_ENABLED] = enabled }
  }

  override suspend fun setCompassFeedbackMode(mode: CompassFeedbackMode) {
    dataStore.edit { it[Keys.COMPASS_FEEDBACK_MODE] = mode.key }
  }

  override suspend fun setMagneticDeclinationEnabled(enabled: Boolean) {
    dataStore.edit { it[Keys.MAGNETIC_DECLINATION_ENABLED] = enabled }
  }

  override suspend fun setAlignmentToleranceDegrees(toleranceDegrees: Double) {
    val safeTolerance = toleranceDegrees.coerceIn(0.5, 10.0)
    dataStore.edit { it[Keys.ALIGNMENT_TOLERANCE_DEGREES] = safeTolerance }
  }

  override suspend fun saveManualLocation(
    cityLabel: String,
    latitude: String,
    longitude: String,
    updatedAtMillis: Long,
  ) {
    dataStore.edit { prefs ->
      prefs[Keys.USE_MANUAL_LOCATION] = true
      prefs[Keys.MANUAL_CITY_LABEL] = cityLabel.trim()
      prefs[Keys.MANUAL_LATITUDE] = latitude.trim()
      prefs[Keys.MANUAL_LONGITUDE] = longitude.trim()
      prefs[Keys.MANUAL_UPDATED_AT] = updatedAtMillis
    }
  }

  override suspend fun clearManualLocation() {
    dataStore.edit { prefs ->
      prefs[Keys.USE_MANUAL_LOCATION] = false
      prefs[Keys.MANUAL_CITY_LABEL] = ""
      prefs[Keys.MANUAL_LATITUDE] = ""
      prefs[Keys.MANUAL_LONGITUDE] = ""
      prefs[Keys.MANUAL_UPDATED_AT] = 0L
    }
  }

  override suspend fun saveLastValidGpsFix(fix: SavedGpsFix) {
    if (!QiblaMath.isValidCoordinate(fix.latitude, fix.longitude)) return
    dataStore.edit { prefs ->
      prefs[Keys.LAST_GPS_LAT] = fix.latitude
      prefs[Keys.LAST_GPS_LON] = fix.longitude
      prefs[Keys.LAST_GPS_ALT] = fix.altitudeMeters
      prefs[Keys.LAST_GPS_ACCURACY] = fix.accuracyMeters
      prefs[Keys.LAST_GPS_TIME] = fix.timestampMillis
    }
  }

  override suspend fun resetToDefaults() {
    dataStore.edit { it.clear() }
  }
}
