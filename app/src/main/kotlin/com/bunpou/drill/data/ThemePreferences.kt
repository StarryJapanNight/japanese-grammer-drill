package com.bunpou.drill.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode(val label: String) {
  SYSTEM("System"),
  LIGHT("Light"),
  DARK("Dark"),
}

interface ThemePreferencesRepository {
  val themeMode: StateFlow<ThemeMode>
  fun setThemeMode(mode: ThemeMode)
}

class InMemoryThemePreferencesRepository(
  initial: ThemeMode = ThemeMode.SYSTEM,
) : ThemePreferencesRepository {
  private val _themeMode = MutableStateFlow(initial)
  override val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

  override fun setThemeMode(mode: ThemeMode) {
    _themeMode.value = mode
  }
}

class SharedPreferencesThemeRepository(context: Context) : ThemePreferencesRepository {
  private val prefs =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private val _themeMode = MutableStateFlow(load())
  override val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

  override fun setThemeMode(mode: ThemeMode) {
    _themeMode.value = mode
    prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
  }

  private fun load(): ThemeMode {
    val saved = prefs.getString(KEY_THEME_MODE, null)
    return ThemeMode.entries.firstOrNull { it.name == saved } ?: ThemeMode.SYSTEM
  }

  companion object {
    private const val PREFS_NAME = "bunpou_drill_prefs"
    private const val KEY_THEME_MODE = "theme_mode"
  }
}
