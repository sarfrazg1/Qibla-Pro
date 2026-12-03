package com.example

import android.app.Application
import android.content.Intent
import android.hardware.SensorManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import com.example.ads.AdBannerPreparationState
import com.example.ads.AdMobConfig
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.CompassFeedbackMode
import com.example.data.DataStoreSettingsRepository
import com.example.data.SavedGpsFix
import com.example.domain.AccuracyTier
import com.example.domain.GpsStatusCode
import com.example.location.AndroidGeomagneticDeclinationProvider
import com.example.location.GpsLocationEngine
import com.example.sensors.CompassSensorEngine
import com.example.ui.QiblaAppUiState
import com.example.ui.QiblaViewModel
import com.example.ui.components.AdBannerSlot
import com.example.ui.localization.LocalAppStrings
import com.example.ui.localization.stringsFor
import com.example.ui.navigation.QiblaProApp
import com.example.ui.theme.QiblaProTheme
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class QiblaProRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @get:Rule
  val tempFolder = TemporaryFolder()

  private fun createScopedRepo(file: File): Pair<DataStoreSettingsRepository, Job> {
    val job = SupervisorJob()
    val scope = CoroutineScope(Dispatchers.IO + job)
    val dataStore =
      PreferenceDataStoreFactory.create(
        scope = scope,
        produceFile = { file },
      )
    return DataStoreSettingsRepository(dataStore) to job
  }

  @Test
  fun `datastore persists settings including alignment tolerance and last valid gps fix across restart`() = runBlocking {
    val prefsFile = File(tempFolder.root, "qibla_restart_test.preferences_pb")

    val (repo1, job1) = createScopedRepo(prefsFile)
    repo1.setLanguage(AppLanguage.URDU)
    repo1.setThemeMode(AppThemeMode.LIGHT)
    repo1.setVibrationEnabled(false)
    repo1.setAutoGpsEnabled(false)
    repo1.setCompassFeedbackMode(CompassFeedbackMode.VISUAL_ONLY)
    repo1.setMagneticDeclinationEnabled(false)
    repo1.setAlignmentToleranceDegrees(5.0)
    repo1.saveManualLocation("Lahore", "31.5204", "74.3587", 123456L)
    repo1.saveLastValidGpsFix(
      SavedGpsFix(
        latitude = 30.1575,
        longitude = 71.5249,
        altitudeMeters = 129.0,
        accuracyMeters = 12.5f,
        timestampMillis = 999999L,
      ),
    )

    val saved1 = repo1.preferences.first()
    assertEquals(AppLanguage.URDU, saved1.language)
    assertEquals(AppThemeMode.LIGHT, saved1.themeMode)
    assertFalse(saved1.vibrationEnabled)
    assertFalse(saved1.autoGpsEnabled)
    assertEquals(CompassFeedbackMode.VISUAL_ONLY, saved1.compassFeedbackMode)
    assertFalse(saved1.magneticDeclinationEnabled)
    assertEquals(5.0, saved1.alignmentToleranceDegrees, 1e-6)
    assertTrue(saved1.useManualLocation)
    assertEquals("Lahore", saved1.manualCityLabel)
    val savedGps = saved1.lastValidGpsFix
    assertNotNull(savedGps)
    assertEquals(30.1575, savedGps!!.latitude, 1e-6)
    assertEquals(71.5249, savedGps.longitude, 1e-6)

    job1.cancelAndJoin()

    val (repo2, job2) = createScopedRepo(prefsFile)
    val reloaded = repo2.preferences.first()
    assertEquals(saved1, reloaded)

    repo2.resetToDefaults()
    val reset = repo2.preferences.first()
    assertEquals(AppLanguage.ENGLISH, reset.language)
    assertEquals(AppThemeMode.DARK, reset.themeMode)
    assertTrue(reset.vibrationEnabled)
    assertTrue(reset.autoGpsEnabled)
    assertEquals(3.0, reset.alignmentToleranceDegrees, 1e-6)
    assertFalse(reset.useManualLocation)
    assertNull(reset.lastValidGpsFix)
    job2.cancelAndJoin()
  }

  @Test
  fun `android geomagnetic field declination and accuracy classifiers work accurately`() {
    val provider = AndroidGeomagneticDeclinationProvider()
    val now = 1767225600000L // 2026-01-01T00:00:00Z

    // New York has negative declination (~ -12° to -13°)
    val nyDecl = provider.getDeclinationDegrees(40.7128, -74.0060, 10.0, now)
    assertNotNull(nyDecl)
    assertTrue("Expected negative declination in NYC, got $nyDecl", nyDecl!! < -10.0)

    // Lahore has positive declination (~ +2° to +4°)
    val lahoreDecl = provider.getDeclinationDegrees(31.5204, 74.3587, 217.0, now)
    assertNotNull(lahoreDecl)
    assertTrue("Expected positive declination in Lahore, got $lahoreDecl", lahoreDecl!! > 1.0)

    // Invalid coordinate returns null
    assertNull(provider.getDeclinationDegrees(95.0, 200.0, 0.0, now))

    // Accuracy tier classifications
    assertEquals(AccuracyTier.GOOD, GpsLocationEngine.classifyAccuracy(12f))
    assertEquals(AccuracyTier.MODERATE, GpsLocationEngine.classifyAccuracy(50f))
    assertEquals(AccuracyTier.LOW, GpsLocationEngine.classifyAccuracy(150f))
    assertEquals(AccuracyTier.UNAVAILABLE, GpsLocationEngine.classifyAccuracy(null))

    assertEquals(
      AccuracyTier.GOOD to false,
      CompassSensorEngine.mapSensorAccuracy(SensorManager.SENSOR_STATUS_ACCURACY_HIGH),
    )
    assertEquals(
      AccuracyTier.MODERATE to false,
      CompassSensorEngine.mapSensorAccuracy(SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM),
    )
    assertEquals(
      AccuracyTier.LOW to false,
      CompassSensorEngine.mapSensorAccuracy(SensorManager.SENSOR_STATUS_ACCURACY_LOW),
    )
    assertEquals(
      AccuracyTier.LOW to true,
      CompassSensorEngine.mapSensorAccuracy(SensorManager.SENSOR_STATUS_UNRELIABLE),
    )
  }

  @Test
  fun `admob build config uses official google test ids by default and hides banner during alignment`() {
    assertEquals("ca-app-pub-3940256099942544~3347511713", AdMobConfig.GOOGLE_TEST_APP_ID)
    assertEquals("ca-app-pub-3940256099942544~3347511713", BuildConfig.ADMOB_APP_ID)
    assertEquals("ca-app-pub-3940256099942544/6300978111", BuildConfig.ADMOB_BANNER_UNIT_ID)
    assertTrue(BuildConfig.ADMOB_USING_TEST_IDS)
    assertEquals(
      "ca-app-pub-3940256099942544/6300978111",
      AdMobConfig.activeBannerUnitId(useTestAds = true),
    )
    assertNull(AdMobConfig.activeBannerUnitId(useTestAds = false))

    composeTestRule.setContent {
      QiblaProTheme {
        androidx.compose.runtime.CompositionLocalProvider(
          LocalAppStrings provides stringsFor(AppLanguage.ENGLISH),
        ) {
          AdBannerSlot(
            adState = AdBannerPreparationState(),
            visibleOnCurrentScreen = true,
            suppressForAlignment = true,
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ad_banner_slot").assertDoesNotExist()
  }

  @Test
  fun `navigation across all 5 screens, distance, tolerance, banner gating, about links, and urdu rtl work`() {
    val prefsFile = File(tempFolder.root, "qibla_ui_test.preferences_pb")
    val (repo, job) = createScopedRepo(prefsFile)
    val viewModel = QiblaViewModel(repo)

    try {
      composeTestRule.setContent {
        val uiState by viewModel.uiState.collectAsState()
        QiblaProApp(
          uiState = uiState,
          onSelectLanguage = viewModel::setLanguage,
          onSelectTheme = viewModel::setThemeMode,
          onToggleVibration = viewModel::setVibrationEnabled,
          onToggleAutoGps = viewModel::setAutoGpsEnabled,
          onSelectFeedbackMode = viewModel::setCompassFeedbackMode,
          onToggleDeclination = viewModel::setMagneticDeclinationEnabled,
          onSelectAlignmentTolerance = viewModel::setAlignmentToleranceDegrees,
          onResetSettings = viewModel::resetAllSettings,
          onManualCityChange = viewModel::onManualCityChange,
          onManualLatChange = viewModel::onManualLatChange,
          onManualLonChange = viewModel::onManualLonChange,
          onSaveManualLocation = viewModel::saveManualLocation,
          onClearManualLocation = viewModel::clearManualLocation,
        )
      }

      composeTestRule.waitForIdle()

      // 1. Verify Home Compass Screen, LTR direction, & Ad banner visible on Home
      composeTestRule.onNodeWithTag("home_compass_screen").assertIsDisplayed()
      composeTestRule.onNodeWithTag("qibla_compass_dial").assertIsDisplayed()
      composeTestRule.onNodeWithTag("ad_banner_slot").assertIsDisplayed()
      assertEquals(
        LayoutDirection.Ltr,
        composeTestRule.onNodeWithTag("home_compass_screen").fetchSemanticsNode().layoutInfo.layoutDirection,
      )

      // 2. Navigate to Location Screen (banner hidden here) & save manual coordinates for Multan
      composeTestRule.onNodeWithTag("nav_tab_location").performClick()
      composeTestRule.waitForIdle()
      composeTestRule.onNodeWithTag("location_screen").assertIsDisplayed()
      composeTestRule.onNodeWithTag("ad_banner_slot").assertDoesNotExist()
      composeTestRule.onNodeWithTag("manual_city_input").performScrollTo().performTextInput("Multan")
      composeTestRule.onNodeWithTag("manual_lat_input").performScrollTo().performTextInput("30.1575")
      composeTestRule.onNodeWithTag("manual_lon_input").performScrollTo().performTextInput("71.5249")
      composeTestRule.onNodeWithTag("save_manual_location_button").performScrollTo().performClick()
      composeTestRule.waitForIdle()

      // Return briefly to Compass tab and verify computed bearing (~260.x°) and Haversine distance (~3,29x km)
      composeTestRule.onNodeWithTag("nav_tab_compass").performClick()
      composeTestRule.waitUntil(timeoutMillis = 3_000) {
        composeTestRule.onAllNodes(hasText("260.", substring = true)).fetchSemanticsNodes().isNotEmpty()
      }
      composeTestRule.onNode(hasText("260.", substring = true)).performScrollTo().assertIsDisplayed()
      composeTestRule.onNode(hasText("3,306", substring = true)).performScrollTo().assertIsDisplayed()

      // 3. Navigate to Calibration Screen -> ad banner is NOT shown here
      composeTestRule.onNodeWithTag("nav_tab_calibrate").performClick()
      composeTestRule.waitForIdle()
      composeTestRule.onNodeWithTag("calibration_screen").assertIsDisplayed()
      composeTestRule.onNodeWithTag("ad_banner_slot").assertDoesNotExist()
      composeTestRule.onNodeWithTag("missing_sensor_guidance_card").performScrollTo().assertIsDisplayed()
      composeTestRule.onNodeWithTag("figure_eight_illustration").performScrollTo().assertIsDisplayed()

      // 4. Navigate to Settings Screen -> ad banner IS shown, tolerance ±1° & calibration shortcut work, Urdu RTL + Light
      composeTestRule.onNodeWithTag("nav_tab_settings").performClick()
      composeTestRule.waitForIdle()
      composeTestRule.onNodeWithTag("settings_screen").assertIsDisplayed()
      composeTestRule.onNodeWithTag("ad_banner_slot").assertIsDisplayed()
      composeTestRule.onNodeWithTag("tolerance_option_1").performScrollTo().performClick()
      composeTestRule.waitUntil(timeoutMillis = 5_000) {
        composeTestRule
          .onAllNodes(hasTestTag("tolerance_option_1") and isSelected())
          .fetchSemanticsNodes()
          .isNotEmpty()
      }
      composeTestRule.onNodeWithTag("tolerance_option_1").assertIsSelected()
      assertEquals(1.0, viewModel.uiState.value.preferences.alignmentToleranceDegrees, 1e-6)

      composeTestRule.onNodeWithTag("settings_calibration_guide_row").performScrollTo().performClick()
      composeTestRule.waitForIdle()
      composeTestRule.onNodeWithTag("calibration_screen").assertIsDisplayed()

      composeTestRule.onNodeWithTag("nav_tab_settings").performClick()
      composeTestRule.waitForIdle()
      composeTestRule.onNodeWithTag("language_option_urdu").performScrollTo().performClick()
      composeTestRule.onNodeWithTag("theme_option_light").performScrollTo().performClick()
      composeTestRule.waitForIdle()

      assertEquals(
        LayoutDirection.Rtl,
        composeTestRule.onNodeWithTag("settings_screen").fetchSemanticsNode().layoutInfo.layoutDirection,
      )
      composeTestRule.onNodeWithTag("screen_header_title").performScrollTo().assertTextEquals("ترتیبات")

      // 5. Navigate to About Screen -> banner visible, Developer info & clickable Facebook / WhatsApp intents verified
      composeTestRule.onNodeWithTag("nav_tab_about").performClick()
      composeTestRule.waitForIdle()
      composeTestRule.onNodeWithTag("about_screen").assertIsDisplayed()
      composeTestRule.onNodeWithTag("ad_banner_slot").assertIsDisplayed()
      composeTestRule.onNodeWithText("QIBLA PRO").performScrollTo().assertIsDisplayed()
      composeTestRule.onNodeWithText("راؤ محمد سرفراز").performScrollTo().assertIsDisplayed()

      val app = ApplicationProvider.getApplicationContext<Application>()
      val shadowApp = Shadows.shadowOf(app)

      composeTestRule.onNodeWithTag("facebook_button").performScrollTo().performClick()
      val fbIntent: Intent? = shadowApp.nextStartedActivity
      assertNotNull(fbIntent)
      assertEquals(Intent.ACTION_VIEW, fbIntent?.action)
      assertEquals("https://www.facebook.com/share/14w4Eq4YQHy/", fbIntent?.dataString)

      composeTestRule.onNodeWithTag("whatsapp_button").performScrollTo().performClick()
      val waIntent: Intent? = shadowApp.nextStartedActivity
      assertNotNull(waIntent)
      assertEquals(Intent.ACTION_VIEW, waIntent?.action)
      assertEquals("https://wa.me/923360074976", waIntent?.dataString)

      // Privacy Policy dialog opens cleanly
      composeTestRule.onNodeWithTag("privacy_policy_button").performScrollTo().performClick()
      composeTestRule.waitForIdle()
      composeTestRule.onNodeWithText("پرائیویسی پالیسی (قبلہ پرو)").assertIsDisplayed()
    } finally {
      job.cancel()
    }
  }

  @Test
  fun `viewmodel handles lifecycle, auto gps disable, and offline empty permission denied gracefully`() {
    val prefsFile = File(tempFolder.root, "qibla_vm_lifecycle_test.preferences_pb")
    val (repo, job) = createScopedRepo(prefsFile)
    val vm = QiblaViewModel(repo)

    try {
      vm.onAppForeground()
      vm.setAutoGpsEnabled(false)
      composeTestRule.waitUntil(timeoutMillis = 5_000) {
        val state = vm.uiState.value
        state.isPreferencesLoaded && !state.preferences.autoGpsEnabled
      }
      val state = vm.uiState.value
      assertEquals(GpsStatusCode.AUTO_GPS_DISABLED, state.compass.gpsStatus)
      assertNull(state.compass.qiblaBearingDegrees)
      assertNull(state.compass.distanceToKaabaKm)
      assertFalse(state.compass.isQiblaAligned)

      vm.onAppBackground()
    } finally {
      runBlocking { job.cancelAndJoin() }
    }
  }
}
