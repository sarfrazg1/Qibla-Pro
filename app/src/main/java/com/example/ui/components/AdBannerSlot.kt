package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ads.AdBannerPreparationState
import com.example.ads.AdMobConfig
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalQiblaColors
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

/**
 * Anchored Google AdMob Banner container positioned outside the compass and controls.
 *
 * Placement & safety rules:
 * - Displayed only on Home, Settings, and About screens.
 * - Suppressed completely while the user is aligned with Qibla (isQiblaAligned == true).
 * - Uses official Google test Banner ID during development; production IDs are configurable.
 * - Fails gracefully offline or in Robolectric/preview environments without interrupting Qibla detection.
 */
@Composable
fun AdBannerSlot(
  adState: AdBannerPreparationState,
  visibleOnCurrentScreen: Boolean = true,
  suppressForAlignment: Boolean = false,
  modifier: Modifier = Modifier,
) {
  if (!visibleOnCurrentScreen || suppressForAlignment) return

  val unitId = adState.activeUnitId?.takeIf { it.isNotBlank() } ?: return
  val isInspection = LocalInspectionMode.current
  val isRobolectric = AdMobConfig.isRobolectricRuntime()

  if (isInspection || isRobolectric) {
    AdBannerTestSlotPreview(
      useTestIds = adState.useTestAds,
      modifier = modifier,
    )
    return
  }

  val context = LocalContext.current
  var isAdLoaded by remember { mutableStateOf(false) }

  val adView =
    remember(unitId) {
      AdView(context).apply {
        setAdSize(AdSize.BANNER)
        adUnitId = unitId
        adListener =
          object : AdListener() {
            override fun onAdLoaded() {
              isAdLoaded = true
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
              isAdLoaded = false
            }
          }
        runCatching { loadAd(AdRequest.Builder().build()) }
      }
    }

  DisposableEffect(adView) {
    onDispose {
      runCatching { adView.destroy() }
    }
  }

  AnimatedVisibility(visible = isAdLoaded) {
    Box(
      modifier =
        modifier
          .fillMaxWidth()
          .padding(vertical = 2.dp)
          .testTag("ad_banner_slot"),
      contentAlignment = Alignment.Center,
    ) {
      AndroidView(
        factory = { adView },
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

@Composable
private fun AdBannerTestSlotPreview(
  useTestIds: Boolean,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val qiblaColors = LocalQiblaColors.current

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .height(54.dp)
        .padding(horizontal = 12.dp, vertical = 4.dp)
        .testTag("ad_banner_slot"),
    shape = MaterialTheme.shapes.small,
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, qiblaColors.cardBorder.copy(alpha = 0.65f)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f),
      ) {
        Icon(
          imageVector = Icons.Outlined.VerifiedUser,
          contentDescription = strings.adSlotLabel,
          tint = qiblaColors.goldPrimary,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
          Text(
            text = strings.adSlotLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = strings.adSlotSubtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      if (useTestIds) {
        Text(
          text = "TEST",
          style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
          color = qiblaColors.goldPrimary,
          modifier = Modifier.padding(start = 8.dp),
        )
      }
    }
  }
}
