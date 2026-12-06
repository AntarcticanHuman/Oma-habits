package com.omarchyhabits.app.pomodoro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.cancel
import kotlinx.coroutines.Job

/**
 * Pomodoro timer screen: work/break sessions with start/pause/reset.
 * Default: 25 min work, 5 min break.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PomodoroTimerScreen(onBack: () -> Unit) {
    val workMinutes = remember { mutableStateOf(25) }
    val breakMinutes = remember { mutableStateOf(5) }
    val secondsRemaining = remember { mutableStateOf(workMinutes.value * 60) }
    val isRunning = remember { mutableStateOf(false) }
    val isWorkSession = remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    val job = remember { mutableStateOf<Job?>(null) }

    fun start() {
        if (isRunning.value) return
        isRunning.value = true
        job.value = scope.launch(Dispatchers.Default) {
            while (isActive && secondsRemaining.value > 0) {
                delay(1000)
                secondsRemaining.value = secondsRemaining.value - 1
            }
            if (secondsRemaining.value == 0 && isActive) {
                isWorkSession.value = !isWorkSession.value
                secondsRemaining.value = if (isWorkSession.value) workMinutes.value * 60 else breakMinutes.value * 60
                isRunning.value = false
            }
        }
    }

    fun pause() {
        isRunning.value = false
        job.value?.cancel()
        job.value = null
    }

    fun reset() {
        pause()
        secondsRemaining.value = if (isWorkSession.value) workMinutes.value * 60 else breakMinutes.value * 60
    }

    val totalSeconds = secondsRemaining.value
    val minutes = totalSeconds / 60
    val secs = totalSeconds % 60
    val displayTime = "${"%02d".format(minutes)}:${"%02d".format(secs)}"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Pomodoro Timer") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text(text = "Back")
                    }
                },
            )
        },
        modifier = Modifier.fillMaxSize(),
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = if (isWorkSession.value) "Work session" else "Break time",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp),
            )

            Text(
                text = displayTime,
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 24.dp),
            )

            TextButton(
                onClick = {
                    if (isRunning.value) pause() else start()
                },
            ) {
                Text(
                    text = if (isRunning.value) "Pause" else "Start",
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            TextButton(
                onClick = { reset() },
            ) {
                Text(
                    text = "Reset",
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Column(
                modifier = Modifier.padding(top = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Work: $workMinutes min   Break: $breakMinutes min",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                )
            }
        }
    }
}
