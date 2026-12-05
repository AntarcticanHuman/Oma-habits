package com.omarchyhabits.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RectangleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.*
import kotlin.collections.mutableListOf

data class OmarchyPalette(
    val background: Color = Color(0xFF1A1B26),
    val surface: Color = Color(0xFF1F2230),
    val surface2: Color = Color(0xFF24283B),
    val foreground: Color = Color(0xFFC0CAF5),
    val darkForeground: Color = Color(0xFF565F89),
    val lightForeground: Color = Color(0xFF8B93B8),
    val accent: Color = Color(0xFF9ECE6A),
    val red: Color = Color(0xFFF7768E),
    val yellow: Color = Color(0xFFE0AF68),
    val blue: Color = Color(0xFF7AA2F7),
    val cyan: Color = Color(0xFF449DAB),
    val magenta: Color = Color(0xFFAD8EE6),
)

fun darkPalette() = OmarchyPalette()
fun lightPalette() = OmarchyPalette(
    background = Color(0xFFFAF5EE),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFF5EFE0),
    foreground = Color(0xFF100F0F),
    darkForeground = Color(0xFF5A554C),
    lightForeground = Color(0xFF8A857C),
    accent = Color(0xFF9ECE6A),
    red = Color(0xFF903C32),
    yellow = Color(0xFF856A00),
    blue = Color(0xFF1F5C8D),
    cyan = Color(0xFF2C6F7E),
    magenta = Color(0xFF8A4FAE),
)

@Composable
fun OmarchyTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) darkPalette() else lightPalette()
    val colorScheme = if (darkTheme) {
        androidx.compose.material3.darkColorScheme(
            primary = palette.accent,
            background = palette.background,
            surface = palette.surface,
        )
    } else {
        androidx.compose.material3.lightColorScheme(
            primary = palette.accent,
            background = palette.background,
            surface = palette.surface,
        )
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MaterialTheme.typography,
        content = content
    )
}

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OmarchyTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = OmarchyPalette().background,
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Text(
                            text = "Omarchy Habits",
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        Text(
                            text = "Earn your apps back",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            repeat(7) { day ->
                                repeat(22) { week ->
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .background(if ((day + week) % 3 == 0) palette.accent else Color(0xFF16161E)),
                                    )
                                }
                                Spacer(modifier = Modifier.width(2.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "No habits yet",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = "Tap 'Add Habit' to get started",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF565F89),
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { },
                        ) {
                            Text("Add Habit")
                        }
                    }
                }
            }
        }
    }
}
