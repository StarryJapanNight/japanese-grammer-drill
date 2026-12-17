package com.bunpou.drill.data

import android.content.Context
import android.content.SharedPreferences
import com.bunpou.drill.domain.GrammarCatalog
import com.bunpou.drill.domain.JlptLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class FormProgress(
  val formId: String,
  val attempts: Int,
  val correct: Int,
) {
  val accuracyPercent: Int
    get() = if (attempts == 0) 0 else (correct * 100) / attempts
}

data class UserStatsSnapshot(
  val totalAttempts: Int = 0,
  val totalCorrect: Int = 0,
  val currentStreak: Int = 0,
  val bestStreak: Int = 0,
  val formProgress: Map<String, FormProgress> = emptyMap(),
) {
  val overallAccuracyPercent: Int
    get() = if (totalAttempts == 0) 0 else (totalCorrect * 100) / totalAttempts

  fun accuracyForLevel(level: JlptLevel): Pair<Int, Int> {
    val formIds = GrammarCatalog.allForms.filter { it.jlptLevel == level }.map { it.id }.toSet()
    var attempts = 0
    var correct = 0
    for (id in formIds) {
      val fp = formProgress[id] ?: continue
      attempts += fp.attempts
      correct += fp.correct
    }
    return correct to attempts
  }

  fun weakestFormIds(limit: Int = 8): List<FormProgress> =
    formProgress.values
      .filter { it.attempts > 0 && it.accuracyPercent < 85 }
      .sortedWith(compareBy<FormProgress> { it.accuracyPercent }.thenByDescending { it.attempts })
      .take(limit)
}

interface StatsRepository {
  val stats: StateFlow<UserStatsSnapshot>
  fun recordAttempt(formId: String, isCorrect: Boolean)
  fun resetStats()
}

class InMemoryStatsRepository : StatsRepository {
  private val _stats = MutableStateFlow(UserStatsSnapshot())
  override val stats: StateFlow<UserStatsSnapshot> = _stats.asStateFlow()

  override fun recordAttempt(formId: String, isCorrect: Boolean) {
    val cur = _stats.value
    val nextStreak = if (isCorrect) cur.currentStreak + 1 else 0
    val prevForm = cur.formProgress[formId] ?: FormProgress(formId, 0, 0)
    val updatedForm = prevForm.copy(
      attempts = prevForm.attempts + 1,
      correct = prevForm.correct + if (isCorrect) 1 else 0,
    )
    _stats.value = cur.copy(
      totalAttempts = cur.totalAttempts + 1,
      totalCorrect = cur.totalCorrect + if (isCorrect) 1 else 0,
      currentStreak = nextStreak,
      bestStreak = maxOf(cur.bestStreak, nextStreak),
      formProgress = cur.formProgress + (formId to updatedForm),
    )
  }

  override fun resetStats() {
    _stats.value = UserStatsSnapshot()
  }
}

class SharedPreferencesStatsRepository(context: Context) : StatsRepository {

  private val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private val _stats = MutableStateFlow(load())
  override val stats: StateFlow<UserStatsSnapshot> = _stats.asStateFlow()

  override fun recordAttempt(formId: String, isCorrect: Boolean) {
    val cur = _stats.value
    val nextStreak = if (isCorrect) cur.currentStreak + 1 else 0
    val prevForm = cur.formProgress[formId] ?: FormProgress(formId, 0, 0)
    val updatedForm = prevForm.copy(
      attempts = prevForm.attempts + 1,
      correct = prevForm.correct + if (isCorrect) 1 else 0,
    )
    val next = cur.copy(
      totalAttempts = cur.totalAttempts + 1,
      totalCorrect = cur.totalCorrect + if (isCorrect) 1 else 0,
      currentStreak = nextStreak,
      bestStreak = maxOf(cur.bestStreak, nextStreak),
      formProgress = cur.formProgress + (formId to updatedForm),
    )
    _stats.value = next
    save(next, formId, updatedForm)
  }

  override fun resetStats() {
    prefs.edit().clear().apply()
    _stats.value = UserStatsSnapshot()
  }

  private fun load(): UserStatsSnapshot {
    val totalAttempts = prefs.getInt(KEY_TOTAL_ATTEMPTS, 0)
    val totalCorrect = prefs.getInt(KEY_TOTAL_CORRECT, 0)
    val currentStreak = prefs.getInt(KEY_CURRENT_STREAK, 0)
    val bestStreak = prefs.getInt(KEY_BEST_STREAK, 0)
    val formMap = mutableMapOf<String, FormProgress>()
    for (form in GrammarCatalog.allForms) {
      val attempts = prefs.getInt("$KEY_FORM_ATTEMPTS_PREFIX${form.id}", 0)
      val correct = prefs.getInt("$KEY_FORM_CORRECT_PREFIX${form.id}", 0)
      if (attempts > 0) {
        formMap[form.id] = FormProgress(form.id, attempts, correct)
      }
    }
    return UserStatsSnapshot(
      totalAttempts = totalAttempts,
      totalCorrect = totalCorrect,
      currentStreak = currentStreak,
      bestStreak = bestStreak,
      formProgress = formMap,
    )
  }

  private fun save(snapshot: UserStatsSnapshot, formId: String, formProgress: FormProgress) {
    prefs.edit()
      .putInt(KEY_TOTAL_ATTEMPTS, snapshot.totalAttempts)
      .putInt(KEY_TOTAL_CORRECT, snapshot.totalCorrect)
      .putInt(KEY_CURRENT_STREAK, snapshot.currentStreak)
      .putInt(KEY_BEST_STREAK, snapshot.bestStreak)
      .putInt("$KEY_FORM_ATTEMPTS_PREFIX$formId", formProgress.attempts)
      .putInt("$KEY_FORM_CORRECT_PREFIX$formId", formProgress.correct)
      .apply()
  }

  companion object {
    private const val PREFS_NAME = "bunpou_drill_stats"
    private const val KEY_TOTAL_ATTEMPTS = "total_attempts"
    private const val KEY_TOTAL_CORRECT = "total_correct"
    private const val KEY_CURRENT_STREAK = "current_streak"
    private const val KEY_BEST_STREAK = "best_streak"
    private const val KEY_FORM_ATTEMPTS_PREFIX = "form_att_"
    private const val KEY_FORM_CORRECT_PREFIX = "form_cor_"
  }
}
