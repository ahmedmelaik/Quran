package com.quran.labs.androidquran.common.ui.core.look

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

class HomeBarItem(val icon: ImageVector, val label: String, val onClick: () -> Unit)

/**
 * The floating bar of the home screens: [items] on both sides of a raised button that opens the mushaf.
 * Its height plus margin is matched by `home_bar_space`, which lists add under their last row.
 */
@Composable
fun HomeBar(
  items: List<HomeBarItem>,
  selectedIndex: Int,
  openLabel: String,
  onOpen: () -> Unit,
  modifier: Modifier = Modifier
) {
  val look = LocalLook.current
  val shape = RoundedCornerShape(33.dp)
  Box(modifier.widthIn(max = 520.dp).fillMaxWidth().height(84.dp)) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .height(66.dp)
        .shadow(10.dp, shape)
        .clip(shape)
        .background(look.bar)
        .border(1.dp, look.barEdge, shape)
        .padding(horizontal = 8.dp)
    ) {
      val half = items.size / 2
      items.forEachIndexed { index, item ->
        if (index == half) Spacer(Modifier.size(72.dp))
        BarItem(item, index == selectedIndex)
      }
    }
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .align(Alignment.TopCenter)
        .size(68.dp)
        .clip(CircleShape)
        .background(look.page)
    ) {
      BallButton(LookIcons.Book, openLabel, onOpen)
    }
  }
}

@Composable
private fun RowScope.BarItem(item: HomeBarItem, isSelected: Boolean) {
  val look = LocalLook.current
  val tint = if (isSelected) look.barSelected else look.onBar
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
    modifier = Modifier
      .weight(1f)
      .fillMaxHeight()
      .clip(RoundedCornerShape(24.dp))
      .selectable(selected = isSelected, role = Role.Tab, onClick = item.onClick)
  ) {
    Icon(item.icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    Text(
      item.label,
      color = tint,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
  }
}
