package com.example.ui.screens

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
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.AccuracyTier
import com.example.domain.CompassSensorSource
import com.example.ui.QiblaAppUiState
import com.example.ui.components.FigureEightIllustration
import com.example.ui.components.OfflineBrandTopBar
import com.example.ui.components.QiblaLuxuryCard
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalQiblaColors
import java.util.Locale

@Composable
fun CalibrationScreen(
  uiState: QiblaAppUiState,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val qiblaColors = LocalQiblaColors.current
  val calibration = uiState.calibration

  val tierColor =
    when (calibration.compassAccuracyTier) {
      AccuracyTier.GOOD -> qiblaColors.alignedGreen
      AccuracyTier.MODERATE -> qiblaColors.goldPrimary
      AccuracyTier.LOW -> qiblaColors.warningAccent
      AccuracyTier.UNAVAILABLE -> MaterialTheme.colorScheme.error
    }

  val tierText = accuracyTierLabel(calibration.compassAccuracyTier, strings)
  val filledBars =
    when (calibration.compassAccuracyTier) {
      AccuracyTier.GOOD -> 3
      AccuracyTier.MODERATE -> 2
      AccuracyTier.LOW -> 1
      AccuracyTier.UNAVAILABLE -> 0
    }

  val sensorSourceText =
    when (calibration.sensorSource) {
      CompassSensorSource.ROTATION_VECTOR -> strings.sensorSourceRotationVector
      CompassSensorSource.ACCEL_MAGNETOMETER -> strings.sensorSourceAccelMag
      CompassSensorSource.UNAVAILABLE -> strings.sensorSourceUnavailable
    }

  val calibrationHint =
    when (calibration.compassAccuracyTier) {
      AccuracyTier.GOOD -> strings.sensorGoodCalibrationHint
      AccuracyTier.MODERATE -> strings.sensorModerateCalibrationHint
      AccuracyTier.LOW -> strings.sensorLowCalibrationHint
      AccuracyTier.UNAVAILABLE -> strings.sensorMissingGuidanceBody
    }

  val fieldMicroTesla = calibration.magneticFieldStrengthMicroTesla
  val isAbnormalField = fieldMicroTesla != null && (fieldMicroTesla < 20f || fieldMicroTesla > 70f)

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(bottom = 16.dp)
        .testTag("calibration_screen"),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
    ) {
      OfflineBrandTopBar(
        title = strings.calibrationScreenTitle,
        subtitle = strings.calibrationScreenSubtitle,
      )

      // Missing sensor guidance banner when device lacks required hardware
      if (calibration.sensorSource == CompassSensorSource.UNAVAILABLE) {
        QiblaLuxuryCard(
          modifier = Modifier.padding(horizontal = 16.dp).testTag("missing_sensor_guidance_card"),
          borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Outlined.ErrorOutline,
              contentDescription = strings.sensorMissingGuidanceTitle,
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = strings.sensorMissingGuidanceTitle,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.error,
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = strings.sensorMissingGuidanceBody,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Spacer(modifier = Modifier.height(12.dp))
      }

      // Live Sensor Accuracy & Hardware Availability Card
      QiblaLuxuryCard(
        modifier = Modifier.padding(horizontal = 16.dp),
        borderColor = tierColor.copy(alpha = 0.55f),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
              imageVector = Icons.Outlined.Sensors,
              contentDescription = strings.sensorAccuracyTitle,
              tint = tierColor,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = strings.sensorAccuracyTitle,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = tierColor.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, tierColor.copy(alpha = 0.45f)),
          ) {
            Text(
              text = tierText,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = tierColor,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Live 3-bar accuracy gauge
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          for (barIndex in 0 until 3) {
            val active = barIndex < filledBars
            Surface(
              modifier = Modifier.weight(1f).height(8.dp),
              shape = MaterialTheme.shapes.extraSmall,
              color = if (active) tierColor else qiblaColors.cardBorder.copy(alpha = 0.45f),
            ) {}
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "${strings.sensorSourceLabel}: $sensorSourceText",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = calibrationHint,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (fieldMicroTesla != null) {
          Spacer(modifier = Modifier.height(10.dp))
          Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceContainer,
          ) {
            Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = strings.magneticFieldStrengthLabel,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = String.format(Locale.US, "%.1f µT", fieldMicroTesla),
                  style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                  color = if (isAbnormalField) qiblaColors.warningAccent else qiblaColors.goldPrimary,
                )
              }
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text =
                  if (isAbnormalField) {
                    strings.magneticFieldInterferenceAlert
                  } else {
                    strings.magneticFieldNormalHint
                  },
                style = MaterialTheme.typography.labelSmall,
                color =
                  if (isAbnormalField) {
                    qiblaColors.warningAccent
                  } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                  },
              )
            }
          }
        }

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
              text = strings.calibrationHonestyNote,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Figure-eight phone movement illustration card
      QiblaLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
          text = strings.figureEightTitle,
          style = MaterialTheme.typography.titleMedium,
          color = qiblaColors.goldPrimary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = strings.figureEightSubtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(1.dp, qiblaColors.cardBorder),
        ) {
          FigureEightIllustration(modifier = Modifier.padding(vertical = 8.dp))
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Calibration Steps Card
      QiblaLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
          text = strings.calibrationStepsTitle,
          style = MaterialTheme.typography.titleMedium,
          color = qiblaColors.goldPrimary,
        )
        Spacer(modifier = Modifier.height(10.dp))

        CalibrationStepRow(
          title = strings.calibrationStep1Title,
          body = strings.calibrationStep1Body,
        )
        Spacer(modifier = Modifier.height(10.dp))
        CalibrationStepRow(
          title = strings.calibrationStep2Title,
          body = strings.calibrationStep2Body,
        )
        Spacer(modifier = Modifier.height(10.dp))
        CalibrationStepRow(
          title = strings.calibrationStep3Title,
          body = strings.calibrationStep3Body,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Magnetic Interference Warning Card
      QiblaLuxuryCard(
        modifier = Modifier.padding(horizontal = 16.dp),
        borderColor = qiblaColors.warningAccent.copy(alpha = 0.45f),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.WarningAmber,
            contentDescription = strings.magneticInterferenceTitle,
            tint = qiblaColors.warningAccent,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = strings.magneticInterferenceTitle,
            style = MaterialTheme.typography.titleMedium,
            color = qiblaColors.warningAccent,
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = strings.magneticInterferenceBody,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))
        strings.magneticInterferenceItems.forEach { item ->
          Row(
            modifier = Modifier.padding(vertical = 3.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Text(
              text = "•",
              style = MaterialTheme.typography.bodyMedium,
              color = qiblaColors.goldPrimary,
              modifier = Modifier.padding(end = 8.dp),
            )
            Text(
              text = item,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CalibrationStepRow(
  title: String,
  body: String,
) {
  Surface(
    shape = MaterialTheme.shapes.small,
    color = MaterialTheme.colorScheme.surfaceContainer,
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(3.dp))
      Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
