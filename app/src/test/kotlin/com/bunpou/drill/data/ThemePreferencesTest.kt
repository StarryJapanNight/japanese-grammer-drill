package com.bunpou.drill.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemePreferencesTest {

  @Test
  fun updatesThemeMode() {
    val repo = InMemoryThemePreferencesRepository()
    assertEquals(ThemeMode.SYSTEM, repo.themeMode.value)

    repo.setThemeMode(ThemeMode.DARK)
    assertEquals(ThemeMode.DARK, repo.themeMode.value)

    repo.setThemeMode(ThemeMode.LIGHT)
    assertEquals(ThemeMode.LIGHT, repo.themeMode.value)
  }
}
