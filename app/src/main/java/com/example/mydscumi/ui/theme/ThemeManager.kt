package com.example.mydscumi.ui.theme

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

// DataStore for theme preference
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "theme_preferences")
private val THEME_KEY = booleanPreferencesKey("dark_theme")

// Extension function to toggle theme preference
suspend fun Context.toggleThemePreference() {
    val currentValue = dataStore.data.first()[THEME_KEY] ?: isSystemInDarkTheme()
    dataStore.edit { preferences ->
        preferences[THEME_KEY] = !currentValue
    }
}

// Function to get theme preference
suspend fun Context.getThemePreference(): Boolean {
    return dataStore.data.first()[THEME_KEY] ?: isSystemInDarkTheme()
}

// Helper function to check system theme
fun isSystemInDarkTheme(): Boolean {
    // This is a simplified version - in a real app, you'd check using LocalContext.current
    // For now, returning false to default to light mode
    return false
}