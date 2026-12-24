package com.quran.labs.androidquran.ui.home

import android.content.Context
import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import com.quran.labs.androidquran.common.ui.core.look.CoverPattern
import com.quran.labs.androidquran.common.ui.core.look.LocalLook
import com.quran.labs.androidquran.ui.util.TypefaceManager
import java.util.Locale
import com.quran.mobile.common.ui.core.R as UiCoreR

private val vowelMarks = Regex("[\u0640\u064B-\u065F\u0670\u06D6-\u06ED]")

/** The Arabic name of every sura without vowel marks, whatever the app language. */
internal fun arabicSuraNames(context: Context): List<String> {
  val configuration = Configuration(context.resources.configuration).apply { setLocale(Locale.forLanguageTag("ar")) }
  return context.createConfigurationContext(configuration).resources
    .getStringArray(UiCoreR.array.sura_names)
    .map { it.replace(vowelMarks, "") }
}

@Composable
internal fun rememberMushafFont(): FontFamily {
  val context = LocalContext.current
  return remember { FontFamily(TypefaceManager.getUthmaniTypeface(context)) }
}

/** The drawn cover of a sura: its Arabic name inside a line pattern. */
@Composable
internal fun SuraCover(name: String, colorIndex: Int, textSize: TextUnit, modifier: Modifier = Modifier) {
  val look = LocalLook.current
  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier.background(look.covers[colorIndex % look.covers.size])
  ) {
    CoverPattern(look.coverLine, Modifier.fillMaxSize())
    Text(
      name,
      color = look.onCover,
      fontFamily = rememberMushafFont(),
      fontSize = textSize,
      lineHeight = textSize * 1.5f,
      maxLines = 1,
      textAlign = TextAlign.Center
    )
  }
}
