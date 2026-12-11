package com.findtrack.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsStore by preferencesDataStore(name = "settings")

/**
 * Small on-device preferences store. All user data stays on the phone —
 * the app has no accounts and no cloud sync.
 */
class PrefsRepository(private val context: Context) {

    private object Keys {
        val DEMO_MODE = booleanPreferencesKey("demo_mode")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val WELCOME_SEEN = booleanPreferencesKey("welcome_seen")
        val LAST_NOTIFIED_VERSION = stringPreferencesKey("last_notified_version")
        val SCAN_PROFILE = stringPreferencesKey("scan_profile")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ALERT_OUT_OF_RANGE = booleanPreferencesKey("alert_out_of_range")
        val ALERT_LEFT_BEHIND = booleanPreferencesKey("alert_left_behind")
        val PEER_VISIBLE = booleanPreferencesKey("peer_visible")
    }

    /** Simulated devices for reviewing the UI without BLE hardware. */
    val demoMode: Flow<Boolean> = context.settingsStore.data.map { it[Keys.DEMO_MODE] ?: false }

    /** Proximity beeps while tracking. */
    val soundEnabled: Flow<Boolean> = context.settingsStore.data.map { it[Keys.SOUND_ENABLED] ?: true }

    /** True once the user has finished (or skipped) the welcome screen. */
    val onboardingDone: Flow<Boolean> = context.settingsStore.data.map { it[Keys.ONBOARDING_DONE] ?: false }

    /** True once the user has seen the first welcome page (it is not shown twice). */
    val welcomeSeen: Flow<Boolean> = context.settingsStore.data.map { it[Keys.WELCOME_SEEN] ?: false }

    /** Version we last raised an "update available" notification for. */
    val lastNotifiedVersion: Flow<String?> = context.settingsStore.data.map { it[Keys.LAST_NOTIFIED_VERSION] }

    /** Scan duty cycle: FAST, BALANCED or SAVER (see ScanProfile). */
    val scanProfile: Flow<String> = context.settingsStore.data.map {
        it[Keys.SCAN_PROFILE] ?: "BALANCED"
    }

    /** SYSTEM, LIGHT or DARK (see ThemeMode). */
    val themeMode: Flow<String> = context.settingsStore.data.map {
        it[Keys.THEME_MODE] ?: "SYSTEM"
    }

    /** Notify when a tracked device drops out of range. */
    val outOfRangeAlerts: Flow<Boolean> = context.settingsStore.data.map {
        it[Keys.ALERT_OUT_OF_RANGE] ?: true
    }

    /** Notify when a watched device is left behind (signal falls below its learned baseline). */
    val leftBehindAlerts: Flow<Boolean> = context.settingsStore.data.map {
        it[Keys.ALERT_LEFT_BEHIND] ?: true
    }

    /** Let other FindTrack phones see this phone over Bluetooth. */
    val peerVisible: Flow<Boolean> = context.settingsStore.data.map {
        it[Keys.PEER_VISIBLE] ?: false
    }

    suspend fun setThemeMode(mode: String) {
        context.settingsStore.edit { it[Keys.THEME_MODE] = mode }
    }

    suspend fun setOutOfRangeAlerts(enabled: Boolean) {
        context.settingsStore.edit { it[Keys.ALERT_OUT_OF_RANGE] = enabled }
    }

    suspend fun setLeftBehindAlerts(enabled: Boolean) {
        context.settingsStore.edit { it[Keys.ALERT_LEFT_BEHIND] = enabled }
    }

    suspend fun setPeerVisible(enabled: Boolean) {
        context.settingsStore.edit { it[Keys.PEER_VISIBLE] = enabled }
    }

    suspend fun setDemoMode(enabled: Boolean) {
        context.settingsStore.edit { it[Keys.DEMO_MODE] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.settingsStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.settingsStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun setWelcomeSeen(seen: Boolean) {
        context.settingsStore.edit { it[Keys.WELCOME_SEEN] = seen }
    }

    suspend fun setLastNotifiedVersion(version: String) {
        context.settingsStore.edit { it[Keys.LAST_NOTIFIED_VERSION] = version }
    }

    suspend fun setScanProfile(profile: String) {
        context.settingsStore.edit { it[Keys.SCAN_PROFILE] = profile }
    }
}
