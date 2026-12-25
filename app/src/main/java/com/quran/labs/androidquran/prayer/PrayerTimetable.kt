package com.quran.labs.androidquran.prayer

import android.icu.util.IslamicCalendar
import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.CalculationParameters
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.HighLatitudeRule
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import java.util.Calendar
import java.util.Date
import java.util.TimeZone
import kotlin.math.abs

/** @param at milliseconds since the epoch */
data class PrayerTime(val prayer: Prayer, val at: Long)

/** @param at when to remind, which is before [prayer] starts for an early reminder */
data class Reminder(val prayer: PrayerTime, val at: Long) {
  val isEarly: Boolean get() = at < prayer.at
}

/** The method the authorities or most mosques of a country use. */
internal fun methodOf(country: String): CalculationMethod = when (country.uppercase()) {
  "SA", "YE" -> CalculationMethod.UMM_AL_QURA
  "EG", "SD", "LY", "SY", "LB", "PS" -> CalculationMethod.EGYPTIAN
  "AE", "OM" -> CalculationMethod.DUBAI
  "KW" -> CalculationMethod.KUWAIT
  "QA" -> CalculationMethod.QATAR
  "PK", "IN", "BD", "AF" -> CalculationMethod.KARACHI
  "SG", "MY", "ID", "BN" -> CalculationMethod.SINGAPORE
  "US", "CA" -> CalculationMethod.NORTH_AMERICA
  else -> CalculationMethod.MUSLIM_WORLD_LEAGUE
}

/** The prayer times at [place] by the calendar days of [zone]. */
class PrayerTimetable(
  private val settings: PrayerSettings,
  private val place: Place,
  private val zone: TimeZone = TimeZone.getDefault()
) {

  /** The times of the day [dayOffset] days after the one of [now]. Empty where the sun does not rise or set. */
  fun day(now: Long, dayOffset: Int = 0): List<PrayerTime> {
    val noon = Calendar.getInstance(zone).apply {
      timeInMillis = now
      set(Calendar.HOUR_OF_DAY, 12)
      add(Calendar.DAY_OF_MONTH, dayOffset)
    }
    val date = DateComponents(
      noon.get(Calendar.YEAR), noon.get(Calendar.MONTH) + 1, noon.get(Calendar.DAY_OF_MONTH)
    )
    val times = PrayerTimes(Coordinates(place.latitude, place.longitude), date, parameters(noon.time))
    return listOf(
      Prayer.FAJR to times.fajr,
      Prayer.SUNRISE to times.sunrise,
      Prayer.DHUHR to times.dhuhr,
      Prayer.ASR to times.asr,
      Prayer.MAGHRIB to times.maghrib,
      Prayer.ISHA to times.isha
    ).mapNotNull { (prayer, time: Date?) ->
      // the library leaves stray milliseconds, which would make the same prayer look like a later one
      time?.let { PrayerTime(prayer, it.time - it.time % MINUTE) }
    }
  }

  /** The prayer before and the prayer after [now]. */
  fun around(now: Long): Pair<PrayerTime, PrayerTime>? {
    val prayers = days(now).filter { it.prayer != Prayer.SUNRISE }
    val previous = prayers.lastOrNull { it.at <= now } ?: return null
    val next = prayers.firstOrNull { it.at > now } ?: return null
    return previous to next
  }

  fun nextReminder(now: Long): Reminder? =
    days(now)
      .filter { settings.reminderFor(it.prayer) != ReminderMode.OFF }
      .flatMap { prayer ->
        listOf(Reminder(prayer, prayer.at), Reminder(prayer, prayer.at - settings.minutesBefore * MINUTE))
      }
      .filter { it.at > now }
      .minByOrNull { it.at }

  // a late isha can fall after midnight, so yesterday counts too
  private fun days(now: Long): List<PrayerTime> = (-1..2).flatMap { day(now, it) }.sortedBy { it.at }

  private fun parameters(day: Date): CalculationParameters {
    val method = settings.method ?: methodOf(place.country)
    return method.parameters.apply {
      madhab = if (settings.hanafiAsr) Madhab.HANAFI else Madhab.SHAFI
      if (abs(place.latitude) > 48) highLatitudeRule = HighLatitudeRule.SEVENTH_OF_THE_NIGHT
      // Umm al-Qura moves isha from 90 to 120 minutes after maghrib in Ramadan
      if (method == CalculationMethod.UMM_AL_QURA && isRamadan(day)) adjustments.isha = 30
    }
  }

  private fun isRamadan(day: Date): Boolean =
    hijriCalendar(day, zone).get(android.icu.util.Calendar.MONTH) == IslamicCalendar.RAMADAN

  companion object {
    const val MINUTE = 60_000L
  }
}

internal fun hijriCalendar(day: Date, zone: TimeZone) =
  IslamicCalendar(android.icu.util.TimeZone.getTimeZone(zone.id)).apply {
    calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
    time = day
  }
