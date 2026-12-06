package com.omarchyhabits.app.ui

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.omarchyhabits.app.habits.InMemoryHabitRepository
import com.omarchyhabits.app.settings.SettingsRepository
import com.omarchyhabits.app.settings.SettingsScreen

// Omarchy dark UI theme palette.
// Canvas:   #1A1B26
// Accent:   #9ECE6A (green)
private val OmarchyBackground = Color(0xFF1A1B26)
private val OmarchyAccent = Color(0xFF9ECE6A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OmarchyTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(
                        context = this@MainActivity,
                    )
                }
            }
        }
    }
}

@Composable
fun MainScreen(context: Context) {
    val settingsRepository = remember { SettingsRepository.get(context) }
    val showSettings = remember { mutableStateOf(false) }

    if (showSettings.value) {
        SettingsScreen(
            repository = settingsRepository,
            onBack = { showSettings.value = false },
        )
    } else {
        HabitsScreen(
            repository = InMemoryHabitRepository(),
            onSettingsClick = { showSettings.value = true },
        )
    }
}

@Composable
fun OmarchyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = OmarchyAccent,
            secondary = OmarchyAccent,
            background = OmarchyBackground,
            surface = OmarchyBackground,
        ),
        content = content
    )
}
