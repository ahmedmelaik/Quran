package com.quran.labs.androidquran.prayer

import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.RawRes
import androidx.annotation.StringRes
import androidx.core.content.edit
import com.batoulapps.adhan.CalculationMethod
import com.quran.labs.androidquran.R
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate

/** The five prayers and the sunrise, which ends the time of the first. */
enum class Prayer(@param:StringRes val title: Int, @param:StringRes val call: Int) {
  FAJR(R.string.prayer_fajr, R.string.prayer_fajr_now),
  SUNRISE(R.string.prayer_sunrise, R.string.prayer_sunrise),
  DHUHR(R.string.prayer_dhuhr, R.string.prayer_dhuhr_now),
  ASR(R.string.prayer_asr, R.string.prayer_asr_now),
  MAGHRIB(R.string.prayer_maghrib, R.string.prayer_maghrib_now),
  ISHA(R.string.prayer_isha, R.string.prayer_isha_now)
}

enum class ReminderMode(@param:StringRes val title: Int) {
  ADHAN(R.string.prayer_mode_adhan),
  NOTIFICATION(R.string.prayer_mode_notification),
  OFF(R.string.prayer_mode_off)
}

/** Fajr always has its own recording, since its words differ. */
enum class AdhanSound(@param:StringRes val title: Int, @param:RawRes private val recording: Int) {
  ALAFASI(R.string.adhan_alafasi, R.raw.adhan_alafasi),
  MAKKAH(R.string.adhan_makkah, R.raw.adhan_makkah),
  ABDULBASIT(R.string.adhan_abdulbasit, R.raw.adhan_abdulbasit),
  RIFAT(R.string.adhan_rifat, R.raw.adhan_rifat);

  @RawRes
  fun recordingFor(prayer: Prayer): Int = if (prayer == Prayer.FAJR) R.raw.adhan_fajr else recording
}

/** @param name empty when it could not be looked up */
data class Place(val latitude: Double, val longitude: Double, val name: String, val country: String)

/**
 * @param place null until the location was found
 * @param method null to use the one of the country
 * @param minutesBefore 0 for no early reminder
 */
data class PrayerSettings(
  val place: Place? = null,
  val method: CalculationMethod? = null,
  val hanafiAsr: Boolean = false,
  val reminders: Map<Prayer, ReminderMode> = emptyMap(),
  val minutesBefore: Int = 0,
  val sound: AdhanSound = AdhanSound.ALAFASI,
  val playsWhenSilent: Boolean = false
) {
  fun reminderFor(prayer: Prayer): ReminderMode =
    if (prayer == Prayer.SUNRISE) ReminderMode.OFF else reminders[prayer] ?: ReminderMode.ADHAN
}

class PrayerStore(context: Context) {
  private val preferences = context.applicationContext.getSharedPreferences("prayer", Context.MODE_PRIVATE)

  val settings: Flow<PrayerSettings> = callbackFlow {
    val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> trySend(load()) }
    preferences.registerOnSharedPreferenceChangeListener(listener)
    trySend(load())
    awaitClose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
  }.conflate()

  fun load() = PrayerSettings(
    place = loadPlace(),
    method = choice<CalculationMethod>(METHOD),
    hanafiAsr = preferences.getBoolean(HANAFI_ASR, false),
    reminders = Prayer.entries.mapNotNull { prayer ->
      choice<ReminderMode>(reminderKey(prayer))?.let { prayer to it }
    }.toMap(),
    minutesBefore = preferences.getInt(MINUTES_BEFORE, 0),
    sound = choice<AdhanSound>(SOUND) ?: AdhanSound.ALAFASI,
    playsWhenSilent = preferences.getBoolean(PLAYS_WHEN_SILENT, false)
  )

  fun save(settings: PrayerSettings) = preferences.edit {
    clear()
    settings.place?.let {
      putString(LATITUDE, it.latitude.toString())
      putString(LONGITUDE, it.longitude.toString())
      putString(PLACE_NAME, it.name)
      putString(COUNTRY, it.country)
    }
    settings.method?.let { putString(METHOD, it.name) }
    putBoolean(HANAFI_ASR, settings.hanafiAsr)
    settings.reminders.forEach { (prayer, mode) -> putString(reminderKey(prayer), mode.name) }
    putInt(MINUTES_BEFORE, settings.minutesBefore)
    putString(SOUND, settings.sound.name)
    putBoolean(PLAYS_WHEN_SILENT, settings.playsWhenSilent)
  }

  private fun loadPlace(): Place? {
    val latitude = preferences.getString(LATITUDE, null)?.toDoubleOrNull() ?: return null
    val longitude = preferences.getString(LONGITUDE, null)?.toDoubleOrNull() ?: return null
    return Place(
      latitude,
      longitude,
      preferences.getString(PLACE_NAME, null).orEmpty(),
      preferences.getString(COUNTRY, null).orEmpty()
    )
  }

  private inline fun <reified T : Enum<T>> choice(key: String): T? =
    preferences.getString(key, null)?.let { name -> enumValues<T>().firstOrNull { it.name == name } }

  private fun reminderKey(prayer: Prayer) = "reminder_${prayer.name}"

  private companion object {
    const val LATITUDE = "latitude"
    const val LONGITUDE = "longitude"
    const val PLACE_NAME = "place_name"
    const val COUNTRY = "country"
    const val METHOD = "method"
    const val HANAFI_ASR = "hanafi_asr"
    const val MINUTES_BEFORE = "minutes_before"
    const val SOUND = "sound"
    const val PLAYS_WHEN_SILENT = "plays_when_silent"
  }
}
