package com.quran.labs.androidquran.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.quran.labs.androidquran.R
import com.quran.labs.androidquran.common.ui.core.QuranIcons
import com.quran.labs.androidquran.common.ui.core.look.DayLook
import com.quran.labs.androidquran.common.ui.core.look.LocalLook
import com.quran.labs.androidquran.common.ui.core.look.Look
import com.quran.labs.androidquran.common.ui.core.look.LookIcons
import com.quran.labs.androidquran.common.ui.core.look.NightLook
import com.quran.labs.androidquran.common.ui.core.look.raised
import com.quran.labs.androidquran.common.ui.core.look.selected

/** The day and night choice and the way to every other setting. */
@Composable
internal fun SettingsScreen(
  qariName: String,
  onNight: (Boolean) -> Unit,
  onPrayers: () -> Unit,
  onTranslations: () -> Unit,
  onAllSettings: () -> Unit,
  onQari: () -> Unit,
  onDownloads: () -> Unit,
  onHelp: () -> Unit,
  onAbout: () -> Unit,
  contentPadding: PaddingValues,
  modifier: Modifier = Modifier
) {
  Column(
    verticalArrangement = Arrangement.spacedBy(14.dp),
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(contentPadding)
      .padding(horizontal = 20.dp, vertical = 12.dp)
  ) {
    val isNight = LocalLook.current.isNight
    ScreenTitle(stringResource(R.string.tab_settings))

    GroupTitle(R.string.settings_look)
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
      LookChoice(DayLook, stringResource(R.string.home_day), !isNight) { onNight(false) }
      LookChoice(NightLook, stringResource(R.string.home_night), isNight) { onNight(true) }
    }

    GroupTitle(R.string.prayer_group)
    Group {
      SettingRow(LookIcons.Mosque, stringResource(R.string.prayer_settings), onClick = onPrayers)
    }

    GroupTitle(R.string.settings_reading)
    Group {
      SettingRow(QuranIcons.Translate, stringResource(R.string.settings_translations), onClick = onTranslations)
      Line()
      SettingRow(LookIcons.Tune, stringResource(R.string.settings_all), onClick = onAllSettings)
    }

    GroupTitle(R.string.settings_sound)
    Group {
      SettingRow(LookIcons.Listen, stringResource(R.string.settings_reciter), qariName, onQari)
      Line()
      SettingRow(LookIcons.Download, stringResource(R.string.listen_downloads), onClick = onDownloads)
    }

    GroupTitle(R.string.settings_app)
    Group {
      SettingRow(LookIcons.Help, stringResource(R.string.menu_help), onClick = onHelp)
      Line()
      SettingRow(LookIcons.Book, stringResource(R.string.menu_about), onClick = onAbout)
    }
  }
}

@Composable
internal fun GroupTitle(title: Int) {
  Text(
    stringResource(title),
    color = LocalLook.current.muted,
    style = MaterialTheme.typography.bodyMedium,
    fontWeight = FontWeight.Bold,
    modifier = Modifier.padding(top = 8.dp).semantics { heading() }
  )
}

/** A small picture of the [shown] look with its name. */
@Composable
private fun RowScope.LookChoice(shown: Look, name: String, isSelected: Boolean, onClick: () -> Unit) {
  val look = LocalLook.current
  val shape = RoundedCornerShape(24.dp)
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
    modifier = Modifier
      .weight(1f)
      .then(if (isSelected) Modifier.selected(shape) else Modifier.raised(shape))
      .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick)
      .padding(10.dp)
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Bottom),
      modifier = Modifier
        .fillMaxWidth()
        .height(108.dp)
        .clip(RoundedCornerShape(18.dp))
        .background(shown.page)
        .padding(12.dp)
    ) {
      Box(Modifier.size(72.dp, 7.dp).clip(CircleShape).background(shown.ink))
      Box(Modifier.size(100.dp, 7.dp).clip(CircleShape).background(shown.muted))
      Box(Modifier.fillMaxWidth().height(20.dp).clip(CircleShape).background(shown.accent))
    }
    Text(
      name,
      color = if (isSelected) look.accentText else look.ink,
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = FontWeight.Bold
    )
  }
}

@Composable
internal fun Group(content: @Composable () -> Unit) {
  Column(Modifier.fillMaxWidth().raised(RoundedCornerShape(24.dp))) { content() }
}

@Composable
internal fun Line() {
  HorizontalDivider(color = LocalLook.current.line, modifier = Modifier.padding(horizontal = 16.dp))
}

@Composable
internal fun SettingRow(icon: ImageVector, title: String, value: String = "", onClick: () -> Unit) {
  val look = LocalLook.current
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(role = Role.Button, onClick = onClick)
      .padding(horizontal = 16.dp)
      .height(60.dp)
  ) {
    Icon(icon, contentDescription = null, tint = look.accentText, modifier = Modifier.size(22.dp))
    Text(
      title,
      color = look.ink,
      style = MaterialTheme.typography.bodyLarge,
      fontWeight = FontWeight.Medium,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f)
    )
    if (value.isEmpty()) {
      Icon(LookIcons.Chevron, contentDescription = null, tint = look.muted, modifier = Modifier.size(18.dp))
    } else {
      Text(
        value,
        color = look.muted,
        style = MaterialTheme.typography.bodySmall,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.width(130.dp),
        textAlign = TextAlign.End
      )
    }
  }
}
