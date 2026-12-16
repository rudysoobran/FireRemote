package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.RemotePreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.remoteDataStore: DataStore<Preferences> by preferencesDataStore(name = "ember_remote_prefs")

class RemotePreferencesRepository(private val context: Context) {

    private object Keys {
        val LAST_DEVICE_ADDRESS = stringPreferencesKey("last_device_address")
        val LAST_DEVICE_NAME = stringPreferencesKey("last_device_name")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val VOLUME_BUTTONS_CONTROL_TV = booleanPreferencesKey("volume_buttons_control_tv")
        val AUTO_RECONNECT = booleanPreferencesKey("auto_reconnect")
        val DPAD_SWIPE_ENABLED = booleanPreferencesKey("dpad_swipe_enabled")
        val DARK_THEME_ENABLED = booleanPreferencesKey("dark_theme_enabled")
    }

    val preferences: Flow<RemotePreferences> = context.remoteDataStore.data.map { prefs ->
        RemotePreferences(
            lastDeviceAddress = prefs[Keys.LAST_DEVICE_ADDRESS],
            lastDeviceName = prefs[Keys.LAST_DEVICE_NAME],
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            volumeButtonsControlTv = prefs[Keys.VOLUME_BUTTONS_CONTROL_TV] ?: true,
            autoReconnect = prefs[Keys.AUTO_RECONNECT] ?: true,
            dpadSwipeEnabled = prefs[Keys.DPAD_SWIPE_ENABLED] ?: true,
            darkThemeEnabled = prefs[Keys.DARK_THEME_ENABLED] ?: true,
        )
    }

    suspend fun saveLastConnectedDevice(address: String, name: String) {
        context.remoteDataStore.edit { prefs ->
            prefs[Keys.LAST_DEVICE_ADDRESS] = address
            prefs[Keys.LAST_DEVICE_NAME] = name
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.remoteDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setVolumeButtonsControlTv(enabled: Boolean) {
        context.remoteDataStore.edit { it[Keys.VOLUME_BUTTONS_CONTROL_TV] = enabled }
    }

    suspend fun setAutoReconnect(enabled: Boolean) {
        context.remoteDataStore.edit { it[Keys.AUTO_RECONNECT] = enabled }
    }

    suspend fun setDpadSwipeEnabled(enabled: Boolean) {
        context.remoteDataStore.edit { it[Keys.DPAD_SWIPE_ENABLED] = enabled }
    }

    suspend fun setDarkThemeEnabled(enabled: Boolean) {
        context.remoteDataStore.edit { it[Keys.DARK_THEME_ENABLED] = enabled }
    }
}
