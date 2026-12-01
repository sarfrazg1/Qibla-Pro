package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalQiblaColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated figure-eight (lemniscate) calibration illustration guiding the user
 * through 3-axis magnetometer calibration movement.
 */
@Composable
fun FigureEightIllustration(
  modifier: Modifier = Modifier,
) {
  val qiblaColors = LocalQiblaColors.current
  val infiniteTransition = rememberInfiniteTransition(label = "figure_eight")
  val progress by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = (2 * PI).toFloat(),
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 3600, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "lemniscate_t",
    )

  Canvas(
    modifier = modifier.fillMaxWidth().height(176.dp).testTag("figure_eight_illustration"),
  ) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val rx = (size.width * 0.34f).coerceAtMost(130.dp.toPx())
    val ry = size.height * 0.30f

    // Build smooth infinity curve: x = rx * sin(t), y = ry * sin(2t)
    val path = Path()
    val steps = 120
    for (i in 0..steps) {
      val t = (i.toFloat() / steps) * (2f * PI.toFloat())
      val x = cx + rx * sin(t)
      val y = cy + ry * sin(2f * t)
      if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()

    // Dashed track guide
    drawPath(
      path = path,
      color = qiblaColors.goldPrimary.copy(alpha = 0.25f),
      style =
        Stroke(
          width = 6.dp.toPx(),
          cap = StrokeCap.Round,
        ),
    )
    drawPath(
      path = path,
      brush =
        Brush.horizontalGradient(
          colors =
            listOf(
              qiblaColors.goldMuted,
              qiblaColors.goldHighlight,
              qiblaColors.goldPrimary,
            ),
        ),
      style =
        Stroke(
          width = 2.5.dp.toPx(),
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f),
        ),
    )

    // Current phone position along the figure-eight path
    val px = cx + rx * sin(progress)
    val py = cy + ry * sin(2f * progress)
    val tiltDeg = (cos(progress) * 28f)

    // Soft halo behind phone icon
    drawCircle(
      color = qiblaColors.goldPrimary.copy(alpha = 0.22f),
      radius = 28.dp.toPx(),
      center = Offset(px, py),
    )

    // Stylized smartphone silhouette rotating smoothly along the path
    rotate(degrees = tiltDeg, pivot = Offset(px, py)) {
      val phoneW = 24.dp.toPx()
      val phoneH = 42.dp.toPx()
      val topLeft = Offset(px - phoneW / 2f, py - phoneH / 2f)
      drawRoundRect(
        color = qiblaColors.compassBezel,
        topLeft = topLeft,
        size = Size(phoneW, phoneH),
        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
      )
      drawRoundRect(
        color = qiblaColors.goldHighlight,
        topLeft = topLeft,
        size = Size(phoneW, phoneH),
        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
        style = Stroke(width = 2.dp.toPx()),
      )
      // Screen inner accent & compass arrow inside phone
      drawRoundRect(
        color = qiblaColors.goldPrimary.copy(alpha = 0.18f),
        topLeft = Offset(topLeft.x + 3.dp.toPx(), topLeft.y + 5.dp.toPx()),
        size = Size(phoneW - 6.dp.toPx(), phoneH - 10.dp.toPx()),
        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
      )
      drawCircle(
        color = Color(0xFF26C26E),
        radius = 2.5.dp.toPx(),
        center = Offset(px, py),
      )
    }
  }
}
