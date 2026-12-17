package com.bunpou.drill.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.bunpou.drill.data.UserStatsSnapshot
import com.bunpou.drill.domain.DrillSettings
import com.bunpou.drill.domain.GrammarCatalog
import com.bunpou.drill.domain.JlptLevel
import com.bunpou.drill.domain.WordType
import com.bunpou.drill.ui.components.JlptBadge

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
  settings: DrillSettings,
  stats: UserStatsSnapshot,
  onSettingsChanged: (DrillSettings) -> Unit,
  onStartDrill: (DrillSettings) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showFormPicker by remember { mutableStateOf(false) }
  val weakForms = remember(stats) { stats.weakestFormIds() }

  val matchingFormsCount = remember(settings.selectedLevels, settings.selectedFormIds) {
    GrammarCatalog.allForms.count { form ->
      form.jlptLevel in settings.selectedLevels &&
        (settings.selectedFormIds.isEmpty() || form.id in settings.selectedFormIds)
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Hero banner
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(
            Icons.Filled.School,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
          )
          Text(
            text = "JLPT N5 – N1 Conjugation & Grammar",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
        Text(
          text = "Type answers in Kanji, Kana, or Romaji across ${GrammarCatalog.allForms.size} grammar forms and get instant rule-by-rule explanations.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
        )
      }
    }

    // Quick Start Presets
    Text(
      text = "Quick Start Drills",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
    )

    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(end = 8.dp),
    ) {
      if (weakForms.isNotEmpty()) {
        item {
          PresetDrillCard(
            title = "Weak Spots",
            subtitle = "${weakForms.size} forms to review",
            badgeText = "FOCUS",
            isAccent = true,
            onClick = {
              onStartDrill(
                settings.copy(
                  selectedLevels = JlptLevel.entries.toSet(),
                  selectedFormIds = emptySet(),
                  weakSpotsOnly = true,
                  questionCount = 15,
                ),
              )
            },
          )
        }
      }
      item {
        PresetDrillCard(
          title = "JLPT N5 Core",
          subtitle = "16 foundational forms",
          badgeText = "N5",
          onClick = {
            onStartDrill(
              settings.copy(
                selectedLevels = setOf(JlptLevel.N5),
                selectedFormIds = emptySet(),
                weakSpotsOnly = false,
                questionCount = 15,
              ),
            )
          },
        )
      }
      item {
        PresetDrillCard(
          title = "JLPT N4 Verbs+",
          subtitle = "20 intermediate forms",
          badgeText = "N4",
          onClick = {
            onStartDrill(
              settings.copy(
                selectedLevels = setOf(JlptLevel.N4),
                selectedFormIds = emptySet(),
                weakSpotsOnly = false,
                questionCount = 15,
              ),
            )
          },
        )
      }
      item {
        PresetDrillCard(
          title = "JLPT N3 Grammar",
          subtitle = "18 upper-int forms",
          badgeText = "N3",
          onClick = {
            onStartDrill(
              settings.copy(
                selectedLevels = setOf(JlptLevel.N3),
                selectedFormIds = emptySet(),
                weakSpotsOnly = false,
                questionCount = 15,
              ),
            )
          },
        )
      }
      item {
        PresetDrillCard(
          title = "JLPT N2 Advanced",
          subtitle = "18 advanced forms",
          badgeText = "N2",
          onClick = {
            onStartDrill(
              settings.copy(
                selectedLevels = setOf(JlptLevel.N2),
                selectedFormIds = emptySet(),
                weakSpotsOnly = false,
                questionCount = 15,
              ),
            )
          },
        )
      }
      item {
        PresetDrillCard(
          title = "JLPT N1 Mastery",
          subtitle = "18 literary & formal forms",
          badgeText = "N1",
          onClick = {
            onStartDrill(
              settings.copy(
                selectedLevels = setOf(JlptLevel.N1),
                selectedFormIds = emptySet(),
                weakSpotsOnly = false,
                questionCount = 15,
              ),
            )
          },
        )
      }
      item {
        PresetDrillCard(
          title = "N5 – N1 All-In",
          subtitle = "All ${GrammarCatalog.allForms.size} grammar forms",
          badgeText = "ALL",
          onClick = {
            onStartDrill(
              settings.copy(
                selectedLevels = JlptLevel.entries.toSet(),
                selectedFormIds = emptySet(),
                weakSpotsOnly = false,
                questionCount = 20,
              ),
            )
          },
        )
      }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

    // Custom Drill Builder
    Text(
      text = "Custom Drill Builder",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
    )

    // JLPT Level Selection
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = "JLPT Levels",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        JlptLevel.entries.forEach { level ->
          val selected = level in settings.selectedLevels
          FilterChip(
            selected = selected,
            onClick = {
              val next = if (selected && settings.selectedLevels.size > 1) {
                settings.selectedLevels - level
              } else {
                settings.selectedLevels + level
              }
              onSettingsChanged(settings.copy(selectedLevels = next))
            },
            label = { Text("JLPT ${level.label} (${level.description})") },
          )
        }
      }
    }

    // Word Types Selection
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = "Word Types",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        WordType.entries.forEach { wordType ->
          val selected = wordType in settings.selectedWordTypes
          FilterChip(
            selected = selected,
            onClick = {
              val next = if (selected && settings.selectedWordTypes.size > 1) {
                settings.selectedWordTypes - wordType
              } else {
                settings.selectedWordTypes + wordType
              }
              onSettingsChanged(settings.copy(selectedWordTypes = next))
            },
            label = { Text(wordType.label) },
          )
        }
      }
    }

    // Specific Forms Picker
    OutlinedButton(
      onClick = { showFormPicker = true },
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(12.dp),
    ) {
      Icon(Icons.Filled.Checklist, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(8.dp))
      val label = if (settings.selectedFormIds.isEmpty()) {
        "Grammar Forms: All $matchingFormsCount matching selected levels"
      } else {
        "Grammar Forms: ${settings.selectedFormIds.size} selected (tap to edit)"
      }
      Text(label)
    }

    // Question Count
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = "Questions per Session",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(10, 15, 25, 40).forEach { count ->
          FilterChip(
            selected = settings.questionCount == count,
            onClick = { onSettingsChanged(settings.copy(questionCount = count)) },
            label = { Text("$count") },
          )
        }
      }
    }

    // Display Preferences Card
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = "Display & Typing Preferences",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
        )
        HomeSwitchRow("Show Kanji", settings.showKanji) {
          onSettingsChanged(settings.copy(showKanji = it))
        }
        HomeSwitchRow("Show Furigana (Kana)", settings.showFurigana) {
          onSettingsChanged(settings.copy(showFurigana = it))
        }
        HomeSwitchRow("Show Romaji Prompt", settings.showRomaji) {
          onSettingsChanged(settings.copy(showRomaji = it))
        }
        HomeSwitchRow("Live Romaji → Kana Preview", settings.autoConvertRomaji) {
          onSettingsChanged(settings.copy(autoConvertRomaji = it))
        }
      }
    }

    Button(
      onClick = { onStartDrill(settings.copy(weakSpotsOnly = false)) },
      modifier = Modifier.fillMaxWidth().height(52.dp),
      shape = RoundedCornerShape(14.dp),
    ) {
      Icon(Icons.Filled.PlayArrow, contentDescription = null)
      Spacer(Modifier.width(8.dp))
      Text(
        text = "Start Typing Drill",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
    }

    Spacer(Modifier.height(12.dp))
  }

  if (showFormPicker) {
    GrammarFormPickerDialog(
      selectedLevels = settings.selectedLevels,
      selectedFormIds = settings.selectedFormIds,
      onApply = { chosen ->
        onSettingsChanged(settings.copy(selectedFormIds = chosen))
        showFormPicker = false
      },
      onDismiss = { showFormPicker = false },
    )
  }
}

@Composable
private fun PresetDrillCard(
  title: String,
  subtitle: String,
  badgeText: String,
  isAccent: Boolean = false,
  onClick: () -> Unit,
) {
  Card(
    modifier = Modifier
      .width(164.dp)
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isAccent) {
        MaterialTheme.colorScheme.secondaryContainer
      } else {
        MaterialTheme.colorScheme.surface
      },
    ),
    border = BorderStroke(
      1.dp,
      if (isAccent) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
    ),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(6.dp),
        color = if (isAccent) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          if (isAccent) {
            Icon(
              Icons.Filled.Bolt,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSecondary,
              modifier = Modifier.size(12.dp),
            )
          }
          Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (isAccent) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onPrimary,
          )
        }
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun HomeSwitchRow(
  label: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(text = label, style = MaterialTheme.typography.bodyMedium)
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}

@Composable
private fun GrammarFormPickerDialog(
  selectedLevels: Set<JlptLevel>,
  selectedFormIds: Set<String>,
  onApply: (Set<String>) -> Unit,
  onDismiss: () -> Unit,
) {
  val availableForms = remember(selectedLevels) {
    GrammarCatalog.allForms.filter { it.jlptLevel in selectedLevels }
  }
  var workingSet by remember {
    mutableStateOf(
      if (selectedFormIds.isEmpty()) availableForms.map { it.id }.toSet() else selectedFormIds,
    )
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Select Grammar Forms") },
    text = {
      Column(modifier = Modifier.height(420.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          TextButton(onClick = { workingSet = availableForms.map { it.id }.toSet() }) {
            Text("Select All")
          }
          TextButton(onClick = { workingSet = emptySet() }) {
            Text("Clear")
          }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          items(availableForms, key = { it.id }) { form ->
            val checked = form.id in workingSet
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  workingSet = if (checked) workingSet - form.id else workingSet + form.id
                }
                .padding(vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Checkbox(
                checked = checked,
                onCheckedChange = { isChecked ->
                  workingSet = if (isChecked) workingSet + form.id else workingSet - form.id
                },
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = form.title,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.Medium,
                )
                Text(
                  text = form.pattern,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              JlptBadge(form.jlptLevel)
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(
        onClick = {
          // Empty set means "all matching"
          val result = if (workingSet.size == availableForms.size || workingSet.isEmpty()) {
            emptySet()
          } else {
            workingSet
          }
          onApply(result)
        },
      ) {
        Text("Done")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}
