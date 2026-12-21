package com.picpocket.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.picpocketDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "picpocket_preferences"
)

data class StudioPreferencesState(
    val voiceCoachEnabled: Boolean = false,
    val autoPilotEnabled: Boolean = true,
    val autoCaptureEnabled: Boolean = false,
    val gridOverlayEnabled: Boolean = true,
    val timerSeconds: Int = 0,
    val levelChimesEnabled: Boolean = true,
    val cloudConsentAcknowledged: Boolean = false,
    val roadmapVotes: Set<String> = emptySet()
)

class StudioPreferencesRepository(private val context: Context) {

    private object Keys {
        val VOICE_COACH = booleanPreferencesKey("voice_coach_enabled")
        val AUTO_PILOT = booleanPreferencesKey("auto_pilot_enabled")
        val AUTO_CAPTURE = booleanPreferencesKey("auto_capture_enabled")
        val GRID_OVERLAY = booleanPreferencesKey("grid_overlay_enabled")
        val TIMER_SECONDS = intPreferencesKey("timer_seconds")
        val LEVEL_CHIMES = booleanPreferencesKey("level_chimes_enabled")
        val CLOUD_CONSENT = booleanPreferencesKey("cloud_consent_acknowledged")
        val ROADMAP_VOTES = stringSetPreferencesKey("roadmap_votes")
    }

    val preferencesFlow: Flow<StudioPreferencesState> =
        context.picpocketDataStore.data.map { prefs ->
            StudioPreferencesState(
                voiceCoachEnabled = prefs[Keys.VOICE_COACH] ?: false,
                autoPilotEnabled = prefs[Keys.AUTO_PILOT] ?: true,
                autoCaptureEnabled = prefs[Keys.AUTO_CAPTURE] ?: false,
                gridOverlayEnabled = prefs[Keys.GRID_OVERLAY] ?: true,
                timerSeconds = prefs[Keys.TIMER_SECONDS] ?: 0,
                levelChimesEnabled = prefs[Keys.LEVEL_CHIMES] ?: true,
                cloudConsentAcknowledged = prefs[Keys.CLOUD_CONSENT] ?: false,
                roadmapVotes = prefs[Keys.ROADMAP_VOTES] ?: emptySet()
            )
        }

    suspend fun setVoiceCoach(enabled: Boolean) {
        context.picpocketDataStore.edit { it[Keys.VOICE_COACH] = enabled }
    }

    suspend fun setAutoPilot(enabled: Boolean) {
        context.picpocketDataStore.edit { it[Keys.AUTO_PILOT] = enabled }
    }

    suspend fun setAutoCapture(enabled: Boolean) {
        context.picpocketDataStore.edit { it[Keys.AUTO_CAPTURE] = enabled }
    }

    suspend fun setGridOverlay(enabled: Boolean) {
        context.picpocketDataStore.edit { it[Keys.GRID_OVERLAY] = enabled }
    }

    suspend fun setTimerSeconds(seconds: Int) {
        context.picpocketDataStore.edit { it[Keys.TIMER_SECONDS] = seconds }
    }

    suspend fun setLevelChimes(enabled: Boolean) {
        context.picpocketDataStore.edit { it[Keys.LEVEL_CHIMES] = enabled }
    }

    suspend fun setCloudConsent(enabled: Boolean) {
        context.picpocketDataStore.edit { it[Keys.CLOUD_CONSENT] = enabled }
    }

    suspend fun toggleRoadmapVote(verticalId: String) {
        context.picpocketDataStore.edit { prefs ->
            val current = prefs[Keys.ROADMAP_VOTES]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(verticalId)) {
                current.remove(verticalId)
            }
            prefs[Keys.ROADMAP_VOTES] = current
        }
    }
}

