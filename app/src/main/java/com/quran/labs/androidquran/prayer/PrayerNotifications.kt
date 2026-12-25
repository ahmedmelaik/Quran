package com.quran.labs.androidquran.prayer

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.text.format.DateFormat
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.quran.labs.androidquran.R
import com.quran.labs.androidquran.util.QuranUtils
import java.util.Date

class PrayerNotifications(private val context: Context) {
  private val manager = NotificationManagerCompat.from(context)

  fun showEarly(reminder: Reminder) {
    val minutes = ((reminder.prayer.at - reminder.at) / PrayerTimetable.MINUTE).toInt()
    val title = context.resources.getQuantityString(
      R.plurals.prayer_early, minutes,
      context.getString(reminder.prayer.prayer.title), QuranUtils.getLocalizedNumber(minutes)
    )
    show(builder(CHANNEL_REMINDER, title, reminder.prayer).build())
  }

  fun showPrayer(prayer: PrayerTime, withSound: Boolean) {
    val channel = if (withSound) CHANNEL_REMINDER else CHANNEL_ADHAN
    show(builder(channel, context.getString(prayer.prayer.call), prayer).build())
  }

  /** What stays after the adhan has ended, without another alert. */
  fun showEnded(prayer: PrayerTime) {
    show(
      builder(CHANNEL_ADHAN, context.getString(prayer.prayer.call), prayer)
        .setOnlyAlertOnce(true)
        .setSilent(true)
        .build()
    )
  }

  /** @param stop ends the adhan, by its button or when the notification is swiped away */
  fun playing(prayer: PrayerTime, stop: PendingIntent): Notification =
    builder(CHANNEL_ADHAN, context.getString(prayer.prayer.call), prayer)
      .setCategory(NotificationCompat.CATEGORY_ALARM)
      .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
      .setDeleteIntent(stop)
      .addAction(R.drawable.ic_notification, context.getString(R.string.prayer_stop), stop)
      .setTimeoutAfter(0)
      .build()

  private fun builder(channel: String, title: String, prayer: PrayerTime): NotificationCompat.Builder {
    createChannels()
    val time = DateFormat.getTimeFormat(context).format(Date(prayer.at))
    val place = PrayerStore(context).load().place?.name.orEmpty()
    val open = PendingIntent.getActivity(
      context, 0, Intent(context, PrayerActivity::class.java),
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    return NotificationCompat.Builder(context, channel)
      .setSmallIcon(R.drawable.ic_notification)
      .setContentTitle(title)
      .setContentText(if (place.isEmpty()) time else context.getString(R.string.prayer_time_in, time, place))
      .setContentIntent(open)
      .setAutoCancel(true)
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setCategory(NotificationCompat.CATEGORY_REMINDER)
      .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
      // kept apart from the download notifications, which would fold it up and hide the stop button
      .setGroup(GROUP)
      .setTimeoutAfter(SHOWN_MILLIS)
  }

  private fun show(notification: Notification) {
    if (!manager.areNotificationsEnabled()) return
    try {
      manager.notify(ID, notification)
    } catch (e: SecurityException) {
      // turned off since the check
    }
  }

  private fun createChannels() {
    manager.createNotificationChannelsCompat(
      listOf(
        // silent, the adhan is played by its service
        NotificationChannelCompat.Builder(CHANNEL_ADHAN, NotificationManagerCompat.IMPORTANCE_HIGH)
          .setName(context.getString(R.string.prayer_channel_adhan))
          .setSound(null, null)
          .setVibrationEnabled(true)
          .build(),
        NotificationChannelCompat.Builder(CHANNEL_REMINDER, NotificationManagerCompat.IMPORTANCE_HIGH)
          .setName(context.getString(R.string.prayer_channel_reminder))
          .setVibrationEnabled(true)
          .build()
      )
    )
  }

  companion object {
    const val ID = 7105
    private const val CHANNEL_ADHAN = "prayer_adhan"
    private const val CHANNEL_REMINDER = "prayer_reminder"
    private const val GROUP = "prayer"
    private const val SHOWN_MILLIS = 60 * 60_000L
  }
}
