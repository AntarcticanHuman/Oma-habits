package com.omarchyhabits.app.blocking

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.view.accessibility.AccessibilityEvent

/**
 * AccessibilityService that monitors window state changes and blocks apps
 * whose package names are in [BlockedAppsRepository].
 *
 * When a blocked app comes to the foreground, the service triggers a
 * block action (currently sends the user to home via an accessibility
 * global action, and logs the block event).
 */
class AppBlockerService : AccessibilityService() {
    private lateinit var repository: BlockedAppsRepository

    override fun onServiceConnected() {
        repository = BlockedAppsRepository.get(this)
        val info = serviceInfo
        if (info == null) {
            val newInfo = AccessibilityServiceInfo().apply {
                eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
                notificationTimeout = 100
            }
            serviceInfo = newInfo
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val packageName = event?.packageName?.toString() ?: return
        if (repository.isBlocked(packageName)) {
            // Block the app: return to home screen
            performGlobalAction(GLOBAL_ACTION_HOME)
        }
    }

    override fun onInterrupt() {
        // Service interrupted - nothing to clean up
    }

    companion object {
        /** True if the accessibility service is currently enabled. */
        fun isEnabled(context: Context): Boolean {
            val manager = context.getSystemService(Context.ACCESSIBILITY_SERVICE)
                as android.view.accessibility.AccessibilityManager
            return manager.getEnabledAccessibilityServiceList(
                AccessibilityServiceInfo.FEEDBACK_GENERIC
            ).any { it.id == "${context.packageName}/.blocking.AppBlockerService" }
        }

        /** Open the Android Accessibility settings page so the user can enable the service. */
        fun openSettings(context: Context) {
            val intent = android.content.Intent(
                android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS
            )
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }
}
