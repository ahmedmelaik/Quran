package com.quran.labs.androidquran.adhkar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.labs.androidquran.R
import com.quran.labs.androidquran.common.ui.core.QuranIcons
import com.quran.labs.androidquran.common.ui.core.look.Dial
import com.quran.labs.androidquran.common.ui.core.look.LocalLook
import com.quran.labs.androidquran.common.ui.core.look.LookIcons
import com.quran.labs.androidquran.common.ui.core.look.RoundButton
import com.quran.labs.androidquran.common.ui.core.look.raised
import com.quran.labs.androidquran.util.QuranUtils
import kotlinx.coroutines.launch

/** One dhikr at a time: every tap counts, and the next one follows when it is complete. */
@Composable
internal fun CounterScreen(texts: Texts, store: DhikrStore, chapterId: Int, onBack: () -> Unit) {
  val chapter = loaded(chapterId) { texts.adhkar().first { it.id == chapterId } }
  if (chapter == null) TextPage("", onBack) {} else Counter(chapter, remember(chapter) { store.counter(chapter) }, onBack)
}

@Composable
private fun Counter(chapter: DhikrChapter, counter: DhikrCounter, onBack: () -> Unit) {
  val total = chapter.items.size
  // the page after the last dhikr says that all are complete
  val pager = rememberPagerState(initialPage = counter.firstOpen) { total + 1 }
  val scope = rememberCoroutineScope()
  val haptics = LocalHapticFeedback.current

  fun tap(index: Int) {
    if (counter.isDone(index)) return
    val isComplete = counter.tap(index)
    haptics.performHapticFeedback(if (isComplete) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove)
    if (isComplete) {
      // skips what was completed before
      val next = (index + 1 until total).firstOrNull { !counter.isDone(it) }
      scope.launch { pager.animateScrollToPage(next ?: if (counter.isDone) total else counter.firstOpen) }
    }
  }

  val shown = pager.currentPage
  TextPage(
    chapter.title,
    onBack,
    detail = if (shown < total) {
      stringResource(
        R.string.adhkar_position, QuranUtils.getLocalizedNumber(shown + 1), QuranUtils.getLocalizedNumber(total)
      )
    } else {
      ""
    },
    action = {
      if (shown < total && counter.said(shown) > 0) {
        RoundButton(LookIcons.Restart, stringResource(R.string.adhkar_restart_one), onClick = { counter.restart(shown) })
      }
    }
  ) {
    HorizontalPager(pager, Modifier.weight(1f)) { page ->
      if (page < total) {
        DhikrText(chapter.items[page].text) { tap(page) }
      } else {
        End(counter.isDone) {
          counter.restartAll()
          scope.launch { pager.scrollToPage(0) }
        }
      }
    }
    if (shown < total) CountButton(counter, shown, chapter.items[shown].count) { tap(shown) }
    SourceLine(R.string.adhkar_source_hisn)
  }
}

@Composable
private fun DhikrText(text: String, onTap: () -> Unit) {
  Column(
    verticalArrangement = Arrangement.Center,
    modifier = Modifier
      .fillMaxSize()
      // the button below does the same, with a label for screen readers
      .clickable(remember { MutableInteractionSource() }, indication = null, onClick = onTap)
      .padding(horizontal = 20.dp, vertical = 8.dp)
      .raised(RoundedCornerShape(26.dp))
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp, vertical = 22.dp)
  ) {
    Text(
      text, color = LocalLook.current.ink, style = readingStyle, textAlign = TextAlign.Center,
      modifier = Modifier.fillMaxWidth()
    )
  }
}

@Composable
private fun ColumnScope.CountButton(counter: DhikrCounter, index: Int, count: Int, onTap: () -> Unit) {
  val look = LocalLook.current
  val isDone = counter.isDone(index)
  Dial(
    counter.said(index) / count.toFloat(),
    Modifier
      .align(Alignment.CenterHorizontally)
      .padding(top = 12.dp)
      .size(136.dp)
      .clip(CircleShape)
      .clickable(role = Role.Button, onClickLabel = stringResource(R.string.adhkar_count), onClick = onTap)
  ) {
    if (isDone) {
      Icon(
        QuranIcons.Check, stringResource(R.string.adhkar_done_one), tint = look.accentText, modifier = Modifier.size(44.dp)
      )
    } else {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          QuranUtils.getLocalizedNumber(counter.remaining(index)),
          color = look.ink, fontSize = 40.sp, lineHeight = 50.sp, fontWeight = FontWeight.Bold
        )
        Text(
          stringResource(R.string.adhkar_of, QuranUtils.getLocalizedNumber(count)),
          color = look.muted, style = MaterialTheme.typography.labelMedium
        )
      }
    }
  }
}

@Composable
private fun End(isDone: Boolean, onRestart: () -> Unit) {
  val look = LocalLook.current
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
    modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp)
  ) {
    if (isDone) {
      Dial(1f, Modifier.size(120.dp)) {
        Icon(QuranIcons.Check, contentDescription = null, tint = look.accentText, modifier = Modifier.size(44.dp))
      }
    }
    Text(
      stringResource(if (isDone) R.string.adhkar_done_all else R.string.adhkar_not_done),
      color = look.ink,
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center
    )
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier
        .raised(CircleShape)
        .clickable(role = Role.Button, onClick = onRestart)
        .padding(horizontal = 22.dp, vertical = 14.dp)
    ) {
      Icon(LookIcons.Restart, contentDescription = null, tint = look.accentText, modifier = Modifier.size(20.dp))
      Text(
        stringResource(R.string.adhkar_restart_all),
        color = look.ink, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold
      )
    }
  }
}
