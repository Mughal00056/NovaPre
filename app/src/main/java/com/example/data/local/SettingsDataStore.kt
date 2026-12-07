package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.PreviewQuality
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "nova_settings")

data class UserPreferences(
    val previewQuality: PreviewQuality = PreviewQuality.HALF,
    val hardwareAcceleration: Boolean = true,
    val showTimelineWaveforms: Boolean = true,
    val autoSaveEnabled: Boolean = true,
    val snapToGrid: Boolean = true,
    val totalEditingSeconds: Long = 360L,
    val defaultFps: Int = 30,
    val defaultResolution: String = "1080p"
)

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val PREVIEW_QUALITY = stringPreferencesKey("preview_quality")
        val HW_ACCEL = booleanPreferencesKey("hw_accel")
        val WAVEFORMS = booleanPreferencesKey("waveforms")
        val AUTO_SAVE = booleanPreferencesKey("auto_save")
        val SNAP_GRID = booleanPreferencesKey("snap_grid")
        val EDITING_SECONDS = longPreferencesKey("editing_seconds")
        val DEFAULT_FPS = intPreferencesKey("default_fps")
        val DEFAULT_RES = stringPreferencesKey("default_res")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val quality = runCatching {
            PreviewQuality.valueOf(prefs[Keys.PREVIEW_QUALITY] ?: PreviewQuality.HALF.name)
        }.getOrDefault(PreviewQuality.HALF)

        UserPreferences(
            previewQuality = quality,
            hardwareAcceleration = prefs[Keys.HW_ACCEL] ?: true,
            showTimelineWaveforms = prefs[Keys.WAVEFORMS] ?: true,
            autoSaveEnabled = prefs[Keys.AUTO_SAVE] ?: true,
            snapToGrid = prefs[Keys.SNAP_GRID] ?: true,
            totalEditingSeconds = prefs[Keys.EDITING_SECONDS] ?: 360L,
            defaultFps = prefs[Keys.DEFAULT_FPS] ?: 30,
            defaultResolution = prefs[Keys.DEFAULT_RES] ?: "1080p"
        )
    }

    suspend fun setPreviewQuality(quality: PreviewQuality) {
        context.dataStore.edit { it[Keys.PREVIEW_QUALITY] = quality.name }
    }

    suspend fun setHardwareAcceleration(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HW_ACCEL] = enabled }
    }

    suspend fun setWaveformsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.WAVEFORMS] = enabled }
    }

    suspend fun setAutoSave(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_SAVE] = enabled }
    }

    suspend fun setSnapToGrid(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SNAP_GRID] = enabled }
    }

    suspend fun addEditingSeconds(seconds: Long) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.EDITING_SECONDS] ?: 360L
            prefs[Keys.EDITING_SECONDS] = current + seconds
        }
    }
}
