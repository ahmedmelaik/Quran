package com.quran.labs.androidquran.common.ui.core.look

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** A round raised button. */
@Composable
fun RoundButton(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  size: Dp = 44.dp
) {
  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier
      .size(size)
      .raised(CircleShape, 4.dp)
      .clickable(role = Role.Button, onClick = onClick)
  ) {
    Icon(icon, contentDescription = label, tint = LocalLook.current.ink, modifier = Modifier.size(size * 0.48f))
  }
}

/** The filled round button: open the mushaf, play. */
@Composable
fun BallButton(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  size: Dp = 60.dp
) {
  val look = LocalLook.current
  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier
      .size(size)
      .clip(CircleShape)
      .background(look.ball)
      .clickable(role = Role.Button, onClick = onClick)
  ) {
    Icon(icon, contentDescription = label, tint = look.onAccent, modifier = Modifier.size(size * 0.45f))
  }
}

/** A round card with a ring filled clockwise from the top by [fraction]. */
@Composable
fun Dial(
  fraction: Float,
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit
) {
  val look = LocalLook.current
  Box(modifier.raised(CircleShape), contentAlignment = Alignment.Center) {
    Canvas(Modifier.fillMaxSize()) {
      val width = 3.5.dp.toPx()
      val inset = 5.dp.toPx() + width / 2
      val ring = Size(size.width - 2 * inset, size.height - 2 * inset)
      val stroke = Stroke(width, cap = StrokeCap.Round)
      drawArc(look.track, 0f, 360f, false, Offset(inset, inset), ring, style = stroke)
      if (fraction > 0f) {
        drawArc(
          look.accent, -90f, 360f * fraction.coerceIn(0.01f, 1f), false, Offset(inset, inset), ring, style = stroke
        )
      }
    }
    content()
  }
}

/** The line pattern on a sura cover: two turned squares around a circle. */
@Composable
fun CoverPattern(color: Color, modifier: Modifier = Modifier) {
  Canvas(modifier) { coverPattern(color.copy(alpha = 0.55f)) }
}

private fun DrawScope.coverPattern(color: Color) {
  val stroke = Stroke(1.dp.toPx())
  for (scale in listOf(0.70f, 0.62f)) {
    val side = size.minDimension * scale
    val corner = Offset(center.x - side / 2, center.y - side / 2)
    for (angle in listOf(0f, 45f)) {
      rotate(angle) { drawRect(color, corner, Size(side, side), style = stroke) }
    }
  }
  drawCircle(color, size.minDimension * 0.29f, style = stroke)
}
