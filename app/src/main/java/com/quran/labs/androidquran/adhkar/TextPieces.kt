package com.quran.labs.androidquran.adhkar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.labs.androidquran.R
import com.quran.labs.androidquran.common.ui.core.QuranIcons
import com.quran.labs.androidquran.common.ui.core.look.LocalLook
import com.quran.labs.androidquran.common.ui.core.look.LookIcons
import com.quran.labs.androidquran.common.ui.core.look.RoundButton
import com.quran.labs.androidquran.common.ui.core.look.pageBackground
import com.quran.labs.androidquran.common.ui.core.look.raised

/** Naskh, the script of the phone, is easier to read with all vowel marks than the Kufi of the app. */
internal val readingStyle = TextStyle(
  fontFamily = FontFamily.Default,
  fontSize = 23.sp,
  lineHeight = 44.sp,
  textDirection = TextDirection.Rtl
)

/** A page with a back button, a title and the site its texts are from. */
@Composable
internal fun TextPage(
  title: String,
  onBack: () -> Unit,
  detail: String = "",
  action: @Composable () -> Unit = {},
  content: @Composable ColumnScope.() -> Unit
) {
  val look = LocalLook.current
  Box(
    contentAlignment = Alignment.TopCenter,
    modifier = Modifier.fillMaxSize().pageBackground(look).windowInsetsPadding(WindowInsets.safeDrawing)
  ) {
    Column(Modifier.widthIn(max = 640.dp).fillMaxSize()) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
      ) {
        RoundButton(QuranIcons.ArrowBack, stringResource(R.string.adhkar_back), onBack)
        Column(Modifier.weight(1f)) {
          Text(
            title,
            color = look.ink,
            fontSize = 21.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.semantics { heading() }
          )
          if (detail.isNotEmpty()) Text(detail, color = look.muted, style = MaterialTheme.typography.bodySmall)
        }
        action()
      }
      content()
    }
  }
}

@Composable
internal fun SourceLine(site: Int, modifier: Modifier = Modifier) {
  Text(
    stringResource(R.string.adhkar_source, stringResource(site)),
    color = LocalLook.current.muted,
    style = MaterialTheme.typography.bodySmall,
    textAlign = TextAlign.Center,
    modifier = modifier.fillMaxWidth().padding(vertical = 8.dp)
  )
}

/** An entry of a list that opens a text. */
@Composable
internal fun TextRow(title: String, detail: String, onClick: () -> Unit, number: String = "") {
  val look = LocalLook.current
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
    modifier = Modifier
      .fillMaxWidth()
      .raised(RoundedCornerShape(20.dp), 3.dp)
      .clickable(role = Role.Button, onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 14.dp)
  ) {
    if (number.isNotEmpty()) {
      Text(
        number,
        color = look.accentText,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = Modifier.widthIn(min = 28.dp)
      )
    }
    Column(Modifier.weight(1f)) {
      Text(
        title,
        color = look.ink,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Medium,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )
      if (detail.isNotEmpty()) Text(detail, color = look.muted, style = MaterialTheme.typography.bodySmall)
    }
    Icon(LookIcons.Chevron, contentDescription = null, tint = look.muted, modifier = Modifier.size(18.dp))
  }
}

/** Reads a text once; null while it loads. */
@Composable
internal fun <T : Any> loaded(key: Any?, load: suspend () -> T): T? {
  val value by produceState<T?>(null, key) { value = load() }
  return value
}
