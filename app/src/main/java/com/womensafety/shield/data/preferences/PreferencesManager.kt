package com.womensafety.shield.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class PreferencesManager(private val context: Context) {
    
    companion object {
        private val CUSTOM_MESSAGE = stringPreferencesKey("custom_message")
        private val USE_CUSTOM_MESSAGE = booleanPreferencesKey("use_custom_message")
        private val COUNTDOWN_SECONDS = intPreferencesKey("countdown_seconds")
        private val POWER_BUTTON_ENABLED = booleanPreferencesKey("power_button_enabled")
        private val VOLUME_BUTTON_ENABLED = booleanPreferencesKey("volume_button_enabled")
        private val AUTO_RECORDING = booleanPreferencesKey("auto_recording")
        
        const val DEFAULT_MESSAGE = "🚨 EMERGENCY! I need help!"
    }
    
    val customMessage: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[CUSTOM_MESSAGE] ?: DEFAULT_MESSAGE
    }
    
    val useCustomMessage: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[USE_CUSTOM_MESSAGE] ?: false
    }
    
    val countdownSeconds: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[COUNTDOWN_SECONDS] ?: 10
    }
    
    val powerButtonEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[POWER_BUTTON_ENABLED] ?: true
    }
    
    val volumeButtonEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[VOLUME_BUTTON_ENABLED] ?: false
    }
    
    val autoRecording: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[AUTO_RECORDING] ?: true
    }
    
    suspend fun setCustomMessage(message: String) {
        context.dataStore.edit { preferences ->
            preferences[CUSTOM_MESSAGE] = message
        }
    }
    
    suspend fun setUseCustomMessage(use: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[USE_CUSTOM_MESSAGE] = use
        }
    }
    
    suspend fun setCountdownSeconds(seconds: Int) {
        context.dataStore.edit { preferences ->
            preferences[COUNTDOWN_SECONDS] = seconds
        }
    }
    
    suspend fun setPowerButtonEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[POWER_BUTTON_ENABLED] = enabled
        }
    }
    
    suspend fun setVolumeButtonEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[VOLUME_BUTTON_ENABLED] = enabled
        }
    }
    
    suspend fun setAutoRecording(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[AUTO_RECORDING] = enabled
        }
    }
    
    suspend fun getCustomMessageSync(): String {
        var message = DEFAULT_MESSAGE
        context.dataStore.data.map { preferences ->
            message = preferences[CUSTOM_MESSAGE] ?: DEFAULT_MESSAGE
        }
        return message
    }
    
    suspend fun getUseCustomMessageSync(): Boolean {
        var use = false
        context.dataStore.data.map { preferences ->
            use = preferences[USE_CUSTOM_MESSAGE] ?: false
        }
        return use
    }
}
