package com.example.data.repository

import android.graphics.drawable.Drawable
import com.example.data.local.AppCategory
import com.example.data.local.CarAppShortcutDao
import com.example.data.local.CarAppShortcutEntity
import com.example.data.local.ConnectionLogDao
import com.example.data.local.ConnectionLogEntity
import com.example.data.local.DefaultSeedData
import com.example.data.local.DriveProfileDao
import com.example.data.local.DriveProfileEntity
import com.example.data.local.LaunchActionType
import com.example.data.local.SafetyTier
import com.example.data.local.SplitOrientation
import com.example.data.local.SplitPairDao
import com.example.data.local.SplitPairEntity
import com.example.data.preferences.CarPreviewLayout
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.system.AppDiscoveryService
import com.example.data.system.CarConnectionMonitor
import com.example.data.system.CarConnectionStatus
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class AutoBridgeRepository(
    private val shortcutDao: CarAppShortcutDao,
    private val profileDao: DriveProfileDao,
    private val logDao: ConnectionLogDao,
    private val splitPairDao: SplitPairDao,
    private val preferencesRepository: UserPreferencesRepository,
    private val appDiscoveryService: AppDiscoveryService,
    private val connectionMonitor: CarConnectionMonitor
) {
    val allShortcuts: Flow<List<CarAppShortcutEntity>> = shortcutDao.observeAll()
    val pinnedShortcuts: Flow<List<CarAppShortcutEntity>> = shortcutDao.observePinned()
    val driveProfiles: Flow<List<DriveProfileEntity>> = profileDao.observeAll()
    val recentLogs: Flow<List<ConnectionLogEntity>> = logDao.observeRecent()
    val splitPairs: Flow<List<SplitPairEntity>> = splitPairDao.observeAll()
    val preferences: Flow<UserPreferences> = preferencesRepository.preferences
    val connectionStatus: Flow<CarConnectionStatus> = connectionMonitor.observeStatus()

    suspend fun ensureSeeded() {
        if (profileDao.count() == 0) {
            profileDao.upsertAll(DefaultSeedData.defaultProfiles)
        }
        if (shortcutDao.count() == 0) {
            shortcutDao.insertAllIgnore(DefaultSeedData.starterShortcuts)
        }
        if (splitPairDao.count() == 0) {
            splitPairDao.insertAllIgnore(DefaultSeedData.starterSplitPairs)
        }
    }

    suspend fun refreshInstalledApps(): Int {
        val discovered = appDiscoveryService.discoverCompatibleApps()
        if (discovered.isNotEmpty()) {
            shortcutDao.insertAllIgnore(discovered)
        }
        return discovered.size
    }

    suspend fun getPinnedSnapshot(): List<CarAppShortcutEntity> = shortcutDao.getPinnedSnapshot()

    fun loadAppIcon(packageName: String): Drawable? = appDiscoveryService.loadAppIcon(packageName)

    suspend fun togglePin(shortcut: CarAppShortcutEntity) {
        val newPinned = !shortcut.isPinned
        shortcutDao.setPinned(shortcut.id, newPinned)
        logEvent(
            type = if (newPinned) "PIN" else "UNPIN",
            title = if (newPinned) "Đã ghim lên xe" else "Đã gỡ khỏi xe",
            detail = shortcut.displayName
        )
    }

    suspend fun toggleSafetyTier(shortcut: CarAppShortcutEntity) {
        val next = if (shortcut.safetyTierEnum == SafetyTier.DRIVING_SAFE) {
            SafetyTier.PARKED_ONLY
        } else {
            SafetyTier.DRIVING_SAFE
        }
        shortcutDao.setSafetyTier(shortcut.id, next.name)
    }

    suspend fun movePinnedOrder(list: List<CarAppShortcutEntity>, fromIndex: Int, toIndex: Int) {
        if (fromIndex == toIndex || fromIndex !in list.indices || toIndex !in list.indices) return
        val mutable = list.toMutableList()
        val moved = mutable.removeAt(fromIndex)
        mutable.add(toIndex, moved)
        mutable.forEachIndexed { index, item ->
            shortcutDao.setSortOrder(item.id, index)
        }
    }

    suspend fun addCustomShortcut(
        displayName: String,
        subtitle: String,
        category: AppCategory,
        safetyTier: SafetyTier,
        actionType: LaunchActionType,
        actionUri: String
    ) {
        val id = "custom_${UUID.randomUUID()}"
        val entity = CarAppShortcutEntity(
            id = id,
            displayName = displayName.trim(),
            packageName = "intent.custom.${actionType.name.lowercase()}",
            category = category.name,
            safetyTier = safetyTier.name,
            launchActionType = actionType.name,
            actionUri = actionUri.trim(),
            isPinned = true,
            isCarNativeSupported = safetyTier == SafetyTier.DRIVING_SAFE,
            isCustomShortcut = true,
            sortOrder = 0,
            subtitle = subtitle.trim().ifBlank { category.labelVi }
        )
        shortcutDao.upsert(entity)
        logEvent(
            type = "CUSTOM",
            title = "Thêm lối tắt mới",
            detail = entity.displayName
        )
    }

    suspend fun deleteCustomShortcut(shortcut: CarAppShortcutEntity) {
        shortcutDao.deleteById(shortcut.id)
        logEvent(
            type = "DELETE",
            title = "Đã xóa lối tắt",
            detail = shortcut.displayName
        )
    }

    suspend fun recordShortcutLaunch(shortcut: CarAppShortcutEntity, source: String) {
        shortcutDao.recordUsage(shortcut.id)
        logEvent(
            type = "LAUNCH",
            title = "Mở ${shortcut.displayName}",
            detail = source
        )
    }

    suspend fun logEvent(type: String, title: String, detail: String) {
        logDao.insert(
            ConnectionLogEntity(
                eventType = type,
                title = title,
                detail = detail
            )
        )
    }

    suspend fun clearLogs() {
        logDao.clearAll()
    }

    suspend fun setThemeMode(mode: ThemeMode) = preferencesRepository.setThemeMode(mode)
    suspend fun setDrivingMode(isDriving: Boolean) = preferencesRepository.setDrivingMode(isDriving)
    suspend fun setMaxCarGridItems(count: Int) = preferencesRepository.setMaxCarGridItems(count)
    suspend fun setLockParkedWhileDriving(locked: Boolean) = preferencesRepository.setLockParkedWhileDriving(locked)
    suspend fun setVoiceReminder(enabled: Boolean) = preferencesRepository.setVoiceReminder(enabled)
    suspend fun setPreviewLayout(layout: CarPreviewLayout) = preferencesRepository.setPreviewLayout(layout)
    suspend fun setPreviewDarkMode(dark: Boolean) = preferencesRepository.setPreviewDarkMode(dark)

    suspend fun setSplitConfig(
        primaryId: String,
        secondaryId: String,
        ratio: Float,
        sideBySide: Boolean
    ) = preferencesRepository.setSplitConfig(primaryId, secondaryId, ratio, sideBySide)

    suspend fun saveSplitPair(
        name: String,
        primaryId: String,
        secondaryId: String,
        ratio: Float,
        sideBySide: Boolean
    ) {
        val pair = SplitPairEntity(
            id = "pair_${UUID.randomUUID()}",
            name = name.trim(),
            primaryShortcutId = primaryId,
            secondaryShortcutId = secondaryId,
            splitRatio = ratio.coerceIn(0.3f, 0.7f),
            orientation = if (sideBySide) SplitOrientation.SIDE_BY_SIDE.name else SplitOrientation.TOP_BOTTOM.name
        )
        splitPairDao.upsert(pair)
        logEvent(
            type = "SPLIT_SAVE",
            title = "Lưu cặp chia đôi",
            detail = pair.name
        )
    }

    suspend fun deleteSplitPair(pair: SplitPairEntity) {
        splitPairDao.deleteById(pair.id)
        logEvent(
            type = "SPLIT_DEL",
            title = "Xóa cặp chia đôi",
            detail = pair.name
        )
    }

    suspend fun recordSplitPairUsage(pairId: String, detail: String) {
        if (pairId.isNotBlank()) {
            splitPairDao.recordUsage(pairId)
        }
        logEvent(
            type = "SPLIT_LAUNCH",
            title = "Mở chia đôi màn hình",
            detail = detail
        )
    }

    suspend fun applyProfile(profile: DriveProfileEntity) {
        preferencesRepository.applyProfile(
            profileId = profile.id,
            maxGridItems = profile.maxGridItems,
            drivingModeDefault = profile.drivingModeDefault,
            lockParkedApps = profile.lockParkedApps,
            highContrastNight = profile.highContrastNight,
            voiceReminderEnabled = profile.voiceReminderEnabled
        )
        logEvent(
            type = "PROFILE",
            title = "Áp dụng hồ sơ lái",
            detail = profile.name
        )
    }
}
