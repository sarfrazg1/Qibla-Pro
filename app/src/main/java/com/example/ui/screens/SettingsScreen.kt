package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.CompassFeedbackMode
import com.example.data.UserPreferences
import com.example.ui.QiblaAppUiState
import com.example.ui.components.OfflineBrandTopBar
import com.example.ui.components.QiblaLuxuryCard
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.LocalQiblaColors

@Composable
fun SettingsScreen(
  uiState: QiblaAppUiState,
  onSelectLanguage: (AppLanguage) -> Unit,
  onSelectTheme: (AppThemeMode) -> Unit,
  onToggleVibration: (Boolean) -> Unit,
  onToggleAutoGps: (Boolean) -> Unit,
  onSelectFeedbackMode: (CompassFeedbackMode) -> Unit,
  onToggleDeclination: (Boolean) -> Unit,
  onSelectAlignmentTolerance: (Double) -> Unit = {},
  onNavigateToCalibration: () -> Unit = {},
  onResetSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val qiblaColors = LocalQiblaColors.current
  val prefs = uiState.preferences
  var showResetDialog by remember { mutableStateOf(false) }

  if (showResetDialog) {
    AlertDialog(
      onDismissRequest = { showResetDialog = false },
      title = { Text(strings.resetDialogTitle) },
      text = { Text(strings.resetDialogMessage) },
      confirmButton = {
        TextButton(
          onClick = {
            showResetDialog = false
            onResetSettings()
          },
          modifier = Modifier.testTag("confirm_reset_button"),
        ) {
          Text(
            text = strings.resetDialogConfirm,
            color = MaterialTheme.colorScheme.error,
          )
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetDialog = false }) {
          Text(strings.resetDialogCancel)
        }
      },
    )
  }

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(bottom = 16.dp)
        .testTag("settings_screen"),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
    ) {
      OfflineBrandTopBar(
        title = strings.settingsScreenTitle,
        subtitle = strings.settingsScreenSubtitle,
      )

      // Language & Theme Card
      QiblaLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
          text = strings.appearanceSectionTitle,
          style = MaterialTheme.typography.titleMedium,
          color = qiblaColors.goldPrimary,
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Language Selection
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.Language,
            contentDescription = strings.languageSettingTitle,
            tint = qiblaColors.goldPrimary,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Text(
              text = strings.languageSettingTitle,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = strings.languageSettingDesc,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          SelectableOptionChip(
            label = strings.languageEnglishLabel,
            selected = prefs.language == AppLanguage.ENGLISH,
            onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
            modifier = Modifier.weight(1f).testTag("language_option_english"),
          )
          SelectableOptionChip(
            label = strings.languageUrduLabel,
            selected = prefs.language == AppLanguage.URDU,
            onClick = { onSelectLanguage(AppLanguage.URDU) },
            modifier = Modifier.weight(1f).testTag("language_option_urdu"),
          )
        }

        HorizontalDivider(
          modifier = Modifier.padding(vertical = 14.dp),
          color = qiblaColors.cardBorder.copy(alpha = 0.55f),
        )

        // Theme Selection
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector =
              if (prefs.themeMode == AppThemeMode.DARK) Icons.Filled.DarkMode else Icons.Filled.LightMode,
            contentDescription = strings.themeSettingTitle,
            tint = qiblaColors.goldPrimary,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Text(
              text = strings.themeSettingTitle,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = strings.themeSettingDesc,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          SelectableOptionChip(
            label = strings.themeDarkLabel,
            selected = prefs.themeMode == AppThemeMode.DARK,
            onClick = { onSelectTheme(AppThemeMode.DARK) },
            modifier = Modifier.weight(1f).testTag("theme_option_dark"),
          )
          SelectableOptionChip(
            label = strings.themeLightLabel,
            selected = prefs.themeMode == AppThemeMode.LIGHT,
            onClick = { onSelectTheme(AppThemeMode.LIGHT) },
            modifier = Modifier.weight(1f).testTag("theme_option_light"),
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Compass & Location Preferences Card
      QiblaLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
          text = strings.compassAndLocationSectionTitle,
          style = MaterialTheme.typography.titleMedium,
          color = qiblaColors.goldPrimary,
        )
        Spacer(modifier = Modifier.height(10.dp))

        SwitchSettingRow(
          icon = Icons.Outlined.Vibration,
          title = strings.vibrationSettingTitle,
          subtitle = strings.vibrationSettingDesc,
          checked = prefs.vibrationEnabled,
          onCheckedChange = onToggleVibration,
          switchTestTag = "switch_vibration",
        )

        HorizontalDivider(
          modifier = Modifier.padding(vertical = 8.dp),
          color = qiblaColors.cardBorder.copy(alpha = 0.55f),
        )

        SwitchSettingRow(
          icon = Icons.Outlined.GpsFixed,
          title = strings.autoGpsSettingTitle,
          subtitle = strings.autoGpsSettingDesc,
          checked = prefs.autoGpsEnabled,
          onCheckedChange = onToggleAutoGps,
          switchTestTag = "switch_auto_gps",
        )

        HorizontalDivider(
          modifier = Modifier.padding(vertical = 8.dp),
          color = qiblaColors.cardBorder.copy(alpha = 0.55f),
        )

        SwitchSettingRow(
          icon = Icons.Outlined.Explore,
          title = strings.declinationSettingTitle,
          subtitle = strings.declinationSettingDesc,
          checked = prefs.magneticDeclinationEnabled,
          onCheckedChange = onToggleDeclination,
          switchTestTag = "switch_declination",
        )

        HorizontalDivider(
          modifier = Modifier.padding(vertical = 10.dp),
          color = qiblaColors.cardBorder.copy(alpha = 0.55f),
        )

        // Compass Feedback Mode
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.NotificationsActive,
            contentDescription = strings.compassFeedbackTitle,
            tint = qiblaColors.goldPrimary,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Text(
              text = strings.compassFeedbackTitle,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = strings.compassFeedbackDesc,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          SelectableOptionChip(
            label = strings.feedbackVisualHaptic,
            selected = prefs.compassFeedbackMode == CompassFeedbackMode.VISUAL_AND_HAPTIC,
            onClick = { onSelectFeedbackMode(CompassFeedbackMode.VISUAL_AND_HAPTIC) },
            modifier = Modifier.fillMaxWidth().testTag("feedback_visual_haptic"),
          )
          SelectableOptionChip(
            label = strings.feedbackVisualOnly,
            selected = prefs.compassFeedbackMode == CompassFeedbackMode.VISUAL_ONLY,
            onClick = { onSelectFeedbackMode(CompassFeedbackMode.VISUAL_ONLY) },
            modifier = Modifier.fillMaxWidth().testTag("feedback_visual_only"),
          )
          SelectableOptionChip(
            label = strings.feedbackSubtle,
            selected = prefs.compassFeedbackMode == CompassFeedbackMode.SUBTLE_INDICATOR,
            onClick = { onSelectFeedbackMode(CompassFeedbackMode.SUBTLE_INDICATOR) },
            modifier = Modifier.fillMaxWidth().testTag("feedback_subtle"),
          )
        }

        HorizontalDivider(
          modifier = Modifier.padding(vertical = 12.dp),
          color = qiblaColors.cardBorder.copy(alpha = 0.55f),
        )

        // Alignment Tolerance Setting
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.Straighten,
            contentDescription = strings.alignmentToleranceTitle,
            tint = qiblaColors.goldPrimary,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Text(
              text = strings.alignmentToleranceTitle,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = strings.alignmentToleranceDesc,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          UserPreferences.SUPPORTED_TOLERANCES.forEach { tol ->
            SelectableOptionChip(
              label = "±${tol.toInt()}°",
              selected = prefs.alignmentToleranceDegrees == tol,
              onClick = { onSelectAlignmentTolerance(tol) },
              modifier = Modifier.weight(1f).testTag("tolerance_option_${tol.toInt()}"),
            )
          }
        }

        HorizontalDivider(
          modifier = Modifier.padding(vertical = 12.dp),
          color = qiblaColors.cardBorder.copy(alpha = 0.55f),
        )

        // Direct link to Compass Calibration Instructions
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clickable(onClick = onNavigateToCalibration)
              .padding(vertical = 4.dp)
              .testTag("settings_calibration_guide_row"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
              imageVector = Icons.Outlined.Tune,
              contentDescription = strings.calibrationGuideSettingTitle,
              tint = qiblaColors.goldPrimary,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = strings.calibrationGuideSettingTitle,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = strings.calibrationGuideSettingDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = strings.calibrationGuideSettingTitle,
            tint = qiblaColors.goldPrimary,
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Reset Settings Card
      QiblaLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
          text = strings.resetSectionTitle,
          style = MaterialTheme.typography.titleMedium,
          color = qiblaColors.goldPrimary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = strings.resetSettingsDesc,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
          onClick = { showResetDialog = true },
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f)),
          colors =
            ButtonDefaults.outlinedButtonColors(
              contentColor = MaterialTheme.colorScheme.error,
            ),
          modifier =
            Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .testTag("reset_settings_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.RestartAlt,
            contentDescription = strings.resetSettingsButton,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(strings.resetSettingsButton)
        }
      }
    }
  }
}

@Composable
private fun SelectableOptionChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val qiblaColors = LocalQiblaColors.current
  Surface(
    selected = selected,
    onClick = onClick,
    modifier = modifier.minimumInteractiveComponentSize(),
    shape = MaterialTheme.shapes.small,
    color = if (selected) qiblaColors.goldContainer else MaterialTheme.colorScheme.surfaceContainer,
    border =
      BorderStroke(
        width = if (selected) 1.5.dp else 1.dp,
        color = if (selected) qiblaColors.goldPrimary else qiblaColors.cardBorder,
      ),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color = if (selected) qiblaColors.goldPrimary else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun SwitchSettingRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  switchTestTag: String,
) {
  val qiblaColors = LocalQiblaColors.current
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.weight(1f).padding(end = 12.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = qiblaColors.goldPrimary,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(switchTestTag),
    )
  }
}
