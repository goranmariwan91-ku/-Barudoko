package com.example.game

import android.content.Context

class LevelRepository(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadLevel(): Int {
        val raw = prefs.getInt(KEY_LEVEL, 1)
        return raw.coerceIn(1, MAX_LEVEL)
    }

    fun saveLevel(level: Int) {
        prefs.edit().putInt(KEY_LEVEL, level.coerceIn(1, MAX_LEVEL)).apply()
    }

    fun loadDarkThemeOverride(): Boolean? = when (prefs.getInt(KEY_THEME, THEME_SYSTEM)) {
        THEME_DARK -> true
        THEME_LIGHT -> false
        else -> null
    }

    fun saveDarkThemeOverride(darkTheme: Boolean?) {
        val value = when (darkTheme) {
            true -> THEME_DARK
            false -> THEME_LIGHT
            null -> THEME_SYSTEM
        }
        prefs.edit().putInt(KEY_THEME, value).apply()
    }

    companion object {
        private const val PREFS_NAME = "barudoko-v1"
        private const val KEY_LEVEL = "level"
        private const val KEY_THEME = "theme_override"
        private const val THEME_SYSTEM = 0
        private const val THEME_LIGHT = 1
        private const val THEME_DARK = 2
        private const val MAX_LEVEL = 100_000
    }
}
