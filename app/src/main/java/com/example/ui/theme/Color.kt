package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Dark Mode — Sacred Astrolabe Palette (Deep Black + Dark Green + Royal Gold)
val ObsidianBlack = Color(0xFF060A08)
val DeepEmeraldSurface = Color(0xFF0B1E15)
val EmeraldSurfaceContainer = Color(0xFF102A1E)
val EmeraldSurfaceHigh = Color(0xFF173828)
val EmeraldOutlineDark = Color(0xFF254F3B)
val RoyalGold = Color(0xFFD4AF37)
val ChampagneGold = Color(0xFFF1D78A)
val AntiqueGold = Color(0xFF9E7E20)
val IvoryText = Color(0xFFF5F2E8)
val MutedSageText = Color(0xFFA6BEB2)

// Light Mode — Alabaster Sanctuary Palette (Off-White + Dark Green + Subtle Gold)
val AlabasterBackground = Color(0xFFF7F5EE)
val CrispParchmentSurface = Color(0xFFFFFFFF)
val SoftSageContainer = Color(0xFFEAF1EC)
val SoftSageContainerHigh = Color(0xFFDDE8E1)
val SageOutlineLight = Color(0xFFC5D5CB)
val DeepForestGreen = Color(0xFF0B3D28)
val EmeraldInk = Color(0xFF0E4B31)
val MutedForestInk = Color(0xFF436455)
val BurnishedGold = Color(0xFFB38B24)
val SoftGoldContainer = Color(0xFFF5ECD2)

// Semantic Status Tokens
val QiblaAlignedEmerald = Color(0xFF26C26E)
val QiblaAlignedContainerDark = Color(0xFF0E3923)
val QiblaAlignedContainerLight = Color(0xFFD7F4E3)
val NorthCrimson = Color(0xFFD94A4A)
val WarningAmberDark = Color(0xFFE8B042)
val WarningAmberLight = Color(0xFF9C680B)

@Immutable
data class QiblaExtendedColors(
  val isDark: Boolean,
  val goldPrimary: Color,
  val goldHighlight: Color,
  val goldMuted: Color,
  val goldContainer: Color,
  val compassBezel: Color,
  val compassDial: Color,
  val compassGridLine: Color,
  val alignedGreen: Color,
  val alignedContainer: Color,
  val northAccent: Color,
  val warningAccent: Color,
  val cardBorder: Color,
  val geometricPatternTint: Color,
)

val DarkQiblaColors =
  QiblaExtendedColors(
    isDark = true,
    goldPrimary = RoyalGold,
    goldHighlight = ChampagneGold,
    goldMuted = AntiqueGold,
    goldContainer = Color(0xFF28220D),
    compassBezel = Color(0xFF132D21),
    compassDial = Color(0xFF08140E),
    compassGridLine = Color(0xFF264C3A),
    alignedGreen = QiblaAlignedEmerald,
    alignedContainer = QiblaAlignedContainerDark,
    northAccent = NorthCrimson,
    warningAccent = WarningAmberDark,
    cardBorder = EmeraldOutlineDark,
    geometricPatternTint = Color(0x22D4AF37),
  )

val LightQiblaColors =
  QiblaExtendedColors(
    isDark = false,
    goldPrimary = BurnishedGold,
    goldHighlight = RoyalGold,
    goldMuted = Color(0xFF8E6E1A),
    goldContainer = SoftGoldContainer,
    compassBezel = Color(0xFFE4ECE6),
    compassDial = Color(0xFFFCFBF7),
    compassGridLine = Color(0xFFC4D4CA),
    alignedGreen = Color(0xFF148549),
    alignedContainer = QiblaAlignedContainerLight,
    northAccent = Color(0xFFC03535),
    warningAccent = WarningAmberLight,
    cardBorder = SageOutlineLight,
    geometricPatternTint = Color(0x1E0B3D28),
  )

val LocalQiblaColors = staticCompositionLocalOf { DarkQiblaColors }
