package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val CinzelFontFamily = FontFamily(Font(R.font.cinzel, FontWeight.Normal))

val JakartaFontFamily = FontFamily(Font(R.font.plus_jakarta_sans, FontWeight.Normal))

val JetBrainsMonoFontFamily = FontFamily(Font(R.font.jetbrains_mono, FontWeight.Normal))

val UrduNastaliqFontFamily = FontFamily(Font(R.font.noto_nastaliq_urdu, FontWeight.Normal))

fun qiblaTypography(isUrdu: Boolean): Typography {
  val displayFamily = if (isUrdu) UrduNastaliqFontFamily else CinzelFontFamily
  val bodyFamily = if (isUrdu) UrduNastaliqFontFamily else JakartaFontFamily
  // Nastaliq script carries tall vertical diacritics and ligature stacking; extra lineHeight prevents clipping.
  val lineScale = if (isUrdu) 1.45f else 1.0f

  return Typography(
    displayLarge =
      TextStyle(
        fontFamily = displayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = if (isUrdu) 30.sp else 34.sp,
        lineHeight = (40 * lineScale).sp,
        letterSpacing = if (isUrdu) 0.sp else 1.2.sp,
      ),
    headlineMedium =
      TextStyle(
        fontFamily = displayFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = if (isUrdu) 22.sp else 24.sp,
        lineHeight = (32 * lineScale).sp,
        letterSpacing = if (isUrdu) 0.sp else 0.5.sp,
      ),
    titleLarge =
      TextStyle(
        fontFamily = displayFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = if (isUrdu) 19.sp else 20.sp,
        lineHeight = (28 * lineScale).sp,
        letterSpacing = if (isUrdu) 0.sp else 0.4.sp,
      ),
    titleMedium =
      TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = if (isUrdu) 16.sp else 16.sp,
        lineHeight = (24 * lineScale).sp,
      ),
    bodyLarge =
      TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = if (isUrdu) 15.sp else 15.sp,
        lineHeight = (22 * lineScale).sp,
      ),
    bodyMedium =
      TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = if (isUrdu) 14.sp else 13.5.sp,
        lineHeight = (20 * lineScale).sp,
      ),
    labelLarge =
      TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = if (isUrdu) 14.sp else 13.sp,
        lineHeight = (18 * lineScale).sp,
      ),
    labelMedium =
      TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Medium,
        fontSize = if (isUrdu) 12.sp else 11.5.sp,
        lineHeight = (16 * lineScale).sp,
      ),
    labelSmall =
      TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Medium,
        fontSize = if (isUrdu) 11.sp else 10.5.sp,
        lineHeight = (14 * lineScale).sp,
      ),
  )
}
