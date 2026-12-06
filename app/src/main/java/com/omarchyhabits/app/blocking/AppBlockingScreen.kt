package com.omarchyhabits.app.blocking

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * App blocking screen: lists launchable apps and toggles which are blocked.
 * Shows a prompt to enable the AccessibilityService if it isn't already.
 * Blocked apps are returned-to-home by AppBlockerService when they open.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBlockingScreen(
    context: Context,
    repository: BlockedAppsRepository,
    onBack: () -> Unit,
) {
    val packageManager: PackageManager = context.packageManager
    val apps by remember { mutableStateOf(loadLaunchableApps(packageManager)) }
    val serviceEnabled = remember { mutableStateOf(AppBlockerService.isEnabled(context)) }

    // Re-check accessibility service state when screen appears or resumes
    LaunchedEffect(Unit) {
        serviceEnabled.value = AppBlockerService.isEnabled(context)
    }

    val showEnableDialog = !serviceEnabled.value

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "App Blocking") },
            )
        },
        modifier = Modifier.fillMaxSize(),
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            if (showEnableDialog) {
                androidx.compose.material3.Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Text(
                            text = "Accessibility service needed",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                        Text(
                            text = "Omarchy Habits needs the AccessibilityService enabled to block apps. " +
                                   "Go to Settings > Accessibility > Installed apps > Omarchy Habits and turn it on.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            modifier = Modifier.padding(bottom = 16.dp),
                        )
                        Button(
                            onClick = { AppBlockerService.openSettings(context) },
                        ) {
                            Text(text = "Open Accessibility Settings")
                        }
                    }
                }
            }

            Text(
                text = "Select apps to block. When a blocked app opens, Omarchy Habits returns you to the home screen.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 16.dp),
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(apps) { appInfo ->
                    val isBlocked = repository.isBlocked(appInfo.packageName)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // App icon placeholder: colored square
                        androidx.compose.material3.Surface(
                            color = appColor(appInfo.packageName),
                            modifier = Modifier.size(20.dp),
                        ) {}
                        Column(
                            modifier = Modifier.weight(1f).padding(start = 12.dp),
                        ) {
                            androidx.compose.material3.Text(
                                text = appInfo.loadLabel(packageManager)?.toString()
                                    ?: appInfo.packageName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                            androidx.compose.material3.Text(
                                text = appInfo.packageName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                maxLines = 1,
                            )
                        }
                        Checkbox(
                            checked = isBlocked,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    repository.addBlockedPackage(appInfo.packageName)
                                } else {
                                    repository.removeBlockedPackage(appInfo.packageName)
                                }
                            },
                            colors = androidx.compose.material3.CheckboxDefaults.colors(
                                checkedColor = MaterialTheme.colorScheme.primary,
                                uncheckedColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                            ),
                            enabled = serviceEnabled.value,
                        )
                    }
                }
            }
        }
    }
}

private fun appColor(packageName: String): Color {
    val hash = packageName.hashCode().toInt() and 0x00FFFFFF
    return Color(0xFF000000L or hash.toLong())
}

private fun loadLaunchableApps(packageManager: PackageManager): List<ApplicationInfo> {
    val intent = Intent(Intent.ACTION_MAIN, null)
    intent.addCategory(Intent.CATEGORY_LAUNCHER)
    return packageManager.queryIntentActivities(intent, 0)
        .mapNotNull { it.activityInfo.applicationInfo }
        .distinctBy { it.packageName }
        .sortedBy { it.loadLabel(packageManager)?.toString() ?: "" }
}
