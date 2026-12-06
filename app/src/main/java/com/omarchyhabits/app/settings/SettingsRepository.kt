package com.omarchyhabits.app.settings

import android.content.Context
import android.content.SharedPreferences

const val PREFS_NAME = "omarchy_habits_settings"

const val KEY_DARK_MODE = "dark_mode"
const val KEY_S_PEN_MODE = "s_pen_mode"
const val KEY_DEX_MODE = "dex_mode"

/**
 * Persists app-wide settings via SharedPreferences.
 * Settings: dark mode, S Pen mode, DeX mode.
 */
class SettingsRepository(private val prefs: SharedPreferences) {
    companion object {
        fun get(context: Context): SettingsRepository {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return SettingsRepository(prefs)
        }
    }

    var darkMode: Boolean
        get() = prefs.getBoolean(KEY_DARK_MODE, true)
        set(value) = prefs.edit().putBoolean(KEY_DARK_MODE, value).apply()

    var sPenMode: Boolean
        get() = prefs.getBoolean(KEY_S_PEN_MODE, false)
        set(value) = prefs.edit().putBoolean(KEY_S_PEN_MODE, value).apply()

    var dexMode: Boolean
        get() = prefs.getBoolean(KEY_DEX_MODE, false)
        set(value) = prefs.edit().putBoolean(KEY_DEX_MODE, value).apply()
}
