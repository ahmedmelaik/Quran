package com.quran.labs.androidquran.ui.home

import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.quran.data.core.QuranInfo
import com.quran.data.model.SuraAyah
import com.quran.labs.androidquran.R
import com.quran.labs.androidquran.common.audio.model.QariItem
import com.quran.labs.androidquran.common.audio.model.playback.AudioRequest
import com.quran.labs.androidquran.common.audio.model.playback.AudioStatus
import com.quran.labs.androidquran.common.audio.model.playback.PlaybackStatus
import com.quran.labs.androidquran.common.audio.repository.AudioStatusRepository
import com.quran.labs.androidquran.feature.reading.presenter.AudioPresenter
import com.quran.labs.androidquran.feature.reading.presenter.AudioPresenterScreen
import com.quran.labs.androidquran.service.AudioService
import com.quran.labs.androidquran.service.QuranDownloadService
import com.quran.labs.androidquran.util.AudioUtils
import com.quran.mobile.common.download.DownloadInfo
import com.quran.mobile.common.download.DownloadInfoStreams
import com.quran.mobile.di.qualifier.ActivityContext
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import timber.log.Timber

/** What the listen screen plays. [ayah] is 0 until the first ayah is known. */
data class ListenState(val sura: Int, val qariId: Int, val ayah: Int, val status: PlaybackStatus?) {
  /** Playing, or about to. */
  val isBusy: Boolean get() = status == PlaybackStatus.PLAYING || status == PlaybackStatus.PREPARING

  fun isFor(sura: Int, qariId: Int?): Boolean = status != null && this.sura == sura && this.qariId == qariId

  companion object {
    val Stopped = ListenState(0, -1, 0, null)
  }
}

/** Plays whole suras for the listen screen, without opening the mushaf. */
class ListenPlayer @Inject constructor(
  @ActivityContext private val context: Context,
  private val audioPresenter: AudioPresenter,
  private val audioStatusRepository: AudioStatusRepository,
  private val downloadInfoStreams: DownloadInfoStreams,
  private val audioUtils: AudioUtils,
  private val quranInfo: QuranInfo
) : AudioPresenterScreen {
  // the choice that waits for the small files playback needs, such as ayah timings
  private val waiting = MutableStateFlow<ListenState?>(null)

  val state: Flow<ListenState> = combine(waiting, audioStatusRepository.audioPlaybackFlow) { waiting, status ->
    waiting ?: status.asListenState()
  }

  /** The request being played, if it came from the listen screen. */
  fun request(): AudioRequest? = audioStatusRepository.audioPlaybackFlow.value.listenPlayback()?.audioRequest

  fun isActive(): Boolean = waiting.value != null || request() != null

  /** Plays or pauses this choice. */
  fun toggle(sura: Int, qari: QariItem) {
    val current = audioStatusRepository.audioPlaybackFlow.value.asListenState()
    when {
      waiting.value?.isFor(sura, qari.id) == true -> waiting.value = null
      !current.isFor(sura, qari.id) -> play(sura, qari)
      current.isBusy -> send(audioUtils.getAudioIntent(context, AudioService.ACTION_PAUSE))
      else -> handlePlayback(null)
    }
  }

  /** Plays from the first ayah, and stops at the end of the sura. */
  fun play(sura: Int, qari: QariItem) {
    waiting.value = null
    audioPresenter.bind(this)
    audioPresenter.play(
      start = SuraAyah(sura, 1),
      end = SuraAyah(sura, quranInfo.getNumberOfAyahs(sura)),
      qari = qari,
      verseRepeat = 0,
      rangeRepeat = 0,
      enforceRange = true,
      playbackSpeed = 1f,
      // starts right away, where a long sura would otherwise be downloaded first.
      // downloaded files are still preferred.
      shouldStream = true
    )
    lastChoice = ListenState(sura, qari.id, 0, PlaybackStatus.PREPARING)
    if (startedDownload) waiting.value = lastChoice
    startedDownload = false
  }

  private var lastChoice = ListenState.Stopped
  private var startedDownload = false

  /** Continues after downloads and reports failures, for as long as the screen exists. */
  suspend fun watch() = coroutineScope {
    launch {
      downloadInfoStreams.downloadInfoStream().collect { info ->
        if (waiting.value == null || (info as? DownloadInfo.DownloadEvent)?.type != QuranDownloadService.DOWNLOAD_TYPE_AUDIO) {
          return@collect
        }
        if (info is DownloadInfo.DownloadBatchSuccess) {
          startedDownload = false
          audioPresenter.onDownloadSuccess()
          // there may be another file to wait for
          if (!startedDownload) waiting.value = null
          startedDownload = false
        } else if (info is DownloadInfo.DownloadBatchError) {
          waiting.value = null
          showFailure()
        }
      }
    }
    launch {
      var wasPreparing = false
      audioStatusRepository.audioPlaybackFlow.collectLatest { status ->
        if (status == AudioStatus.Stopped && wasPreparing) {
          // the player also stops for a moment between two files
          delay(FAILURE_DELAY_MS)
          wasPreparing = false
          showFailure()
        } else {
          wasPreparing = status.listenPlayback()?.playbackStatus == PlaybackStatus.PREPARING
        }
      }
    }
  }

  override fun handlePlayback(request: AudioRequest?) {
    val intent = audioUtils.getAudioIntent(context, AudioService.ACTION_PLAYBACK)
    if (request != null) {
      intent.putExtra(AudioService.EXTRA_PLAY_INFO, request.copy(startedFromListen = true))
    }
    send(intent)
  }

  override fun handleRequiredDownload(downloadIntent: Intent?) = proceedWithDownload(downloadIntent)

  override fun proceedWithDownload(downloadIntent: Intent?) {
    if (downloadIntent != null) startedDownload = send(downloadIntent)
  }

  override fun getString(resId: Int): String = context.getString(resId)

  private fun send(intent: Intent): Boolean =
    try {
      context.startService(intent)
      true
    } catch (exception: IllegalStateException) {
      // the app went to the background meanwhile
      Timber.w(exception, "Audio could not be started")
      false
    }

  private fun showFailure() {
    Toast.makeText(context, R.string.listen_failed, Toast.LENGTH_LONG).show()
  }

  private fun AudioStatus.listenPlayback(): AudioStatus.Playback? =
    (this as? AudioStatus.Playback)?.takeIf { it.audioRequest.startedFromListen }

  private fun AudioStatus.asListenState(): ListenState =
    listenPlayback()?.let {
      ListenState(it.audioRequest.start.sura, it.audioRequest.qari.id, it.currentAyah.ayah, it.playbackStatus)
    } ?: ListenState.Stopped

  companion object {
    private const val FAILURE_DELAY_MS = 600L
  }
}
