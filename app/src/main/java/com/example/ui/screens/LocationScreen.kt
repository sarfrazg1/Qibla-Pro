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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditLocationAlt
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.AccuracyTier
import com.example.domain.GpsStatusCode
import com.example.ui.QiblaAppUiState
import com.example.ui.components.OfflineBrandTopBar
import com.example.ui.components.QiblaLuxuryCard
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalQiblaColors
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LocationScreen(
  uiState: QiblaAppUiState,
  onCityChange: (String) -> Unit,
  onLatChange: (String) -> Unit,
  onLonChange: (String) -> Unit,
  onSaveManualLocation: () -> Unit,
  onClearManualLocation: () -> Unit,
  onRequestLocationPermission: () -> Unit = {},
  onOpenLocationSettings: () -> Unit = {},
  onRefreshGps: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val qiblaColors = LocalQiblaColors.current
  val location = uiState.location

  val formattedTimestamp =
    if (location.lastUpdatedMillis > 0L) {
      DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        .format(Date(location.lastUpdatedMillis))
    } else {
      strings.lastUpdateNever
    }

  val statusText =
    when (location.gpsStatus) {
      GpsStatusCode.PERMISSION_DENIED -> strings.gpsStatusPermissionDenied
      GpsStatusCode.LOCATION_SERVICES_DISABLED -> strings.gpsStatusServicesDisabled
      GpsStatusCode.GPS_UNAVAILABLE -> strings.gpsStatusHardwareUnavailable
      GpsStatusCode.SEARCHING_FOR_FIX -> strings.gpsStatusSearchingFix
      GpsStatusCode.FIX_ACTIVE -> strings.gpsStatusFixActive
      GpsStatusCode.CACHED_LAST_FIX -> strings.gpsStatusCachedLastFix
      GpsStatusCode.MANUAL_MODE -> strings.gpsStatusManualActive
      GpsStatusCode.AUTO_GPS_DISABLED -> strings.gpsStatusAutoDisabled
    }

  val tierText = accuracyTierLabel(location.locationAccuracyTier, strings)
  val tierColor =
    when (location.locationAccuracyTier) {
      AccuracyTier.GOOD -> qiblaColors.alignedGreen
      AccuracyTier.MODERATE -> qiblaColors.goldPrimary
      AccuracyTier.LOW -> qiblaColors.warningAccent
      AccuracyTier.UNAVAILABLE -> MaterialTheme.colorScheme.error
    }

  val latText =
    location.latitude?.let { String.format(Locale.US, "%.5f°", it) } ?: strings.placeholderDashCoord
  val lonText =
    location.longitude?.let { String.format(Locale.US, "%.5f°", it) } ?: strings.placeholderDashCoord
  val accuracyText =
    when {
      location.isManualOverrideActive -> strings.manualSourceTag
      location.gpsAccuracyMeters != null &&
        location.gpsAccuracyMeters.isFinite() &&
        location.gpsAccuracyMeters < Float.MAX_VALUE ->
        String.format(Locale.US, "%.0f m (%s)", location.gpsAccuracyMeters, tierText)
      else -> strings.gpsAccuracyUnavailable
    }

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(bottom = 16.dp)
        .testTag("location_screen"),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
    ) {
      OfflineBrandTopBar(
        title = strings.locationScreenTitle,
        subtitle = strings.locationScreenSubtitle,
      )

      // GPS Location Engine Status Card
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
              imageVector = Icons.Filled.GpsFixed,
              contentDescription = strings.autoDetectionStatusLabel,
              tint = tierColor,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = strings.autoDetectionStatusLabel,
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

        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = statusText,
          style = MaterialTheme.typography.bodyLarge,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
        )

        val helperText =
          when (location.gpsStatus) {
            GpsStatusCode.PERMISSION_DENIED -> strings.gpsPermissionRationale
            GpsStatusCode.LOCATION_SERVICES_DISABLED -> strings.gpsDisabledRationale
            GpsStatusCode.SEARCHING_FOR_FIX, GpsStatusCode.CACHED_LAST_FIX ->
              strings.gpsOfflineAcquisitionNote
            else ->
              if (location.locationAccuracyTier == AccuracyTier.LOW) {
                strings.gpsWeakAccuracyWarning
              } else {
                null
              }
          }

        if (helperText != null) {
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = helperText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        if (location.locationAccuracyTier == AccuracyTier.LOW) {
          Spacer(modifier = Modifier.height(8.dp))
          Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceContainer,
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = qiblaColors.warningAccent,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = strings.gpsWeakAccuracyWarning,
                style = MaterialTheme.typography.labelMedium,
                color = qiblaColors.warningAccent,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          when {
            !location.hasLocationPermission && location.autoGpsEnabled -> {
              Button(
                onClick = onRequestLocationPermission,
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("grant_location_permission_button"),
              ) {
                Text(strings.grantLocationPermissionButton)
              }
            }
            !location.isLocationProviderEnabled && location.isGpsHardwareAvailable && location.autoGpsEnabled -> {
              Button(
                onClick = onOpenLocationSettings,
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("enable_gps_settings_button"),
              ) {
                Text(strings.enableLocationServicesButton)
              }
            }
            location.autoGpsEnabled && location.isGpsHardwareAvailable -> {
              OutlinedButton(
                onClick = onRefreshGps,
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("refresh_gps_button"),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Refresh,
                  contentDescription = strings.refreshGpsButton,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.refreshGpsButton)
              }
            }
          }

          if (location.isManualOverrideActive && location.autoGpsEnabled) {
            OutlinedButton(
              onClick = onClearManualLocation,
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
            ) {
              Text(strings.useLiveGpsButton)
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Current Location Display Card
      QiblaLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = strings.currentLocationCardTitle,
            style = MaterialTheme.typography.titleMedium,
            color = qiblaColors.goldPrimary,
          )
          val badgeLabel =
            when {
              location.isManualOverrideActive -> strings.manualSourceTag
              location.gpsStatus == GpsStatusCode.FIX_ACTIVE -> strings.liveGpsSourceTag
              location.isCachedLastGpsFix -> strings.cachedGpsSourceTag
              else -> null
            }
          if (badgeLabel != null) {
            Surface(
              shape = MaterialTheme.shapes.extraLarge,
              color = qiblaColors.alignedContainer,
              border = BorderStroke(1.dp, qiblaColors.alignedGreen.copy(alpha = 0.4f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = null,
                  tint = qiblaColors.alignedGreen,
                  modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = badgeLabel,
                  style = MaterialTheme.typography.labelSmall,
                  color = qiblaColors.alignedGreen,
                )
              }
            }
          }
        }

        if (!location.cityLabel.isNullOrBlank()) {
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = location.cityLabel,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LocationDetailRow(
          icon = Icons.Outlined.MyLocation,
          label = strings.latitudeLabel,
          value = latText,
          isMono = true,
        )
        HorizontalDivider(
          modifier = Modifier.padding(vertical = 8.dp),
          color = qiblaColors.cardBorder.copy(alpha = 0.5f),
        )
        LocationDetailRow(
          icon = Icons.Outlined.MyLocation,
          label = strings.longitudeLabel,
          value = lonText,
          isMono = true,
        )
        HorizontalDivider(
          modifier = Modifier.padding(vertical = 8.dp),
          color = qiblaColors.cardBorder.copy(alpha = 0.5f),
        )
        LocationDetailRow(
          icon = Icons.Outlined.Speed,
          label = strings.gpsAccuracyLabel,
          value = accuracyText,
          isMono = false,
        )
        HorizontalDivider(
          modifier = Modifier.padding(vertical = 8.dp),
          color = qiblaColors.cardBorder.copy(alpha = 0.5f),
        )
        LocationDetailRow(
          icon = Icons.Outlined.Schedule,
          label = strings.lastUpdateLabel,
          value = formattedTimestamp,
          isMono = false,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Manual Location Entry Form
      QiblaLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.EditLocationAlt,
            contentDescription = strings.manualEntryTitle,
            tint = qiblaColors.goldPrimary,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = strings.manualEntryTitle,
            style = MaterialTheme.typography.titleMedium,
            color = qiblaColors.goldPrimary,
          )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = strings.manualEntrySubtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
          value = uiState.manualCityInput,
          onValueChange = onCityChange,
          label = { Text(strings.cityOptionalLabel) },
          placeholder = { Text(strings.cityPlaceholder) },
          leadingIcon = {
            Icon(
              imageVector = Icons.Outlined.LocationCity,
              contentDescription = null,
            )
          },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("manual_city_input"),
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedTextField(
            value = uiState.manualLatInput,
            onValueChange = onLatChange,
            label = { Text(strings.latitudeInputLabel) },
            isError = uiState.manualLatError,
            supportingText =
              if (uiState.manualLatError) {
                { Text(strings.invalidLatitudeError) }
              } else {
                null
              },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("manual_lat_input"),
          )

          OutlinedTextField(
            value = uiState.manualLonInput,
            onValueChange = onLonChange,
            label = { Text(strings.longitudeInputLabel) },
            isError = uiState.manualLonError,
            supportingText =
              if (uiState.manualLonError) {
                { Text(strings.invalidLongitudeError) }
              } else {
                null
              },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("manual_lon_input"),
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = onClearManualLocation,
            modifier =
              Modifier
                .weight(0.42f)
                .minimumInteractiveComponentSize()
                .testTag("clear_manual_location_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = strings.clearManualLocation,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(strings.clearManualLocation)
          }

          Button(
            onClick = onSaveManualLocation,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
            modifier =
              Modifier
                .weight(0.58f)
                .minimumInteractiveComponentSize()
                .testTag("save_manual_location_button"),
          ) {
            Text(strings.saveManualLocation)
          }
        }
      }
    }
  }
}

@Composable
private fun LocationDetailRow(
  icon: ImageVector,
  label: String,
  value: String,
  isMono: Boolean,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = LocalQiblaColors.current.goldPrimary,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Text(
      text = value,
      style =
        if (isMono) {
          MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily)
        } else {
          MaterialTheme.typography.bodyMedium
        },
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}
