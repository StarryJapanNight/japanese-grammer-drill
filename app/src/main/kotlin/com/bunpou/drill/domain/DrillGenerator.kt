package com.bunpou.drill.domain

import kotlin.random.Random

object DrillGenerator {

  fun generateDrill(
    settings: DrillSettings,
    weakFormIds: Set<String> = emptySet(),
    random: Random = Random.Default,
  ): List<DrillItem> {
    val activeLevels = settings.selectedLevels.ifEmpty { JlptLevel.entries.toSet() }
    val activeWordTypes = settings.selectedWordTypes.ifEmpty { WordType.entries.toSet() }

    val candidateForms = GrammarCatalog.allForms.filter { form ->
      val levelOk = form.jlptLevel in activeLevels
      val explicitOk = settings.selectedFormIds.isEmpty() || form.id in settings.selectedFormIds
      val weakOk = !settings.weakSpotsOnly || weakFormIds.isEmpty() || form.id in weakFormIds
      levelOk && explicitOk && weakOk
    }.ifEmpty {
      GrammarCatalog.allForms.filter { it.jlptLevel in activeLevels }
    }.ifEmpty {
      GrammarCatalog.allForms
    }

    val candidateWords = VocabularyCatalog.allWords.filter { word ->
      word.wordType in activeWordTypes && word.jlptLevel in activeLevels
    }.ifEmpty {
      VocabularyCatalog.allWords.filter { it.wordType in activeWordTypes }
    }.ifEmpty {
      VocabularyCatalog.allWords
    }

    val pairs = mutableListOf<Pair<VocabWord, GrammarForm>>()
    for (form in candidateForms) {
      for (word in candidateWords) {
        if (ConjugationEngine.canConjugate(word, form)) {
          pairs.add(word to form)
        }
      }
    }

    // Fallback if selected word types & forms had zero overlap
    if (pairs.isEmpty()) {
      for (form in candidateForms) {
        for (word in VocabularyCatalog.allWords) {
          if (ConjugationEngine.canConjugate(word, form)) {
            pairs.add(word to form)
          }
        }
      }
    }

    // Prioritize weak forms slightly when weakSpotsOnly is false, or shuffle evenly
    val shuffled = pairs.shuffled(random)
    val selectedPairs = if (settings.questionCount <= 0) {
      shuffled.take(30)
    } else if (shuffled.size >= settings.questionCount) {
      // Spread across forms so we don't repeat the same form consecutively when avoidable
      val result = mutableListOf<Pair<VocabWord, GrammarForm>>()
      val pool = shuffled.toMutableList()
      var lastFormId: String? = null
      while (result.size < settings.questionCount && pool.isNotEmpty()) {
        val nextIndex = pool.indexOfFirst { it.second.id != lastFormId }.takeIf { it >= 0 } ?: 0
        val picked = pool.removeAt(nextIndex)
        result.add(picked)
        lastFormId = picked.second.id
      }
      result
    } else {
      val repeated = mutableListOf<Pair<VocabWord, GrammarForm>>()
      while (repeated.size < settings.questionCount) {
        repeated.addAll(shuffled)
      }
      repeated.take(settings.questionCount)
    }

    return selectedPairs.map { (word, form) ->
      DrillItem(
        word = word,
        form = form,
        result = ConjugationEngine.conjugate(word, form),
      )
    }
  }
}
