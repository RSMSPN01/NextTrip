package com.example.nexttrip.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import java.io.IOException
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

enum class ThemeMode { System, Light, Dark }

private val Context.dataStore by preferencesDataStore("settings")
private val THEME_KEY = stringPreferencesKey("theme_mode")

@Singleton
class SettingsRepository @Inject constructor(@ApplicationContext private val context: Context) {
    val themeMode: Flow<ThemeMode> = context.dataStore.data.catch { if (it is IOException) emit(emptyPreferences()) else throw it }.map { prefs ->
        ThemeMode.entries.firstOrNull { it.name == prefs[THEME_KEY] } ?: ThemeMode.System
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[THEME_KEY] = mode.name }
    }
}
