package com.quran.labs.androidquran.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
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
import com.quran.labs.androidquran.adhkar.TextPart
import com.quran.labs.androidquran.common.ui.core.QuranIcons
import com.quran.labs.androidquran.common.ui.core.look.Dial
import com.quran.labs.androidquran.common.ui.core.look.LocalLook
import com.quran.labs.androidquran.common.ui.core.look.LookIcons
import com.quran.labs.androidquran.common.ui.core.look.RoundButton
import com.quran.labs.androidquran.common.ui.core.look.raised
import com.quran.labs.androidquran.prayer.NextPrayer
import com.quran.labs.androidquran.util.QuranUtils

/** A sura on the carousel and the page it opens. */
@Immutable
internal data class SuraCard(val sura: Int, val arabicName: String, val juz: Int, val page: Int)

/** Where the reader stopped. */
@Immutable
internal data class ReadingPlace(val page: Int, val pageCount: Int, val juz: Int, val sura: Int)

/** The parts of the index the home tiles open. */
internal enum class IndexPart { SURAS, JUZS, BOOKMARKS, NOTES }

/**
 * @param place null until something was read
 * @param prayer null until the prayer times are known
 * @param cards the most recent sura first
 */
@Composable
internal fun HomeScreen(
  place: ReadingPlace?,
  cards: List<SuraCard>,
  prayer: NextPrayer?,
  onPrayers: () -> Unit,
  onSearch: () -> Unit,
  onToggleTheme: () -> Unit,
  onOpenPage: (Int) -> Unit,
  onContinue: () -> Unit,
  onOpenIndex: (IndexPart) -> Unit,
  onOpenTexts: (TextPart) -> Unit,
  contentPadding: PaddingValues,
  modifier: Modifier = Modifier
) {
  Column(
    verticalArrangement = Arrangement.spacedBy(24.dp),
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(contentPadding)
      .padding(vertical = 12.dp)
  ) {
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
      TopRow(onSearch, onToggleTheme)
      Greeting()
      PrayerCard(prayer, onPrayers)
    }
    if (cards.isNotEmpty()) Carousel(cards, onOpenPage)
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
      ContinueButton(hasPlace = place != null, onContinue)
      if (place != null) Dials(place)
      Tiles(onOpenIndex)
      TextTiles(onOpenTexts)
    }
  }
}

@Composable
private fun TopRow(onSearch: () -> Unit, onToggleTheme: () -> Unit) {
  val look = LocalLook.current
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
    Text(
      stringResource(R.string.home_title),
      color = look.ink,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.weight(1f)
    )
    RoundButton(QuranIcons.Search, stringResource(R.string.menu_search), onSearch)
    RoundButton(
      if (look.isNight) LookIcons.Sun else LookIcons.Moon,
      stringResource(if (look.isNight) R.string.home_use_day else R.string.home_use_night),
      onToggleTheme
    )
  }
}

@Composable
private fun Greeting() {
  val look = LocalLook.current
  Column {
    Text(
      stringResource(R.string.home_greeting),
      color = look.accentText,
      style = MaterialTheme.typography.bodyLarge,
      fontWeight = FontWeight.Medium
    )
    Text(
      stringResource(R.string.home_question),
      color = look.ink,
      fontSize = 32.sp,
      lineHeight = 48.sp,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.semantics { heading() }
    )
  }
}

/** The next prayer, or the way to set the prayer times up. */
@Composable
private fun PrayerCard(prayer: NextPrayer?, onClick: () -> Unit) {
  val look = LocalLook.current
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
    modifier = Modifier
      .fillMaxWidth()
      .raised(RoundedCornerShape(24.dp))
      .clickable(role = Role.Button, onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 12.dp)
  ) {
    Icon(LookIcons.Mosque, contentDescription = null, tint = look.accentText, modifier = Modifier.size(26.dp))
    Column(Modifier.weight(1f)) {
      Text(
        if (prayer == null) stringResource(R.string.prayer_title) else stringResource(prayer.name),
        color = look.ink,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
      )
      Text(
        prayer?.remaining ?: stringResource(R.string.prayer_set_up),
        color = look.muted,
        style = MaterialTheme.typography.bodySmall
      )
    }
    if (prayer == null) {
      Icon(LookIcons.Chevron, contentDescription = null, tint = look.muted, modifier = Modifier.size(18.dp))
    } else {
      Text(
        prayer.time,
        color = look.accentText,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold
      )
    }
  }
}

/** The first card stands in the middle with the next two cut off by the edges of the screen. */
@Composable
private fun Carousel(cards: List<SuraCard>, onOpenPage: (Int) -> Unit) {
  BoxWithConstraints(Modifier.fillMaxWidth().clipToBounds(), contentAlignment = Alignment.Center) {
    val width = (maxWidth * 0.48f).coerceAtMost(230.dp)
    val sideWidth = width * 0.86f
    val shift = width / 2 + 16.dp + sideWidth / 2
    cards.getOrNull(1)?.let { Card(it, 1, false, onOpenPage, Modifier.offset(x = -shift).size(sideWidth, sideWidth * 1.36f)) }
    cards.getOrNull(2)?.let { Card(it, 2, false, onOpenPage, Modifier.offset(x = shift).size(sideWidth, sideWidth * 1.36f)) }
    Card(cards.first(), 0, true, onOpenPage, Modifier.size(width, width * 1.4f))
  }
}

@Composable
private fun Card(
  card: SuraCard,
  colorIndex: Int,
  isMain: Boolean,
  onOpenPage: (Int) -> Unit,
  modifier: Modifier = Modifier
) {
  val look = LocalLook.current
  Box(
    modifier
      .alpha(if (isMain) 1f else 0.85f)
      .clip(RoundedCornerShape(26.dp))
      .clickable(role = Role.Button) { onOpenPage(card.page) }
  ) {
    SuraCover(card.arabicName, colorIndex, if (isMain) 34.sp else 28.sp, Modifier.fillMaxSize())
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp)
    ) {
      if (isMain) {
        Text(
          stringResource(R.string.juz2_description, QuranUtils.getLocalizedNumber(card.juz)),
          color = look.onCover,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold
        )
      }
      Text(
        stringResource(R.string.home_page_number, QuranUtils.getLocalizedNumber(card.page)),
        color = look.onCover,
        style = MaterialTheme.typography.labelMedium
      )
    }
  }
}

@Composable
private fun ContinueButton(hasPlace: Boolean, onClick: () -> Unit) {
  val look = LocalLook.current
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier
      .fillMaxWidth()
      .height(62.dp)
      .clip(CircleShape)
      .background(look.strong)
      .clickable(role = Role.Button, onClick = onClick)
      .padding(6.dp)
  ) {
    Box(
      Modifier.size(50.dp).clip(CircleShape).background(look.strongKnob),
      contentAlignment = Alignment.Center
    ) {
      Icon(LookIcons.Book, contentDescription = null, tint = look.onStrongKnob, modifier = Modifier.size(22.dp))
    }
    Text(
      stringResource(if (hasPlace) R.string.home_continue else R.string.home_start),
      color = look.onStrong,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.weight(1f).padding(horizontal = 15.dp)
    )
    Icon(
      LookIcons.Chevron, contentDescription = null, tint = look.onStrong,
      modifier = Modifier.padding(end = 16.dp).size(20.dp)
    )
  }
}

@Composable
private fun Dials(place: ReadingPlace) {
  Row(
    Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(16.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    NumberDial(place.juz, place.juz / 30f, stringResource(R.string.home_juz), false, Modifier.weight(1f))
    NumberDial(
      place.page, place.page / place.pageCount.toFloat(),
      stringResource(R.string.home_page_of, QuranUtils.getLocalizedNumber(place.pageCount)),
      true, Modifier.weight(1.3f)
    )
    NumberDial(place.sura, place.sura / 114f, stringResource(R.string.home_sura), false, Modifier.weight(1f))
  }
}

@Composable
private fun NumberDial(number: Int, fraction: Float, label: String, isMain: Boolean, modifier: Modifier) {
  val look = LocalLook.current
  Dial(fraction, modifier.aspectRatio(1f)) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        QuranUtils.getLocalizedNumber(number),
        color = look.ink,
        fontSize = if (isMain) 30.sp else 24.sp,
        lineHeight = if (isMain) 38.sp else 32.sp,
        fontWeight = FontWeight.Bold
      )
      Text(label, color = look.muted, style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
  }
}

@Composable
private fun Tiles(onOpen: (IndexPart) -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    Text(
      stringResource(R.string.home_sections),
      color = LocalLook.current.ink,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.semantics { heading() }
    )
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
      TileButton(
        0, LookIcons.Index, stringResource(R.string.index_suras),
        stringResource(R.string.home_all_suras, QuranUtils.getLocalizedNumber(114))
      ) { onOpen(IndexPart.SURAS) }
      TileButton(
        1, LookIcons.Book, stringResource(R.string.index_juzs),
        stringResource(R.string.home_all_juzs, QuranUtils.getLocalizedNumber(30))
      ) { onOpen(IndexPart.JUZS) }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
      TileButton(
        2, LookIcons.Bookmark, stringResource(R.string.menu_bookmarks), stringResource(R.string.home_saved)
      ) { onOpen(IndexPart.BOOKMARKS) }
      TileButton(
        3, LookIcons.Note, stringResource(R.string.index_notes), stringResource(R.string.home_on_ayahs)
      ) { onOpen(IndexPart.NOTES) }
    }
  }
}

@Composable
private fun TextTiles(onOpen: (TextPart) -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    Text(
      stringResource(R.string.adhkar_section),
      color = LocalLook.current.ink,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.semantics { heading() }
    )
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
      TileButton(2, LookIcons.Sun, stringResource(R.string.adhkar_morning), "") { onOpen(TextPart.MORNING) }
      TileButton(3, LookIcons.Moon, stringResource(R.string.adhkar_evening), "") { onOpen(TextPart.EVENING) }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
      TileButton(
        0, LookIcons.Beads, stringResource(R.string.adhkar_title), stringResource(R.string.adhkar_hisn)
      ) { onOpen(TextPart.ADHKAR) }
      TileButton(1, LookIcons.Quote, stringResource(R.string.adhkar_hadiths), "") { onOpen(TextPart.HADITHS) }
    }
    Row {
      TileButton(
        3, LookIcons.Book, stringResource(R.string.adhkar_nawawi),
        stringResource(R.string.adhkar_nawawi_count, QuranUtils.getLocalizedNumber(42))
      ) { onOpen(TextPart.NAWAWI) }
    }
  }
}

@Composable
private fun RowScope.TileButton(
  tileIndex: Int,
  icon: ImageVector,
  title: String,
  detail: String,
  onClick: () -> Unit
) {
  val tile = LocalLook.current.tiles[tileIndex]
  Column(
    Modifier
      .weight(1f)
      .clip(RoundedCornerShape(24.dp))
      .background(tile.fill)
      .clickable(role = Role.Button, onClick = onClick)
      .padding(16.dp)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(icon, contentDescription = null, tint = tile.text, modifier = Modifier.size(22.dp))
      Spacer(Modifier.weight(1f))
      Text(detail, color = tile.text, style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
    Spacer(Modifier.height(18.dp))
    Text(
      title, color = tile.text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
      maxLines = 1, overflow = TextOverflow.Ellipsis
    )
  }
}
