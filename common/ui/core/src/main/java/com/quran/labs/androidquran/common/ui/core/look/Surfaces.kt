package com.quran.labs.androidquran.common.ui.core.look

import android.graphics.Paint
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The page behind everything: plain cream by day, two violet glows by night. */
fun Modifier.pageBackground(look: Look): Modifier = drawBehind {
  drawRect(look.page)
  if (look.isNight) {
    glow(Color(0xFF6B3FD6).copy(alpha = 0.55f), Offset(size.width * 0.85f, 0f), size.width * 1.1f)
    glow(Color(0xFF3C1F86).copy(alpha = 0.45f), Offset(0f, size.height * 0.45f), size.width * 0.9f)
  }
}

private fun DrawScope.glow(color: Color, center: Offset, radius: Float) {
  drawRect(Brush.radialGradient(listOf(color, Color.Transparent), center = center, radius = radius))
}

/** A card or button: raised out of the page by day, a pane of glass by night. */
@Composable
fun Modifier.raised(shape: Shape, elevation: Dp = 5.dp): Modifier {
  val look = LocalLook.current
  return when {
    look.isNight ->
      clip(shape)
        .background(Color.White.copy(alpha = 0.08f))
        .border(1.dp, Color.White.copy(alpha = 0.13f), shape)
    canDrawSoftShadows -> softRaised(shape, look.page, elevation).clip(shape)
    else -> clip(shape).background(Color(0xFFE9E3D8))
  }
}

/** The chosen item of a group: pressed into the page by day, lit glass by night. */
@Composable
fun Modifier.selected(shape: Shape): Modifier {
  val look = LocalLook.current
  return when {
    look.isNight ->
      clip(shape)
        .background(look.accent.copy(alpha = 0.20f))
        .border(1.dp, look.accent.copy(alpha = 0.60f), shape)
    canDrawSoftShadows -> pressed(shape, Color(0xFFECE7DE)).clip(shape)
    else -> clip(shape).background(Color(0xFFDDD6C9))
  }
}

// shadow layers on paths need Android 9
private val canDrawSoftShadows = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P

private val lowShadow = Color(0xFFD0C8BB)
private val pressedShadow = Color(0xFFCBC2B4)

private fun shadowPaint(fill: Color, shadow: Color, blur: Float, offset: Float) =
  Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = fill.toArgb()
    setShadowLayer(blur, offset, offset, shadow.toArgb())
  }

private fun Outline.toPath(): Path = when (this) {
  is Outline.Rounded -> Path().apply { addRoundRect(roundRect) }
  is Outline.Rectangle -> Path().apply { addRect(rect) }
  is Outline.Generic -> path
}

private fun Modifier.softRaised(shape: Shape, fill: Color, elevation: Dp) = drawWithCache {
  val path = shape.createOutline(size, layoutDirection, this).toPath().asAndroidPath()
  val offset = elevation.toPx()
  val low = shadowPaint(fill, lowShadow, offset * 2.1f, offset)
  val high = shadowPaint(fill, Color.White, offset * 2f, -offset)
  onDrawBehind {
    drawIntoCanvas {
      it.nativeCanvas.drawPath(path, low)
      it.nativeCanvas.drawPath(path, high)
    }
  }
}

private fun Modifier.pressed(shape: Shape, fill: Color) = drawWithCache {
  val hole = shape.createOutline(size, layoutDirection, this).toPath()
  val margin = 40.dp.toPx()
  val frame = Path().apply {
    fillType = PathFillType.EvenOdd
    addRect(Rect(-margin, -margin, size.width + margin, size.height + margin))
    addPath(hole)
  }.asAndroidPath()
  val offset = 3.dp.toPx()
  val low = shadowPaint(fill, pressedShadow, offset * 2.2f, offset)
  val high = shadowPaint(fill, Color.White, offset * 2.2f, -offset)
  onDrawBehind {
    clipPath(hole) {
      drawRect(fill)
      drawIntoCanvas {
        it.nativeCanvas.drawPath(frame, low)
        it.nativeCanvas.drawPath(frame, high)
      }
    }
  }
}
