package com.example.ui.viewmodel

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppCategory
import com.example.data.local.CarAppShortcutEntity
import com.example.data.local.ConnectionLogEntity
import com.example.data.local.DriveProfileEntity
import com.example.data.local.LaunchActionType
import com.example.data.local.SafetyTier
import com.example.data.local.SplitOrientation
import com.example.data.local.SplitPairEntity
import com.example.data.preferences.CarPreviewLayout
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.UserPreferences
import com.example.data.repository.AutoBridgeRepository
import com.example.data.system.CarConnectionStatus
import com.example.data.system.IntentLauncher
import com.example.data.system.LaunchResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppFilter(val labelVi: String) {
    ALL("Tất cả"),
    AA_NATIVE("Chuẩn AA"),
    NAVIGATION("Bản đồ"),
    MEDIA("Âm nhạc"),
    COMMUNICATION("Liên lạc"),
    PARKED("Đỗ xe")
}

data class AutoBridgeUiState(
    val allShortcuts: List<CarAppShortcutEntity> = emptyList(),
    val pinnedShortcuts: List<CarAppShortcutEntity> = emptyList(),
    val filteredShortcuts: List<CarAppShortcutEntity> = emptyList(),
    val profiles: List<DriveProfileEntity> = emptyList(),
    val recentLogs: List<ConnectionLogEntity> = emptyList(),
    val splitPairs: List<SplitPairEntity> = emptyList(),
    val prefs: UserPreferences = UserPreferences(),
    val connectionStatus: CarConnectionStatus = CarConnectionStatus.UNKNOWN,
    val searchQuery: String = "",
    val activeFilter: AppFilter = AppFilter.ALL,
    val isScanningApps: Boolean = false,
    val showAddShortcutSheet: Boolean = false,
    val isLoaded: Boolean = false
) {
    val aaNativeCount: Int get() = allShortcuts.count { it.isCarNativeSupported }
    val pinnedCount: Int get() = pinnedShortcuts.size
    val activeProfile: DriveProfileEntity?
        get() = profiles.firstOrNull { it.id == prefs.activeProfileId } ?: profiles.firstOrNull()
    val splitPrimaryShortcut: CarAppShortcutEntity?
        get() = allShortcuts.firstOrNull { it.id == prefs.splitPrimaryId }
            ?: pinnedShortcuts.firstOrNull()
            ?: allShortcuts.firstOrNull()
    val splitSecondaryShortcut: CarAppShortcutEntity?
        get() = allShortcuts.firstOrNull { it.id == prefs.splitSecondaryId }
            ?: pinnedShortcuts.getOrNull(1)
            ?: allShortcuts.firstOrNull { it.id != splitPrimaryShortcut?.id }
            ?: splitPrimaryShortcut
}

private data class LocalUiControls(
    val searchQuery: String = "",
    val activeFilter: AppFilter = AppFilter.ALL,
    val isScanningApps: Boolean = false,
    val showAddShortcutSheet: Boolean = false,
    val isLoaded: Boolean = false
)

class AutoBridgeViewModel(
    private val repository: AutoBridgeRepository
) : ViewModel() {

    private val localControls = MutableStateFlow(LocalUiControls())
    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val dataFlow = combine(
        repository.allShortcuts,
        repository.pinnedShortcuts,
        repository.driveProfiles,
        repository.recentLogs,
        repository.splitPairs
    ) { all, pinned, profiles, logs, pairs ->
        Quint(all, pinned, profiles, logs, pairs)
    }

    private val metaFlow = combine(
        repository.preferences,
        repository.connectionStatus,
        localControls
    ) { prefs, connection, controls ->
        Triple(prefs, connection, controls)
    }

    val uiState: StateFlow<AutoBridgeUiState> = combine(dataFlow, metaFlow) { data, meta ->
        val (all, pinned, profiles, logs, pairs) = data
        val (prefs, connection, controls) = meta
        val query = controls.searchQuery.trim().lowercase()

        val filtered = all.filter { item ->
            val matchesFilter = when (controls.activeFilter) {
                AppFilter.ALL -> true
                AppFilter.AA_NATIVE -> item.isCarNativeSupported
                AppFilter.NAVIGATION -> item.categoryEnum == AppCategory.NAVIGATION
                AppFilter.MEDIA -> item.categoryEnum == AppCategory.MEDIA
                AppFilter.COMMUNICATION -> item.categoryEnum == AppCategory.COMMUNICATION
                AppFilter.PARKED -> item.safetyTierEnum == SafetyTier.PARKED_ONLY ||
                    item.categoryEnum == AppCategory.PARKED_UTILITY
            }
            val matchesQuery = query.isEmpty() ||
                item.displayName.lowercase().contains(query) ||
                item.packageName.lowercase().contains(query) ||
                item.subtitle.lowercase().contains(query)
            matchesFilter && matchesQuery
        }

        AutoBridgeUiState(
            allShortcuts = all,
            pinnedShortcuts = pinned,
            filteredShortcuts = filtered,
            profiles = profiles,
            recentLogs = logs,
            splitPairs = pairs,
            prefs = prefs,
            connectionStatus = connection,
            searchQuery = controls.searchQuery,
            activeFilter = controls.activeFilter,
            isScanningApps = controls.isScanningApps,
            showAddShortcutSheet = controls.showAddShortcutSheet,
            isLoaded = controls.isLoaded
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AutoBridgeUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            localControls.value = localControls.value.copy(isScanningApps = true)
            runCatching { repository.refreshInstalledApps() }
            localControls.value = localControls.value.copy(isScanningApps = false, isLoaded = true)
        }
    }

    fun loadAppIcon(packageName: String): Drawable? = repository.loadAppIcon(packageName)

    fun setSearchQuery(query: String) {
        localControls.value = localControls.value.copy(searchQuery = query)
    }

    fun setFilter(filter: AppFilter) {
        localControls.value = localControls.value.copy(activeFilter = filter)
    }

    fun setShowAddShortcutSheet(show: Boolean) {
        localControls.value = localControls.value.copy(showAddShortcutSheet = show)
    }

    fun refreshApps() {
        viewModelScope.launch {
            localControls.value = localControls.value.copy(isScanningApps = true)
            val count = runCatching { repository.refreshInstalledApps() }.getOrDefault(0)
            localControls.value = localControls.value.copy(isScanningApps = false)
            _toastMessage.tryEmit("Đã quét $count ứng dụng tương thích an toàn trên máy.")
        }
    }

    fun togglePin(shortcut: CarAppShortcutEntity) {
        viewModelScope.launch {
            repository.togglePin(shortcut)
            val msg = if (!shortcut.isPinned) {
                "Đã ghim \"${shortcut.displayName}\" lên màn hình xe"
            } else {
                "Đã gỡ \"${shortcut.displayName}\" khỏi màn hình xe"
            }
            _toastMessage.tryEmit(msg)
        }
    }

    fun toggleSafetyTier(shortcut: CarAppShortcutEntity) {
        viewModelScope.launch {
            repository.toggleSafetyTier(shortcut)
            val nextLabel = if (shortcut.safetyTierEnum == SafetyTier.DRIVING_SAFE) {
                "Chỉ khi đỗ"
            } else {
                "An toàn lái"
            }
            _toastMessage.tryEmit("Đã đặt \"${shortcut.displayName}\": $nextLabel")
        }
    }

    fun movePinnedItem(fromIndex: Int, toIndex: Int) {
        val current = uiState.value.pinnedShortcuts
        viewModelScope.launch {
            repository.movePinnedOrder(current, fromIndex, toIndex)
        }
    }

    fun addCustomShortcut(
        displayName: String,
        subtitle: String,
        category: AppCategory,
        safetyTier: SafetyTier,
        actionType: LaunchActionType,
        actionUri: String
    ) {
        if (displayName.isBlank()) {
            _toastMessage.tryEmit("Vui lòng nhập tên lối tắt.")
            return
        }
        viewModelScope.launch {
            repository.addCustomShortcut(
                displayName = displayName,
                subtitle = subtitle,
                category = category,
                safetyTier = safetyTier,
                actionType = actionType,
                actionUri = actionUri
            )
            localControls.value = localControls.value.copy(showAddShortcutSheet = false)
            _toastMessage.tryEmit("Đã thêm \"${displayName.trim()}\" lên màn hình ô tô.")
        }
    }

    fun deleteCustomShortcut(shortcut: CarAppShortcutEntity) {
        viewModelScope.launch {
            repository.deleteCustomShortcut(shortcut)
            _toastMessage.tryEmit("Đã xóa \"${shortcut.displayName}\".")
        }
    }

    fun launchShortcut(context: Context, shortcut: CarAppShortcutEntity, source: String) {
        val prefs = uiState.value.prefs
        val blockedBySafety = prefs.isDrivingMode &&
            prefs.lockParkedWhileDriving &&
            shortcut.safetyTierEnum == SafetyTier.PARKED_ONLY

        if (blockedBySafety) {
            _toastMessage.tryEmit("\"${shortcut.displayName}\" bị khóa khi đang lái xe. Hãy chuyển sang Đang đỗ xe để mở.")
            return
        }

        val result = IntentLauncher.launchShortcut(context, shortcut)
        viewModelScope.launch {
            repository.recordShortcutLaunch(shortcut, source)
        }
        when (result) {
            is LaunchResult.Success -> _toastMessage.tryEmit(result.message)
            is LaunchResult.Failure -> _toastMessage.tryEmit(result.message)
        }
    }

    fun openAndroidAutoSettings(context: Context) {
        val result = IntentLauncher.openAndroidAutoSettings(context)
        val msg = when (result) {
            is LaunchResult.Success -> result.message
            is LaunchResult.Failure -> result.message
        }
        _toastMessage.tryEmit(msg)
    }

    fun setDrivingMode(isDriving: Boolean) {
        viewModelScope.launch {
            repository.setDrivingMode(isDriving)
            _toastMessage.tryEmit(
                if (isDriving) "Đã bật chế độ Đang lái xe an toàn" else "Đã mở chế độ Đang đỗ xe"
            )
        }
    }

    fun setMaxCarGridItems(count: Int) {
        viewModelScope.launch { repository.setMaxCarGridItems(count) }
    }

    fun setLockParkedWhileDriving(locked: Boolean) {
        viewModelScope.launch { repository.setLockParkedWhileDriving(locked) }
    }

    fun setVoiceReminder(enabled: Boolean) {
        viewModelScope.launch { repository.setVoiceReminder(enabled) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setPreviewLayout(layout: CarPreviewLayout) {
        viewModelScope.launch { repository.setPreviewLayout(layout) }
    }

    fun setPreviewDarkMode(dark: Boolean) {
        viewModelScope.launch { repository.setPreviewDarkMode(dark) }
    }

    fun applyProfile(profile: DriveProfileEntity) {
        viewModelScope.launch {
            repository.applyProfile(profile)
            _toastMessage.tryEmit("Đã kích hoạt hồ sơ \"${profile.name}\"")
        }
    }

    fun clearLogs() {
        viewModelScope.launch {
            repository.clearLogs()
            _toastMessage.tryEmit("Đã xóa lịch sử hoạt động.")
        }
    }

    fun selectSplitPrimary(shortcut: CarAppShortcutEntity) {
        val prefs = uiState.value.prefs
        viewModelScope.launch {
            repository.setSplitConfig(
                primaryId = shortcut.id,
                secondaryId = prefs.splitSecondaryId,
                ratio = prefs.splitRatio,
                sideBySide = prefs.splitSideBySide
            )
        }
    }

    fun selectSplitSecondary(shortcut: CarAppShortcutEntity) {
        val prefs = uiState.value.prefs
        viewModelScope.launch {
            repository.setSplitConfig(
                primaryId = prefs.splitPrimaryId,
                secondaryId = shortcut.id,
                ratio = prefs.splitRatio,
                sideBySide = prefs.splitSideBySide
            )
        }
    }

    fun swapSplitApps() {
        val primary = uiState.value.splitPrimaryShortcut ?: return
        val secondary = uiState.value.splitSecondaryShortcut ?: return
        val prefs = uiState.value.prefs
        viewModelScope.launch {
            repository.setSplitConfig(
                primaryId = secondary.id,
                secondaryId = primary.id,
                ratio = (1f - prefs.splitRatio).coerceIn(0.3f, 0.7f),
                sideBySide = prefs.splitSideBySide
            )
        }
    }

    fun setSplitRatio(ratio: Float) {
        val prefs = uiState.value.prefs
        val primaryId = uiState.value.splitPrimaryShortcut?.id ?: prefs.splitPrimaryId
        val secondaryId = uiState.value.splitSecondaryShortcut?.id ?: prefs.splitSecondaryId
        viewModelScope.launch {
            repository.setSplitConfig(
                primaryId = primaryId,
                secondaryId = secondaryId,
                ratio = ratio.coerceIn(0.3f, 0.7f),
                sideBySide = prefs.splitSideBySide
            )
        }
    }

    fun setSplitSideBySide(sideBySide: Boolean) {
        val prefs = uiState.value.prefs
        val primaryId = uiState.value.splitPrimaryShortcut?.id ?: prefs.splitPrimaryId
        val secondaryId = uiState.value.splitSecondaryShortcut?.id ?: prefs.splitSecondaryId
        viewModelScope.launch {
            repository.setSplitConfig(
                primaryId = primaryId,
                secondaryId = secondaryId,
                ratio = prefs.splitRatio,
                sideBySide = sideBySide
            )
        }
    }

    fun applySplitPair(pair: SplitPairEntity) {
        viewModelScope.launch {
            repository.setSplitConfig(
                primaryId = pair.primaryShortcutId,
                secondaryId = pair.secondaryShortcutId,
                ratio = pair.splitRatio,
                sideBySide = pair.orientationEnum == SplitOrientation.SIDE_BY_SIDE
            )
            _toastMessage.tryEmit("Đã nạp cặp \"${pair.name}\"")
        }
    }

    fun saveCurrentSplitPair(customName: String) {
        val primary = uiState.value.splitPrimaryShortcut ?: return
        val secondary = uiState.value.splitSecondaryShortcut ?: return
        val prefs = uiState.value.prefs
        val finalName = customName.trim().ifBlank {
            "${primary.displayName} + ${secondary.displayName}"
        }
        viewModelScope.launch {
            repository.saveSplitPair(
                name = finalName,
                primaryId = primary.id,
                secondaryId = secondary.id,
                ratio = prefs.splitRatio,
                sideBySide = prefs.splitSideBySide
            )
            _toastMessage.tryEmit("Đã lưu cặp \"$finalName\"")
        }
    }

    fun deleteSplitPair(pair: SplitPairEntity) {
        viewModelScope.launch {
            repository.deleteSplitPair(pair)
            _toastMessage.tryEmit("Đã xóa cặp \"${pair.name}\"")
        }
    }

    fun launchSplitPair(
        context: Context,
        primary: CarAppShortcutEntity,
        secondary: CarAppShortcutEntity,
        pairId: String = ""
    ) {
        val prefs = uiState.value.prefs
        val lockActive = prefs.isDrivingMode && prefs.lockParkedWhileDriving
        if (lockActive && (primary.safetyTierEnum == SafetyTier.PARKED_ONLY ||
                secondary.safetyTierEnum == SafetyTier.PARKED_ONLY)
        ) {
            _toastMessage.tryEmit("Có ứng dụng chỉ dùng khi đỗ xe. Hãy chuyển sang Đang đỗ xe để mở chia đôi.")
            return
        }

        val result = IntentLauncher.launchSplitScreenPair(context, primary, secondary)
        viewModelScope.launch {
            repository.recordSplitPairUsage(
                pairId = pairId,
                detail = "${primary.displayName} + ${secondary.displayName}"
            )
        }
        when (result) {
            is LaunchResult.Success -> _toastMessage.tryEmit(result.message)
            is LaunchResult.Failure -> _toastMessage.tryEmit(result.message)
        }
    }

    private data class Quint<A, B, C, D, E>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D,
        val fifth: E
    )

    class Factory(private val repository: AutoBridgeRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AutoBridgeViewModel(repository) as T
        }
    }
}
