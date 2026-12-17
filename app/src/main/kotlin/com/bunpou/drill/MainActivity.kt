package com.bunpou.drill

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bunpou.drill.data.SharedPreferencesThemeRepository
import com.bunpou.drill.ui.theme.BunpouDrillTheme
import com.bunpou.drill.ui.theme.resolveDarkTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    setContent {
      val themeRepository = remember { SharedPreferencesThemeRepository(applicationContext) }
      val themeMode by themeRepository.themeMode.collectAsStateWithLifecycle()
      val isDark = themeMode.resolveDarkTheme()

      LaunchedEffect(isDark) {
        enableEdgeToEdge(
          statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { isDark },
          navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { isDark },
        )
      }

      BunpouDrillTheme(darkTheme = isDark) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
          MainNavigation(
            themeMode = themeMode,
            onThemeModeChange = themeRepository::setThemeMode,
          )
        }
      }
    }
  }
}
