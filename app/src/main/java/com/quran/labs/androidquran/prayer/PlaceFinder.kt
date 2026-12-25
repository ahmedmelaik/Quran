package com.quran.labs.androidquran.prayer

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.CancellationSignal
import android.os.SystemClock
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.quran.labs.androidquran.util.QuranUtils
import java.io.IOException
import java.util.TimeZone
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import timber.log.Timber

enum class PlaceResult { FOUND, NOT_ALLOWED, LOCATION_OFF, NOT_FOUND }

/** Finds where the device is and keeps the prayer times and reminders in step with it. */
class PlaceFinder(private val context: Context, private val store: PrayerStore) {
  private val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

  val isAllowed: Boolean
    get() = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
      PackageManager.PERMISSION_GRANTED

  suspend fun update(): PlaceResult {
    if (!isAllowed) return PlaceResult.NOT_ALLOWED
    if (!LocationManagerCompat.isLocationEnabled(manager)) return PlaceResult.LOCATION_OFF
    val location = locate() ?: return PlaceResult.NOT_FOUND
    val known = store.load().place
    if (known == null || known.name.isEmpty() || known.distanceTo(location) > SAME_PLACE_METERS) {
      val place = describe(location)
      // read again, a setting may have changed during the lookup
      store.save(store.load().copy(place = place))
      PrayerAlarms.schedule(context)
    }
    return PlaceResult.FOUND
  }

  private suspend fun locate(): Location? {
    val enabled = manager.getProviders(true)
    val providers = PROVIDERS.filter { it in enabled }
    val last = providers.mapNotNull(::lastLocation).maxByOrNull { it.elapsedRealtimeNanos }
    if (last != null && last.ageMillis() < FRESH_MILLIS) return last
    return providers.firstNotNullOfOrNull { provider ->
      withTimeoutOrNull(LOCATE_TIMEOUT_MILLIS) { currentLocation(provider) }
    } ?: last
  }

  @SuppressLint("MissingPermission") // checked in update
  private fun lastLocation(provider: String): Location? = try {
    manager.getLastKnownLocation(provider)
  } catch (e: SecurityException) {
    // before Android 12 gps needs the precise permission
    null
  }

  @SuppressLint("MissingPermission") // checked in update
  private suspend fun currentLocation(provider: String): Location? = suspendCancellableCoroutine { continuation ->
    val signal = CancellationSignal()
    continuation.invokeOnCancellation { signal.cancel() }
    try {
      LocationManagerCompat.getCurrentLocation(
        manager, provider, signal, ContextCompat.getMainExecutor(context)
      ) { if (continuation.isActive) continuation.resume(it) }
    } catch (e: SecurityException) {
      continuation.resume(null)
    }
  }

  private suspend fun describe(location: Location): Place = withContext(Dispatchers.IO) {
    val address = try {
      @Suppress("DEPRECATION") // the replacement needs Android 13
      Geocoder(context, QuranUtils.getCurrentLocale())
        .getFromLocation(location.latitude, location.longitude, 1)
        ?.firstOrNull()
    } catch (e: IOException) {
      Timber.d(e, "no name for the current place")
      null
    }
    Place(
      latitude = location.latitude,
      longitude = location.longitude,
      name = address?.run { locality ?: subAdminArea ?: adminArea ?: countryName }.orEmpty(),
      country = address?.countryCode ?: countryOf(TimeZone.getDefault())
    )
  }

  private fun Location.ageMillis() = (SystemClock.elapsedRealtimeNanos() - elapsedRealtimeNanos) / 1_000_000

  private fun Place.distanceTo(location: Location): Float {
    val result = FloatArray(1)
    Location.distanceBetween(latitude, longitude, location.latitude, location.longitude, result)
    return result[0]
  }

  private companion object {
    val PROVIDERS = listOf("fused", LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
    const val SAME_PLACE_METERS = 3_000f
    const val FRESH_MILLIS = 15 * 60_000L
    const val LOCATE_TIMEOUT_MILLIS = 15_000L
  }
}

/** The country code of a time zone, empty for zones without one. */
internal fun countryOf(zone: TimeZone): String =
  try {
    android.icu.util.TimeZone.getRegion(zone.id).takeIf { it.length == 2 }.orEmpty()
  } catch (e: IllegalArgumentException) {
    ""
  }
