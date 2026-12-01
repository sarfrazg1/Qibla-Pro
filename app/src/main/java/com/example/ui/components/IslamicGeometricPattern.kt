package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalQiblaColors
import kotlin.math.cos
import kotlin.math.sin

/**
 * Subtle Islamic geometric lattice backdrop using Rub el Hizb (8-pointed star)
 * rosettes scaled proportionally to the canvas without heavy visual clutter.
 */
@Composable
fun IslamicGeometricBackdrop(
  modifier: Modifier = Modifier,
) {
  val qiblaColors = LocalQiblaColors.current
  val patternColor = qiblaColors.geometricPatternTint

  Canvas(modifier = modifier.fillMaxSize()) {
    val step = 110.dp.toPx()
    val cols = (size.width / step).toInt() + 2
    val rows = (size.height / step).toInt() + 2
    val strokeWidth = 1.dp.toPx()

    for (row in 0..rows) {
      for (col in 0..cols) {
        val cx = col * step + if (row % 2 == 1) step * 0.5f else 0f
        val cy = row * step
        val r = step * 0.34f

        // Two overlapping squares rotated 45 degrees forming Rub el Hizb
        drawSquareCentered(Offset(cx, cy), r, 0f, patternColor, strokeWidth)
        drawSquareCentered(Offset(cx, cy), r, 45f, patternColor, strokeWidth)
      }
    }
  }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSquareCentered(
  center: Offset,
  radius: Float,
  degrees: Float,
  color: Color,
  strokeWidth: Float,
) {
  rotate(degrees = degrees, pivot = center) {
    val path =
      Path().apply {
        moveTo(center.x - radius, center.y - radius)
        lineTo(center.x + radius, center.y - radius)
        lineTo(center.x + radius, center.y + radius)
        lineTo(center.x - radius, center.y + radius)
        close()
      }
    drawPath(path = path, color = color, style = Stroke(width = strokeWidth))
  }
}

/**
 * Crisp 8-pointed Rub el Hizb Islamic star emblem with inner Kaaba silhouette.
 */
@Composable
fun RubElHizbKaabaCrest(
  size: Dp = 44.dp,
  modifier: Modifier = Modifier,
) {
  val qiblaColors = LocalQiblaColors.current
  val gold = qiblaColors.goldPrimary
  val highlight = qiblaColors.goldHighlight

  Canvas(modifier = modifier.size(size)) {
    val center = Offset(this.size.width / 2f, this.size.height / 2f)
    val outerR = this.size.minDimension * 0.42f
    val stroke = (this.size.minDimension * 0.045f).coerceAtLeast(1.5f)

    // Outer 8-point star
    drawSquareCentered(center, outerR * 0.72f, 0f, gold, stroke)
    drawSquareCentered(center, outerR * 0.72f, 45f, highlight, stroke)

    // Inner circle
    drawCircle(
      color = gold.copy(alpha = 0.55f),
      radius = outerR * 0.48f,
      center = center,
      style = Stroke(width = stroke * 0.75f),
    )

    // Minimalist Kaaba cube silhouette at center
    val kSize = outerR * 0.38f
    val kaabaRect =
      Path().apply {
        moveTo(center.x - kSize / 2f, center.y - kSize / 2f)
        lineTo(center.x + kSize / 2f, center.y - kSize / 2f)
        lineTo(center.x + kSize / 2f, center.y + kSize / 2f)
        lineTo(center.x - kSize / 2f, center.y + kSize / 2f)
        close()
      }
    drawPath(kaabaRect, color = gold)

    // Gold Kiswah band across upper third of Kaaba
    val bandY = center.y - kSize * 0.16f
    drawLine(
      color = if (qiblaColors.isDark) Color(0xFF071A12) else Color.White,
      start = Offset(center.x - kSize / 2f, bandY),
      end = Offset(center.x + kSize / 2f, bandY),
      strokeWidth = stroke * 0.9f,
    )
  }
}

/**
 * Helper to draw an 8-point rosette outline inside the compass dial.
 */
fun androidx.compose.ui.graphics.drawscope.DrawScope.drawAstrolabeRosette(
  center: Offset,
  radius: Float,
  color: Color,
  strokeWidth: Float,
) {
  val points = 16
  val path = Path()
  for (i in 0 until points) {
    val angleRad = Math.toRadians((i * 360.0 / points) - 90.0)
    val r = if (i % 2 == 0) radius else radius * 0.62f
    val x = center.x + (r * cos(angleRad)).toFloat()
    val y = center.y + (r * sin(angleRad)).toFloat()
    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
  }
  path.close()
  drawPath(path = path, color = color, style = Stroke(width = strokeWidth))
}
