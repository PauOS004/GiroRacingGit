package com.example.giroracing.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.giroracing.viewmodel.CarModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val CAR_COLOR = intPreferencesKey("car_color")
        val CAR_MODEL = stringPreferencesKey("car_model")
        val ACCELEROMETER_SENSITIVITY = floatPreferencesKey("accelerometer_sensitivity")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val AUTO_SYNC_SCORES = booleanPreferencesKey("auto_sync_scores")
        val WIFI_ONLY = booleanPreferencesKey("wifi_only")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    }

    val carColor: Flow<Color> = context.dataStore.data.map { prefs ->
        val colorInt = prefs[Keys.CAR_COLOR] ?: Color(0xFFE10600).toArgb()
        Color(colorInt)
    }

    val carModel: Flow<CarModel> = context.dataStore.data.map { prefs ->
        val modelName = prefs[Keys.CAR_MODEL] ?: CarModel.F1.name
        try { CarModel.valueOf(modelName) } catch (_: IllegalArgumentException) { CarModel.F1 }
    }

    val accelerometerSensitivity: Flow<Float> = context.dataStore.data.map { prefs ->
        prefs[Keys.ACCELEROMETER_SENSITIVITY] ?: 18f
    }

    val vibrationEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.VIBRATION_ENABLED] ?: true
    }

    val autoSyncScores: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.AUTO_SYNC_SCORES] ?: true
    }

    val wifiOnly: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.WIFI_ONLY] ?: false
    }

    val displayName: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.DISPLAY_NAME] ?: ""
    }

    val notificationsEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.NOTIFICATIONS_ENABLED] ?: true
    }

    suspend fun saveCarSkin(color: Color, model: CarModel) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CAR_COLOR] = color.toArgb()
            prefs[Keys.CAR_MODEL] = model.name
        }
    }

    suspend fun saveAccelerometerSensitivity(value: Float) {
        context.dataStore.edit { prefs -> prefs[Keys.ACCELEROMETER_SENSITIVITY] = value }
    }

    suspend fun saveVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun saveAutoSyncScores(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.AUTO_SYNC_SCORES] = enabled }
    }

    suspend fun saveWifiOnly(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.WIFI_ONLY] = enabled }
    }

    suspend fun saveDisplayName(name: String) {
        context.dataStore.edit { prefs -> prefs[Keys.DISPLAY_NAME] = name }
    }

    suspend fun saveNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }
}
