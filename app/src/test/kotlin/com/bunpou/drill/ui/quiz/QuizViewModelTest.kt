package com.bunpou.drill.ui.quiz

import com.bunpou.drill.data.InMemoryStatsRepository
import com.bunpou.drill.domain.DrillSettings
import com.bunpou.drill.domain.JlptLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizViewModelTest {

  @Test
  fun quizFlowTracksCorrectAndMissedItemsAndRetries() {
    val statsRepo = InMemoryStatsRepository()
    val settings = DrillSettings(
      selectedLevels = setOf(JlptLevel.N5),
      questionCount = 2,
      autoConvertRomaji = true,
    )
    val vm = QuizViewModel(settings, statsRepo)

    val firstItem = vm.uiState.value.currentItem!!
    assertEquals(firstItem.word.sentencePrefix(showKanji = true), vm.uiState.value.userInput)
    vm.onInputChanged("${vm.uiState.value.sentencePrefill}wronganswer")
    vm.submitAnswer()

    val afterWrong = vm.uiState.value
    assertNotNull(afterWrong.evaluation)
    assertFalse(afterWrong.evaluation!!.isCorrect)
    assertEquals(1, afterWrong.missedItems.size)
    assertEquals(0, afterWrong.sessionStreak)
    assertEquals(1, statsRepo.stats.value.totalAttempts)
    assertEquals(0, statsRepo.stats.value.totalCorrect)

    vm.nextQuestion()
    val secondItem = vm.uiState.value.currentItem!!
    assertEquals(secondItem.word.sentencePrefix(showKanji = true), vm.uiState.value.userInput)
    vm.onInputChanged("${vm.uiState.value.sentencePrefill}${secondItem.result.romajiForm}")
    assertTrue(vm.uiState.value.liveKanaPreview.isNotBlank())
    vm.submitAnswer()

    val afterRight = vm.uiState.value
    assertTrue(afterRight.evaluation!!.isCorrect)
    assertEquals(1, afterRight.sessionStreak)
    assertEquals(2, statsRepo.stats.value.totalAttempts)
    assertEquals(1, statsRepo.stats.value.totalCorrect)

    vm.nextQuestion()
    assertTrue(vm.uiState.value.isFinished)

    vm.retryMissedItems()
    assertFalse(vm.uiState.value.isFinished)
    assertEquals(1, vm.uiState.value.items.size)
    assertEquals(firstItem.word.id, vm.uiState.value.currentItem!!.word.id)
    assertEquals(firstItem.word.sentencePrefix(showKanji = true), vm.uiState.value.userInput)
  }

  @Test
  fun drillingSpecificFormFiltersToOnlyThatForm() {
    val statsRepo = InMemoryStatsRepository()
    val settings = DrillSettings(
      selectedLevels = setOf(JlptLevel.N3),
      selectedFormIds = setOf("n3_tabakari"),
      questionCount = 10,
    )
    val vm = QuizViewModel(settings, statsRepo)
    assertEquals(10, vm.uiState.value.items.size)
    assertTrue(vm.uiState.value.items.all { it.form.id == "n3_tabakari" })
  }
}
