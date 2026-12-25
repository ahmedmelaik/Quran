package com.quran.labs.androidquran.prayer

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.batoulapps.adhan.CalculationMethod
import com.quran.labs.androidquran.R
import com.quran.labs.androidquran.common.ui.core.QuranIcons
import com.quran.labs.androidquran.common.ui.core.look.Dial
import com.quran.labs.androidquran.common.ui.core.look.LocalLook
import com.quran.labs.androidquran.common.ui.core.look.LookIcons
import com.quran.labs.androidquran.common.ui.core.look.RoundButton
import com.quran.labs.androidquran.common.ui.core.look.pageBackground
import com.quran.labs.androidquran.common.ui.core.look.raised
import com.quran.labs.androidquran.ui.home.Choice
import com.quran.labs.androidquran.ui.home.ChoiceSheet
import com.quran.labs.androidquran.ui.home.Group
import com.quran.labs.androidquran.ui.home.GroupTitle
import com.quran.labs.androidquran.ui.home.Line
import com.quran.labs.androidquran.ui.home.SettingRow
import com.quran.labs.androidquran.util.QuranUtils
import java.util.Date
import java.util.TimeZone

/** The search for the current place. */
internal sealed interface PlaceSearch {
  data object Idle : PlaceSearch
  data object Running : PlaceSearch
  data class Done(val result: PlaceResult) : PlaceSearch
}

/** The lists that can be open. */
private enum class PrayerPicker(val prayer: Prayer? = null) {
  FAJR(Prayer.FAJR), DHUHR(Prayer.DHUHR), ASR(Prayer.ASR), MAGHRIB(Prayer.MAGHRIB), ISHA(Prayer.ISHA),
  SOUND, MINUTES_BEFORE, METHOD, ASR_TIME
}

private val minutesBeforeChoices = listOf(0, 10, 15, 20, 30)

@Composable
internal fun PrayerScreen(
  settings: PrayerSettings,
  now: Long,
  search: PlaceSearch,
  isAdhanPlaying: Boolean,
  isSamplePlaying: Boolean,
  canNotify: Boolean,
  onBack: () -> Unit,
  onFindPlace: () -> Unit,
  onLocationSettings: () -> Unit,
  onAppSettings: () -> Unit,
  onStopAdhan: () -> Unit,
  onSample: () -> Unit,
  onChange: (PrayerSettings) -> Unit
) {
  val look = LocalLook.current
  var picker by rememberSaveable { mutableStateOf<PrayerPicker?>(null) }
  // scrolls below the status bar rather than under it
  Box(Modifier.fillMaxSize().pageBackground(look).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(
      verticalArrangement = Arrangement.spacedBy(14.dp),
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
      Title(settings.place, onBack, onFindPlace)
      if (isAdhanPlaying) StrongButton(QuranIcons.Stop, stringResource(R.string.prayer_stop_adhan), onStopAdhan)
      val place = settings.place
      if (place == null) {
        PlaceNeeded(search, onFindPlace, onLocationSettings, onAppSettings)
      } else {
        PlaceAndDate(place, now, search)
        val timetable = remember(settings, TimeZone.getDefault()) { PrayerTimetable(settings, place) }
        val around = remember(timetable, now) { timetable.around(now) }
        if (around == null) {
          Notice(stringResource(R.string.prayer_no_times))
        } else {
          NextDial(around.first, around.second, now)
        }
        if (!canNotify) {
          Notice(stringResource(R.string.prayer_notifications_off), stringResource(R.string.prayer_open_settings), onAppSettings)
        }
        val times = remember(timetable, now) { timetable.day(now) }
        Group {
          times.forEachIndexed { index, time ->
            if (index > 0) Line()
            PrayerRow(time, settings.reminderFor(time.prayer), isNext = time == around?.second) {
              picker = PrayerPicker.entries.firstOrNull { it.prayer == time.prayer }
            }
          }
        }
      }
      ReminderSettings(settings, isSamplePlaying, onSample, onChange) { picker = it }
      CalculationSettings(settings) { picker = it }
    }
  }
  picker?.let { Picker(it, settings, onChange) { picker = null } }
}

@Composable
private fun Title(place: Place?, onBack: () -> Unit, onFindPlace: () -> Unit) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
    RoundButton(QuranIcons.ArrowBack, stringResource(R.string.prayer_back), onBack)
    Text(
      stringResource(R.string.prayer_title),
      color = LocalLook.current.ink,
      fontSize = 24.sp,
      lineHeight = 40.sp,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.weight(1f).semantics { heading() }
    )
    if (place != null) RoundButton(LookIcons.Pin, stringResource(R.string.prayer_update_place), onFindPlace)
  }
}

@Composable
private fun PlaceNeeded(
  search: PlaceSearch,
  onFindPlace: () -> Unit,
  onLocationSettings: () -> Unit,
  onAppSettings: () -> Unit
) {
  val result = (search as? PlaceSearch.Done)?.result
  val message = when {
    search == PlaceSearch.Running -> R.string.prayer_finding
    result == PlaceResult.NOT_ALLOWED -> R.string.prayer_not_allowed
    result == PlaceResult.LOCATION_OFF -> R.string.prayer_location_off
    result == PlaceResult.NOT_FOUND -> R.string.prayer_not_found
    else -> R.string.prayer_why_place
  }
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(16.dp),
    modifier = Modifier.fillMaxWidth().raised(RoundedCornerShape(26.dp)).padding(20.dp)
  ) {
    val look = LocalLook.current
    Icon(LookIcons.Mosque, contentDescription = null, tint = look.accentText, modifier = Modifier.size(48.dp))
    Text(
      stringResource(message), color = look.ink, style = MaterialTheme.typography.bodyLarge,
      textAlign = TextAlign.Center
    )
    when {
      search == PlaceSearch.Running -> Unit
      result == PlaceResult.NOT_ALLOWED ->
        StrongButton(LookIcons.Tune, stringResource(R.string.prayer_open_settings), onAppSettings)
      result == PlaceResult.LOCATION_OFF ->
        StrongButton(LookIcons.Tune, stringResource(R.string.prayer_open_settings), onLocationSettings)
      else -> StrongButton(LookIcons.Pin, stringResource(R.string.prayer_find_place), onFindPlace)
    }
  }
}

@Composable
private fun PlaceAndDate(place: Place, now: Long, search: PlaceSearch) {
  val look = LocalLook.current
  val date = remember(now) { hijriDate(now) }
  Column {
    Text(
      when {
        search == PlaceSearch.Running && place.name.isEmpty() -> stringResource(R.string.prayer_finding)
        place.name.isEmpty() -> stringResource(R.string.prayer_here)
        else -> place.name
      },
      color = look.accentText,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold
    )
    Text(date, color = look.muted, style = MaterialTheme.typography.bodyMedium)
  }
}

private fun hijriDate(now: Long): String {
  val calendar = hijriCalendar(Date(now), TimeZone.getDefault())
  val format = android.icu.text.DateFormat.getDateInstance(
    calendar, android.icu.text.DateFormat.FULL, QuranUtils.getCurrentLocale()
  )
  return format.format(calendar.time)
}

@Composable
private fun NextDial(previous: PrayerTime, next: PrayerTime, now: Long) {
  val look = LocalLook.current
  val fraction = (now - previous.at).toFloat() / (next.at - previous.at)
  Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
    Dial(fraction, Modifier.size(210.dp)) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          stringResource(next.prayer.title), color = look.accentText,
          style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold
        )
        Text(
          LocalContext.current.clockTime(next.at), color = look.ink, fontSize = 32.sp, lineHeight = 46.sp,
          fontWeight = FontWeight.Bold
        )
        Text(remainingText(next.at - now), color = look.muted, style = MaterialTheme.typography.bodyMedium)
      }
    }
  }
}

/** A prayer and its time. A tap changes its reminder, which sunrise does not have. */
@Composable
private fun PrayerRow(time: PrayerTime, mode: ReminderMode, isNext: Boolean, onClick: () -> Unit) {
  val look = LocalLook.current
  val hasReminder = time.prayer != Prayer.SUNRISE
  val name = stringResource(time.prayer.title)
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
    modifier = Modifier
      .fillMaxWidth()
      .then(
        if (hasReminder) {
          Modifier.clickable(
            role = Role.Button, onClickLabel = stringResource(R.string.prayer_reminder_for, name), onClick = onClick
          )
        } else {
          Modifier
        }
      )
      .padding(horizontal = 16.dp)
      .height(64.dp)
  ) {
    Icon(
      if (hasReminder) mode.icon else LookIcons.Sun,
      contentDescription = null,
      tint = if (mode == ReminderMode.OFF) look.muted else look.accentText,
      modifier = Modifier.size(22.dp)
    )
    Column(Modifier.weight(1f)) {
      Text(
        name,
        color = if (isNext) look.accentText else look.ink,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Bold
      )
      if (hasReminder) {
        Text(stringResource(mode.title), color = look.muted, style = MaterialTheme.typography.bodySmall)
      }
    }
    Text(
      LocalContext.current.clockTime(time.at),
      color = if (isNext) look.accentText else look.ink,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold
    )
  }
}

@Composable
private fun ReminderSettings(
  settings: PrayerSettings,
  isSamplePlaying: Boolean,
  onSample: () -> Unit,
  onChange: (PrayerSettings) -> Unit,
  onPick: (PrayerPicker) -> Unit
) {
  val look = LocalLook.current
  GroupTitle(R.string.prayer_reminders)
  Group {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(Modifier.weight(1f)) {
        SettingRow(LookIcons.Speaker, stringResource(R.string.prayer_sound), stringResource(settings.sound.title)) {
          onPick(PrayerPicker.SOUND)
        }
      }
      RoundButton(
        if (isSamplePlaying) QuranIcons.Stop else QuranIcons.PlayArrow,
        stringResource(if (isSamplePlaying) R.string.prayer_stop_adhan else R.string.prayer_listen),
        onSample,
        Modifier.padding(end = 12.dp),
        size = 40.dp
      )
    }
    Line()
    SettingRow(LookIcons.Clock, stringResource(R.string.prayer_before), minutesText(settings.minutesBefore)) {
      onPick(PrayerPicker.MINUTES_BEFORE)
    }
    Line()
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      modifier = Modifier
        .fillMaxWidth()
        .toggleable(settings.playsWhenSilent, role = Role.Switch) { onChange(settings.copy(playsWhenSilent = it)) }
        .padding(horizontal = 16.dp)
        .height(60.dp)
    ) {
      Icon(LookIcons.BellOff, contentDescription = null, tint = look.accentText, modifier = Modifier.size(22.dp))
      Text(
        stringResource(R.string.prayer_when_silent),
        color = look.ink,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f)
      )
      Switch(
        checked = settings.playsWhenSilent,
        onCheckedChange = null,
        colors = SwitchDefaults.colors(
          checkedTrackColor = look.accent,
          checkedThumbColor = look.onAccent,
          uncheckedTrackColor = look.track,
          uncheckedThumbColor = look.muted,
          uncheckedBorderColor = Color.Transparent
        )
      )
    }
  }
}

@Composable
private fun CalculationSettings(settings: PrayerSettings, onPick: (PrayerPicker) -> Unit) {
  GroupTitle(R.string.prayer_calculation)
  Group {
    val method = settings.method ?: methodOf(settings.place?.country.orEmpty())
    SettingRow(LookIcons.Mosque, stringResource(R.string.prayer_method), stringResource(method.title)) {
      onPick(PrayerPicker.METHOD)
    }
    Line()
    SettingRow(LookIcons.Sun, stringResource(R.string.prayer_asr_time), stringResource(asrTitle(settings.hanafiAsr))) {
      onPick(PrayerPicker.ASR_TIME)
    }
  }
}

@Composable
private fun Picker(
  picker: PrayerPicker,
  settings: PrayerSettings,
  onChange: (PrayerSettings) -> Unit,
  onClosed: () -> Unit
) {
  when (picker) {
    PrayerPicker.SOUND -> Sheet(
      R.string.prayer_sound,
      AdhanSound.entries.map { Choice(it.ordinal, stringResource(it.title)) },
      settings.sound.ordinal,
      { onChange(settings.copy(sound = AdhanSound.entries[it])) },
      onClosed
    )
    PrayerPicker.MINUTES_BEFORE -> Sheet(
      R.string.prayer_before,
      minutesBeforeChoices.map { Choice(it, minutesText(it)) },
      settings.minutesBefore,
      { onChange(settings.copy(minutesBefore = it)) },
      onClosed
    )
    PrayerPicker.METHOD -> {
      val automatic = stringResource(methodOf(settings.place?.country.orEmpty()).title)
      val methods = CalculationMethod.entries.filter { it != CalculationMethod.OTHER }
      Sheet(
        R.string.prayer_method,
        listOf(Choice(AUTOMATIC, stringResource(R.string.prayer_method_auto, automatic))) +
          methods.map { Choice(it.ordinal, stringResource(it.title)) },
        settings.method?.ordinal ?: AUTOMATIC,
        { id -> onChange(settings.copy(method = methods.firstOrNull { it.ordinal == id })) },
        onClosed
      )
    }
    PrayerPicker.ASR_TIME -> Sheet(
      R.string.prayer_asr_time,
      listOf(false, true).map { Choice(if (it) 1 else 0, stringResource(asrTitle(it))) },
      if (settings.hanafiAsr) 1 else 0,
      { onChange(settings.copy(hanafiAsr = it == 1)) },
      onClosed
    )
    else -> picker.prayer?.let { prayer ->
      ChoiceSheet(
        stringResource(R.string.prayer_reminder_for, stringResource(prayer.title)),
        ReminderMode.entries.map { Choice(it.ordinal, stringResource(it.title)) },
        settings.reminderFor(prayer).ordinal,
        showNumbers = false,
        onChoose = { onChange(settings.copy(reminders = settings.reminders + (prayer to ReminderMode.entries[it]))) },
        onClosed = onClosed,
        searchable = false
      )
    }
  }
}

@Composable
private fun Sheet(
  @StringRes title: Int,
  choices: List<Choice>,
  chosenId: Int,
  onChoose: (Int) -> Unit,
  onClosed: () -> Unit
) {
  ChoiceSheet(
    stringResource(title), choices, chosenId, showNumbers = false, onChoose = onChoose, onClosed = onClosed,
    searchable = false
  )
}

@Composable
private fun Notice(text: String, action: String? = null, onAction: () -> Unit = {}) {
  val look = LocalLook.current
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier
      .fillMaxWidth()
      .raised(RoundedCornerShape(22.dp))
      .then(if (action != null) Modifier.clickable(role = Role.Button, onClick = onAction) else Modifier)
      .padding(16.dp)
  ) {
    Icon(QuranIcons.Warning, contentDescription = null, tint = look.accentText, modifier = Modifier.size(22.dp))
    Column(Modifier.weight(1f)) {
      Text(text, color = look.ink, style = MaterialTheme.typography.bodyMedium)
      if (action != null) {
        Text(
          action, color = look.accentText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold
        )
      }
    }
  }
}

@Composable
private fun StrongButton(icon: ImageVector, label: String, onClick: () -> Unit) {
  val look = LocalLook.current
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
    modifier = Modifier
      .fillMaxWidth()
      .height(56.dp)
      .clip(CircleShape)
      .background(look.strong)
      .clickable(role = Role.Button, onClick = onClick)
  ) {
    Icon(icon, contentDescription = null, tint = look.onStrong, modifier = Modifier.size(22.dp))
    Text(label, color = look.onStrong, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
  }
}

@Composable
private fun minutesText(minutes: Int): String =
  if (minutes == 0) {
    stringResource(R.string.prayer_before_off)
  } else {
    pluralStringResource(R.plurals.prayer_minutes_before, minutes, QuranUtils.getLocalizedNumber(minutes))
  }

private const val AUTOMATIC = -1

private val ReminderMode.icon: ImageVector
  get() = when (this) {
    ReminderMode.ADHAN -> LookIcons.Speaker
    ReminderMode.NOTIFICATION -> LookIcons.Bell
    ReminderMode.OFF -> LookIcons.BellOff
  }

@StringRes
private fun asrTitle(hanafi: Boolean): Int = if (hanafi) R.string.prayer_asr_hanafi else R.string.prayer_asr_standard

@get:StringRes
private val CalculationMethod.title: Int
  get() = when (this) {
    CalculationMethod.MUSLIM_WORLD_LEAGUE, CalculationMethod.OTHER -> R.string.method_mwl
    CalculationMethod.EGYPTIAN -> R.string.method_egypt
    CalculationMethod.KARACHI -> R.string.method_karachi
    CalculationMethod.UMM_AL_QURA -> R.string.method_makkah
    CalculationMethod.DUBAI -> R.string.method_dubai
    CalculationMethod.MOON_SIGHTING_COMMITTEE -> R.string.method_moonsighting
    CalculationMethod.NORTH_AMERICA -> R.string.method_isna
    CalculationMethod.KUWAIT -> R.string.method_kuwait
    CalculationMethod.QATAR -> R.string.method_qatar
    CalculationMethod.SINGAPORE -> R.string.method_singapore
  }
