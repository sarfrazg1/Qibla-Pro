package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.outlined.RotateRight
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.domain.AccuracyTier
import com.example.domain.CompassSensorSource
import com.example.domain.GpsStatusCode
import com.example.ui.QiblaAppUiState
import com.example.ui.components.MetricReadoutTile
import com.example.ui.components.OfflineBrandTopBar
import com.example.ui.components.QiblaCompassDial
import com.example.ui.components.QiblaLuxuryCard
import com.example.ui.components.StatusPill
import com.example.ui.localization.AppStrings
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.LocalQiblaColors
import java.util.Locale
import kotlin.math.abs

@Composable
fun HomeCompassScreen(
  uiState: QiblaAppUiState,
  onNavigateToLocation: () -> Unit,
  onNavigateToCalibration: () -> Unit,
  onRequestLocationPermission: () -> Unit = {},
  onOpenLocationSettings: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val qiblaColors = LocalQiblaColors.current
  val compass = uiState.compass
  val prefs = uiState.preferences
  val isUrdu = prefs.language == AppLanguage.URDU

  val locationStatusText =
    when (compass.gpsStatus) {
      GpsStatusCode.MANUAL_MODE -> compass.activeLocationLabel ?: strings.gpsStatusManualActive
      GpsStatusCode.FIX_ACTIVE -> strings.gpsStatusFixActive
      GpsStatusCode.CACHED_LAST_FIX -> strings.gpsStatusCachedLastFix
      GpsStatusCode.PERMISSION_DENIED -> strings.gpsStatusPermissionDenied
      GpsStatusCode.LOCATION_SERVICES_DISABLED -> strings.gpsStatusServicesDisabled
      GpsStatusCode.GPS_UNAVAILABLE -> strings.gpsStatusHardwareUnavailable
      GpsStatusCode.AUTO_GPS_DISABLED -> strings.gpsStatusAutoDisabled
      GpsStatusCode.SEARCHING_FOR_FIX -> strings.gpsStatusSearchingFix
    }

  val compassAccuracyLabelText = accuracyTierLabel(compass.compassAccuracyTier, strings)
  val locationAccuracyLabelText = accuracyTierLabel(compass.locationAccuracyTier, strings)

  val qiblaBearingDisplay =
    compass.qiblaBearingDegrees?.let { String.format(Locale.US, "%.1f°", it) }
      ?: strings.placeholderDashDegrees
  val currentHeadingDisplay =
    compass.currentHeadingDegrees?.let { String.format(Locale.US, "%.1f°", it) }
      ?: strings.placeholderDashDegrees
  val distanceDisplay =
    compass.distanceToKaabaKm?.let { km ->
      val unitSuffix = if (isUrdu) "کلومیٹر" else "km"
      when {
        km < 10.0 -> String.format(Locale.US, "%.2f %s", km, unitSuffix)
        km < 100.0 -> String.format(Locale.US, "%.1f %s", km, unitSuffix)
        else -> String.format(Locale.US, "%,.0f %s", km, unitSuffix)
      }
    } ?: strings.placeholderDashKm

  val activeTolerance = prefs.alignmentToleranceDegrees
  val angularOffsetDisplay =
    compass.angularDifferenceSigned?.let { signed ->
      String.format(Locale.US, "%.1f°", abs(signed))
    } ?: strings.placeholderDashDegrees

  val angularOffsetHint =
    compass.angularDifferenceSigned?.let { signed ->
      when {
        abs(signed) <= activeTolerance -> strings.qiblaAlignedBannerTitle
        signed > 0 -> strings.compassTurnRightHint
        else -> strings.compassTurnLeftHint
      }
    } ?: strings.notAvailableYet

  val sensorSourceText =
    when (compass.sensorSource) {
      CompassSensorSource.ROTATION_VECTOR -> strings.sensorSourceRotationVector
      CompassSensorSource.ACCEL_MAGNETOMETER -> strings.sensorSourceAccelMag
      CompassSensorSource.UNAVAILABLE -> strings.sensorSourceUnavailable
    }

  val compassAccentColor =
    when (compass.compassAccuracyTier) {
      AccuracyTier.GOOD -> qiblaColors.alignedGreen
      AccuracyTier.MODERATE -> qiblaColors.goldPrimary
      AccuracyTier.LOW -> qiblaColors.warningAccent
      AccuracyTier.UNAVAILABLE -> MaterialTheme.colorScheme.error
    }

  val locationAccentColor =
    when (compass.locationAccuracyTier) {
      AccuracyTier.GOOD -> qiblaColors.alignedGreen
      AccuracyTier.MODERATE -> qiblaColors.goldPrimary
      AccuracyTier.LOW -> qiblaColors.warningAccent
      AccuracyTier.UNAVAILABLE -> MaterialTheme.colorScheme.error
    }

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(bottom = 16.dp)
        .testTag("home_compass_screen"),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      OfflineBrandTopBar(
        title = strings.appBrandTitle,
        subtitle = strings.compassScreenSubtitle,
      )

      // Top status pills: Location status & Compass accuracy status
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        StatusPill(
          icon = Icons.Filled.GpsFixed,
          label = "${strings.locationStatusLabel} · $locationAccuracyLabelText",
          value = locationStatusText,
          accentColor = locationAccentColor,
          onClick = onNavigateToLocation,
          modifier = Modifier.weight(1f).testTag("home_location_status_pill"),
        )
        StatusPill(
          icon = Icons.Outlined.Sensors,
          label = strings.compassAccuracyLabel,
          value = compassAccuracyLabelText,
          accentColor = compassAccentColor,
          onClick = onNavigateToCalibration,
          modifier = Modifier.weight(1f).testTag("home_accuracy_status_pill"),
        )
      }

      // Green QIBLA ALIGNED banner when aligned within ±3° with valid reliable inputs
      AnimatedVisibility(visible = compass.isQiblaAligned) {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = qiblaColors.alignedContainer,
          border = BorderStroke(1.5.dp, qiblaColors.alignedGreen),
          modifier =
            Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 10.dp)
              .testTag("qibla_aligned_banner"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.CheckCircle,
              contentDescription = strings.qiblaAlignedBannerTitle,
              tint = qiblaColors.alignedGreen,
              modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = strings.qiblaAlignedBannerTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = qiblaColors.alignedGreen,
              )
              Text(
                text = "${strings.qiblaAlignedBannerSubtitle} (±${activeTolerance.toInt()}°)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      // Actionable GPS recovery banner when permission denied, GPS off, or sensor missing
      if (
        !compass.hasValidLocation &&
          (compass.gpsStatus == GpsStatusCode.PERMISSION_DENIED ||
            compass.gpsStatus == GpsStatusCode.LOCATION_SERVICES_DISABLED)
      ) {
        Spacer(modifier = Modifier.height(10.dp))
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(1.dp, qiblaColors.warningAccent.copy(alpha = 0.55f)),
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).testTag("gps_action_banner"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = qiblaColors.warningAccent,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text =
                  if (compass.gpsStatus == GpsStatusCode.PERMISSION_DENIED) {
                    strings.gpsStatusPermissionDenied
                  } else {
                    strings.gpsStatusServicesDisabled
                  },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
              onClick =
                if (compass.gpsStatus == GpsStatusCode.PERMISSION_DENIED) {
                  onRequestLocationPermission
                } else {
                  onOpenLocationSettings
                },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Text(
                text =
                  if (compass.gpsStatus == GpsStatusCode.PERMISSION_DENIED) {
                    strings.grantLocationPermissionButton
                  } else {
                    strings.enableLocationServicesButton
                  },
                maxLines = 1,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Large circular Islamic astrolabe compass UI
      QiblaCompassDial(
        compassState = compass,
        isUrdu = isUrdu,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
      )

      Spacer(modifier = Modifier.height(8.dp))

      // Legend for North indicator and Kaaba marker
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        LegendTag(
          label = strings.compassNorthLabel,
          dotColor = qiblaColors.northAccent,
        )
        Spacer(modifier = Modifier.width(16.dp))
        LegendTag(
          label = strings.compassKaabaMarkerLabel,
          dotColor = if (compass.isQiblaAligned) qiblaColors.alignedGreen else qiblaColors.goldPrimary,
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Row 1: Qibla Bearing & Current Heading
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        MetricReadoutTile(
          label = strings.qiblaBearingLabel,
          value = qiblaBearingDisplay,
          icon = Icons.Outlined.Mosque,
          subtext = compass.activeLocationLabel ?: locationStatusText,
          accentColor = qiblaColors.goldPrimary,
          modifier = Modifier.weight(1f).testTag("metric_qibla_bearing"),
        )
        MetricReadoutTile(
          label = strings.currentHeadingLabel,
          value = currentHeadingDisplay,
          icon = Icons.Outlined.Navigation,
          subtext = sensorSourceText,
          accentColor = if (compass.isQiblaAligned) qiblaColors.alignedGreen else qiblaColors.goldHighlight,
          modifier = Modifier.weight(1f).testTag("metric_current_heading"),
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Row 2: Shortest Angular Offset & Distance to Kaaba
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        MetricReadoutTile(
          label = strings.angularOffsetLabel,
          value = angularOffsetDisplay,
          icon = Icons.Outlined.RotateRight,
          subtext = angularOffsetHint,
          accentColor = if (compass.isQiblaAligned) qiblaColors.alignedGreen else qiblaColors.goldPrimary,
          modifier = Modifier.weight(1f).testTag("metric_angular_offset"),
        )
        MetricReadoutTile(
          label = strings.distanceToKaabaLabel,
          value = distanceDisplay,
          icon = Icons.Outlined.Explore,
          subtext = strings.kaabaReferenceSubtext,
          accentColor = qiblaColors.goldPrimary,
          modifier = Modifier.weight(1f).testTag("metric_distance_kaaba"),
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Quick Actions: Calibrate & Location
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onNavigateToCalibration,
          border = BorderStroke(1.dp, qiblaColors.goldPrimary.copy(alpha = 0.6f)),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("home_calibrate_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Tune,
            contentDescription = strings.quickActionCalibrate,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = strings.quickActionCalibrate,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Button(
          onClick = onNavigateToLocation,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("home_location_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.MyLocation,
            contentDescription = strings.quickActionLocation,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = strings.quickActionLocation,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Hardware & Accuracy Diagnostics Card
      QiblaLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
          text = strings.part2ReadinessTitle,
          style = MaterialTheme.typography.titleMedium,
          color = qiblaColors.goldPrimary,
        )
        Spacer(modifier = Modifier.height(10.dp))

        DiagnosticRow(
          icon = Icons.Filled.Explore,
          label = strings.sensorSourceLabel,
          status = sensorSourceText,
          statusColor = compassAccentColor,
        )
        Spacer(modifier = Modifier.height(8.dp))
        DiagnosticRow(
          icon = Icons.Outlined.Explore,
          label = strings.magneticDeclinationLabel,
          status =
            if (prefs.magneticDeclinationEnabled) {
              compass.magneticDeclinationDegrees?.let { decl ->
                String.format(Locale.US, "%+.2f° (%s)", decl, strings.magneticDeclinationOn)
              } ?: strings.magneticDeclinationOn
            } else {
              strings.magneticDeclinationOff
            },
          statusColor =
            if (prefs.magneticDeclinationEnabled) {
              qiblaColors.goldPrimary
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
        Spacer(modifier = Modifier.height(8.dp))
        DiagnosticRow(
          icon = Icons.Outlined.Vibration,
          label = strings.hapticCueLabel,
          status = if (prefs.vibrationEnabled) strings.hapticCueArmed else strings.hapticCueMuted,
          statusColor =
            if (prefs.vibrationEnabled) {
              qiblaColors.goldPrimary
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
        Spacer(modifier = Modifier.height(10.dp))

        Surface(
          shape = MaterialTheme.shapes.small,
          color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Outlined.Info,
              contentDescription = null,
              tint = qiblaColors.goldPrimary,
              modifier = Modifier.size(16.dp).padding(top = 2.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = strings.compassAccuracyDisclaimer,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

fun accuracyTierLabel(tier: AccuracyTier, strings: AppStrings): String =
  when (tier) {
    AccuracyTier.GOOD -> strings.accuracyTierGood
    AccuracyTier.MODERATE -> strings.accuracyTierModerate
    AccuracyTier.LOW -> strings.accuracyTierLow
    AccuracyTier.UNAVAILABLE -> strings.accuracyTierUnavailable
  }

@Composable
private fun LegendTag(
  label: String,
  dotColor: Color,
) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Surface(
      shape = MaterialTheme.shapes.extraLarge,
      color = dotColor,
      modifier = Modifier.size(10.dp),
    ) {}
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun DiagnosticRow(
  icon: ImageVector,
  label: String,
  status: String,
  statusColor: Color,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = statusColor,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Text(
      text = status,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.SemiBold,
      color = statusColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
