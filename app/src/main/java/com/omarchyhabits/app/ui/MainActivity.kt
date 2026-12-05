package com.omarchyhabits.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RectangleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
                    HabitsScreen()
                }
            }
        }
    }
}

@Composable
fun HabitsScreen() {
    val palette = OmarchyPalette()
    var habits by remember { mutableStateOf(listOf<HabitItem>()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var newHabitName by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Habits",
            style = MaterialTheme.typography.headlineMedium,
        )
        Divider(modifier = Modifier.padding(vertical = 12.dp))

        Row(
            modifier = Modifier.fillMaxWidth().height(100.dp),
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

        Divider(modifier = Modifier.padding(vertical = 12.dp))

        Text(
            text = "${habits.size} habit${if (habits.size != 1) "s" else ""}",
            style = MaterialTheme.typography.bodyMedium,
        )
        Divider(modifier = Modifier.padding(vertical = 12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
        ) {
            items(habits, key = { it.id }) { habit ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                ) {
                    Text(
                        text = if (habit.done) "✓" else "○",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (habit.done) Color(0xFF9ECE6A) else Color(0xFF565F89),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = habit.name,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = "${habit.targetValue} ${habit.unit}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF565F89),
                        )
                    }
                }
            }
        }

        Divider(modifier = Modifier.padding(vertical = 16.dp))

        Button(
            onClick = { showAddDialog = true },
        ) {
            Text("Add Habit")
        }

        if (showAddDialog) {
            AddHabitDialog(
                onDismiss = { showAddDialog = false },
                onSave = { name, target, unit ->
                    habits = habits + UiHabit(
                        id = System.currentTimeMillis(),
                        name = name,
                        targetValue = target.toIntOrNull() ?: 1,
                        unit = unit,
                        color = "#9ECE6A",
                    )
                    showAddDialog = false
                },
            )
        }
    }
}

private fun Int.formatTime(): String {
    val m = this / 60
    val s = this % 60
    return "${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
}

@Composable
fun AddHabitDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit,
) {
    val palette = OmarchyPalette()
    var name by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("1") }
    var unit by remember { mutableStateOf("count") }
    var color by remember { mutableStateOf("#9ECE6A") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = { onSave(name, target, unit) },
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        title = {
            Text("Add Habit", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(modifier = Modifier.width(320.dp)) {
                TextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Habit Name") },
                    placeholder = { Text("e.g. Walk 10,000 steps") },
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row {
                    TextField(
                        modifier = Modifier.weight(1f),
                        value = target,
                        onValueChange = { target = it },
                        label = { Text("Target") },
                        placeholder = { Text("1") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    TextField(
                        modifier = Modifier.width(100.dp),
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit") },
                        placeholder = { Text("count") },
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Color",
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    listOf(
                        "#9ECE6A" to "Green",
                        "#7AA2F7" to "Blue",
                        "#AD8EE6" to "Purple",
                        "#E0AF68" to "Yellow",
                        "#F7768E" to "Red",
                        "#449DAB" to "Cyan",
                    ).forEachIndexed { index, (hex, label) ->
                        val isSelected = color == hex
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color(hex))
                                .border(
                                    BorderStroke(
                                        1.dp,
                                        if (isSelected) Color.White else Color.Unspecified,
                                    ),
                                    shape = RectangleShape,
                                )
                                .clickable { color = hex },
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.align(Alignment.Center),
                            )
                        }
                        if (index < 5) {
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                    }
                }
            }
        },
    )
}

@Composable
fun BlocksScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Blocks",
            style = MaterialTheme.typography.headlineMedium,
        )
        Divider(modifier = Modifier.padding(vertical = 12.dp))

        Text(
            text = "App blocking coming soon!",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
fun AnalyticsScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Reports",
            style = MaterialTheme.typography.headlineMedium,
        )
        Divider(modifier = Modifier.padding(vertical = 12.dp))
        Text(
            text = "Analytics coming soon!",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
fun SettingsScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium,
        )
        Divider(modifier = Modifier.padding(vertical = 16.dp))

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                Text(
                    text = "Appearance",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.DarkMode,
                        contentDescription = "Theme",
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Dark Theme",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = "Omarchy-style dark interface",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = true,
                        onCheckedChange = {},
                    )
                }
            }
        }
    }
}

enum class Screen(val index: Int) {
    Habits(0), Blocks(1), Analytics(2), Settings(3)
}

data class UiHabit(
    val id: Long,
    val name: String,
    val targetValue: Int,
    val unit: String,
    val color: String,
    var done: Boolean = false,
)