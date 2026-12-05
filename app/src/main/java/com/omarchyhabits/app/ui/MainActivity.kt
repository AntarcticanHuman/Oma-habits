package com.omarchyhabits.app.ui

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.*
import kotlin.collections.mutableListOf

data class UiHabit(
    val id: Long,
    val name: String,
    val targetValue: Int,
    val unit: String,
    val color: String,
    var done: Boolean = false,
    val groupName: String? = null,
)

data class UiBlock(
    val id: Long,
    val name: String,
    val habitMode: String,
    val requiredCount: Int,
    val isScheduled: Boolean = false,
    val scheduleTimeWindow: String? = null,
    val isLocationBased: Boolean = false,
    val locationName: String? = null,
)

data class UiApp(
    val name: String,
    val packageName: String,
)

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

@Composable
fun OmarchyHabitsApp() {
    var selectedScreen by remember { mutableStateOf(Screen.Habits) }
    var pomodoroActive by remember { mutableStateOf(false) }
    var pomodoroSeconds by remember { mutableStateOf(25 * 60) }
    var accessibilityEnabled by remember { mutableStateOf(false) }
    var showAccessibilityDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        checkAccessibility()
    }

    fun checkAccessibility() {
        val settings = context.contentResolver
        val isEnabled = Settings.Secure.getInt(settings, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, 0) != 0
        val isOmarchyEnabled = Settings.Secure.getString(settings, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?.contains("com.omarchyhabits.app") ?: false
        accessibilityEnabled = isEnabled && isOmarchyEnabled
        if (!accessibilityEnabled) {
            showAccessibilityDialog = true
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        when (selectedScreen) {
            Screen.Habits -> HabitsScreen(
                pomodoroActive = pomodoroActive,
                pomodoroSeconds = pomodoroSeconds,
                onTogglePomodoro = { pomodoroActive = !pomodoroActive },
                onResetPomodoro = { pomodoroActive = false; pomodoroSeconds = 25 * 60 },
            )
            Screen.Blocks -> BlocksScreen()
            Screen.Analytics -> AnalyticsScreen()
            Screen.Settings -> SettingsScreen()
        }

        BottomNavigation(
            selectedItemId = selectedScreen.index,
            onItemClick = { selectedScreen = Screen.values()[it] },
        ) {
            BottomNavigationItem(
                icon = { Icon(Icons.Default.Checklist, contentDescription = "Habits") },
                label = { Text("Habits") },
                selected = selectedScreen == Screen.Habits,
                onClick = {},
            )
            BottomNavigationItem(
                icon = { Icon(Icons.Default.Block, contentDescription = "Blocks") },
                label = { Text("Blocks") },
                selected = selectedScreen == Screen.Blocks,
                onClick = {},
            )
            BottomNavigationItem(
                icon = { Icon(Icons.Default.BarChart, contentDescription = "Reports") },
                label = { Text("Reports") },
                selected = selectedScreen == Screen.Analytics,
                onClick = {},
            )
            BottomNavigationItem(
                icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                label = { Text("Settings") },
                selected = selectedScreen == Screen.Settings,
                onClick = {},
            )
        }
    }

    if (showAccessibilityDialog) {
        AlertDialog(
            onDismissRequest = { showAccessibilityDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        showAccessibilityDialog = false
                        val intent = android.content.Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                        context.startActivity(intent)
                    },
                ) {
                    Text("Open Settings")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAccessibilityDialog = false }) {
                    Text("Skip")
                }
            },
            title = {
                Text("Accessibility Permission Required")
            },
            text = {
                Column(modifier = Modifier.width(320.dp)) {
                    Text(
                        text = "Omarchy Habits needs Accessibility permission to block distracting apps when your habits aren't complete. Please enable it in Settings.",
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Settings → Accessibility → Installed apps → Omarchy Habits → Turn ON",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF565F89),
                    )
                }
            },
        )
    }
}

enum class Screen(val index: Int) {
    Habits(0), Blocks(1), Analytics(2), Settings(3)
}

@Composable
fun HabitsScreen(
    pomodoroActive: Boolean,
    pomodoroSeconds: Int,
    onTogglePomodoro: () -> Unit,
    onResetPomodoro: () -> Unit,
) {
    val palette = OmarchyPalette()
    var habits by remember { mutableStateOf(listOf<UiHabit>()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var newHabitName by remember { mutableStateOf("") }
    var newHabitTarget by remember { mutableStateOf("1") }
    var newHabitUnit by remember { mutableStateOf("count") }
    var newHabitColor by remember { mutableStateOf("#9ECE6A") }
    var useGroup by remember { mutableStateOf(false) }
    var groupName by remember { mutableStateOf("") }
    var groupLogic by remember { mutableStateOf("ANY_ONE") }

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

        val total = habits.size
        val doneToday = habits.count { it.done }

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "$doneToday / $total complete today",
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .background(if (doneToday == total && total > 0) Color(0xFF9ECE6A) else Color(0xFF414868))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    text = if (doneToday == total && total > 0) "All Complete" else "In Progress",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF0C0E10),
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }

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
                        val groupLabel = if (habit.groupName != null) "[${habit.groupName}]" else ""
                        Text(
                            text = "${habit.targetValue} ${habit.unit} $groupLabel",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF565F89),
                        )
                    }
                }
            }
        }

        Divider(modifier = Modifier.padding(vertical = 16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "⏱ Focus Session",
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${pomodoroSeconds / 60}:${pomodoroSeconds % 60}".padStart(5, '0'),
                style = MaterialTheme.typography.titleMedium,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Button(
                onClick = { onTogglePomodoro() },
            ) {
                Text(if (pomodoroActive) "Stop" else "Start")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { onResetPomodoro() },
            ) {
                Text("Reset")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { showAddDialog = true },
        ) {
            Text("Add Habit")
        }

        if (showAddDialog) {
            AddHabitDialog(
                onDismiss = { showAddDialog = false },
                onSave = { name, target, unit, type ->
                    habits = habits + UiHabit(
                        id = System.currentTimeMillis(),
                        name = name,
                        targetValue = target.toIntOrNull() ?: 1,
                        unit = unit,
                        color = newHabitColor,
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
    onSave: (String, String, String, String) -> Unit,
) {
    val palette = OmarchyPalette()
    var name by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("1") }
    var unit by remember { mutableStateOf("count") }
    var type by remember { mutableStateOf("MANUAL") }
    var color by remember { mutableStateOf("#9ECE6A") }
    var useGroup by remember { mutableStateOf(false) }
    var groupName by remember { mutableStateOf("") }
    var groupLogic by remember { mutableStateOf("ANY_ONE") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = { onSave(name, target, unit, type) },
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
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = useGroup,
                        onCheckedChange = { useGroup = it },
                    )
                    Text(
                        text = "Assign to habit group",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                if (useGroup) {
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = groupName,
                        onValueChange = { groupName = it },
                        label = { Text("Group Name") },
                        placeholder = { Text("e.g. Health") },
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Group Logic",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        listOf(
                            "ANY_ONE" to "OR (any one)",
                            "ALL" to "AND (all required)",
                        ).forEachIndexed { index, (logic, label) ->
                            val isSelected = groupLogic == logic
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (isSelected) palette.accent else Color.Unspecified)
                                    .border(
                                        BorderStroke(
                                            1.dp,
                                            if (isSelected) palette.accent else Color(0xFF414868),
                                        ),
                                        shape = RectangleShape,
                                    )
                                    .clickable { groupLogic = logic },
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.align(Alignment.Center),
                                )
                            }
                            if (index < 1) {
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                        }
                    }
                }
            }
        },
    )
}

@Composable
fun BlocksScreen() {
    val palette = OmarchyPalette()
    var showAddDialog by remember { mutableStateOf(false) }

    val installedApps by remember {
        mutableStateOf(
            listOf(
                UiApp("Instagram", "com.instagram.android"),
                UiApp("TikTok", "com.zhiliaoapp.musically"),
                UiApp("YouTube", "com.google.android.youtube"),
                UiApp("Reddit", "com.reddit.frontpage"),
                UiApp("Twitter / X", "com.twitter.android"),
                UiApp("Facebook", "com.facebook.katana"),
                UiApp("Snapchat", "com.snapchat.android"),
                UiApp("Discord", "com.discord"),
            )
        )
    }

    val blocks by remember {
        mutableStateOf(
            listOf(
                UiBlock(1, "Social Media", "ANY_ONE", 1),
                UiBlock(2, "Work Focus", "ALL", 2, isScheduled = true, scheduleTimeWindow = "09:00-17:00"),
                UiBlock(3, "Gym Focus", "ANY_ONE", 1, isLocationBased = true, locationName = "Gym"),
            )
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Blocked Apps",
            style = MaterialTheme.typography.headlineMedium,
        )
        Divider(modifier = Modifier.padding(vertical = 12.dp))

        Text(
            text = "All apps currently blocked by your habit blocks.",
            style = MaterialTheme.typography.bodyMedium,
        )

        Button(
            onClick = { showAddDialog = true },
        ) {
            Text("Add Block")
        }

        Divider(modifier = Modifier.padding(vertical = 12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
        ) {
            items(blocks, key = { it.id }) { block ->
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = block.name,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        if (block.isScheduled) {
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF449DAB))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = "SCHEDULED",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF0C0E10),
                                    modifier = Modifier.align(Alignment.Center),
                                )
                            }
                        }
                        if (block.isLocationBased) {
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFAD8EE6))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = "LOC: ${block.locationName ?: "?"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF0C0E10),
                                    modifier = Modifier.align(Alignment.Center),
                                )
                            }
                        }
                    }
                    Divider(modifier = Modifier.padding(vertical = 4.dp))
                }
            }
        }
    }

    if (showAddDialog) {
        BlockEditDialog(
            blockId = null,
            availableApps = installedApps,
            onDismiss = { showAddDialog = false },
            onSave = { block, selectedApps ->
                showAddDialog = false
            },
        )
    }
}

@Composable
fun BlockEditDialog(
    blockId: Long?,
    availableApps: List<UiApp>,
    onDismiss: () -> Unit,
    onSave: (UiBlock, List<String>) -> Unit,
) {
    val palette = OmarchyPalette()
    var blockName by remember { mutableStateOf("") }
    var selectedMode by remember { mutableStateOf("ANY_ONE") }
    var selectedApps by remember { mutableSetOf<String>() }
    var isScheduled by remember { mutableStateOf(false) }
    var scheduleTimeWindow by remember { mutableStateOf("") }
    var isLocationBased by remember { mutableStateOf(false) }
    var locationName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    val block = UiBlock(
                        id = blockId ?: System.currentTimeMillis(),
                        name = blockName,
                        habitMode = selectedMode,
                        requiredCount = 1,
                        isScheduled = isScheduled,
                        scheduleTimeWindow = if (isScheduled) scheduleTimeWindow.takeIf { it.isNotEmpty() } else null,
                        isLocationBased = isLocationBased,
                        locationName = if (isLocationBased) locationName.takeIf { it.isNotEmpty() } else null,
                    )
                    onSave(block, selectedApps.toList())
                    onDismiss()
                },
            ) {
                Text("Save Block")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        title = {
            Text("Add Block", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(modifier = Modifier.width(340.dp)) {
                TextField(
                    value = blockName,
                    onValueChange = { blockName = it },
                    label = { Text("Block Name") },
                    placeholder = { Text("e.g. Social Media Block") },
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Select Apps to Block",
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(modifier = Modifier.height(4.dp))
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(160.dp),
                ) {
                    items(availableApps, key = { it.packageName }) { app ->
                        val isChecked = selectedApps.contains(app.packageName)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    if (isChecked) {
                                        selectedApps.remove(app.packageName)
                                    } else {
                                        selectedApps.add(app.packageName)
                                    }
                                },
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .background(if (isChecked) palette.accent else Color(0xFF414868)),
                                ) {
                                    Text(
                                        text = if (isChecked) "✓" else "○",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF0C0E10),
                                        modifier = Modifier.align(Alignment.Center),
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = app.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                    Text(
                                        text = app.packageName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF565F89),
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = isScheduled,
                        onCheckedChange = { isScheduled = it },
                    )
                    Text(
                        text = "Scheduled block",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                if (isScheduled) {
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = scheduleTimeWindow,
                        onValueChange = { scheduleTimeWindow = it },
                        label = { Text("Time Window") },
                        placeholder = { Text("e.g. 09:00-17:00") },
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = isLocationBased,
                        onCheckedChange = { isLocationBased = it },
                    )
                    Text(
                        text = "Location-based block",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                if (isLocationBased) {
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = locationName,
                        onValueChange = { locationName = it },
                        label = { Text("Location Name") },
                        placeholder = { Text("e.g. Gym") },
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Mode",
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    listOf(
                        "ANY_ONE" to "Any One",
                        "ALL" to "All",
                        "ANY_TWO_OF_THREE" to "Any 2 of 3",
                    ).forEachIndexed { index, (mode, label) ->
                        val isSelected = selectedMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (isSelected) palette.accent else Color.Unspecified)
                                .border(
                                    BorderStroke(
                                        1.dp,
                                        if (isSelected) palette.accent else Color(0xFF414868),
                                    ),
                                    shape = RectangleShape,
                                )
                                .clickable { selectedMode = mode },
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.align(Alignment.Center),
                                )
                            }
                            if (index < 2) {
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                        }
                    }
                }
            }
        },
    )
}

@Composable
fun AnalyticsScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Reports",
            style = MaterialTheme.typography.headlineMedium,
        )
        Divider(modifier = Modifier.padding(vertical = 12.dp))

        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "App Usage This Week",
                    style = MaterialTheme.typography.bodySmall,
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                ) {
                    items(
                        listOf(
                            Pair("Social Media", "2.3h saved"),
                            Pair("Games", "1.1h saved"),
                            Pair("Streaming", "45m saved"),
                        ),
                        key = { it.first },
                    ) { (app, saved) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = app,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = saved,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF9ECE6A),
                            )
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Weekly Summary",
                    style = MaterialTheme.typography.bodySmall,
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                ) {
                    items(
                        listOf(
                            Pair("Habits Completed", "18 / 25"),
                            Pair("Focus Time", "12h 30m"),
                            Pair("Blocks Triggered", "6"),
                        ),
                        key = { it.first },
                    ) { (label, value) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = value,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Data",
                    style = MaterialTheme.typography.bodySmall,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(
                        onClick = { },
                    ) {
                        Text("Export Data (CSV)")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { },
                    ) {
                        Text("Backup / Restore")
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val palette = OmarchyPalette()
    var darkMode by remember { mutableStateOf(true) }
    var showAccessibilityDialog by remember { mutableStateOf(false) }
    var dexMode by remember { mutableStateOf(true) }
    var spenIntegration by remember { mutableStateOf(true) }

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
                        checked = darkMode,
                        onCheckedChange = { darkMode = it },
                    )
                }
            }
            item {
                Divider()
            }
            item {
                Text(
                    text = "Accessibility",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        .clickable { showAccessibilityDialog = true },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = "Accessibility",
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "App Blocking Access",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = "Required to block distracting apps",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Next",
                    )
                }
            }
            item {
                Divider()
            }
            item {
                Text(
                    text = "About",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "About",
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Omarchy Habits",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = "v1.0.0 · Free for personal use · Earn your apps back",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
    }

    if (showAccessibilityDialog) {
        AlertDialog(
            onDismissRequest = { showAccessibilityDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        showAccessibilityDialog = false
                        val intent = android.content.Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                        context.startActivity(intent)
                    },
                ) {
                    Text("Open Settings")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAccessibilityDialog = false }) {
                    Text("Cancel")
                }
            },
            title = {
                Text("Accessibility Permission")
            },
            text = {
                Column(modifier = Modifier.width(320.dp)) {
                    Text(
                        text = "Omarchy Habits needs access to your Accessibility service to block distracting apps until your habits are complete.",
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Go to Settings → Accessibility → Installed apps → Omarchy Habits → Turn on",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            },
        )
    }
}
