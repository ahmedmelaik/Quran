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

  val Mosque by line(
    "Mosque",
    "M3 20.5 H21 M8 20.5 V13 H20 V20.5 M9 13 C8 9.5 12 8.5 14 5.5 C16 8.5 20 9.5 19 13 M14 5.5 V3.5 M12.3 20.5 V18 A1.7 1.7 0 0 1 15.7 18 V20.5 M4.5 20.5 V6.5"
  )
  val Bell by line("Bell", "M6 16.5 V11 A6 6 0 0 1 18 11 V16.5 L19.5 18.5 H4.5 Z M10 21 H14 M12 5 V3.5")
  val BellOff by line(
    "BellOff", "M6 16.5 V11 A6 6 0 0 1 18 11 V16.5 L19.5 18.5 H4.5 Z M10 21 H14 M12 5 V3.5 M4 4 L20 21"
  )
  val Speaker by line(
    "Speaker", "M4 9.5 V14.5 H7.5 L12 18.5 V5.5 L7.5 9.5 Z M15.5 9 A4.2 4.2 0 0 1 15.5 15 M18 6.5 A8 8 0 0 1 18 17.5"
  )
  val Pin by line("Pin", "M12 21 C8 16.5 6 13.5 6 10 A6 6 0 0 1 18 10 C18 13.5 16 16.5 12 21 Z M10 10 A2 2 0 1 0 14 10 A2 2 0 1 0 10 10 Z")
  val Clock by line("Clock", "M3 12 A9 9 0 1 0 21 12 A9 9 0 1 0 3 12 Z M12 7 V12 L15.5 14")
  val Beads by line(
    "Beads", "M5 10 A7 7 0 1 0 19 10 A7 7 0 1 0 5 10 Z M12 17 V18.5 M10.5 18.5 H13.5 L14 21.5 H10 Z"
  )
  val Quote by line(
    "Quote", "M4 5 H20 V16.5 H12 L8 20.5 V16.5 H4 Z M8 9 H16 M8 12.5 H13", autoMirror = true
  )
  val Restart by line("Restart", "M5 12 A7 7 0 1 0 7.5 6.6 M7.8 3 L7.3 6.8 L11.2 7.3")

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
