package com.bunpou.drill.ui.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bunpou.drill.R
import com.bunpou.drill.data.StatsRepository
import com.bunpou.drill.data.ThemeMode
import com.bunpou.drill.domain.DrillSettings
import com.bunpou.drill.domain.WordType
import com.bunpou.drill.ui.home.HomeScreen
import com.bunpou.drill.ui.reference.ReferenceScreen
import com.bunpou.drill.ui.stats.StatsScreen
import com.bunpou.drill.ui.theme.LocalIsDarkTheme

private enum class MainTab(val label: String) {
  DRILL("Drill"),
  REFERENCE("Reference"),
  STATS("Progress"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
  settings: DrillSettings,
  statsRepository: StatsRepository,
  onSettingsChanged: (DrillSettings) -> Unit,
  onStartDrill: (DrillSettings) -> Unit,
  modifier: Modifier = Modifier,
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  onThemeModeChange: (ThemeMode) -> Unit = {},
) {
  var currentTab by rememberSaveable { mutableStateOf(MainTab.DRILL) }
  val stats by statsRepository.stats.collectAsStateWithLifecycle()
  val isDark = LocalIsDarkTheme.current

  Scaffold(
    modifier = modifier,
    topBar = {
      CenterAlignedTopAppBar(
        title = {
          Text(
            text = when (currentTab) {
              MainTab.DRILL -> stringResource(R.string.app_name)
              MainTab.REFERENCE -> "Grammar & Charts"
              MainTab.STATS -> "Your Progress"
            },
            fontWeight = FontWeight.Bold,
          )
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface,
          titleContentColor = MaterialTheme.colorScheme.primary,
        ),
        actions = {
          IconButton(
            onClick = {
              onThemeModeChange(if (isDark) ThemeMode.LIGHT else ThemeMode.DARK)
            },
          ) {
            Icon(
              imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
              contentDescription = if (isDark) "Switch to Light Mode" else "Switch to Dark Mode",
            )
          }
        },
      )
    },
    bottomBar = {
      NavigationBar {
        NavigationBarItem(
          selected = currentTab == MainTab.DRILL,
          onClick = { currentTab = MainTab.DRILL },
          icon = { Icon(Icons.Filled.EditNote, contentDescription = null) },
          label = { Text(MainTab.DRILL.label) },
        )
        NavigationBarItem(
          selected = currentTab == MainTab.REFERENCE,
          onClick = { currentTab = MainTab.REFERENCE },
          icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null) },
          label = { Text(MainTab.REFERENCE.label) },
        )
        NavigationBarItem(
          selected = currentTab == MainTab.STATS,
          onClick = { currentTab = MainTab.STATS },
          icon = { Icon(Icons.Filled.BarChart, contentDescription = null) },
          label = { Text(MainTab.STATS.label) },
        )
      }
    },
  ) { innerPadding ->
    when (currentTab) {
      MainTab.DRILL -> HomeScreen(
        settings = settings,
        stats = stats,
        onSettingsChanged = onSettingsChanged,
        onStartDrill = onStartDrill,
        modifier = Modifier.padding(innerPadding),
      )
      MainTab.REFERENCE -> ReferenceScreen(
        onDrillForm = { form ->
          onStartDrill(
            settings.copy(
              selectedLevels = setOf(form.jlptLevel),
              selectedWordTypes = WordType.entries.toSet(),
              selectedFormIds = setOf(form.id),
              weakSpotsOnly = false,
              questionCount = 10,
            ),
          )
        },
        modifier = Modifier.padding(innerPadding),
      )
      MainTab.STATS -> StatsScreen(
        stats = stats,
        onDrillWeakForms = {
          onStartDrill(
            settings.copy(
              weakSpotsOnly = true,
              selectedFormIds = emptySet(),
              questionCount = 15,
            ),
          )
        },
        onResetStats = statsRepository::resetStats,
        modifier = Modifier.padding(innerPadding),
      )
    }
  }
}
