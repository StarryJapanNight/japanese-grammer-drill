package com.bunpou.drill.ui.quiz

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bunpou.drill.data.StatsRepository
import com.bunpou.drill.data.ThemeMode
import com.bunpou.drill.domain.AnswerEvaluation
import com.bunpou.drill.domain.DrillItem
import com.bunpou.drill.domain.DrillSettings
import com.bunpou.drill.ui.components.InfoPill
import com.bunpou.drill.ui.components.JlptBadge
import com.bunpou.drill.ui.theme.LocalIsDarkTheme
import com.bunpou.drill.ui.theme.studyColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
  settings: DrillSettings,
  statsRepository: StatsRepository,
  onExit: () -> Unit,
  sessionKey: String = "quiz_default",
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  onThemeModeChange: (ThemeMode) -> Unit = {},
  viewModel: QuizViewModel = viewModel(key = sessionKey) { QuizViewModel(settings, statsRepository) },
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var showOptionsDialog by remember { mutableStateOf(false) }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
    topBar = {
      TopAppBar(
        title = {
          if (uiState.isFinished) {
            Text("Session Summary")
          } else {
            Text(
              text = "Question ${uiState.currentIndex + 1} / ${uiState.items.size}",
              style = MaterialTheme.typography.titleMedium,
            )
          }
        },
        navigationIcon = {
          IconButton(onClick = onExit) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          if (uiState.sessionStreak > 0 && !uiState.isFinished) {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.secondaryContainer,
              modifier = Modifier.padding(end = 4.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  Icons.Filled.LocalFireDepartment,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                  text = "${uiState.sessionStreak}",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
              }
            }
          }
          IconButton(onClick = { showOptionsDialog = true }) {
            Icon(Icons.Filled.Tune, contentDescription = "Display options")
          }
        },
      )
    },
  ) { innerPadding ->
    if (uiState.isFinished) {
      QuizSummaryContent(
        uiState = uiState,
        onRetryMissed = viewModel::retryMissedItems,
        onRestart = viewModel::restartFullQuiz,
        onDone = onExit,
        modifier = Modifier.padding(innerPadding),
      )
    } else {
      val item = uiState.currentItem
      if (item != null) {
        ActiveQuizContent(
          uiState = uiState,
          item = item,
          onInputChanged = viewModel::onInputChanged,
          onResetInput = viewModel::resetInputToPrefix,
          onToggleHint = viewModel::toggleHint,
          onSubmit = viewModel::submitAnswer,
          onNext = viewModel::nextQuestion,
          modifier = Modifier.padding(innerPadding),
        )
      }
    }
  }

  if (showOptionsDialog) {
    DisplayOptionsDialog(
      settings = uiState.settings,
      isDark = LocalIsDarkTheme.current,
      onToggleDarkMode = { dark ->
        onThemeModeChange(if (dark) ThemeMode.DARK else ThemeMode.LIGHT)
      },
      onUpdate = { showKanji, showFurigana, showRomaji, autoConvertRomaji ->
        viewModel.updateDisplayOptions(
          showKanji = showKanji,
          showFurigana = showFurigana,
          showRomaji = showRomaji,
          autoConvertRomaji = autoConvertRomaji,
        )
      },
      onDismiss = { showOptionsDialog = false },
    )
  }
}

@Composable
private fun ActiveQuizContent(
  uiState: QuizUiState,
  item: DrillItem,
  onInputChanged: (String) -> Unit,
  onResetInput: () -> Unit,
  onToggleHint: () -> Unit,
  onSubmit: () -> Unit,
  onNext: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  val evaluation = uiState.evaluation
  val density = LocalDensity.current
  val isImeVisible = WindowInsets.ime.getBottom(density) > WindowInsets.navigationBars.getBottom(density)
  var textFieldValue by remember(uiState.currentIndex, uiState.items) {
    mutableStateOf(TextFieldValue(uiState.userInput, TextRange(uiState.userInput.length)))
  }
  if (textFieldValue.text != uiState.userInput) {
    textFieldValue = TextFieldValue(uiState.userInput, TextRange(uiState.userInput.length))
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
      .verticalScroll(scrollState)
      .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(if (isImeVisible) 8.dp else 12.dp),
  ) {
    LinearProgressIndicator(
      progress = { uiState.progressFraction },
      modifier = Modifier.fillMaxWidth().height(6.dp),
    )

    // Prompt Card
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(if (isImeVisible) 12.dp else 18.dp),
        verticalArrangement = Arrangement.spacedBy(if (isImeVisible) 6.dp else 10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            JlptBadge(item.form.jlptLevel)
            InfoPill(item.word.wordType.label)
          }
          Text(
            text = "Score ${uiState.sessionCorrectCount}/${uiState.sessionAttemptedCount}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        // Target Word
        Column(
          modifier = Modifier.fillMaxWidth().padding(vertical = if (isImeVisible) 0.dp else 4.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          val primaryWordText = if (uiState.settings.showKanji) item.word.kanji else item.word.reading
          Text(
            text = primaryWordText,
            fontSize = if (isImeVisible) 28.sp else 34.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
          )
          if (uiState.settings.showFurigana && uiState.settings.showKanji && item.word.hasKanji) {
            Text(
              text = item.word.reading,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          if (uiState.settings.showRomaji) {
            Text(
              text = item.word.romaji,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Spacer(Modifier.height(4.dp))
          Text(
            text = item.word.english,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Target Grammar Form
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "CONJUGATE TO",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary,
          )
          Text(
            text = item.form.title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${item.form.pattern}  •  ${item.form.englishMeaning}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Medium,
          )
        }
      }
    }

    // Typing Input with pre-filled example sentence
    OutlinedTextField(
      value = textFieldValue,
      onValueChange = { updated ->
        textFieldValue = updated
        if (updated.text != uiState.userInput) {
          onInputChanged(updated.text)
        }
      },
      enabled = evaluation == null,
      singleLine = true,
      modifier = Modifier
        .fillMaxWidth()
        .onPreviewKeyEvent { event ->
          if (event.type == KeyEventType.KeyUp && event.key == Key.Enter) {
            if (evaluation == null) onSubmit() else onNext()
            true
          } else {
            false
          }
        },
      label = { Text("Complete sentence (Kanji, Kana, or Romaji)") },
      placeholder = { Text("e.g. 朝ごはんをたべない") },
      suffix = if (item.word.sentenceTemplateKanji.endsWith("。") && !uiState.userInput.endsWith("。")) {
        { Text("。") }
      } else {
        null
      },
      trailingIcon = if (evaluation == null && uiState.userInput != uiState.sentencePrefill) {
        {
          IconButton(onClick = {
            onResetInput()
            textFieldValue = TextFieldValue(uiState.sentencePrefill, TextRange(uiState.sentencePrefill.length))
          }) {
            Icon(Icons.Filled.Refresh, contentDescription = "Reset sentence")
          }
        }
      } else {
        null
      },
      supportingText = if (
        evaluation == null &&
        uiState.liveKanaPreview.isBlank() &&
        uiState.settings.showFurigana &&
        uiState.settings.showKanji &&
        item.word.sentenceTemplateKanji != item.word.sentenceTemplateKana
      ) {
        { Text("Sentence reading: ${item.word.sentenceTemplateKana}") }
      } else {
        null
      },
      keyboardOptions = KeyboardOptions(
        imeAction = ImeAction.Done,
        capitalization = KeyboardCapitalization.None,
        autoCorrectEnabled = false,
      ),
      keyboardActions = KeyboardActions(
        onDone = {
          if (evaluation == null) onSubmit() else onNext()
        },
      ),
    )

    if (uiState.liveKanaPreview.isNotBlank() && evaluation == null) {
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
      ) {
        Text(
          text = "Kana preview: ${uiState.liveKanaPreview}",
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
          fontWeight = FontWeight.Medium,
        )
      }
    }

    // Hint box
    AnimatedVisibility(visible = uiState.showHint && evaluation == null) {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            Icons.Filled.Lightbulb,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
          )
          Text(
            text = item.result.hint,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
          )
        }
      }
    }

    // Action Row before submission
    if (evaluation == null) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onToggleHint,
          modifier = Modifier.weight(1f),
        ) {
          Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(if (uiState.showHint) "Hide Hint" else "Hint")
        }
        Button(
          onClick = onSubmit,
          enabled = uiState.userInput.isNotBlank() && uiState.userInput.trim() != uiState.sentencePrefill.trim(),
          modifier = Modifier.weight(2f),
        ) {
          Text("Check Answer")
        }
      }
    } else {
      EvaluationFeedbackCard(
        evaluation = evaluation,
        isLastQuestion = uiState.currentIndex == uiState.items.lastIndex,
        onNext = onNext,
      )
    }
  }
}

@Composable
private fun EvaluationFeedbackCard(
  evaluation: AnswerEvaluation,
  isLastQuestion: Boolean,
  onNext: () -> Unit,
) {
  val colors = studyColors()
  val containerColor = if (evaluation.isCorrect) colors.correctContainer else colors.wrongContainer
  val accentColor = if (evaluation.isCorrect) colors.correct else colors.wrong
  val buttonContentColor = if (LocalIsDarkTheme.current) {
    MaterialTheme.colorScheme.surface
  } else {
    MaterialTheme.colorScheme.onPrimary
  }

  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = containerColor),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = if (evaluation.isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Close,
          contentDescription = null,
          tint = accentColor,
        )
        Text(
          text = if (evaluation.isCorrect) "Correct!" else "Not quite — review the rule",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = accentColor,
        )
      }

      if (!evaluation.isCorrect && evaluation.userRawInput.isNotBlank()) {
        Text(
          text = "Your answer: ${evaluation.userRawInput}" +
            if (evaluation.userConvertedKana != evaluation.userRawInput && evaluation.userConvertedKana.isNotBlank()) {
              " (${evaluation.userConvertedKana})"
            } else {
              ""
            },
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = "Expected Sentence",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = evaluation.expectedPrimary,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
          if (evaluation.expectedPrimary != evaluation.expectedKana) {
            Text(
              text = "${evaluation.expectedKana}  •  ${evaluation.expectedRomaji}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          } else {
            Text(
              text = evaluation.expectedRomaji,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          if (evaluation.exampleSentenceEnglish.isNotBlank()) {
            Text(
              text = evaluation.exampleSentenceEnglish,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Text(
        text = "Rule: ${evaluation.ruleBreakdown}",
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Text(
        text = evaluation.formExplanation,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Button(
        onClick = onNext,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
          containerColor = accentColor,
          contentColor = buttonContentColor,
        ),
      ) {
        Text(if (isLastQuestion) "Finish & View Summary" else "Next Question")
        Spacer(Modifier.width(6.dp))
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
      }
    }
  }
}

@Composable
private fun QuizSummaryContent(
  uiState: QuizUiState,
  onRetryMissed: () -> Unit,
  onRestart: () -> Unit,
  onDone: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val accuracy = if (uiState.sessionAttemptedCount == 0) 0 else {
    (uiState.sessionCorrectCount * 100) / uiState.sessionAttemptedCount
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .windowInsetsPadding(WindowInsets.navigationBars)
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = "$accuracy%",
          fontSize = 44.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Text(
          text = "${uiState.sessionCorrectCount} of ${uiState.sessionAttemptedCount} correct  •  Best streak: ${uiState.bestSessionStreak}",
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
      }
    }

    if (uiState.missedItems.isNotEmpty()) {
      Button(
        onClick = onRetryMissed,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Practice ${uiState.missedItems.size} Missed Item(s)")
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      FilledTonalButton(onClick = onRestart, modifier = Modifier.weight(1f)) {
        Text("New Drill")
      }
      OutlinedButton(onClick = onDone, modifier = Modifier.weight(1f)) {
        Text("Back to Setup")
      }
    }

    if (uiState.missedItems.isNotEmpty()) {
      val colors = studyColors()
      Text(
        text = "Mistakes to Review",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      uiState.missedItems.forEach { record ->
        Card(
          modifier = Modifier.fillMaxWidth(),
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
                text = "${record.item.word.kanji} → ${record.item.form.title}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              JlptBadge(record.item.form.jlptLevel)
            }
            Text(
              text = "Answer: ${record.evaluation.expectedPrimary} (${record.evaluation.expectedKana})",
              style = MaterialTheme.typography.bodyMedium,
              color = colors.correct,
              fontWeight = FontWeight.SemiBold,
            )
            Text(
              text = "You typed: ${record.evaluation.userRawInput}",
              style = MaterialTheme.typography.bodySmall,
              color = colors.wrong,
            )
            Text(
              text = record.evaluation.ruleBreakdown,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun DisplayOptionsDialog(
  settings: DrillSettings,
  isDark: Boolean,
  onToggleDarkMode: (Boolean) -> Unit,
  onUpdate: (Boolean, Boolean, Boolean, Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  var darkMode by remember { mutableStateOf(isDark) }
  var showKanji by remember { mutableStateOf(settings.showKanji) }
  var showFurigana by remember { mutableStateOf(settings.showFurigana) }
  var showRomaji by remember { mutableStateOf(settings.showRomaji) }
  var autoConvert by remember { mutableStateOf(settings.autoConvertRomaji) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Display & Input Options") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OptionSwitchRow("Dark Mode", darkMode) {
          darkMode = it
          onToggleDarkMode(it)
        }
        OptionSwitchRow("Show Kanji", showKanji) { showKanji = it }
        OptionSwitchRow("Show Furigana / Kana", showFurigana) { showFurigana = it }
        OptionSwitchRow("Show Romaji", showRomaji) { showRomaji = it }
        OptionSwitchRow("Live Romaji → Kana Preview", autoConvert) { autoConvert = it }
      }
    },
    confirmButton = {
      TextButton(onClick = {
        onUpdate(showKanji, showFurigana, showRomaji, autoConvert)
        onDismiss()
      }) {
        Text("Apply")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}

@Composable
private fun OptionSwitchRow(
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
