package com.bunpou.drill.ui.main

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.bunpou.drill.data.InMemoryStatsRepository
import com.bunpou.drill.domain.DrillSettings
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** UI tests for [com.bunpou.drill.ui.main.MainScreen]. */
class MainScreenTest {

  @get:Rule val composeTestRule = createAndroidComposeRule<ComponentActivity>()

  @Before
  fun setup() {
    composeTestRule.setContent {
      MainScreen(
        settings = DrillSettings(),
        statsRepository = InMemoryStatsRepository(),
        onSettingsChanged = {},
        onStartDrill = {},
      )
    }
  }

  @Test
  fun homeScreenShowsStartButton() {
    composeTestRule.onNodeWithText("Start Typing Drill").assertExists()
  }
}
