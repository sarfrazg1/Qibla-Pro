package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.AppLanguage
import com.example.data.AppThemeMode

private val DarkColorScheme =
  darkColorScheme(
    primary = RoyalGold,
    onPrimary = ObsidianBlack,
    primaryContainer = EmeraldSurfaceHigh,
    onPrimaryContainer = ChampagneGold,
    secondary = Color(0xFF42A877),
    onSecondary = ObsidianBlack,
    secondaryContainer = EmeraldSurfaceContainer,
    onSecondaryContainer = IvoryText,
    tertiary = ChampagneGold,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = IvoryText,
    surface = DeepEmeraldSurface,
    onSurface = IvoryText,
    surfaceVariant = EmeraldSurfaceContainer,
    onSurfaceVariant = MutedSageText,
    surfaceContainerLow = DeepEmeraldSurface,
    surfaceContainer = EmeraldSurfaceContainer,
    surfaceContainerHigh = EmeraldSurfaceHigh,
    outline = EmeraldOutlineDark,
    outlineVariant = Color(0xFF1A382A),
    error = NorthCrimson,
    onError = Color.White,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = DeepForestGreen,
    onPrimary = Color.White,
    primaryContainer = SoftGoldContainer,
    onPrimaryContainer = DeepForestGreen,
    secondary = BurnishedGold,
    onSecondary = Color.White,
    secondaryContainer = SoftSageContainer,
    onSecondaryContainer = EmeraldInk,
    tertiary = BurnishedGold,
    onTertiary = Color.White,
    background = AlabasterBackground,
    onBackground = DeepForestGreen,
    surface = CrispParchmentSurface,
    onSurface = DeepForestGreen,
    surfaceVariant = SoftSageContainer,
    onSurfaceVariant = MutedForestInk,
    surfaceContainerLow = CrispParchmentSurface,
    surfaceContainer = SoftSageContainer,
    surfaceContainerHigh = SoftSageContainerHigh,
    outline = SageOutlineLight,
    outlineVariant = Color(0xFFDDE6E0),
    error = Color(0xFFC03535),
    onError = Color.White,
  )

val QiblaShapes =
  Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

@Composable
fun QiblaProTheme(
  themeMode: AppThemeMode = AppThemeMode.DARK,
  language: AppLanguage = AppLanguage.ENGLISH,
  content: @Composable () -> Unit,
) {
  val isDark = themeMode == AppThemeMode.DARK
  val isUrdu = language == AppLanguage.URDU
  val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
  val extendedColors = if (isDark) DarkQiblaColors else LightQiblaColors
  val layoutDirection = if (isUrdu) LayoutDirection.Rtl else LayoutDirection.Ltr

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        WindowCompat.getInsetsController(window, view).apply {
          isAppearanceLightStatusBars = !isDark
          isAppearanceLightNavigationBars = !isDark
        }
      }
    }
  }

  CompositionLocalProvider(
    LocalQiblaColors provides extendedColors,
    LocalLayoutDirection provides layoutDirection,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = qiblaTypography(isUrdu = isUrdu),
      shapes = QiblaShapes,
      content = content,
    )
  }
}
