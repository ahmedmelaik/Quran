package com.quran.labs.androidquran.prayer

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.PowerManager
import androidx.annotation.RawRes
import androidx.media.AudioAttributesCompat
import androidx.media.AudioFocusRequestCompat
import androidx.media.AudioManagerCompat
import java.io.IOException
import timber.log.Timber

/** Plays one recording at the alarm volume, and ends when a call or another app takes over the sound. */
class AdhanPlayer(private val context: Context, private val onEnded: () -> Unit) {
  private val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
  private var player: MediaPlayer? = null

  private val focus = AudioFocusRequestCompat.Builder(AudioManagerCompat.AUDIOFOCUS_GAIN_TRANSIENT)
    .setAudioAttributes(
      AudioAttributesCompat.Builder()
        .setUsage(AudioAttributesCompat.USAGE_ALARM)
        .setContentType(AudioAttributesCompat.CONTENT_TYPE_MUSIC)
        .build()
    )
    .setOnAudioFocusChangeListener { change ->
      if (change == AudioManager.AUDIOFOCUS_LOSS || change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) end()
    }
    .build()

  /** Returns whether it plays, which it does not during a call. */
  fun play(@RawRes recording: Int): Boolean {
    stop()
    if (AudioManagerCompat.requestAudioFocus(audio, focus) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) return false
    val player = MediaPlayer()
    this.player = player
    return try {
      player.setAudioAttributes(
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_ALARM)
          .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
          .build()
      )
      player.setWakeMode(context, PowerManager.PARTIAL_WAKE_LOCK)
      context.resources.openRawResourceFd(recording).use {
        player.setDataSource(it.fileDescriptor, it.startOffset, it.length)
      }
      player.setOnCompletionListener { end() }
      player.setOnErrorListener { _, what, extra ->
        Timber.e("adhan player failed: %d %d", what, extra)
        end()
        true
      }
      player.prepare()
      player.start()
      true
    } catch (e: IOException) {
      Timber.e(e, "couldn't open the adhan")
      stop()
      false
    }
  }

  fun stop() {
    val player = player ?: return
    this.player = null
    player.release()
    AudioManagerCompat.abandonAudioFocusRequest(audio, focus)
  }

  private fun end() {
    if (player == null) return
    stop()
    onEnded()
  }
}
