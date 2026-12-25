package com.quran.labs.androidquran.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.labs.androidquran.R
import com.quran.labs.androidquran.common.ui.core.QuranIcons
import com.quran.labs.androidquran.common.ui.core.look.BallButton
import com.quran.labs.androidquran.common.ui.core.look.Dial
import com.quran.labs.androidquran.common.ui.core.look.LocalLook
import com.quran.labs.androidquran.common.ui.core.look.LookIcons
import com.quran.labs.androidquran.common.ui.core.look.RoundButton
import com.quran.labs.androidquran.common.ui.core.look.raised
import com.quran.labs.androidquran.util.QuranUtils

private enum class Picker { SURA, RECITER }

/** Choose a sura and a reciter, and listen without leaving the screen. */
@Composable
internal fun ListenScreen(
  sura: Int,
  arabicName: String,
  title: String,
  detail: String,
  ayahCount: Int,
  state: ListenState,
  suras: List<Choice>,
  qaris: List<Choice>,
  currentQariId: Int?,
  onSura: (Int) -> Unit,
  onPlay: () -> Unit,
  onQari: (Int) -> Unit,
  onDownloads: () -> Unit,
  contentPadding: PaddingValues,
  modifier: Modifier = Modifier
) {
  val look = LocalLook.current
  var picker by rememberSaveable { mutableStateOf<Picker?>(null) }
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(contentPadding)
      .padding(horizontal = 20.dp, vertical = 12.dp)
  ) {
    ScreenTitle(stringResource(R.string.tab_listen)) {
      RoundButton(LookIcons.Download, stringResource(R.string.listen_downloads), onDownloads)
    }
    Dial(state.ayah / ayahCount.toFloat(), Modifier.padding(top = 20.dp).size(230.dp)) {
      SuraCover(arabicName, sura - 1, 38.sp, Modifier.size(200.dp).clip(CircleShape))
    }
    Text(
      title, color = look.ink, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
      maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 20.dp)
    )
    Text(
      if (state.ayah > 0) {
        stringResource(
          R.string.listen_ayah,
          QuranUtils.getLocalizedNumber(state.ayah),
          QuranUtils.getLocalizedNumber(ayahCount)
        )
      } else {
        detail
      },
      color = look.muted,
      style = MaterialTheme.typography.bodyMedium
    )
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(24.dp),
      modifier = Modifier.padding(top = 18.dp, bottom = 26.dp)
    ) {
      RoundButton(
        LookIcons.Previous, stringResource(R.string.listen_previous),
        onClick = { onSura(if (sura == 1) 114 else sura - 1) }, size = 50.dp
      )
      if (state.isBusy) {
        BallButton(QuranIcons.Pause, stringResource(R.string.listen_pause), onPlay, size = 68.dp)
      } else {
        BallButton(QuranIcons.PlayArrow, stringResource(R.string.listen_play), onPlay, size = 68.dp)
      }
      RoundButton(
        LookIcons.Next, stringResource(R.string.listen_next),
        onClick = { onSura(if (sura == 114) 1 else sura + 1) }, size = 50.dp
      )
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      PickerRow(LookIcons.Book, stringResource(R.string.home_sura), title) { picker = Picker.SURA }
      PickerRow(
        QuranIcons.Person, stringResource(R.string.settings_reciter),
        qaris.firstOrNull { it.id == currentQariId }?.name.orEmpty()
      ) { picker = Picker.RECITER }
    }
  }

  when (picker) {
    Picker.SURA -> ChoiceSheet(
      stringResource(R.string.index_suras), suras, sura, showNumbers = true,
      onChoose = onSura, onClosed = { picker = null }
    )
    Picker.RECITER -> ChoiceSheet(
      stringResource(R.string.listen_reciters), qaris, currentQariId, showNumbers = false,
      onChoose = onQari, onClosed = { picker = null }
    )
    null -> Unit
  }
}

/** Shows the current choice and opens the list to change it. */
@Composable
private fun PickerRow(icon: ImageVector, label: String, value: String, onClick: () -> Unit) {
  val look = LocalLook.current
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
    modifier = Modifier
      .fillMaxWidth()
      .raised(RoundedCornerShape(22.dp), 4.dp)
      .clickable(role = Role.DropdownList, onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 10.dp)
  ) {
    Icon(icon, contentDescription = null, tint = look.accentText, modifier = Modifier.size(22.dp))
    Column(Modifier.weight(1f)) {
      Text(label, color = look.muted, style = MaterialTheme.typography.bodySmall)
      Text(
        value,
        color = look.ink,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
    Icon(QuranIcons.ExpandMore, contentDescription = null, tint = look.muted, modifier = Modifier.size(22.dp))
  }
}

@Composable
internal fun ScreenTitle(title: String, action: @Composable () -> Unit = {}) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Text(
      title,
      color = LocalLook.current.ink,
      fontSize = 26.sp,
      lineHeight = 44.sp,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.weight(1f).semantics { heading() }
    )
    action()
  }
}
