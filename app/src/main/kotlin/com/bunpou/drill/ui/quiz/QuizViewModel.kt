package com.bunpou.drill.ui.quiz

import androidx.lifecycle.ViewModel
import com.bunpou.drill.data.StatsRepository
import com.bunpou.drill.domain.AnswerEvaluation
import com.bunpou.drill.domain.ConjugationEngine
import com.bunpou.drill.domain.DrillGenerator
import com.bunpou.drill.domain.DrillItem
import com.bunpou.drill.domain.DrillSettings
import com.bunpou.drill.domain.RomajiConverter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MissedDrillRecord(
  val item: DrillItem,
  val evaluation: AnswerEvaluation,
)

data class QuizUiState(
  val settings: DrillSettings,
  val items: List<DrillItem>,
  val currentIndex: Int = 0,
  val userInput: String = "",
  val liveKanaPreview: String = "",
  val showHint: Boolean = false,
  val evaluation: AnswerEvaluation? = null,
  val sessionCorrectCount: Int = 0,
  val sessionAttemptedCount: Int = 0,
  val sessionStreak: Int = 0,
  val bestSessionStreak: Int = 0,
  val missedItems: List<MissedDrillRecord> = emptyList(),
  val isFinished: Boolean = false,
) {
  val currentItem: DrillItem?
    get() = items.getOrNull(currentIndex)

  val sentencePrefill: String
    get() = currentItem?.word?.sentencePrefix(settings.showKanji).orEmpty()

  val progressFraction: Float
    get() = if (items.isEmpty()) 0f else (currentIndex + if (evaluation != null) 1 else 0).toFloat() / items.size
}

class QuizViewModel(
  initialSettings: DrillSettings,
  private val statsRepository: StatsRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow(createInitialState(initialSettings))
  val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

  private fun createInitialState(settings: DrillSettings): QuizUiState {
    val weakIds = statsRepository.stats.value.weakestFormIds().map { it.formId }.toSet()
    val items = DrillGenerator.generateDrill(settings, weakFormIds = weakIds)
    val initialPrefill = items.firstOrNull()?.word?.sentencePrefix(settings.showKanji).orEmpty()
    return QuizUiState(
      settings = settings,
      items = items,
      userInput = initialPrefill,
    )
  }

  fun onInputChanged(value: String) {
    _uiState.update { state ->
      if (state.evaluation != null) return@update state
      val preview = computeLivePreview(state.settings, value)
      state.copy(userInput = value, liveKanaPreview = preview)
    }
  }

  fun resetInputToPrefix() {
    _uiState.update { state ->
      if (state.evaluation != null) return@update state
      state.copy(userInput = state.sentencePrefill, liveKanaPreview = "")
    }
  }

  fun toggleHint() {
    _uiState.update { it.copy(showHint = !it.showHint) }
  }

  fun updateDisplayOptions(
    showKanji: Boolean = _uiState.value.settings.showKanji,
    showFurigana: Boolean = _uiState.value.settings.showFurigana,
    showRomaji: Boolean = _uiState.value.settings.showRomaji,
    autoConvertRomaji: Boolean = _uiState.value.settings.autoConvertRomaji,
  ) {
    _uiState.update { state ->
      val oldPrefill = state.sentencePrefill
      val updated = state.settings.copy(
        showKanji = showKanji,
        showFurigana = showFurigana,
        showRomaji = showRomaji,
        autoConvertRomaji = autoConvertRomaji,
      )
      val newPrefill = state.currentItem?.word?.sentencePrefix(updated.showKanji).orEmpty()
      val nextInput = if (state.evaluation == null && state.userInput == oldPrefill) {
        newPrefill
      } else {
        state.userInput
      }
      val preview = computeLivePreview(updated, nextInput)
      state.copy(settings = updated, userInput = nextInput, liveKanaPreview = preview)
    }
  }

  fun submitAnswer() {
    val state = _uiState.value
    val item = state.currentItem ?: return
    if (state.evaluation != null || state.userInput.isBlank() || state.userInput.trim() == state.sentencePrefill.trim()) {
      return
    }

    val eval = ConjugationEngine.evaluateAnswer(item, state.userInput)
    statsRepository.recordAttempt(item.form.id, eval.isCorrect)

    val nextStreak = if (eval.isCorrect) state.sessionStreak + 1 else 0
    val nextMissed = if (eval.isCorrect) {
      state.missedItems
    } else {
      state.missedItems + MissedDrillRecord(item, eval)
    }

    _uiState.update {
      it.copy(
        evaluation = eval,
        sessionAttemptedCount = it.sessionAttemptedCount + 1,
        sessionCorrectCount = it.sessionCorrectCount + if (eval.isCorrect) 1 else 0,
        sessionStreak = nextStreak,
        bestSessionStreak = maxOf(it.bestSessionStreak, nextStreak),
        missedItems = nextMissed,
      )
    }
  }

  fun nextQuestion() {
    _uiState.update { state ->
      val nextIdx = state.currentIndex + 1
      if (nextIdx >= state.items.size) {
        state.copy(isFinished = true, evaluation = null, userInput = "", liveKanaPreview = "", showHint = false)
      } else {
        val nextPrefill = state.items[nextIdx].word.sentencePrefix(state.settings.showKanji)
        state.copy(
          currentIndex = nextIdx,
          userInput = nextPrefill,
          liveKanaPreview = "",
          showHint = false,
          evaluation = null,
        )
      }
    }
  }

  fun retryMissedItems() {
    val state = _uiState.value
    val retryItems = state.missedItems.map { it.item }.distinctBy { "${it.word.id}_${it.form.id}" }
    if (retryItems.isEmpty()) return
    val initialPrefill = retryItems.first().word.sentencePrefix(state.settings.showKanji)
    _uiState.value = QuizUiState(
      settings = state.settings,
      items = retryItems,
      userInput = initialPrefill,
    )
  }

  fun restartFullQuiz() {
    _uiState.value = createInitialState(_uiState.value.settings)
  }

  private fun computeLivePreview(settings: DrillSettings, value: String): String =
    if (settings.autoConvertRomaji && RomajiConverter.containsLatinLetters(value)) {
      RomajiConverter.toHiragana(value, commitTrailingN = false)
    } else {
      ""
    }
}
