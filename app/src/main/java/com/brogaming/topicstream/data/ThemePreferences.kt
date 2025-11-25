package com.brogaming.topicstream.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

enum class AppTheme(val value: Int) {
    LIGHT(0), DARK(1), SYSTEM(2);
    companion object {
        fun fromValue(value: Int) = entries.find { it.value == value } ?: SYSTEM
    }
}

private val Context.dataStore by preferencesDataStore(name = "settings")

class ThemePreferences(private val context: Context) {
    private val THEME_KEY = intPreferencesKey("app_theme")

    val themeFlow = context.dataStore.data.map { prefs ->
        AppTheme.fromValue(prefs[THEME_KEY] ?: AppTheme.SYSTEM.value)
    }

    suspend fun saveTheme(theme: AppTheme) {
        context.dataStore.edit { prefs ->
            prefs[THEME_KEY] = theme.value
        }
    }
}
