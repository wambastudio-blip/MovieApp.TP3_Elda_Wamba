package com.example.movieapp.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserPreferences(private val context: Context) {

    companion object {
        val DARK_MODE            = booleanPreferencesKey("dark_mode")
        val SHOW_FAVORITES_ONLY  = booleanPreferencesKey("show_favorites_only")
    }

    val isDarkMode: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[DARK_MODE] ?: false }

    val showFavoritesOnly: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[SHOW_FAVORITES_ONLY] ?: false }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[DARK_MODE] = enabled }
    }

    suspend fun setShowFavoritesOnly(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[SHOW_FAVORITES_ONLY] = enabled }
    }
}