package com.quran.labs.androidquran.prayer

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import androidx.core.app.AlarmManagerCompat
import timber.log.Timber

/** Keeps one alarm set, for the next reminder. Each one that goes off sets the one after it. */
object PrayerAlarms {
  private const val EXTRA_PRAYER = "prayer"
  private const val EXTRA_PRAYER_AT = "prayer_at"
  private const val EXTRA_REMIND_AT = "remind_at"

  /** @param after the time from which on reminders are due */
  fun schedule(context: Context, after: Long = System.currentTimeMillis()) {
    val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val settings = PrayerStore(context).load()
    val reminder = settings.place?.let { PrayerTimetable(settings, it).nextReminder(after) }
    if (reminder == null) {
      alarms.cancel(pendingIntent(context, Intent(context, PrayerAlarmReceiver::class.java)))
      return
    }
    val intent = Intent(context, PrayerAlarmReceiver::class.java)
      .putExtra(EXTRA_PRAYER, reminder.prayer.prayer.name)
      .putExtra(EXTRA_PRAYER_AT, reminder.prayer.at)
      .putExtra(EXTRA_REMIND_AT, reminder.at)
    val pendingIntent = pendingIntent(context, intent)
    val isExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()
    if (isExact) {
      AlarmManagerCompat.setExactAndAllowWhileIdle(alarms, AlarmManager.RTC_WAKEUP, reminder.at, pendingIntent)
    } else {
      AlarmManagerCompat.setAndAllowWhileIdle(alarms, AlarmManager.RTC_WAKEUP, reminder.at, pendingIntent)
    }
  }

  fun reminderOf(intent: Intent): Reminder? {
    val prayer = Prayer.entries.firstOrNull { it.name == intent.getStringExtra(EXTRA_PRAYER) } ?: return null
    return Reminder(
      PrayerTime(prayer, intent.getLongExtra(EXTRA_PRAYER_AT, 0)),
      intent.getLongExtra(EXTRA_REMIND_AT, 0)
    )
  }

  private fun pendingIntent(context: Context, intent: Intent) = PendingIntent.getBroadcast(
    context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
  )
}

/** Goes off at a prayer time or the chosen minutes before it. */
class PrayerAlarmReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val reminder = PrayerAlarms.reminderOf(intent) ?: return
    val now = System.currentTimeMillis()
    PrayerAlarms.schedule(context, after = maxOf(now, reminder.at))
    // the phone was off or its clock moved
    if (now - reminder.at > TOO_LATE_MILLIS) return

    val settings = PrayerStore(context).load()
    val notifications = PrayerNotifications(context)
    val mode = settings.reminderFor(reminder.prayer.prayer)
    when {
      mode == ReminderMode.OFF -> Unit
      reminder.isEarly -> notifications.showEarly(reminder)
      mode == ReminderMode.NOTIFICATION -> notifications.showPrayer(reminder.prayer, withSound = true)
      !settings.playsWhenSilent && isSilenced(context) ->
        notifications.showPrayer(reminder.prayer, withSound = false)
      else -> try {
        AdhanService.start(context, reminder.prayer)
      } catch (e: IllegalStateException) {
        // not allowed to start from the background, when exact alarms are turned off
        Timber.e(e, "couldn't play the adhan")
        notifications.showPrayer(reminder.prayer, withSound = true)
      }
    }
  }

  private fun isSilenced(context: Context): Boolean {
    val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    return audio.ringerMode != AudioManager.RINGER_MODE_NORMAL
  }

  private companion object {
    const val TOO_LATE_MILLIS = 10 * 60_000L
  }
}

/** Alarms are lost on a restart or an update, and wrong after the clock changes. */
class PrayerRescheduleReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    PrayerAlarms.schedule(context)
  }
}
