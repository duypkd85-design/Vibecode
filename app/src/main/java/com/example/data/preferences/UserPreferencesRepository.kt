package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "autobridge_prefs")

enum class ThemeMode(val labelVi: String) {
    DARK("Buồng lái tối"),
    LIGHT("Ban ngày sáng"),
    SYSTEM("Theo hệ thống")
}

enum class CarPreviewLayout(val labelVi: String) {
    COOLWALK("Chia đôi"),
    GRID("Lưới"),
    LIST("Danh sách")
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val isDrivingMode: Boolean = true,
    val maxCarGridItems: Int = 6,
    val lockParkedWhileDriving: Boolean = true,
    val voiceConfirmationReminder: Boolean = true,
    val activeProfileId: String = "commute",
    val previewLayout: CarPreviewLayout = CarPreviewLayout.COOLWALK,
    val previewDarkMode: Boolean = true,
    val splitPrimaryId: String = "quick_gas_station",
    val splitSecondaryId: String = "quick_dial",
    val splitRatio: Float = 0.55f,
    val splitSideBySide: Boolean = true
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val IS_DRIVING_MODE = booleanPreferencesKey("is_driving_mode")
        val MAX_CAR_GRID_ITEMS = intPreferencesKey("max_car_grid_items")
        val LOCK_PARKED = booleanPreferencesKey("lock_parked_while_driving")
        val VOICE_REMINDER = booleanPreferencesKey("voice_confirmation_reminder")
        val ACTIVE_PROFILE_ID = stringPreferencesKey("active_profile_id")
        val PREVIEW_LAYOUT = stringPreferencesKey("preview_layout")
        val PREVIEW_DARK_MODE = booleanPreferencesKey("preview_dark_mode")
        val SPLIT_PRIMARY_ID = stringPreferencesKey("split_primary_id")
        val SPLIT_SECONDARY_ID = stringPreferencesKey("split_secondary_id")
        val SPLIT_RATIO_PERCENT = intPreferencesKey("split_ratio_percent")
        val SPLIT_SIDE_BY_SIDE = booleanPreferencesKey("split_side_by_side")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            themeMode = runCatching {
                ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name)
            }.getOrDefault(ThemeMode.DARK),
            isDrivingMode = prefs[Keys.IS_DRIVING_MODE] ?: true,
            maxCarGridItems = (prefs[Keys.MAX_CAR_GRID_ITEMS] ?: 6).coerceIn(4, 8),
            lockParkedWhileDriving = prefs[Keys.LOCK_PARKED] ?: true,
            voiceConfirmationReminder = prefs[Keys.VOICE_REMINDER] ?: true,
            activeProfileId = prefs[Keys.ACTIVE_PROFILE_ID] ?: "commute",
            previewLayout = runCatching {
                CarPreviewLayout.valueOf(prefs[Keys.PREVIEW_LAYOUT] ?: CarPreviewLayout.COOLWALK.name)
            }.getOrDefault(CarPreviewLayout.COOLWALK),
            previewDarkMode = prefs[Keys.PREVIEW_DARK_MODE] ?: true,
            splitPrimaryId = prefs[Keys.SPLIT_PRIMARY_ID] ?: "quick_gas_station",
            splitSecondaryId = prefs[Keys.SPLIT_SECONDARY_ID] ?: "quick_dial",
            splitRatio = ((prefs[Keys.SPLIT_RATIO_PERCENT] ?: 55).coerceIn(30, 70)) / 100f,
            splitSideBySide = prefs[Keys.SPLIT_SIDE_BY_SIDE] ?: true
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDrivingMode(isDriving: Boolean) {
        context.dataStore.edit { it[Keys.IS_DRIVING_MODE] = isDriving }
    }

    suspend fun setMaxCarGridItems(count: Int) {
        context.dataStore.edit { it[Keys.MAX_CAR_GRID_ITEMS] = count.coerceIn(4, 8) }
    }

    suspend fun setLockParkedWhileDriving(locked: Boolean) {
        context.dataStore.edit { it[Keys.LOCK_PARKED] = locked }
    }

    suspend fun setVoiceReminder(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VOICE_REMINDER] = enabled }
    }

    suspend fun setActiveProfileId(profileId: String) {
        context.dataStore.edit { it[Keys.ACTIVE_PROFILE_ID] = profileId }
    }

    suspend fun setPreviewLayout(layout: CarPreviewLayout) {
        context.dataStore.edit { it[Keys.PREVIEW_LAYOUT] = layout.name }
    }

    suspend fun setPreviewDarkMode(dark: Boolean) {
        context.dataStore.edit { it[Keys.PREVIEW_DARK_MODE] = dark }
    }

    suspend fun setSplitConfig(
        primaryId: String,
        secondaryId: String,
        ratio: Float,
        sideBySide: Boolean
    ) {
        context.dataStore.edit {
            it[Keys.SPLIT_PRIMARY_ID] = primaryId
            it[Keys.SPLIT_SECONDARY_ID] = secondaryId
            it[Keys.SPLIT_RATIO_PERCENT] = (ratio * 100f).toInt().coerceIn(30, 70)
            it[Keys.SPLIT_SIDE_BY_SIDE] = sideBySide
        }
    }

    suspend fun applyProfile(
        profileId: String,
        maxGridItems: Int,
        drivingModeDefault: Boolean,
        lockParkedApps: Boolean,
        highContrastNight: Boolean,
        voiceReminderEnabled: Boolean
    ) {
        context.dataStore.edit {
            it[Keys.ACTIVE_PROFILE_ID] = profileId
            it[Keys.MAX_CAR_GRID_ITEMS] = maxGridItems.coerceIn(4, 8)
            it[Keys.IS_DRIVING_MODE] = drivingModeDefault
            it[Keys.LOCK_PARKED] = lockParkedApps
            it[Keys.PREVIEW_DARK_MODE] = highContrastNight
            it[Keys.VOICE_REMINDER] = voiceReminderEnabled
        }
    }
}
