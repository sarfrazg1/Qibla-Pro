package com.example.data

enum class AppLanguage(val code: String) {
  ENGLISH("en"),
  URDU("ur");

  companion object {
    fun fromCode(code: String?): AppLanguage =
      entries.firstOrNull { it.code == code } ?: ENGLISH
  }
}

enum class AppThemeMode(val key: String) {
  DARK("dark"),
  LIGHT("light");

  companion object {
    fun fromKey(key: String?): AppThemeMode =
      entries.firstOrNull { it.key == key } ?: DARK
  }
}

enum class CompassFeedbackMode(val key: String) {
  VISUAL_AND_HAPTIC("visual_haptic"),
  VISUAL_ONLY("visual_only"),
  SUBTLE_INDICATOR("subtle");

  companion object {
    fun fromKey(key: String?): CompassFeedbackMode =
      entries.firstOrNull { it.key == key } ?: VISUAL_AND_HAPTIC
  }
}

data class SavedGpsFix(
  val latitude: Double,
  val longitude: Double,
  val altitudeMeters: Double = 0.0,
  val accuracyMeters: Float,
  val timestampMillis: Long,
)

data class UserPreferences(
  val language: AppLanguage = AppLanguage.ENGLISH,
  val themeMode: AppThemeMode = AppThemeMode.DARK,
  val vibrationEnabled: Boolean = true,
  val autoGpsEnabled: Boolean = true,
  val compassFeedbackMode: CompassFeedbackMode = CompassFeedbackMode.VISUAL_AND_HAPTIC,
  val magneticDeclinationEnabled: Boolean = true,
  val alignmentToleranceDegrees: Double = DEFAULT_TOLERANCE_DEGREES,
  val useManualLocation: Boolean = false,
  val manualCityLabel: String = "",
  val manualLatitude: String = "",
  val manualLongitude: String = "",
  val manualUpdatedTimestamp: Long = 0L,
  val lastValidGpsFix: SavedGpsFix? = null,
) {
  companion object {
    const val DEFAULT_TOLERANCE_DEGREES = 3.0
    val SUPPORTED_TOLERANCES = listOf(1.0, 2.0, 3.0, 5.0)
  }
}
