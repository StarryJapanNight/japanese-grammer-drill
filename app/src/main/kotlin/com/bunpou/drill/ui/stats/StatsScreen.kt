package com.bunpou.drill.ui.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bunpou.drill.data.UserStatsSnapshot
import com.bunpou.drill.domain.GrammarCatalog
import com.bunpou.drill.domain.JlptLevel
import com.bunpou.drill.ui.components.JlptBadge
import com.bunpou.drill.ui.components.jlptLevelColor

@Composable
fun StatsScreen(
  stats: UserStatsSnapshot,
  onDrillWeakForms: () -> Unit,
  onResetStats: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showResetConfirm by remember { mutableStateOf(false) }
  val weakForms = remember(stats) { stats.weakestFormIds() }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Summary Metrics Row
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      MetricCard(
        title = "Accuracy",
        value = "${stats.overallAccuracyPercent}%",
        subtitle = "${stats.totalCorrect}/${stats.totalAttempts} right",
        modifier = Modifier.weight(1f),
      )
      MetricCard(
        title = "Best Streak",
        value = "${stats.bestStreak}",
        subtitle = "Current: ${stats.currentStreak}",
        modifier = Modifier.weight(1f),
        showFire = stats.currentStreak > 0,
      )
    }

    // JLPT Level Breakdown
    Text(
      text = "JLPT Mastery Breakdown",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
    )

    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(14.dp),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        JlptLevel.entries.forEach { level ->
          val (correct, attempts) = stats.accuracyForLevel(level)
          val pct = if (attempts == 0) 0 else (correct * 100) / attempts
          val fraction = if (attempts == 0) 0f else correct.toFloat() / attempts.toFloat()

          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JlptBadge(level)
                Text(
                  text = level.description,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.Medium,
                )
              }
              Text(
                text = if (attempts == 0) "Not started" else "$pct% ($correct/$attempts)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            LinearProgressIndicator(
              progress = { fraction },
              modifier = Modifier.fillMaxWidth().height(8.dp),
              color = jlptLevelColor(level),
            )
          }
        }
      }
    }

    // Weak Spots Section
    Text(
      text = "Forms Needing Practice",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
    )

    if (weakForms.isEmpty()) {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
      ) {
        Text(
          text = if (stats.totalAttempts == 0) {
            "Complete your first typing drill to see per-form accuracy and weak spots here."
          } else {
            "Great job! All practiced forms are currently at 85%+ accuracy."
          },
          modifier = Modifier.padding(16.dp),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    } else {
      Button(
        onClick = onDrillWeakForms,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Drill Weak Forms Now")
      }

      weakForms.forEach { fp ->
        val form = GrammarCatalog.findById(fp.formId)
        if (form != null) {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = form.title,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = "${form.pattern}  •  ${fp.correct}/${fp.attempts} correct",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                  text = "${fp.accuracyPercent}%",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.secondary,
                )
                JlptBadge(form.jlptLevel)
              }
            }
          }
        }
      }
    }

    if (stats.totalAttempts > 0) {
      OutlinedButton(
        onClick = { showResetConfirm = true },
        modifier = Modifier.fillMaxWidth(),
      ) {
        Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Reset Progress Stats")
      }
    }
  }

  if (showResetConfirm) {
    AlertDialog(
      onDismissRequest = { showResetConfirm = false },
      title = { Text("Reset all stats?") },
      text = { Text("This will clear your saved accuracy, streaks, and per-form progress.") },
      confirmButton = {
        TextButton(onClick = {
          onResetStats()
          showResetConfirm = false
        }) {
          Text("Reset")
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun MetricCard(
  title: String,
  value: String,
  subtitle: String,
  modifier: Modifier = Modifier,
  showFire: Boolean = false,
) {
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
      )
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = value,
          fontSize = 30.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        if (showFire) {
          Icon(
            Icons.Filled.LocalFireDepartment,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
          )
        }
      }
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
      )
    }
  }
}
