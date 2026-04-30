package com.codex.lanclipboard.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appSettingsDataStore by preferencesDataStore(name = "lan_clipboard_settings")

interface SettingsStoreContract {
    val settings: Flow<AppSettings>
    suspend fun updateServerUrl(value: String)
    suspend fun updatePresentationMode(enabled: Boolean)
}

class SettingsStore(
    private val context: Context
) : SettingsStoreContract {
    override val settings: Flow<AppSettings> =
        context.appSettingsDataStore.data.map { preferences ->
            AppSettings(
                serverUrl = preferences[ServerUrlKey] ?: AppSettings().serverUrl,
                presentationModeEnabled = preferences[PresentationModeKey] ?: false
            )
        }

    override suspend fun updateServerUrl(value: String) {
        context.appSettingsDataStore.edit { preferences ->
            preferences[ServerUrlKey] = value
        }
    }

    override suspend fun updatePresentationMode(enabled: Boolean) {
        context.appSettingsDataStore.edit { preferences ->
            preferences[PresentationModeKey] = enabled
        }
    }

    private companion object {
        val ServerUrlKey: Preferences.Key<String> = stringPreferencesKey("server_url")
        val PresentationModeKey: Preferences.Key<Boolean> = booleanPreferencesKey("presentation_mode")
    }
}
