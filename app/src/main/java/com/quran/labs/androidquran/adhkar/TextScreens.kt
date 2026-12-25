package com.quran.labs.androidquran.adhkar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.labs.androidquran.R
import com.quran.labs.androidquran.common.ui.core.look.LocalLook
import com.quran.labs.androidquran.common.ui.core.look.raised
import com.quran.labs.androidquran.ui.home.SearchField
import com.quran.labs.androidquran.ui.home.folded
import com.quran.labs.androidquran.util.QuranUtils

/** The chapters of Hisn al-Muslim. */
@Composable
internal fun AdhkarScreen(texts: Texts, onOpen: (TextPlace) -> Unit, onBack: () -> Unit) {
  var query by rememberSaveable { mutableStateOf("") }
  val chapters = loaded(Unit) { texts.adhkar() }
  val shown = remember(chapters, query) { chapters.orEmpty().search(query) { it.title } }
  TextPage(stringResource(R.string.adhkar_title), onBack) {
    SearchField(query) { query = it }
    TextList(R.string.adhkar_source_hisn, isEmpty = chapters != null && shown.isEmpty()) {
      items(shown, key = { it.id }) { chapter ->
        TextRow(
          chapter.title,
          pluralStringResource(R.plurals.adhkar_items, chapter.items.size, QuranUtils.getLocalizedNumber(chapter.items.size)),
          onClick = { onOpen(TextPlace(TextPlace.Kind.COUNTER, chapter.id)) }
        )
      }
    }
  }
}

@Composable
internal fun NawawiScreen(texts: Texts, onOpen: (TextPlace) -> Unit, onBack: () -> Unit) {
  val hadiths = loaded(Unit) { texts.nawawi() }.orEmpty()
  TextPage(stringResource(R.string.adhkar_nawawi), onBack) {
    TextList(R.string.adhkar_source_encyclopedia) {
      itemsIndexed(hadiths, key = { _, hadith -> hadith.id }) { index, hadith ->
        TextRow(
          hadith.title, "", number = QuranUtils.getLocalizedNumber(hadith.id),
          onClick = { onOpen(TextPlace(TextPlace.Kind.NAWAWI_HADITH, index)) }
        )
      }
    }
  }
}

@Composable
internal fun NawawiHadithScreen(texts: Texts, index: Int, onBack: () -> Unit) {
  val hadiths = loaded(Unit) { texts.nawawi() }
  HadithPages(hadiths, index, R.string.adhkar_source_encyclopedia, onBack) { hadith ->
    stringResource(R.string.adhkar_hadith_number, QuranUtils.getLocalizedNumber(hadith.id))
  }
}

@Composable
internal fun CategoriesScreen(texts: Texts, onOpen: (TextPlace) -> Unit, onBack: () -> Unit) {
  val categories = loaded(Unit) { texts.categories() }.orEmpty()
  TextPage(stringResource(R.string.adhkar_hadiths), onBack) {
    TextList(R.string.adhkar_source_encyclopedia) {
      items(categories, key = { it.id }) { category ->
        TextRow(
          category.title,
          pluralStringResource(R.plurals.adhkar_hadith_count, category.count, QuranUtils.getLocalizedNumber(category.count)),
          onClick = { onOpen(TextPlace(TextPlace.Kind.HADITHS, category.id)) }
        )
      }
    }
  }
}

@Composable
internal fun HadithsScreen(texts: Texts, category: Int, onOpen: (TextPlace) -> Unit, onBack: () -> Unit) {
  var query by rememberSaveable { mutableStateOf("") }
  val title = loaded(category) { texts.categories().first { it.id == category }.title }.orEmpty()
  val hadiths = loaded(category) { texts.hadiths(category) }
  val shown = remember(hadiths, query) { hadiths.orEmpty().withIndex().toList().search(query) { it.value.title } }
  TextPage(title, onBack) {
    SearchField(query) { query = it }
    TextList(R.string.adhkar_source_encyclopedia, isEmpty = hadiths != null && shown.isEmpty()) {
      items(shown, key = { it.value.id }) { (index, hadith) ->
        TextRow(hadith.title, hadith.grade, onClick = { onOpen(TextPlace(TextPlace.Kind.HADITH, index, category)) })
      }
    }
  }
}

@Composable
internal fun HadithScreen(texts: Texts, category: Int, index: Int, onBack: () -> Unit) {
  val hadiths = loaded(category) { texts.hadiths(category) }
  HadithPages(hadiths, index, R.string.adhkar_source_encyclopedia, onBack) { stringResource(R.string.adhkar_hadith) }
}

/** The hadiths side by side, starting with the one at [index]. */
@Composable
private fun HadithPages(
  hadiths: List<Hadith>?,
  index: Int,
  site: Int,
  onBack: () -> Unit,
  title: @Composable (Hadith) -> String
) {
  if (hadiths == null) return TextPage("", onBack) {}
  val pager = rememberPagerState(initialPage = index) { hadiths.size }
  TextPage(
    title(hadiths[pager.currentPage]),
    onBack,
    detail = stringResource(
      R.string.adhkar_position,
      QuranUtils.getLocalizedNumber(pager.currentPage + 1), QuranUtils.getLocalizedNumber(hadiths.size)
    )
  ) {
    HorizontalPager(pager, Modifier.weight(1f)) { HadithText(hadiths[it]) }
    SourceLine(site)
  }
}

@Composable
private fun HadithText(hadith: Hadith) {
  val look = LocalLook.current
  SelectionContainer {
    Column(
      verticalArrangement = Arrangement.spacedBy(14.dp),
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
      Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth().raised(RoundedCornerShape(26.dp)).padding(20.dp)
      ) {
        Text(hadith.text, color = look.ink, style = readingStyle, modifier = Modifier.fillMaxWidth())
        val origin = listOf(hadith.grade, hadith.attribution).filter { it.isNotEmpty() }.joinToString("\n")
        if (origin.isNotEmpty()) {
          Text(origin, color = look.accentText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        }
      }
      if (hadith.explanation.isNotEmpty()) {
        Text(
          stringResource(R.string.adhkar_explanation),
          color = look.ink, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
        )
        Text(
          hadith.explanation,
          color = look.ink,
          style = readingStyle.copy(fontSize = 18.sp, lineHeight = 34.sp),
          modifier = Modifier.fillMaxWidth()
        )
      }
    }
  }
}

@Composable
private fun ColumnScope.TextList(site: Int, isEmpty: Boolean = false, content: LazyListScope.() -> Unit) {
  LazyColumn(
    verticalArrangement = Arrangement.spacedBy(10.dp),
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    modifier = Modifier.weight(1f).imePadding()
  ) {
    if (isEmpty) {
      item {
        Text(
          stringResource(R.string.listen_no_match),
          color = LocalLook.current.muted,
          style = MaterialTheme.typography.bodyLarge,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp)
        )
      }
    }
    content()
    item { SourceLine(site) }
  }
}

/** The entries that contain every word of [query], with or without vowel marks. */
internal fun <T> List<T>.search(query: String, text: (T) -> String): List<T> {
  val words = query.folded().split(' ').filter { it.isNotEmpty() }
  if (words.isEmpty()) return this
  return filter { entry -> text(entry).folded().let { folded -> words.all { it in folded } } }
}
