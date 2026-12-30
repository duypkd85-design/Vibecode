package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CarAppShortcutEntity::class,
        DriveProfileEntity::class,
        ConnectionLogEntity::class,
        SplitPairEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AutoBridgeDatabase : RoomDatabase() {
    abstract fun shortcutDao(): CarAppShortcutDao
    abstract fun profileDao(): DriveProfileDao
    abstract fun logDao(): ConnectionLogDao
    abstract fun splitPairDao(): SplitPairDao

    companion object {
        @Volatile
        private var instance: AutoBridgeDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `split_pairs` (
                        `id` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `primaryShortcutId` TEXT NOT NULL,
                        `secondaryShortcutId` TEXT NOT NULL,
                        `splitRatio` REAL NOT NULL,
                        `orientation` TEXT NOT NULL,
                        `sortOrder` INTEGER NOT NULL,
                        `usageCount` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AutoBridgeDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AutoBridgeDatabase::class.java,
                    "autobridge_local.db"
                ).addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}

object DefaultSeedData {
    val defaultProfiles: List<DriveProfileEntity> = listOf(
        DriveProfileEntity(
            id = "commute",
            name = "Đi làm hằng ngày",
            description = "Tối đa 6 biểu tượng, ưu tiên bản đồ và nghe nhạc nhanh.",
            maxGridItems = 6,
            drivingModeDefault = true,
            lockParkedApps = true,
            highContrastNight = true,
            voiceReminderEnabled = true
        ),
        DriveProfileEntity(
            id = "highway",
            name = "Đường dài cao tốc",
            description = "Tối giản 4 ô lớn chống phân tâm, khóa toàn bộ mục đỗ xe.",
            maxGridItems = 4,
            drivingModeDefault = true,
            lockParkedApps = true,
            highContrastNight = true,
            voiceReminderEnabled = true
        ),
        DriveProfileEntity(
            id = "parked",
            name = "Nghỉ ngơi khi đỗ",
            description = "Mở khóa tiện ích tra cứu và tối đa 8 lối tắt trên màn hình xe.",
            maxGridItems = 8,
            drivingModeDefault = false,
            lockParkedApps = false,
            highContrastNight = false,
            voiceReminderEnabled = false
        )
    )

    val starterShortcuts: List<CarAppShortcutEntity> = listOf(
        CarAppShortcutEntity(
            id = "quick_gas_station",
            displayName = "Trạm xăng gần nhất",
            packageName = "intent.geo.gas",
            category = AppCategory.NAVIGATION.name,
            safetyTier = SafetyTier.DRIVING_SAFE.name,
            launchActionType = LaunchActionType.GEO_URI.name,
            actionUri = "geo:0,0?q=gas+station",
            isPinned = true,
            isCarNativeSupported = true,
            isCustomShortcut = true,
            sortOrder = 0,
            subtitle = "Tìm cây xăng quanh đây"
        ),
        CarAppShortcutEntity(
            id = "quick_ev_charging",
            displayName = "Trạm sạc EV",
            packageName = "intent.geo.ev",
            category = AppCategory.NAVIGATION.name,
            safetyTier = SafetyTier.DRIVING_SAFE.name,
            launchActionType = LaunchActionType.GEO_URI.name,
            actionUri = "geo:0,0?q=ev+charging+station",
            isPinned = true,
            isCarNativeSupported = true,
            isCustomShortcut = true,
            sortOrder = 1,
            subtitle = "Điểm sạc xe điện"
        ),
        CarAppShortcutEntity(
            id = "quick_parking",
            displayName = "Tìm bãi đỗ xe",
            packageName = "intent.geo.parking",
            category = AppCategory.NAVIGATION.name,
            safetyTier = SafetyTier.DRIVING_SAFE.name,
            launchActionType = LaunchActionType.GEO_URI.name,
            actionUri = "geo:0,0?q=parking",
            isPinned = true,
            isCarNativeSupported = true,
            isCustomShortcut = true,
            sortOrder = 2,
            subtitle = "Bãi đỗ gần nhất"
        ),
        CarAppShortcutEntity(
            id = "quick_dial",
            displayName = "Gọi điện nhanh",
            packageName = "intent.tel.dialer",
            category = AppCategory.COMMUNICATION.name,
            safetyTier = SafetyTier.DRIVING_SAFE.name,
            launchActionType = LaunchActionType.TEL_URI.name,
            actionUri = "tel:",
            isPinned = true,
            isCarNativeSupported = true,
            isCustomShortcut = true,
            sortOrder = 3,
            subtitle = "Mở trình quay số"
        ),
        CarAppShortcutEntity(
            id = "quick_sms",
            displayName = "Tin nhắn nhanh",
            packageName = "intent.sms.compose",
            category = AppCategory.COMMUNICATION.name,
            safetyTier = SafetyTier.DRIVING_SAFE.name,
            launchActionType = LaunchActionType.SMS_URI.name,
            actionUri = "smsto:",
            isPinned = true,
            isCarNativeSupported = true,
            isCustomShortcut = true,
            sortOrder = 4,
            subtitle = "Soạn tin an toàn"
        ),
        CarAppShortcutEntity(
            id = "quick_web_traffic",
            displayName = "Tra cứu giao thông",
            packageName = "intent.web.traffic",
            category = AppCategory.PARKED_UTILITY.name,
            safetyTier = SafetyTier.PARKED_ONLY.name,
            launchActionType = LaunchActionType.WEB_URI.name,
            actionUri = "https://maps.google.com",
            isPinned = true,
            isCarNativeSupported = false,
            isCustomShortcut = true,
            sortOrder = 5,
            subtitle = "Xem khi xe đã đỗ"
        )
    )

    val starterSplitPairs: List<SplitPairEntity> = listOf(
        SplitPairEntity(
            id = "pair_nav_dial",
            name = "Bản đồ + Gọi nhanh",
            primaryShortcutId = "quick_gas_station",
            secondaryShortcutId = "quick_dial",
            splitRatio = 0.58f,
            orientation = SplitOrientation.SIDE_BY_SIDE.name,
            sortOrder = 0
        ),
        SplitPairEntity(
            id = "pair_ev_parking",
            name = "Trạm sạc EV + Bãi đỗ",
            primaryShortcutId = "quick_ev_charging",
            secondaryShortcutId = "quick_parking",
            splitRatio = 0.5f,
            orientation = SplitOrientation.SIDE_BY_SIDE.name,
            sortOrder = 1
        )
    )
}
