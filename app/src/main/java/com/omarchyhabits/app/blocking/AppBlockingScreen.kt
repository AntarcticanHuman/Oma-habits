package com.omarchyhabits.app.blocking

import android.content.Context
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
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * App blocking screen: list installed apps and toggle which are blocked.
 * Blocked apps are automatically returned-to-home by AppBlockerService
 * when they come to the foreground (service must be enabled in Accessibility settings).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBlockingScreen(
    context: Context,
    repository: BlockedAppsRepository,
    onBack: () -> Unit,
) {
    val packageManager: PackageManager = context.packageManager
    val apps by remember { mutableStateOf(loadInstalledApps(packageManager)) }

    val toggleBlock = { packageName: String, blocked: Boolean ->
        if (blocked) {
            repository.addBlockedPackage(packageName)
        } else {
            repository.removeBlockedPackage(packageName)
        }
    }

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
                                text = appInfo.packageName,
                            )
                            androidx.compose.material3.Text(
                                text = appInfo.packageName,
                            )
                        }
                        Checkbox(
                            checked = isBlocked,
                            onCheckedChange = { toggleBlock(appInfo.packageName, it) },
                            colors = androidx.compose.material3.CheckboxDefaults.colors(
                                checkedColor = MaterialTheme.colorScheme.primary,
                                uncheckedColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                            ),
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

private fun loadInstalledApps(packageManager: PackageManager): List<ApplicationInfo> {
    return packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
        .sortedBy { it.loadLabel(packageManager)?.toString() ?: "" }
}
