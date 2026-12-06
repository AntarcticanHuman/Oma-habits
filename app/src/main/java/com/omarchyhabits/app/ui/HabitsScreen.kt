package com.omarchyhabits.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import com.omarchyhabits.app.habits.Habit
import com.omarchyhabits.app.habits.HabitCompletion
import com.omarchyhabits.app.habits.HabitRepository
import com.omarchyhabits.app.habits.InMemoryHabitRepository
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Main habits screen: list of active habits with a per-day completion toggle.
 * Renders in the Omarchy dark theme (canvas #1A1B26, accent #9ECE6A).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreen(repository: HabitRepository = InMemoryHabitRepository()) {
    val habitsState = remember { mutableStateOf(listOf<Habit>()) }
    val completionsState = remember { mutableStateOf(mutableMapOf<String, HabitCompletion?>() ) }
    val today = LocalDate.now()
    val scope = rememberCoroutineScope()

    // Load habits + today's completions once from the suspend repository.
    LaunchedEffect(Unit) {
        val list = repository.getHabits()
        habitsState.value = list
        val map = list.associateBy({ it.id }) { repository.getCompletion(it.id, today) }
        completionsState.value = map.toMutableMap()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Omarchy Habits") },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* add-habit dialog placeholder */ },
                containerColor = MaterialTheme.colorScheme.primary,
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add habit",
                    tint = MaterialTheme.colorScheme.onPrimary,
                )
            }
        },
        modifier = Modifier.fillMaxSize(),
    ) { paddingValues ->
        androidx.compose.foundation.layout.Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            if (habitsState.value.isEmpty()) {
                Text(
                    text = "No habits yet — tap + to add one.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 48.dp),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(habitsState.value) { habit ->
                        val completed = completionsState.value[habit.id]?.value ?: 0 >= habit.targetValue
                        HabitRow(
                            habit = habit,
                            completed = completed,
                            onCompletedChanged = { completed ->
                                scope.launch {
                                    val value = if (completed) 0 else habit.targetValue
                                    repository.addOrUpdateCompletion(
                                        completionsState.value[habit.id]?.copy(value = value)
                                            ?: HabitCompletion(
                                                habitId = habit.id,
                                                date = today,
                                                value = value,
                                            ),
                                    )
                                    completionsState.value[habit.id] = completionsState.value[habit.id]?.copy(value = value)
                                        ?: HabitCompletion(habitId = habit.id, date = today, value = value)
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HabitRow(
    habit: Habit,
    completed: Boolean,
    onCompletedChanged: (Boolean) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clickable { onCompletedChanged(!completed) },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = habit.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${habit.targetType.name} target: ${habit.targetValue}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                )
            }
            Checkbox(
                checked = completed,
                onCheckedChange = { onCompletedChanged(it) },
                colors = androidx.compose.material3.CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                    uncheckedColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                ),
            )
        }
    }
}
