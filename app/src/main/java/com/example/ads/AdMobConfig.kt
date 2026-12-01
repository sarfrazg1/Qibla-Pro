package com.example.ads

import android.content.Context
import android.os.Build
import com.example.BuildConfig
import com.google.android.gms.ads.MobileAds

/**
 * Official Google Mobile Ads (AdMob) configuration for QIBLA PRO.
 *
 * - Uses official Google test IDs by default during development.
 * - Production IDs are injected cleanly via Gradle properties or environment variables
 *   (QIBLA_PROD_ADMOB_APP_ID and QIBLA_PROD_BANNER_UNIT_ID) without inventing IDs.
 * - Banner-only placement on Home, Settings, and About screens; hidden during Qibla alignment.
 * - No interstitial ads; offline Qibla & GPS features never block on ad loading.
 */
object AdMobConfig {
  /** Official Google Mobile Ads sample App ID for development & testing. */
  const val GOOGLE_TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"

  /** Official Google Mobile Ads sample Banner Ad Unit ID for development & testing. */
  const val GOOGLE_TEST_BANNER_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"

  fun configuredAppId(): String = BuildConfig.ADMOB_APP_ID

  fun configuredBannerUnitId(): String = BuildConfig.ADMOB_BANNER_UNIT_ID

  fun isUsingTestIds(): Boolean = BuildConfig.ADMOB_USING_TEST_IDS

  fun activeBannerUnitId(useTestAds: Boolean = isUsingTestIds()): String? =
    if (useTestAds) {
      GOOGLE_TEST_BANNER_UNIT_ID
    } else {
      configuredBannerUnitId().takeIf {
        it.isNotBlank() && it != GOOGLE_TEST_BANNER_UNIT_ID
      }
    }

  fun isRobolectricRuntime(): Boolean =
    Build.FINGERPRINT.equals("robolectric", ignoreCase = true)

  fun initializeSafely(context: Context, onComplete: () -> Unit = {}) {
    if (isRobolectricRuntime()) return
    runCatching {
      MobileAds.initialize(context.applicationContext) {
        onComplete()
      }
    }
  }
}

enum class AdSlotPlacement {
  ANCHORED_BOTTOM_BANNER,
}

data class AdBannerPreparationState(
  val isSdkInitialized: Boolean = false,
  val useTestAds: Boolean = AdMobConfig.isUsingTestIds(),
  val placement: AdSlotPlacement = AdSlotPlacement.ANCHORED_BOTTOM_BANNER,
  val activeUnitId: String? = AdMobConfig.configuredBannerUnitId(),
)
