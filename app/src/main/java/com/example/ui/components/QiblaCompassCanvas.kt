package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CompassSensorSource
import com.example.domain.QiblaCompassUiState
import com.example.domain.QiblaMath
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalQiblaColors
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

/**
 * Circular Islamic astrolabe Qibla compass UI connected to live sensor heading
 * and real great-circle Qibla bearing with seamless 0°/360° boundary rotation.
 */
@Composable
fun QiblaCompassDial(
  compassState: QiblaCompassUiState,
  isUrdu: Boolean,
  modifier: Modifier = Modifier,
) {
  val qiblaColors = LocalQiblaColors.current
  val strings = LocalAppStrings.current
  val textMeasurer = rememberTextMeasurer()

  val isSensorMissing = compassState.sensorSource == CompassSensorSource.UNAVAILABLE
  val hasLiveHeading = compassState.currentHeadingDegrees != null && !isSensorMissing

  // Unwrap heading continuously so crossing 359° <-> 1° never jumps backward 358°
  var unwrappedHeading by remember { mutableStateOf<Float?>(null) }
  LaunchedEffect(compassState.currentHeadingDegrees, isSensorMissing) {
    val raw = if (isSensorMissing) null else compassState.currentHeadingDegrees?.toFloat()
    if (raw == null) {
      unwrappedHeading = null
    } else {
      val prev = unwrappedHeading
      unwrappedHeading =
        if (prev == null) {
          raw
        } else {
          prev + QiblaMath.shortestSignedAngleDiff(prev.toDouble(), raw.toDouble()).toFloat()
        }
    }
  }

  val animatedDialRotation by
    animateFloatAsState(
      targetValue = -(unwrappedHeading ?: 0f),
      animationSpec = tween(durationMillis = 120, easing = LinearEasing),
      label = "compass_dial_rotation",
    )

  var unwrappedQibla by remember { mutableStateOf<Float?>(null) }
  LaunchedEffect(compassState.qiblaBearingDegrees) {
    val raw = compassState.qiblaBearingDegrees?.toFloat()
    if (raw == null) {
      unwrappedQibla = null
    } else {
      val prev = unwrappedQibla
      unwrappedQibla =
        if (prev == null) {
          raw
        } else {
          prev + QiblaMath.shortestSignedAngleDiff(prev.toDouble(), raw.toDouble()).toFloat()
        }
    }
  }

  val animatedQiblaAngle by
    animateFloatAsState(
      targetValue = unwrappedQibla ?: 0f,
      animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
      label = "qibla_marker_rotation",
    )

  val infiniteTransition = rememberInfiniteTransition(label = "searching_pulse")
  val pulseAlpha by
    infiniteTransition.animateFloat(
      initialValue = 0.22f,
      targetValue = 0.65f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 1700, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulse_alpha",
    )

  val activeAccent by
    animateColorAsState(
      targetValue =
        when {
          compassState.isQiblaAligned -> qiblaColors.alignedGreen
          isSensorMissing -> MaterialTheme.colorScheme.error
          else -> qiblaColors.goldPrimary
        },
      animationSpec = tween(durationMillis = 200),
      label = "compass_accent",
    )

  val cardinalStyle =
    TextStyle(
      fontFamily = if (isUrdu) MaterialTheme.typography.titleMedium.fontFamily else CinzelFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 16.sp,
    )

  BoxWithConstraints(
    modifier = modifier.widthIn(max = 360.dp).aspectRatio(1f).testTag("qibla_compass_dial"),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
      val center = Offset(size.width / 2f, size.height / 2f)
      val outerRadius = size.minDimension / 2f

      // Outer radial glow (vibrant green when QIBLA ALIGNED)
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                activeAccent.copy(alpha = if (compassState.isQiblaAligned) 0.34f else 0.14f),
                Color.Transparent,
              ),
            center = center,
            radius = outerRadius,
          ),
        radius = outerRadius,
        center = center,
      )

      // Outer bezel ring
      drawCircle(
        color = qiblaColors.compassBezel,
        radius = outerRadius * 0.94f,
        center = center,
      )
      drawCircle(
        color = activeAccent.copy(alpha = if (compassState.isQiblaAligned) 0.95f else 0.65f),
        radius = outerRadius * 0.94f,
        center = center,
        style = Stroke(width = if (compassState.isQiblaAligned) 3.dp.toPx() else 2.dp.toPx()),
      )

      // Inner compass dial
      drawCircle(
        color = qiblaColors.compassDial,
        radius = outerRadius * 0.82f,
        center = center,
      )
      drawCircle(
        color = qiblaColors.compassGridLine,
        radius = outerRadius * 0.82f,
        center = center,
        style = Stroke(width = 1.2.dp.toPx()),
      )

      // Subtle Islamic 8-pointed rosette inside dial
      drawAstrolabeRosette(
        center = center,
        radius = outerRadius * 0.56f,
        color = qiblaColors.compassGridLine.copy(alpha = 0.55f),
        strokeWidth = 1.dp.toPx(),
      )
      drawCircle(
        color = qiblaColors.compassGridLine.copy(alpha = 0.45f),
        radius = outerRadius * 0.38f,
        center = center,
        style = Stroke(width = 1.dp.toPx()),
      )

      // Top phone-alignment reference notch (fixed at 12 o'clock)
      drawTopReferenceNotch(
        center = center,
        outerRadius = outerRadius * 0.98f,
        color = activeAccent,
      )

      // Rotating compass rose driven by live device heading
      rotate(degrees = animatedDialRotation, pivot = center) {
        drawDegreeTicks(
          center = center,
          outerTickRadius = outerRadius * 0.91f,
          majorColor = qiblaColors.goldHighlight,
          minorColor = qiblaColors.compassGridLine,
        )

        drawNorthMarker(
          center = center,
          radius = outerRadius * 0.82f,
          color = qiblaColors.northAccent,
        )

        drawCardinalLabels(
          center = center,
          labelRadius = outerRadius * 0.70f,
          textMeasurer = textMeasurer,
          style = cardinalStyle,
          northText = strings.compassCardinalNorth,
          eastText = strings.compassCardinalEast,
          southText = strings.compassCardinalSouth,
          westText = strings.compassCardinalWest,
          northColor = qiblaColors.northAccent,
          otherColor = qiblaColors.goldHighlight,
        )

        // Kaaba / Qibla direction needle & outer bezel marker when valid location exists
        if (unwrappedQibla != null) {
          rotate(degrees = animatedQiblaAngle, pivot = center) {
            drawKaabaDirectionNeedle(
              center = center,
              dialRadius = outerRadius * 0.84f,
              needleColor = activeAccent,
              isAligned = compassState.isQiblaAligned,
            )
            drawKaabaCrestMarker(
              center = center,
              ringRadius = outerRadius * 0.88f,
              fillColor = activeAccent,
              trimColor = if (qiblaColors.isDark) Color(0xFF071A12) else Color.White,
            )
          }
        }
      }

      // Pulse ring when waiting for live location or sensor fix
      if (!hasLiveHeading || unwrappedQibla == null) {
        drawCircle(
          color = activeAccent.copy(alpha = pulseAlpha),
          radius = outerRadius * 0.28f,
          center = center,
          style = Stroke(width = 1.8.dp.toPx()),
        )
      }
    }

    // Center hub displaying alignment state or live heading readout
    Surface(
      shape = MaterialTheme.shapes.extraLarge,
      color =
        if (compassState.isQiblaAligned) {
          qiblaColors.alignedContainer.copy(alpha = 0.96f)
        } else {
          qiblaColors.compassBezel.copy(alpha = 0.94f)
        },
      border =
        BorderStroke(
          width = if (compassState.isQiblaAligned) 1.5.dp else 1.dp,
          color = activeAccent.copy(alpha = 0.75f),
        ),
      modifier = Modifier.size(124.dp),
    ) {
      Column(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        RubElHizbKaabaCrest(size = 38.dp)
        Spacer(modifier = Modifier.height(4.dp))
        val hubText =
          when {
            isSensorMissing -> strings.compassCenterUnavailableLabel
            compassState.isQiblaAligned -> strings.compassCenterReadyLabel
            compassState.currentHeadingDegrees != null ->
              String.format(Locale.US, "%.0f°", compassState.currentHeadingDegrees)
            else -> strings.compassCenterSearchingLabel
          }
        Text(
          text = hubText,
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily =
                if (compassState.currentHeadingDegrees != null && !compassState.isQiblaAligned && !isSensorMissing) {
                  JetBrainsMonoFontFamily
                } else {
                  MaterialTheme.typography.labelMedium.fontFamily
                },
            ),
          fontWeight = FontWeight.Bold,
          color = activeAccent,
          textAlign = TextAlign.Center,
          maxLines = 1,
        )
      }
    }
  }
}

private fun DrawScope.drawTopReferenceNotch(
  center: Offset,
  outerRadius: Float,
  color: Color,
) {
  val tip = Offset(center.x, center.y - outerRadius + 2.dp.toPx())
  val halfW = 7.dp.toPx()
  val h = 11.dp.toPx()
  val path =
    Path().apply {
      moveTo(tip.x, tip.y + h)
      lineTo(tip.x - halfW, tip.y)
      lineTo(tip.x + halfW, tip.y)
      close()
    }
  drawPath(path = path, color = color)
}

private fun DrawScope.drawDegreeTicks(
  center: Offset,
  outerTickRadius: Float,
  majorColor: Color,
  minorColor: Color,
) {
  for (deg in 0 until 360 step 5) {
    val isMajor = deg % 30 == 0
    val isMid = deg % 15 == 0
    val len =
      when {
        isMajor -> 11.dp.toPx()
        isMid -> 7.dp.toPx()
        else -> 4.dp.toPx()
      }
    val rad = Math.toRadians((deg - 90).toDouble())
    val cosA = cos(rad).toFloat()
    val sinA = sin(rad).toFloat()
    val start =
      Offset(center.x + (outerTickRadius - len) * cosA, center.y + (outerTickRadius - len) * sinA)
    val end = Offset(center.x + outerTickRadius * cosA, center.y + outerTickRadius * sinA)
    drawLine(
      color = if (isMajor) majorColor else minorColor,
      start = start,
      end = end,
      strokeWidth = if (isMajor) 2.dp.toPx() else 1.dp.toPx(),
      cap = StrokeCap.Round,
    )
  }
}

private fun DrawScope.drawNorthMarker(
  center: Offset,
  radius: Float,
  color: Color,
) {
  val tipY = center.y - radius - 2.dp.toPx()
  val path =
    Path().apply {
      moveTo(center.x, tipY - 8.dp.toPx())
      lineTo(center.x - 5.dp.toPx(), tipY + 2.dp.toPx())
      lineTo(center.x + 5.dp.toPx(), tipY + 2.dp.toPx())
      close()
    }
  drawPath(path = path, color = color)
}

private fun DrawScope.drawCardinalLabels(
  center: Offset,
  labelRadius: Float,
  textMeasurer: TextMeasurer,
  style: TextStyle,
  northText: String,
  eastText: String,
  southText: String,
  westText: String,
  northColor: Color,
  otherColor: Color,
) {
  val cardinals =
    listOf(
      Triple(0, northText, northColor),
      Triple(90, eastText, otherColor),
      Triple(180, southText, otherColor),
      Triple(270, westText, otherColor),
    )
  for ((deg, label, color) in cardinals) {
    val result = textMeasurer.measure(text = label, style = style.copy(color = color))
    val rad = Math.toRadians((deg - 90).toDouble())
    val x = center.x + labelRadius * cos(rad).toFloat() - result.size.width / 2f
    val y = center.y + labelRadius * sin(rad).toFloat() - result.size.height / 2f
    drawText(textLayoutResult = result, topLeft = Offset(x, y))
  }
}

private fun DrawScope.drawKaabaDirectionNeedle(
  center: Offset,
  dialRadius: Float,
  needleColor: Color,
  isAligned: Boolean,
) {
  val tipY = center.y - dialRadius * 0.88f
  val baseRadius = dialRadius * 0.34f
  val halfWidth = if (isAligned) 8.5.dp.toPx() else 6.5.dp.toPx()
  val needlePath =
    Path().apply {
      moveTo(center.x, tipY)
      lineTo(center.x - halfWidth, center.y - baseRadius)
      lineTo(center.x + halfWidth, center.y - baseRadius)
      close()
    }
  drawPath(path = needlePath, color = needleColor)
}

private fun DrawScope.drawKaabaCrestMarker(
  center: Offset,
  ringRadius: Float,
  fillColor: Color,
  trimColor: Color,
) {
  val markerSize = 14.dp.toPx()
  val topCenter = Offset(center.x, center.y - ringRadius)
  val left = topCenter.x - markerSize / 2f
  val top = topCenter.y - markerSize / 2f
  drawRoundRect(
    color = fillColor,
    topLeft = Offset(left, top),
    size = Size(markerSize, markerSize),
    cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
  )
  drawLine(
    color = trimColor,
    start = Offset(left + 1.5.dp.toPx(), top + markerSize * 0.32f),
    end = Offset(left + markerSize - 1.5.dp.toPx(), top + markerSize * 0.32f),
    strokeWidth = 1.8.dp.toPx(),
  )
}
