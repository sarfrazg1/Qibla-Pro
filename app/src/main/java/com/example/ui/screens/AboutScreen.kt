package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.OfflineBolt
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ui.components.OfflineBrandTopBar
import com.example.ui.components.QiblaLuxuryCard
import com.example.ui.components.RubElHizbKaabaCrest
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalQiblaColors

private const val FACEBOOK_PAGE_URL = "https://www.facebook.com/share/14w4Eq4YQHy/"
private const val WHATSAPP_BUSINESS_URL = "https://wa.me/923360074976"

@Composable
fun AboutScreen(
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val qiblaColors = LocalQiblaColors.current
  val context = LocalContext.current
  var showPrivacyDialog by remember { mutableStateOf(false) }

  if (showPrivacyDialog) {
    AlertDialog(
      onDismissRequest = { showPrivacyDialog = false },
      title = { Text(strings.privacyDialogTitle) },
      text = {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
          Text(
            text = strings.privacyDialogBody,
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      },
      confirmButton = {
        TextButton(onClick = { showPrivacyDialog = false }) {
          Text(strings.closeAction)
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
        .testTag("about_screen"),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
    ) {
      OfflineBrandTopBar(
        title = strings.aboutScreenTitle,
        subtitle = strings.aboutScreenSubtitle,
      )

      // App Hero Crest Card
      QiblaLuxuryCard(
        modifier = Modifier.padding(horizontal = 16.dp),
        borderColor = qiblaColors.goldPrimary.copy(alpha = 0.5f),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          RubElHizbKaabaCrest(size = 76.dp)
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "QIBLA PRO",
            style = MaterialTheme.typography.headlineMedium,
            color = qiblaColors.goldPrimary,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = strings.appBrandSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(10.dp))
          Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = qiblaColors.goldContainer,
            border = BorderStroke(1.dp, qiblaColors.goldPrimary.copy(alpha = 0.4f)),
          ) {
            Text(
              text = "${strings.aboutVersionLabel} ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
              style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
              color = qiblaColors.goldPrimary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Developer Card with Clickable Facebook and WhatsApp Business Buttons
      QiblaLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.Code,
            contentDescription = strings.developerSectionTitle,
            tint = qiblaColors.goldPrimary,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = strings.developerSectionTitle,
            style = MaterialTheme.typography.titleMedium,
            color = qiblaColors.goldPrimary,
          )
        }
        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = strings.developerRoleLabel,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = strings.developerName,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = strings.developerBio,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = {
              openExternalUrl(context, FACEBOOK_PAGE_URL) {
                onShowMessage(strings.openLinkError)
              }
            },
            border = BorderStroke(1.dp, qiblaColors.goldPrimary.copy(alpha = 0.65f)),
            modifier =
              Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("facebook_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Public,
              contentDescription = strings.facebookButtonLabel,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(strings.facebookButtonLabel)
          }

          Button(
            onClick = {
              openExternalUrl(context, WHATSAPP_BUSINESS_URL) {
                onShowMessage(strings.openLinkError)
              }
            },
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
            modifier =
              Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("whatsapp_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Chat,
              contentDescription = strings.whatsappButtonLabel,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(strings.whatsappButtonLabel)
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Offline Commitment, Privacy Policy Placeholder & Copyright Card
      QiblaLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.OfflineBolt,
            contentDescription = strings.offlinePromiseTitle,
            tint = qiblaColors.alignedGreen,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = strings.offlinePromiseTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = strings.offlinePromiseBody,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        HorizontalDivider(
          modifier = Modifier.padding(vertical = 12.dp),
          color = qiblaColors.cardBorder.copy(alpha = 0.55f),
        )

        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clickable { showPrivacyDialog = true }
              .padding(vertical = 6.dp)
              .testTag("privacy_policy_button"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
              imageVector = Icons.Outlined.Policy,
              contentDescription = strings.privacyPolicyLabel,
              tint = qiblaColors.goldPrimary,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = strings.privacyPolicyLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = strings.privacyPolicySubtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Icon(
            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
            contentDescription = strings.privacyPolicyLabel,
            tint = qiblaColors.goldPrimary,
            modifier = Modifier.size(18.dp),
          )
        }

        HorizontalDivider(
          modifier = Modifier.padding(vertical = 12.dp),
          color = qiblaColors.cardBorder.copy(alpha = 0.55f),
        )

        Text(
          text = strings.copyrightText,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}

private fun openExternalUrl(
  context: Context,
  url: String,
  onFailure: () -> Unit,
) {
  try {
    val intent =
      Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    context.startActivity(intent)
  } catch (_: ActivityNotFoundException) {
    onFailure()
  }
}
