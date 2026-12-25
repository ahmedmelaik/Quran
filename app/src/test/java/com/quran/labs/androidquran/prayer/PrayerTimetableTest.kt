package com.quran.labs.androidquran.prayer

import com.batoulapps.adhan.CalculationMethod
import com.google.common.truth.Truth.assertThat
import com.quran.labs.androidquran.base.TestApplication
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@Config(application = TestApplication::class, sdk = [33])
@RunWith(RobolectricTestRunner::class)
class PrayerTimetableTest {
  private val riyadh = Place(24.7136, 46.6753, "Riyadh", "SA")
  private val riyadhZone = TimeZone.getTimeZone("Asia/Riyadh")
  private val clock = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply { timeZone = riyadhZone }

  private fun at(time: String): Long = clock.parse(time)!!.time

  private fun timetable(settings: PrayerSettings = PrayerSettings()) = PrayerTimetable(settings, riyadh, riyadhZone)

  private fun PrayerTimetable.isha(day: String): Long =
    day(at("$day 09:00")).let { times ->
      (times.single { it.prayer == Prayer.ISHA }.at - times.single { it.prayer == Prayer.MAGHRIB }.at) / 60_000
    }

  // published at truecalendar.com for Riyadh, with a minute of tolerance for the coordinates and rounding
  @Test fun `times match a published timetable`() {
    val times = timetable(PrayerSettings(method = CalculationMethod.MUSLIM_WORLD_LEAGUE)).day(at("2026-12-25 09:00"))

    val published = listOf("05:13", "06:35", "11:53", "14:51", "17:11", "18:28").map { at("2026-12-25 $it") }
    assertThat(times.map { it.prayer }).isEqualTo(Prayer.entries)
    times.zip(published).forEach { (time, expected) ->
      assertThat(time.at).isIn(com.google.common.collect.Range.closed(expected - 60_000, expected + 60_000))
    }
  }

  @Test fun `umm al-qura is used in saudi arabia with a later isha in ramadan`() {
    assertThat(timetable().isha("2026-12-25")).isEqualTo(90)
    // Ramadan 1447 was 18 February to 19 March 2026
    assertThat(timetable().isha("2026-02-17")).isEqualTo(90)
    assertThat(timetable().isha("2026-02-18")).isEqualTo(120)
    assertThat(timetable().isha("2026-03-19")).isEqualTo(120)
    assertThat(timetable().isha("2026-03-20")).isEqualTo(90)
  }

  @Test fun `after isha the next prayer is fajr of tomorrow`() {
    val (previous, next) = timetable().around(at("2026-12-25 23:30"))!!

    assertThat(previous.prayer).isEqualTo(Prayer.ISHA)
    assertThat(next.prayer).isEqualTo(Prayer.FAJR)
    assertThat(clock.format(next.at)).startsWith("2026-12-26 05:")
  }

  @Test fun `sunrise is not a prayer to wait for or be reminded of`() {
    val afterFajr = at("2026-12-25 06:00")

    assertThat(timetable().around(afterFajr)!!.second.prayer).isEqualTo(Prayer.DHUHR)
    assertThat(timetable().nextReminder(afterFajr)!!.prayer.prayer).isEqualTo(Prayer.DHUHR)
  }

  @Test fun `the early reminder comes first and the prayer itself after it`() {
    val timetable = timetable(PrayerSettings(minutesBefore = 15))

    val early = timetable.nextReminder(at("2026-12-25 09:00"))!!
    val onTime = timetable.nextReminder(early.at)!!

    assertThat(early.isEarly).isTrue()
    assertThat(early.prayer.at - early.at).isEqualTo(15 * 60_000L)
    assertThat(onTime.isEarly).isFalse()
    assertThat(onTime.prayer).isEqualTo(early.prayer)
  }

  @Test fun `prayers without a reminder are skipped`() {
    val off = Prayer.entries.associateWith { ReminderMode.OFF }

    val onlyIsha = timetable(PrayerSettings(reminders = off - Prayer.ISHA)).nextReminder(at("2026-12-25 09:00"))!!

    assertThat(onlyIsha.prayer.prayer).isEqualTo(Prayer.ISHA)
    assertThat(timetable(PrayerSettings(reminders = off)).nextReminder(at("2026-12-25 09:00"))).isNull()
  }

  @Test fun `the country of a time zone picks the method without internet`() {
    assertThat(countryOf(riyadhZone)).isEqualTo("SA")
    assertThat(methodOf(countryOf(TimeZone.getTimeZone("Africa/Cairo")))).isEqualTo(CalculationMethod.EGYPTIAN)
    assertThat(countryOf(TimeZone.getTimeZone("UTC"))).isEmpty()
  }
}
