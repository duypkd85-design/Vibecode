package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AppCategory(val labelVi: String) {
    AA_NATIVE("Chuẩn AA"),
    NAVIGATION("Bản đồ"),
    MEDIA("Âm nhạc"),
    COMMUNICATION("Liên lạc"),
    PARKED_UTILITY("Đỗ xe")
}

enum class SafetyTier(val labelVi: String) {
    DRIVING_SAFE("An toàn lái"),
    PARKED_ONLY("Chỉ khi đỗ")
}

enum class LaunchActionType {
    APP_INTENT,
    GEO_URI,
    TEL_URI,
    SMS_URI,
    WEB_URI
}

@Entity(tableName = "car_app_shortcuts")
data class CarAppShortcutEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val packageName: String,
    val category: String,
    val safetyTier: String,
    val launchActionType: String,
    val actionUri: String,
    val isPinned: Boolean = true,
    val isCarNativeSupported: Boolean = false,
    val isCustomShortcut: Boolean = false,
    val sortOrder: Int = 0,
    val usageCount: Int = 0,
    val lastUsedAt: Long = 0L,
    val subtitle: String = ""
) {
    val categoryEnum: AppCategory
        get() = runCatching { AppCategory.valueOf(category) }.getOrDefault(AppCategory.PARKED_UTILITY)

    val safetyTierEnum: SafetyTier
        get() = runCatching { SafetyTier.valueOf(safetyTier) }.getOrDefault(SafetyTier.PARKED_ONLY)

    val actionTypeEnum: LaunchActionType
        get() = runCatching { LaunchActionType.valueOf(launchActionType) }.getOrDefault(LaunchActionType.APP_INTENT)
}

@Entity(tableName = "drive_profiles")
data class DriveProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val maxGridItems: Int,
    val drivingModeDefault: Boolean,
    val lockParkedApps: Boolean,
    val highContrastNight: Boolean,
    val voiceReminderEnabled: Boolean
)

@Entity(tableName = "connection_logs")
data class ConnectionLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val eventType: String,
    val title: String,
    val detail: String,
    val timestamp: Long = System.currentTimeMillis()
)

enum class SplitOrientation(val labelVi: String) {
    SIDE_BY_SIDE("Ngang"),
    TOP_BOTTOM("Dọc")
}

@Entity(tableName = "split_pairs")
data class SplitPairEntity(
    @PrimaryKey val id: String,
    val name: String,
    val primaryShortcutId: String,
    val secondaryShortcutId: String,
    val splitRatio: Float = 0.5f,
    val orientation: String = SplitOrientation.SIDE_BY_SIDE.name,
    val sortOrder: Int = 0,
    val usageCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    val orientationEnum: SplitOrientation
        get() = runCatching { SplitOrientation.valueOf(orientation) }.getOrDefault(SplitOrientation.SIDE_BY_SIDE)
}
