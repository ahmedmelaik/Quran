package com.quran.labs.androidquran.prayer

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.quran.labs.androidquran.common.ui.core.QuranTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** The prayer times of today, with the choices of reminder, adhan and calculation. */
class PrayerActivity : AppCompatActivity() {
  private val store by lazy { PrayerStore(this) }
  private val finder by lazy { PlaceFinder(applicationContext, store) }
  private val sample by lazy { AdhanPlayer(this) { isSamplePlaying = false } }

  private var search by mutableStateOf<PlaceSearch>(PlaceSearch.Idle)
  private var searchJob: Job? = null
  private var isSamplePlaying by mutableStateOf(false)
  private var canNotify by mutableStateOf(true)

  private val askPermissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
    canNotify = NotificationManagerCompat.from(this).areNotificationsEnabled()
    findPlace()
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    enableEdgeToEdge()
    super.onCreate(savedInstanceState)
    setContentView(ComposeView(this).apply {
      setContent {
        QuranTheme {
          val settings by remember { store.settings }.collectAsStateWithLifecycle(remember { store.load() })
          val isAdhanPlaying by AdhanService.isPlaying.collectAsStateWithLifecycle()
          PrayerScreen(
            settings = settings,
            now = currentMinute(),
            search = search,
            isAdhanPlaying = isAdhanPlaying,
            isSamplePlaying = isSamplePlaying,
            canNotify = canNotify,
            onBack = ::finish,
            onFindPlace = { askPermissions.launch(PERMISSIONS) },
            onLocationSettings = { open(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) },
            onAppSettings = {
              open(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:$packageName".toUri()))
            },
            onStopAdhan = { AdhanService.stop(this@PrayerActivity) },
            onSample = ::toggleSample,
            onChange = ::change
          )
        }
      }
    })
  }

  override fun onStart() {
    super.onStart()
    canNotify = NotificationManagerCompat.from(this).areNotificationsEnabled()
    // also after a visit to the settings
    if (finder.isAllowed) findPlace()
  }

  override fun onStop() {
    stopSample()
    super.onStop()
  }

  private fun findPlace() {
    if (searchJob?.isActive == true) return
    search = PlaceSearch.Running
    searchJob = lifecycleScope.launch { search = PlaceSearch.Done(finder.update()) }
  }

  private fun change(settings: PrayerSettings) {
    if (settings.sound != store.load().sound) stopSample()
    store.save(settings)
    PrayerAlarms.schedule(this)
  }

  private fun toggleSample() {
    if (isSamplePlaying) {
      stopSample()
    } else {
      isSamplePlaying = sample.play(store.load().sound.recordingFor(Prayer.DHUHR))
    }
  }

  private fun stopSample() {
    sample.stop()
    isSamplePlaying = false
  }

  private fun open(intent: Intent) {
    try {
      startActivity(intent)
    } catch (e: ActivityNotFoundException) {
      startActivity(Intent(Settings.ACTION_SETTINGS))
    }
  }

  private companion object {
    val PERMISSIONS = buildList {
      add(Manifest.permission.ACCESS_COARSE_LOCATION)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
    }.toTypedArray()
  }
}
