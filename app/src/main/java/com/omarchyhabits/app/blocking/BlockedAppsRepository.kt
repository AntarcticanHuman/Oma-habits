package com.omarchyhabits.app.blocking

import android.content.Context
import android.content.SharedPreferences

const val BLOCKED_PREFS = "omarchy_blocked_apps"
const val KEY_BLOCKED_PACKAGES = "blocked_packages"

class BlockedAppsRepository(private val prefs: SharedPreferences) {
    companion object {
        fun get(context: Context): BlockedAppsRepository {
            val prefs = context.getSharedPreferences(BLOCKED_PREFS, Context.MODE_PRIVATE)
            return BlockedAppsRepository(prefs)
        }
    }

    val blockedPackages: Set<String>
        get() = prefs.getStringSet(KEY_BLOCKED_PACKAGES, hashSetOf<String>()) ?: hashSetOf()

    fun addBlockedPackage(packageName: String) {
        val current = blockedPackages.toMutableSet()
        current.add(packageName)
        prefs.edit().putStringSet(KEY_BLOCKED_PACKAGES, current).apply()
    }

    fun removeBlockedPackage(packageName: String) {
        val current = blockedPackages.toMutableSet()
        current.remove(packageName)
        prefs.edit().putStringSet(KEY_BLOCKED_PACKAGES, current).apply()
    }

    fun isBlocked(packageName: String): Boolean = blockedPackages.contains(packageName)

    fun clearAll() {
        prefs.edit().remove(KEY_BLOCKED_PACKAGES).apply()
    }
}
