package com.bunpou.drill.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bunpou.drill.domain.JlptLevel
import com.bunpou.drill.ui.theme.N1BadgeColor
import com.bunpou.drill.ui.theme.N2BadgeColor
import com.bunpou.drill.ui.theme.N3BadgeColor
import com.bunpou.drill.ui.theme.N4BadgeColor
import com.bunpou.drill.ui.theme.N5BadgeColor

fun jlptLevelColor(level: JlptLevel): Color = when (level) {
  JlptLevel.N5 -> N5BadgeColor
  JlptLevel.N4 -> N4BadgeColor
  JlptLevel.N3 -> N3BadgeColor
  JlptLevel.N2 -> N2BadgeColor
  JlptLevel.N1 -> N1BadgeColor
}

@Composable
fun JlptBadge(
  level: JlptLevel,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(6.dp))
      .background(jlptLevelColor(level))
      .padding(horizontal = 8.dp, vertical = 3.dp),
  ) {
    Text(
      text = "JLPT ${level.label}",
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = Color.White,
    )
  }
}

@Composable
fun InfoPill(
  text: String,
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
  contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(6.dp),
    color = containerColor,
  ) {
    Text(
      text = text,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Medium,
      color = contentColor,
    )
  }
}
