package com.example.demo_sanmarcosstore_lab8.data.session

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.example.demo_sanmarcosstore_lab8.data.remote.NetworkConstants
private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "fleet_session"
)

class SessionManager(
    private val context: Context
) {

    private companion object {

        val KEY_PROJECT_SLUG =
            stringPreferencesKey("project_slug")
        val KEY_IS_LOGGED_IN =
            booleanPreferencesKey("is_logged_in")

        val KEY_USERNAME =
            stringPreferencesKey("username")

        val KEY_ACCESS_TOKEN =
            stringPreferencesKey("access_token")

        val KEY_REFRESH_TOKEN =
            stringPreferencesKey("refresh_token")

        val KEY_DARK_MODE =
            booleanPreferencesKey("dark_mode")
    }

    val isLoggedIn: Flow<Boolean> =
        context.sessionDataStore.data.map { preferences ->
            preferences[KEY_IS_LOGGED_IN] ?: false
        }

    val currentUsername: Flow<String?> =
        context.sessionDataStore.data.map { preferences ->
            preferences[KEY_USERNAME]
        }

    val accessToken: Flow<String?> =
        context.sessionDataStore.data.map { preferences ->
            preferences[KEY_ACCESS_TOKEN]
        }

    val refreshToken: Flow<String?> =
        context.sessionDataStore.data.map { preferences ->
            preferences[KEY_REFRESH_TOKEN]
        }

    val isDarkMode: Flow<Boolean?> =
        context.sessionDataStore.data.map { preferences ->
            preferences[KEY_DARK_MODE]
        }

    val projectSlug: Flow<String> =
        context.sessionDataStore.data.map { preferences ->
            preferences[KEY_PROJECT_SLUG]
                ?: NetworkConstants.DEFAULT_PROJECT_SLUG
        }

    @SuppressLint("HardwareIds")
    fun getDeviceId(): String {
        return Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "unknown_device"
    }

    suspend fun setProjectSlug(
        projectSlug: String
    ) {
        context.sessionDataStore.edit { preferences ->
            preferences[KEY_PROJECT_SLUG] =
                projectSlug.trim()
        }
    }


    suspend fun login(
        username: String,
        access: String,
        refresh: String
    ) {
        context.sessionDataStore.edit { preferences ->
            preferences[KEY_IS_LOGGED_IN] = true
            preferences[KEY_USERNAME] = username
            preferences[KEY_ACCESS_TOKEN] = access
            preferences[KEY_REFRESH_TOKEN] = refresh
        }
    }

    suspend fun updateTokens(
        access: String,
        refresh: String
    ) {
        context.sessionDataStore.edit { preferences ->
            preferences[KEY_ACCESS_TOKEN] = access
            preferences[KEY_REFRESH_TOKEN] = refresh
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.sessionDataStore.edit { preferences ->
            preferences[KEY_DARK_MODE] = enabled
        }
    }

    suspend fun logout() {
        context.sessionDataStore.edit { preferences ->

            val currentTheme =
                preferences[KEY_DARK_MODE]

            val currentProjectSlug =
                preferences[KEY_PROJECT_SLUG]

            preferences.clear()

            if (currentTheme != null) {
                preferences[KEY_DARK_MODE] =
                    currentTheme
            }

            if (currentProjectSlug != null) {
                preferences[KEY_PROJECT_SLUG] =
                    currentProjectSlug
            }
        }
    }
}