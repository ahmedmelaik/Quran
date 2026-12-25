package com.quran.labs.androidquran.prayer

import android.app.AlarmManager
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.quran.labs.androidquran.R
import com.quran.labs.androidquran.base.TestApplication
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@Config(application = TestApplication::class, sdk = [33])
@RunWith(RobolectricTestRunner::class)
class PrayerAlarmsTest {
  private val context = ApplicationProvider.getApplicationContext<Application>()
  private val store = PrayerStore(context)
  private val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
  private val notifications = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
  private val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
  private val settings = PrayerSettings(place = Place(24.7136, 46.6753, "Riyadh", "SA"))

  @Before fun setup() {
    audio.ringerMode = AudioManager.RINGER_MODE_NORMAL
  }

  /** Sets the alarm for [saved] and returns what goes off, as if it were due now. */
  private fun dueAlarm(saved: PrayerSettings): Intent {
    store.save(saved)
    PrayerAlarms.schedule(context)
    val intent = shadowOf(shadowOf(alarms).scheduledAlarms.single().operation).savedIntent
    val now = System.currentTimeMillis()
    return Intent(intent).putExtra("prayer_at", now).putExtra("remind_at", now)
  }

  @Test fun `settings are kept`() {
    val changed = settings.copy(
      reminders = mapOf(Prayer.FAJR to ReminderMode.OFF), minutesBefore = 20, sound = AdhanSound.RIFAT,
      playsWhenSilent = true, hanafiAsr = true
    )
    store.save(changed)

    assertThat(PrayerStore(context).load()).isEqualTo(changed)
  }

  @Test fun `no alarm without a place or reminders`() {
    store.save(settings)
    PrayerAlarms.schedule(context)
    assertThat(shadowOf(alarms).scheduledAlarms).hasSize(1)

    store.save(settings.copy(reminders = Prayer.entries.associateWith { ReminderMode.OFF }))
    PrayerAlarms.schedule(context)
    assertThat(shadowOf(alarms).scheduledAlarms).isEmpty()

    store.save(PrayerSettings())
    PrayerAlarms.schedule(context)
    assertThat(shadowOf(alarms).scheduledAlarms).isEmpty()
  }

  @Test fun `an alarm plays the adhan and sets the next one`() {
    val alarm = dueAlarm(settings)
    shadowOf(alarms).scheduledAlarms.clear()

    PrayerAlarmReceiver().onReceive(context, alarm)

    assertThat(shadowOf(context).nextStartedService.component!!.className).isEqualTo(AdhanService::class.java.name)
    assertThat(shadowOf(alarms).scheduledAlarms).hasSize(1)
  }

  @Test fun `a silent phone shows the prayer without the adhan`() {
    val alarm = dueAlarm(settings)
    audio.ringerMode = AudioManager.RINGER_MODE_SILENT

    PrayerAlarmReceiver().onReceive(context, alarm)

    assertThat(shadowOf(context).nextStartedService).isNull()
    assertThat(shadowOf(notifications).size()).isEqualTo(1)
  }

  @Test fun `an alarm that comes far too late is dropped`() {
    val alarm = dueAlarm(settings).putExtra("remind_at", System.currentTimeMillis() - 60 * 60_000L)

    PrayerAlarmReceiver().onReceive(context, alarm)

    assertThat(shadowOf(context).nextStartedService).isNull()
    assertThat(shadowOf(notifications).size()).isEqualTo(0)
  }

  @Test fun `fajr has its own adhan with every voice`() {
    AdhanSound.entries.forEach {
      assertThat(it.recordingFor(Prayer.FAJR)).isEqualTo(R.raw.adhan_fajr)
      assertThat(it.recordingFor(Prayer.ISHA)).isNotEqualTo(R.raw.adhan_fajr)
    }
  }
}
