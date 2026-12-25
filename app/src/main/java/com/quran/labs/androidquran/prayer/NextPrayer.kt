package com.quran.labs.androidquran.prayer

import android.content.Context
import android.text.format.DateFormat
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.quran.labs.androidquran.R
import com.quran.labs.androidquran.util.QuranUtils
import java.util.Date
import kotlinx.coroutines.delay

/** The coming prayer as shown on the home screen. */
@Immutable
data class NextPrayer(@param:StringRes val name: Int, val time: String, val remaining: String)

/** The current time, which moves on every minute while the screen is shown. */
@Composable
fun currentMinute(): Long {
  var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
  val owner = LocalLifecycleOwner.current
  LaunchedEffect(owner) {
    owner.repeatOnLifecycle(Lifecycle.State.STARTED) {
      while (true) {
        now = System.currentTimeMillis()
        delay(PrayerTimetable.MINUTE - now % PrayerTimetable.MINUTE)
      }
    }
  }
  return now
}

@Composable
fun nextPrayer(settings: PrayerSettings, now: Long): NextPrayer? {
  val next = remember(settings, now) {
    settings.place?.let { PrayerTimetable(settings, it).around(now)?.second }
  } ?: return null
  return NextPrayer(next.prayer.title, LocalContext.current.clockTime(next.at), remainingText(next.at - now))
}

/** Hours and minutes until a prayer, with a started minute counted in full. */
@Composable
internal fun remainingText(millis: Long): String {
  val minutes = minutesUntil(millis)
  return if (minutes < 60) {
    stringResource(R.string.prayer_in_minutes, QuranUtils.getLocalizedNumber(minutes))
  } else {
    stringResource(
      R.string.prayer_in_hours,
      QuranUtils.getLocalizedNumber(minutes / 60), QuranUtils.getLocalizedNumber(minutes % 60)
    )
  }
}

internal fun minutesUntil(millis: Long): Int =
  ((millis + PrayerTimetable.MINUTE - 1) / PrayerTimetable.MINUTE).toInt()

internal fun Context.clockTime(at: Long): String = DateFormat.getTimeFormat(this).format(Date(at))
