package com.quran.labs.androidquran.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.quran.labs.androidquran.R
import com.quran.labs.androidquran.common.ui.core.QuranIcons
import com.quran.labs.androidquran.common.ui.core.look.LocalLook
import com.quran.labs.androidquran.common.ui.core.look.raised
import com.quran.labs.androidquran.common.ui.core.look.selected
import com.quran.labs.androidquran.util.QuranUtils
import java.text.Normalizer
import java.util.Locale
import kotlinx.coroutines.launch

/** An entry of a [ChoiceSheet]. */
internal data class Choice(val id: Int, val name: String, val detail: String = "")

private val marks = Regex("[\\p{M}\u0640'\u2019\u02BF\u02BE-]")

/** Folds what people leave out when they type: vowel marks, hamzas, accents, dashes and case. */
internal fun String.folded(): String =
  Normalizer.normalize(this, Normalizer.Form.NFD)
    .replace(marks, "")
    .replace('\u0629', '\u0647') // teh marbuta to heh
    .replace('\u0649', '\u064A') // alef maksura to yeh
    .lowercase(Locale.ROOT)

/** The choices whose name contains every word of [query], or whose number it is. */
internal fun List<Choice>.matching(query: String, byNumber: Boolean): List<Choice> {
  val number = query.trim().toIntOrNull()
  if (byNumber && number != null) return filter { it.id == number }
  val words = query.folded().split(' ').filter { it.isNotEmpty() }
  return filter { choice ->
    val name = choice.name.folded()
    words.all { it in name }
  }
}

/** A list to choose one entry from. A long one is [searchable]. */
@Composable
internal fun ChoiceSheet(
  title: String,
  choices: List<Choice>,
  chosenId: Int?,
  showNumbers: Boolean,
  onChoose: (Int) -> Unit,
  onClosed: () -> Unit,
  searchable: Boolean = true
) {
  val look = LocalLook.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val scope = rememberCoroutineScope()
  var query by rememberSaveable { mutableStateOf("") }
  val shown = remember(choices, query) { choices.matching(query, showNumbers) }
  val listState = rememberLazyListState(choices.indexOfFirst { it.id == chosenId }.coerceAtLeast(0))
  LaunchedEffect(query) { if (query.isNotEmpty()) listState.scrollToItem(0) }
  ModalBottomSheet(
    onDismissRequest = onClosed,
    sheetState = sheetState,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    containerColor = look.page,
    contentColor = look.ink
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.fillMaxWidth().then(if (searchable) Modifier.fillMaxHeight(0.9f) else Modifier).imePadding()
    ) {
      Text(
        title,
        color = look.ink,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 20.dp).semantics { heading() }
      )
      if (searchable) SearchField(query) { query = it }
      LazyColumn(
        state = listState,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 20.dp),
        modifier = Modifier.weight(1f, fill = searchable)
      ) {
        if (shown.isEmpty()) {
          item {
            Text(
              stringResource(R.string.listen_no_match),
              color = look.muted,
              style = MaterialTheme.typography.bodyLarge,
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth().padding(top = 32.dp)
            )
          }
        }
        items(shown, key = { it.id }) { choice ->
          ChoiceRow(choice, choice.id == chosenId, showNumbers) {
            onChoose(choice.id)
            scope.launch { sheetState.hide() }.invokeOnCompletion { onClosed() }
          }
        }
      }
    }
  }
}

@Composable
internal fun SearchField(query: String, onQuery: (String) -> Unit) {
  val look = LocalLook.current
  val hint = stringResource(R.string.listen_search)
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier
      .padding(horizontal = 20.dp)
      .fillMaxWidth()
      .selected(RoundedCornerShape(22.dp))
      .padding(horizontal = 16.dp, vertical = 13.dp)
  ) {
    Icon(QuranIcons.Search, contentDescription = null, tint = look.muted, modifier = Modifier.size(20.dp))
    BasicTextField(
      value = query,
      onValueChange = onQuery,
      singleLine = true,
      textStyle = MaterialTheme.typography.bodyLarge.copy(color = look.ink),
      cursorBrush = SolidColor(look.accent),
      modifier = Modifier.weight(1f).semantics { contentDescription = hint },
      decorationBox = { field ->
        Box {
          if (query.isEmpty()) Text(hint, color = look.muted, style = MaterialTheme.typography.bodyLarge)
          field()
        }
      }
    )
  }
}

@Composable
private fun ChoiceRow(choice: Choice, isChosen: Boolean, showNumber: Boolean, onClick: () -> Unit) {
  val look = LocalLook.current
  val shape = RoundedCornerShape(20.dp)
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier
      .fillMaxWidth()
      .then(if (isChosen) Modifier.selected(shape) else Modifier.raised(shape, 3.dp))
      .selectable(selected = isChosen, role = Role.RadioButton, onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 12.dp)
  ) {
    if (showNumber) {
      Text(
        QuranUtils.getLocalizedNumber(choice.id),
        color = look.muted,
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
        modifier = Modifier.width(30.dp)
      )
    }
    Column(Modifier.weight(1f)) {
      Text(
        choice.name,
        color = if (isChosen) look.accentText else look.ink,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      if (choice.detail.isNotEmpty()) {
        Text(choice.detail, color = look.muted, style = MaterialTheme.typography.bodySmall)
      }
    }
    if (isChosen) {
      Icon(QuranIcons.Check, contentDescription = null, tint = look.accentText, modifier = Modifier.size(20.dp))
    }
  }
}
