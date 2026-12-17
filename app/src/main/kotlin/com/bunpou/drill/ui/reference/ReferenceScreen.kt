package com.bunpou.drill.ui.reference

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bunpou.drill.domain.ConjugationEngine
import com.bunpou.drill.domain.GrammarCatalog
import com.bunpou.drill.domain.GrammarForm
import com.bunpou.drill.domain.JlptLevel
import com.bunpou.drill.domain.VocabWord
import com.bunpou.drill.domain.VocabularyCatalog
import com.bunpou.drill.ui.components.InfoPill
import com.bunpou.drill.ui.components.JlptBadge

@Composable
fun ReferenceScreen(
  onDrillForm: (GrammarForm) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Grammar, 1 = Words
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedLevel by rememberSaveable { mutableStateOf<JlptLevel?>(null) }
  var activeFormDialog by remember { mutableStateOf<GrammarForm?>(null) }
  var activeWordDialog by remember { mutableStateOf<VocabWord?>(null) }

  val filteredForms = remember(searchQuery, selectedLevel) {
    val q = searchQuery.trim().lowercase()
    GrammarCatalog.allForms.filter { form ->
      val levelOk = selectedLevel == null || form.jlptLevel == selectedLevel
      val queryOk = q.isEmpty() ||
        form.title.lowercase().contains(q) ||
        form.pattern.lowercase().contains(q) ||
        form.englishMeaning.lowercase().contains(q)
      levelOk && queryOk
    }
  }

  val filteredWords = remember(searchQuery, selectedLevel) {
    val q = searchQuery.trim().lowercase()
    VocabularyCatalog.allWords.filter { word ->
      val levelOk = selectedLevel == null || word.jlptLevel == selectedLevel
      val queryOk = q.isEmpty() ||
        word.kanji.lowercase().contains(q) ||
        word.reading.lowercase().contains(q) ||
        word.romaji.lowercase().contains(q) ||
        word.english.lowercase().contains(q)
      levelOk && queryOk
    }
  }

  Column(
    modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
      listOf("Grammar (${GrammarCatalog.allForms.size})", "Word Charts (${VocabularyCatalog.allWords.size})").forEachIndexed { idx, label ->
        SegmentedButton(
          selected = selectedTab == idx,
          onClick = { selectedTab = idx },
          shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2),
        ) {
          Text(label)
        }
      }
    }

    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(),
      leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(onClick = { searchQuery = "" }) {
            Icon(Icons.Filled.Close, contentDescription = "Clear search")
          }
        }
      },
      placeholder = {
        Text(if (selectedTab == 0) "Search grammar, pattern, or meaning..." else "Search kanji, kana, romaji, or English...")
      },
    )

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      FilterChip(
        selected = selectedLevel == null,
        onClick = { selectedLevel = null },
        label = { Text("All") },
      )
      JlptLevel.entries.forEach { level ->
        FilterChip(
          selected = selectedLevel == level,
          onClick = { selectedLevel = if (selectedLevel == level) null else level },
          label = { Text(level.label) },
        )
      }
    }

    if (selectedTab == 0) {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(filteredForms, key = { it.id }) { form ->
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { activeFormDialog = form },
            shape = RoundedCornerShape(12.dp),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = form.title,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.weight(1f),
                )
                JlptBadge(form.jlptLevel)
              }
              Text(
                text = form.pattern,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text = form.englishMeaning,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(filteredWords, key = { it.id }) { word ->
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { activeWordDialog = word },
            shape = RoundedCornerShape(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = if (word.hasKanji) "${word.kanji}（${word.reading}）" else word.kanji,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = "${word.romaji}  •  ${word.english}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                JlptBadge(word.jlptLevel)
                InfoPill(word.wordType.label)
              }
            }
          }
        }
      }
    }
  }

  activeFormDialog?.let { form ->
    GrammarLessonDialog(
      form = form,
      onDrill = {
        activeFormDialog = null
        onDrillForm(form)
      },
      onDismiss = { activeFormDialog = null },
    )
  }

  activeWordDialog?.let { word ->
    WordConjugationSheetDialog(
      word = word,
      onDismiss = { activeWordDialog = null },
    )
  }
}

@Composable
private fun GrammarLessonDialog(
  form: GrammarForm,
  onDrill: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(form.title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
          JlptBadge(form.jlptLevel)
        }
        Text(
          text = form.pattern,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    },
    text = {
      Column(
        modifier = Modifier.height(380.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(text = form.englishMeaning, fontWeight = FontWeight.SemiBold)
        Text(text = form.explanation, style = MaterialTheme.typography.bodyMedium)

        HorizontalDivider()
        Text(
          text = "Formation Rules",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
        )
        form.rulesByType.forEach { (type, rule) ->
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
          ) {
            Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
              Text(
                text = type.label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(text = rule, style = MaterialTheme.typography.bodySmall)
            }
          }
        }

        if (form.examples.isNotEmpty()) {
          HorizontalDivider()
          Text(
            text = "Examples",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          form.examples.forEach { ex ->
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(text = ex.japanese, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
              Text(text = "${ex.reading} (${ex.romaji})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text(text = ex.english, style = MaterialTheme.typography.bodySmall)
            }
          }
        }
      }
    },
    confirmButton = {
      Button(onClick = onDrill) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(4.dp))
        Text("Drill This Form")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Close") }
    },
  )
}

@Composable
private fun WordConjugationSheetDialog(
  word: VocabWord,
  onDismiss: () -> Unit,
) {
  val conjugatedRows = remember(word) {
    GrammarCatalog.allForms
      .filter { ConjugationEngine.canConjugate(word, it) }
      .map { form -> form to ConjugationEngine.conjugate(word, form) }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = if (word.hasKanji) "${word.kanji}（${word.reading}）" else word.kanji,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "${word.english}  •  ${word.wordType.label}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    },
    text = {
      LazyColumn(
        modifier = Modifier.height(420.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(conjugatedRows, key = { it.first.id }) { (form, result) ->
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          ) {
            Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = form.title,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.weight(1f),
                )
                JlptBadge(form.jlptLevel)
              }
              Text(
                text = result.kanjiForm,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              if (result.kanjiForm != result.kanaForm) {
                Text(
                  text = "${result.kanaForm} (${result.romajiForm})",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.primary,
                )
              } else {
                Text(
                  text = result.romajiForm,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("Close") }
    },
  )
}
