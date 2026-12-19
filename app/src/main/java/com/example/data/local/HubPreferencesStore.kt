package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.HubPreferences
import com.example.data.model.PerformanceProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.hubDataStore: DataStore<Preferences> by preferencesDataStore(name = "nexus_hub_prefs")

class HubPreferencesStore(private val context: Context) {

    private object Keys {
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val USE_COMPACT_GRID = booleanPreferencesKey("use_compact_grid")
        val SHOW_HOME_TELEMETRY = booleanPreferencesKey("show_home_telemetry")
        val AUTO_DETECT_GAMES = booleanPreferencesKey("auto_detect_games")
        val MUTE_ON_PERFORMANCE = booleanPreferencesKey("mute_on_performance")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val DEFAULT_PROFILE = stringPreferencesKey("default_profile")
        val BRIGHTNESS_OVERRIDE = floatPreferencesKey("brightness_override")
    }

    val preferences: Flow<HubPreferences> = context.hubDataStore.data.map { prefs ->
        HubPreferences(
            accentPresetId = prefs[Keys.ACCENT_PRESET] ?: "cyan",
            useCompactGrid = prefs[Keys.USE_COMPACT_GRID] ?: false,
            showHomeTelemetryStrip = prefs[Keys.SHOW_HOME_TELEMETRY] ?: true,
            autoDetectGames = prefs[Keys.AUTO_DETECT_GAMES] ?: true,
            muteOnPerformanceLaunch = prefs[Keys.MUTE_ON_PERFORMANCE] ?: false,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false,
            defaultProfileId = prefs[Keys.DEFAULT_PROFILE] ?: PerformanceProfile.BALANCED.id,
            brightnessOverride = prefs[Keys.BRIGHTNESS_OVERRIDE] ?: -1f
        )
    }

    suspend fun setAccentPreset(id: String) {
        context.hubDataStore.edit { it[Keys.ACCENT_PRESET] = id }
    }

    suspend fun setUseCompactGrid(enabled: Boolean) {
        context.hubDataStore.edit { it[Keys.USE_COMPACT_GRID] = enabled }
    }

    suspend fun setShowHomeTelemetryStrip(enabled: Boolean) {
        context.hubDataStore.edit { it[Keys.SHOW_HOME_TELEMETRY] = enabled }
    }

    suspend fun setAutoDetectGames(enabled: Boolean) {
        context.hubDataStore.edit { it[Keys.AUTO_DETECT_GAMES] = enabled }
    }

    suspend fun setMuteOnPerformanceLaunch(enabled: Boolean) {
        context.hubDataStore.edit { it[Keys.MUTE_ON_PERFORMANCE] = enabled }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.hubDataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    }

    suspend fun setDefaultProfile(profileId: String) {
        context.hubDataStore.edit { it[Keys.DEFAULT_PROFILE] = profileId }
    }

    suspend fun setBrightnessOverride(value: Float) {
        context.hubDataStore.edit { it[Keys.BRIGHTNESS_OVERRIDE] = value }
    }
}
