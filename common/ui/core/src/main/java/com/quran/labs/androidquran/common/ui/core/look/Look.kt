package com.quran.labs.androidquran.common.ui.core.look

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor

/** A filled tile and the text drawn on it. */
@Immutable
data class Tile(val fill: Color, val text: Color)

/**
 * The colors of the home screens and the audio bar.
 * Day is soft cream with raised buttons, night is violet glass.
 */
@Immutable
class Look(
  val isNight: Boolean,
  val page: Color,
  val ink: Color,
  val muted: Color,
  /** fills, rings and small marks */
  val accent: Color,
  /** accent colored text, dark enough to read on [page] */
  val accentText: Color,
  val onAccent: Color,
  /** the main button of a screen */
  val strong: Brush,
  val onStrong: Color,
  val strongKnob: Color,
  val onStrongKnob: Color,
  /** the round raised button in the bottom bar and the play buttons */
  val ball: Brush,
  val bar: Color,
  val barEdge: Color,
  val onBar: Color,
  val barSelected: Color,
  val track: Color,
  val line: Color,
  val covers: List<Color>,
  val onCover: Color,
  val coverLine: Color,
  val tiles: List<Tile>
)

val DayLook = Look(
  isNight = false,
  page = Color(0xFFF1EDE6),
  ink = Color(0xFF232B27),
  muted = Color(0xFF626860),
  accent = Color(0xFFE8714F),
  accentText = Color(0xFFB5421F),
  onAccent = Color.White,
  strong = SolidColor(Color(0xFF1F2321)),
  onStrong = Color.White,
  strongKnob = Color(0xFFE8714F),
  onStrongKnob = Color.White,
  ball = SolidColor(Color(0xFFE8714F)),
  bar = Color(0xFF1F2321),
  barEdge = Color.Transparent,
  onBar = Color(0xFFC9CDC8),
  barSelected = Color.White,
  track = Color(0xFFDDD6C9),
  line = Color(0xFFDED7CA),
  covers = listOf(Color(0xFF1F3B31), Color(0xFF7A3422), Color(0xFF4A4470)),
  onCover = Color(0xFFF4EFE7),
  coverLine = Color(0xFFE9B99F),
  tiles = listOf(Color(0xFFB9D9C3), Color(0xFFF7B5A3), Color(0xFFF5D27A), Color(0xFFC9BEF5))
    .map { Tile(it, Color(0xFF1B1F1C)) }
)

val NightLook = Look(
  isNight = true,
  page = Color(0xFF0D0A19),
  ink = Color(0xFFF2EEFF),
  muted = Color(0xFFB4ACCB),
  accent = Color(0xFFB59CFF),
  accentText = Color(0xFFCDBDFF),
  onAccent = Color(0xFF1A1030),
  strong = Brush.linearGradient(listOf(Color(0xFFEDE6FF), Color(0xFFB59CFF))),
  onStrong = Color(0xFF1A1030),
  strongKnob = Color(0xFF1A1030),
  onStrongKnob = Color(0xFFEDE6FF),
  ball = Brush.linearGradient(listOf(Color(0xFFEDE6FF), Color(0xFFB59CFF))),
  bar = Color(0xFF1A1530),
  barEdge = Color.White.copy(alpha = 0.14f),
  onBar = Color(0xFFB4ACCB),
  barSelected = Color(0xFFD9CCFF),
  track = Color.White.copy(alpha = 0.16f),
  line = Color.White.copy(alpha = 0.10f),
  covers = listOf(Color(0xFF3B2383), Color(0xFF7A2F5E), Color(0xFF1F4A66)),
  onCover = Color(0xFFF6F1FF),
  coverLine = Color(0xFFCDBDFF),
  tiles = listOf(
    Color(0xFF4CD38A).copy(alpha = 0.20f),
    Color(0xFFFF8278).copy(alpha = 0.20f),
    Color(0xFFFFBE50).copy(alpha = 0.20f),
    Color(0xFFB59CFF).copy(alpha = 0.24f)
  ).map { Tile(it, Color(0xFFF2EEFF)) }
)

val LocalLook = staticCompositionLocalOf { DayLook }
