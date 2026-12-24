package com.quran.labs.androidquran.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.labs.androidquran.R
import com.quran.labs.androidquran.common.audio.model.QariItem
import com.quran.labs.androidquran.common.ui.core.QuranIcons
import com.quran.labs.androidquran.common.ui.core.look.BallButton
import com.quran.labs.androidquran.common.ui.core.look.Dial
import com.quran.labs.androidquran.common.ui.core.look.LocalLook
import com.quran.labs.androidquran.common.ui.core.look.LookIcons
import com.quran.labs.androidquran.common.ui.core.look.RoundButton
import com.quran.labs.androidquran.common.ui.core.look.raised
import com.quran.labs.androidquran.common.ui.core.look.selected

/** Choose a sura and a reciter, then play it in the mushaf. */
@Composable
internal fun ListenScreen(
  sura: Int,
  arabicName: String,
  title: String,
  detail: String,
  qaris: List<QariItem>,
  currentQariId: Int?,
  onSura: (Int) -> Unit,
  onPlay: () -> Unit,
  onQari: (Int) -> Unit,
  onDownloads: () -> Unit,
  contentPadding: PaddingValues,
  modifier: Modifier = Modifier
) {
  val look = LocalLook.current
  val direction = LocalLayoutDirection.current
  LazyColumn(
    verticalArrangement = Arrangement.spacedBy(12.dp),
    contentPadding = PaddingValues(
      start = contentPadding.calculateStartPadding(direction) + 20.dp,
      end = contentPadding.calculateEndPadding(direction) + 20.dp,
      top = contentPadding.calculateTopPadding() + 12.dp,
      bottom = contentPadding.calculateBottomPadding() + 12.dp
    ),
    modifier = modifier.fillMaxSize()
  ) {
    item {
      ScreenTitle(stringResource(R.string.tab_listen)) {
        RoundButton(LookIcons.Download, stringResource(R.string.listen_downloads), onDownloads)
      }
    }
    item {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
      ) {
        Dial(sura / 114f, Modifier.size(230.dp)) {
          SuraCover(arabicName, sura - 1, 38.sp, Modifier.size(200.dp).clip(CircleShape))
        }
        Text(
          title, color = look.ink, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
          maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 20.dp)
        )
        Text(detail, color = look.muted, style = MaterialTheme.typography.bodyMedium)
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(24.dp),
          modifier = Modifier.padding(top = 18.dp)
        ) {
          RoundButton(
            LookIcons.Previous, stringResource(R.string.listen_previous),
            onClick = { onSura(if (sura == 1) 114 else sura - 1) }, size = 50.dp
          )
          BallButton(QuranIcons.PlayArrow, stringResource(R.string.listen_play), onPlay, size = 68.dp)
          RoundButton(
            LookIcons.Next, stringResource(R.string.listen_next),
            onClick = { onSura(if (sura == 114) 1 else sura + 1) }, size = 50.dp
          )
        }
      }
    }
    item {
      Text(
        stringResource(R.string.listen_reciters), color = look.ink,
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
        modifier = Modifier.semantics { heading() }
      )
    }
    itemsIndexed(qaris, key = { _, qari -> qari.id }) { index, qari ->
      QariRow(qari.name, index, qari.id == currentQariId) { onQari(qari.id) }
    }
  }
}

@Composable
private fun QariRow(name: String, colorIndex: Int, isSelected: Boolean, onClick: () -> Unit) {
  val look = LocalLook.current
  val shape = RoundedCornerShape(22.dp)
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier
      .fillMaxWidth()
      .then(if (isSelected) Modifier.selected(shape) else Modifier.raised(shape, 4.dp))
      .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 11.dp)
  ) {
    Box(
      Modifier.size(38.dp).clip(CircleShape).background(look.covers[colorIndex % look.covers.size]),
      contentAlignment = Alignment.Center
    ) {
      Icon(QuranIcons.Person, contentDescription = null, tint = look.onCover, modifier = Modifier.size(20.dp))
    }
    Text(
      name,
      color = if (isSelected) look.accentText else look.ink,
      style = MaterialTheme.typography.bodyLarge,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f)
    )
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
