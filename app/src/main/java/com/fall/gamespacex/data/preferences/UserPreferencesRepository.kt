package com.fall.gamespacex.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.fall.gamespacex.data.model.PerformanceProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "game_space_x_prefs")

data class UserPreferences(
    val activeProfile: PerformanceProfile = PerformanceProfile.BALANCED,
    val languageTag: String = "en",
    val autoBoostOnLaunch: Boolean = true,
    val autoDndOnLaunch: Boolean = false,
    val overlayOpacity: Float = 0.90f,
    val pingHost: String = "1.1.1.1"
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val ACTIVE_PROFILE = stringPreferencesKey("active_profile")
        val LANGUAGE_TAG = stringPreferencesKey("language_tag")
        val AUTO_BOOST = booleanPreferencesKey("auto_boost_on_launch")
        val AUTO_DND = booleanPreferencesKey("auto_dnd_on_launch")
        val OVERLAY_OPACITY = floatPreferencesKey("overlay_opacity")
        val PING_HOST = stringPreferencesKey("ping_host")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            activeProfile = PerformanceProfile.fromId(prefs[Keys.ACTIVE_PROFILE]),
            languageTag = prefs[Keys.LANGUAGE_TAG] ?: "en",
            autoBoostOnLaunch = prefs[Keys.AUTO_BOOST] ?: true,
            autoDndOnLaunch = prefs[Keys.AUTO_DND] ?: false,
            overlayOpacity = prefs[Keys.OVERLAY_OPACITY] ?: 0.90f,
            pingHost = prefs[Keys.PING_HOST] ?: "1.1.1.1"
        )
    }

    suspend fun setActiveProfile(profile: PerformanceProfile) {
        context.dataStore.edit { it[Keys.ACTIVE_PROFILE] = profile.id }
    }

    suspend fun setLanguageTag(tag: String) {
        context.dataStore.edit { it[Keys.LANGUAGE_TAG] = tag }
    }

    suspend fun setAutoBoostOnLaunch(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_BOOST] = enabled }
    }

    suspend fun setAutoDndOnLaunch(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_DND] = enabled }
    }

    suspend fun setOverlayOpacity(opacity: Float) {
        context.dataStore.edit { it[Keys.OVERLAY_OPACITY] = opacity.coerceIn(0.4f, 1.0f) }
    }

    suspend fun setPingHost(host: String) {
        context.dataStore.edit { it[Keys.PING_HOST] = host.trim().ifEmpty { "1.1.1.1" } }
    }
}
