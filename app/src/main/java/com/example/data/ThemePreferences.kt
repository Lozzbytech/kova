package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.kovaDataStore by preferencesDataStore(name = "kova_preferences")

class ThemePreferences(private val context: Context) {

    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val notificationsKey = booleanPreferencesKey("notifications_enabled")

    val themeMode: Flow<ThemeMode> = context.kovaDataStore.data.map { prefs ->
        val raw = prefs[themeModeKey] ?: ThemeMode.SYSTEM.name
        runCatching { ThemeMode.valueOf(raw) }.getOrDefault(ThemeMode.SYSTEM)
    }

    val notificationsEnabled: Flow<Boolean> = context.kovaDataStore.data.map { prefs ->
        prefs[notificationsKey] ?: true
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.kovaDataStore.edit { prefs ->
            prefs[themeModeKey] = mode.name
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.kovaDataStore.edit { prefs ->
            prefs[notificationsKey] = enabled
        }
    }
}
