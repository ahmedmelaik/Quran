package com.quran.labs.androidquran.common.ui.core.look

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Thin line icons for the home screens. */
object LookIcons {
  val Home by line("Home", "M4 11 L12 4 L20 11 V19 A1 1 0 0 1 19 20 H5 A1 1 0 0 1 4 19 Z M10 20 V14 H14 V20")
  val Index by line("Index", "M9 6 H20 M9 12 H20 M9 18 H20 M4 6 H5 M4 12 H5 M4 18 H5", autoMirror = true)
  val Listen by line(
    "Listen",
    "M4 18 V12 A8 8 0 0 1 20 12 V18 M4 14 H6 A1 1 0 0 1 7 15 V19 A1 1 0 0 1 6 20 H5 A1 1 0 0 1 4 19 Z " +
      "M20 14 H18 A1 1 0 0 0 17 15 V19 A1 1 0 0 0 18 20 H19 A1 1 0 0 0 20 19 Z"
  )
  val Tune by line("Tune", "M4 8 H13 M17 8 H20 M4 16 H7 M11 16 H20 M15 6 V10 M9 14 V18")
  val Book by line(
    "Book",
    "M12 6.5 C10 5 7 4.5 3 5 V18.5 C7 18 10 18.5 12 20 C14 18.5 17 18 21 18.5 V5 C17 4.5 14 5 12 6.5 Z M12 6.5 V20"
  )
  val Bookmark by line("Bookmark", "M6 4 H18 V20 L12 15.5 L6 20 Z")
  val Note by line("Note", "M5 4 H19 V14 L13 20 H5 Z M19 14 H13 V20 M8.5 8.5 H15.5 M8.5 12 H12", autoMirror = true)
  val Download by line("Download", "M12 4 V15 M7 10.5 L12 15.5 L17 10.5 M5 20 H19")
  val Moon by line("Moon", "M20 14.5 A8.5 8.5 0 1 1 9.5 4 A7 7 0 0 0 20 14.5 Z")
  val Sun by line(
    "Sun",
    "M8 12 A4 4 0 1 0 16 12 A4 4 0 1 0 8 12 Z M12 3 V4.5 M12 19.5 V21 M3 12 H4.5 M19.5 12 H21 " +
      "M5.6 5.6 L6.7 6.7 M17.3 17.3 L18.4 18.4 M5.6 18.4 L6.7 17.3 M17.3 6.7 L18.4 5.6"
  )
  val Next by line("Next", "M7 5 L16 12 L7 19 Z M18.5 5 V19", autoMirror = true)
  val Previous by line("Previous", "M17 5 L8 12 L17 19 Z M5.5 5 V19", autoMirror = true)
  val Chevron by line("Chevron", "M9 5.5 L15.5 12 L9 18.5", autoMirror = true)
  val Help by line(
    "Help",
    "M3 12 A9 9 0 1 0 21 12 A9 9 0 1 0 3 12 Z M9.5 9.5 A2.5 2.5 0 1 1 12 12.3 V13.5 M12 16.5 V16.6"
  )

  private fun line(name: String, path: String, autoMirror: Boolean = false) = lazy {
    ImageVector.Builder(
      name = "Look.$name",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = autoMirror
    ).addPath(
      pathData = addPathNodes(path),
      stroke = SolidColor(Color.Black),
      strokeLineWidth = 1.8f,
      strokeLineCap = StrokeCap.Round,
      strokeLineJoin = StrokeJoin.Round
    ).build()
  }
}
