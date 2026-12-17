package com.bunpou.drill

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.bunpou.drill.data.SharedPreferencesStatsRepository
import com.bunpou.drill.data.ThemeMode
import com.bunpou.drill.domain.DrillSettings
import com.bunpou.drill.ui.main.MainScreen
import com.bunpou.drill.ui.quiz.QuizScreen

@Composable
fun MainNavigation(
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  onThemeModeChange: (ThemeMode) -> Unit = {},
) {
  val context = LocalContext.current
  val statsRepository = remember(context) { SharedPreferencesStatsRepository(context) }
  var currentSettings by remember { mutableStateOf(DrillSettings()) }
  var activeQuizSettings by remember { mutableStateOf(DrillSettings()) }
  var nextSessionId by rememberSaveable { mutableLongStateOf(1L) }

  val backStack = rememberNavBackStack(Main)

  NavDisplay(
    backStack = backStack,
    onBack = {
      if (backStack.size > 1) {
        backStack.removeLastOrNull()
      }
    },
    entryProvider = { key: NavKey ->
      when (key) {
        is Main -> NavEntry(key) {
          MainScreen(
            settings = currentSettings,
            statsRepository = statsRepository,
            themeMode = themeMode,
            onThemeModeChange = onThemeModeChange,
            onSettingsChanged = { currentSettings = it },
            onStartDrill = { drillSettings ->
              activeQuizSettings = drillSettings
              val sessionId = nextSessionId++
              backStack.add(Quiz(sessionId = sessionId))
            },
          )
        }
        is Quiz -> NavEntry(key) {
          QuizScreen(
            sessionKey = "quiz_${key.sessionId}",
            settings = activeQuizSettings,
            statsRepository = statsRepository,
            themeMode = themeMode,
            onThemeModeChange = onThemeModeChange,
            onExit = {
              if (backStack.size > 1) {
                backStack.removeLastOrNull()
              }
            },
          )
        }
        else -> NavEntry(key) {}
      }
    },
  )
}
