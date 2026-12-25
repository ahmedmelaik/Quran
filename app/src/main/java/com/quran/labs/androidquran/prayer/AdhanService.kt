package com.quran.labs.androidquran.prayer

import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Plays the adhan of one prayer behind a notification that can stop it. */
class AdhanService : Service() {
  private lateinit var notifications: PrayerNotifications
  private lateinit var player: AdhanPlayer
  private var prayer: PrayerTime? = null

  override fun onCreate() {
    super.onCreate()
    notifications = PrayerNotifications(this)
    player = AdhanPlayer(this) { finish(keepNotification = true) }
  }

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    val called = Prayer.entries.firstOrNull { it.name == intent?.getStringExtra(EXTRA_PRAYER) }
    if (called == null) {
      finish(keepNotification = false)
      return START_NOT_STICKY
    }
    val prayer = PrayerTime(called, intent?.getLongExtra(EXTRA_PRAYER_AT, 0) ?: 0)
    this.prayer = prayer
    val stop = PendingIntent.getService(
      this, 0, Intent(this, AdhanService::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    ServiceCompat.startForeground(
      this, PrayerNotifications.ID, notifications.playing(prayer, stop),
      ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
    )
    if (player.play(PrayerStore(this).load().sound.recordingFor(called))) {
      playing.value = true
    } else {
      finish(keepNotification = true)
    }
    return START_NOT_STICKY
  }

  override fun onDestroy() {
    player.stop()
    playing.value = false
    super.onDestroy()
  }

  private fun finish(keepNotification: Boolean) {
    player.stop()
    playing.value = false
    val prayer = prayer
    if (keepNotification && prayer != null) {
      ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_DETACH)
      notifications.showEnded(prayer)
    } else {
      ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
    }
    stopSelf()
  }

  companion object {
    private const val EXTRA_PRAYER = "prayer"
    private const val EXTRA_PRAYER_AT = "prayer_at"
    private val playing = MutableStateFlow(false)

    val isPlaying: StateFlow<Boolean> = playing.asStateFlow()

    fun start(context: Context, prayer: PrayerTime) {
      val intent = Intent(context, AdhanService::class.java)
        .putExtra(EXTRA_PRAYER, prayer.prayer.name)
        .putExtra(EXTRA_PRAYER_AT, prayer.at)
      ContextCompat.startForegroundService(context, intent)
    }

    fun stop(context: Context) {
      context.stopService(Intent(context, AdhanService::class.java))
    }
  }
}
