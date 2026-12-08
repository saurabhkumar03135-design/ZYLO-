package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "zylo_prefs")

data class ZyloSettingsState(
    val isDarkMode: Boolean = true,
    val isPadhaiMode: Boolean = false,
    val isMummyPapaMode: Boolean = false,
    val isKidsMode: Boolean = false,
    val isPrivateAccount: Boolean = false,
    val allowDmsFromEveryone: Boolean = true,
    val showActivityStatus: Boolean = true,
    val hideStoryFromUnknowns: Boolean = false,
    val zyloCoins: Int = 520,
    val vaultPin: String = "2026",
    val parentPin: String = "1234",
    val padhaiMinutesLeft: Int = 25
)

class ZyloPreferencesRepository(private val context: Context) {

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val PADHAI_MODE = booleanPreferencesKey("padhai_mode")
        val MUMMY_PAPA_MODE = booleanPreferencesKey("mummy_papa_mode")
        val KIDS_MODE = booleanPreferencesKey("kids_mode")
        val PRIVATE_ACCOUNT = booleanPreferencesKey("private_account")
        val ALLOW_ALL_DMS = booleanPreferencesKey("allow_all_dms")
        val ACTIVITY_STATUS = booleanPreferencesKey("activity_status")
        val HIDE_STORY_UNKNOWNS = booleanPreferencesKey("hide_story_unknowns")
        val ZYLO_COINS = intPreferencesKey("zylo_coins")
        val VAULT_PIN = stringPreferencesKey("vault_pin")
        val PARENT_PIN = stringPreferencesKey("parent_pin")
        val PADHAI_MINUTES = intPreferencesKey("padhai_minutes")
    }

    val settingsFlow: Flow<ZyloSettingsState> = context.dataStore.data.map { prefs ->
        ZyloSettingsState(
            isDarkMode = prefs[Keys.DARK_MODE] ?: true,
            isPadhaiMode = prefs[Keys.PADHAI_MODE] ?: false,
            isMummyPapaMode = prefs[Keys.MUMMY_PAPA_MODE] ?: false,
            isKidsMode = prefs[Keys.KIDS_MODE] ?: false,
            isPrivateAccount = prefs[Keys.PRIVATE_ACCOUNT] ?: false,
            allowDmsFromEveryone = prefs[Keys.ALLOW_ALL_DMS] ?: true,
            showActivityStatus = prefs[Keys.ACTIVITY_STATUS] ?: true,
            hideStoryFromUnknowns = prefs[Keys.HIDE_STORY_UNKNOWNS] ?: false,
            zyloCoins = prefs[Keys.ZYLO_COINS] ?: 520,
            vaultPin = prefs[Keys.VAULT_PIN] ?: "2026",
            parentPin = prefs[Keys.PARENT_PIN] ?: "1234",
            padhaiMinutesLeft = prefs[Keys.PADHAI_MINUTES] ?: 25
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setPadhaiMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PADHAI_MODE] = enabled }
    }

    suspend fun setMummyPapaMode(enabled: Boolean) {
        context.dataStore.edit {
            it[Keys.MUMMY_PAPA_MODE] = enabled
            if (enabled) it[Keys.KIDS_MODE] = false
        }
    }

    suspend fun setKidsMode(enabled: Boolean) {
        context.dataStore.edit {
            it[Keys.KIDS_MODE] = enabled
            if (enabled) it[Keys.MUMMY_PAPA_MODE] = false
        }
    }

    suspend fun updatePrivacy(
        privateAccount: Boolean,
        allowDms: Boolean,
        activityStatus: Boolean,
        hideStory: Boolean
    ) {
        context.dataStore.edit {
            it[Keys.PRIVATE_ACCOUNT] = privateAccount
            it[Keys.ALLOW_ALL_DMS] = allowDms
            it[Keys.ACTIVITY_STATUS] = activityStatus
            it[Keys.HIDE_STORY_UNKNOWNS] = hideStory
        }
    }

    suspend fun addCoins(delta: Int) {
        context.dataStore.edit {
            val current = it[Keys.ZYLO_COINS] ?: 520
            it[Keys.ZYLO_COINS] = (current + delta).coerceAtLeast(0)
        }
    }

    suspend fun updateVaultPin(newPin: String) {
        context.dataStore.edit { it[Keys.VAULT_PIN] = newPin }
    }
}
