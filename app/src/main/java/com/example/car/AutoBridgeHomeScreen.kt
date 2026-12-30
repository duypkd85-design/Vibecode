package com.example.car

import android.content.Intent
import android.net.Uri
import androidx.car.app.CarContext
import androidx.car.app.CarToast
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.CarColor
import androidx.car.app.model.CarIcon
import androidx.car.app.model.GridItem
import androidx.car.app.model.GridTemplate
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.MessageTemplate
import androidx.car.app.model.Pane
import androidx.car.app.model.PaneTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import androidx.core.graphics.drawable.IconCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.example.AutoBridgeApp
import com.example.R
import com.example.data.local.AppCategory
import com.example.data.local.CarAppShortcutEntity
import com.example.data.local.LaunchActionType
import com.example.data.local.SafetyTier
import com.example.data.local.SplitPairEntity
import com.example.data.preferences.UserPreferences
import com.example.data.system.IntentLauncher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class AutoBridgeHomeScreen(carContext: CarContext) : Screen(carContext) {
    private val appContainer = (carContext.applicationContext as AutoBridgeApp).container
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var observerJob: Job? = null

    private var pinnedItems: List<CarAppShortcutEntity> = emptyList()
    private var allItems: List<CarAppShortcutEntity> = emptyList()
    private var splitPairs: List<SplitPairEntity> = emptyList()
    private var prefs: UserPreferences = UserPreferences()
    private var isLoading: Boolean = true

    init {
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                observerJob?.cancel()
                observerJob = scope.launch {
                    appContainer.repository.ensureSeeded()
                    combine(
                        appContainer.repository.allShortcuts,
                        appContainer.repository.pinnedShortcuts,
                        appContainer.repository.splitPairs,
                        appContainer.repository.preferences
                    ) { all, pinned, pairs, userPrefs ->
                        CarHomeData(all, pinned, pairs, userPrefs)
                    }.collect { data ->
                        allItems = data.all
                        pinnedItems = data.pinned
                        splitPairs = data.pairs
                        prefs = data.prefs
                        isLoading = false
                        invalidate()
                    }
                }
            }

            override fun onStop(owner: LifecycleOwner) {
                observerJob?.cancel()
            }

            override fun onDestroy(owner: LifecycleOwner) {
                scope.cancel()
            }
        })
    }

    override fun onGetTemplate(): Template {
        val actionStrip = ActionStrip.Builder()
            .addAction(
                Action.Builder()
                    .setTitle("Chia đôi")
                    .setOnClickListener {
                        screenManager.push(
                            AutoBridgeSplitPairsScreen(
                                carContext = carContext,
                                pairs = splitPairs,
                                allShortcuts = allItems,
                                onSelectPair = { pair, p, s ->
                                    scope.launch {
                                        appContainer.repository.recordSplitPairUsage(pair.id, pair.name)
                                    }
                                    val res = IntentLauncher.launchSplitScreenPair(carContext, p, s)
                                    val msg = when (res) {
                                        is com.example.data.system.LaunchResult.Success -> "Đã kích hoạt: ${pair.name}"
                                        is com.example.data.system.LaunchResult.Failure -> res.message
                                    }
                                    CarToast.makeText(carContext, msg, CarToast.LENGTH_SHORT).show()
                                }
                            )
                        )
                    }
                    .build()
            )
            .addAction(
                Action.Builder()
                    .setTitle(if (prefs.isDrivingMode) "Đang lái" else "Đang đỗ")
                    .setIcon(
                        CarIcon.Builder(
                            IconCompat.createWithResource(
                                carContext,
                                if (prefs.isDrivingMode) R.drawable.ic_car_shield else R.drawable.ic_car_park
                            )
                        ).build()
                    )
                    .setOnClickListener {
                        scope.launch {
                            val next = !prefs.isDrivingMode
                            appContainer.repository.setDrivingMode(next)
                            CarToast.makeText(
                                carContext,
                                if (next) "Đã bật chế độ Đang lái xe an toàn" else "Đã mở chế độ Đang đỗ xe",
                                CarToast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    .build()
            )
            .build()

        if (isLoading) {
            return GridTemplate.Builder()
                .setTitle(carContext.getString(R.string.car_home_title))
                .setHeaderAction(Action.APP_ICON)
                .setLoading(true)
                .build()
        }

        val visibleItems = pinnedItems.take(prefs.maxCarGridItems.coerceIn(4, 8))
        if (visibleItems.isEmpty()) {
            return MessageTemplate.Builder(carContext.getString(R.string.car_empty_pinned))
                .setTitle(carContext.getString(R.string.car_home_title))
                .setHeaderAction(Action.APP_ICON)
                .setActionStrip(actionStrip)
                .build()
        }

        val listBuilder = ItemList.Builder()
        for (shortcut in visibleItems) {
            val isLocked = prefs.isDrivingMode &&
                prefs.lockParkedWhileDriving &&
                shortcut.safetyTierEnum == SafetyTier.PARKED_ONLY

            val iconRes = when {
                isLocked -> R.drawable.ic_car_park
                shortcut.categoryEnum == AppCategory.NAVIGATION -> R.drawable.ic_car_nav
                shortcut.categoryEnum == AppCategory.MEDIA -> R.drawable.ic_car_media
                shortcut.categoryEnum == AppCategory.COMMUNICATION -> R.drawable.ic_car_phone
                shortcut.categoryEnum == AppCategory.PARKED_UTILITY -> R.drawable.ic_car_park
                else -> R.drawable.ic_car_app
            }

            val tintColor = when {
                isLocked -> CarColor.YELLOW
                shortcut.safetyTierEnum == SafetyTier.DRIVING_SAFE -> CarColor.GREEN
                else -> CarColor.PRIMARY
            }

            val gridItem = GridItem.Builder()
                .setTitle(shortcut.displayName)
                .setText(if (isLocked) "Chỉ khi đỗ" else shortcut.categoryEnum.labelVi)
                .setImage(
                    CarIcon.Builder(IconCompat.createWithResource(carContext, iconRes))
                        .setTint(tintColor)
                        .build()
                )
                .setOnClickListener { handleShortcutClick(shortcut, isLocked) }
                .build()

            listBuilder.addItem(gridItem)
        }

        return GridTemplate.Builder()
            .setTitle("AutoBridge • ${if (prefs.isDrivingMode) "An toàn lái" else "Đỗ xe"}")
            .setHeaderAction(Action.APP_ICON)
            .setActionStrip(actionStrip)
            .setSingleList(listBuilder.build())
            .build()
    }

    private fun handleShortcutClick(shortcut: CarAppShortcutEntity, isLocked: Boolean) {
        if (isLocked) {
            screenManager.push(
                AutoBridgeParkedNoticeScreen(
                    carContext = carContext,
                    shortcut = shortcut,
                    onSwitchToParked = {
                        scope.launch {
                            appContainer.repository.setDrivingMode(false)
                        }
                    }
                )
            )
            return
        }

        scope.launch {
            appContainer.repository.recordShortcutLaunch(shortcut, "Android Auto")
        }

        val handled = when (shortcut.actionTypeEnum) {
            LaunchActionType.GEO_URI -> tryStartCarApp(
                Intent(CarContext.ACTION_NAVIGATE, Uri.parse(shortcut.actionUri.ifBlank { "geo:0,0?q=" }))
            )
            LaunchActionType.TEL_URI -> tryStartCarApp(
                Intent(Intent.ACTION_DIAL, Uri.parse(shortcut.actionUri.ifBlank { "tel:" }))
            )
            LaunchActionType.SMS_URI -> {
                CarToast.makeText(
                    carContext,
                    "Mở ${shortcut.displayName} trên điện thoại để gửi tin nhắn an toàn",
                    CarToast.LENGTH_SHORT
                ).show()
                true
            }
            LaunchActionType.WEB_URI,
            LaunchActionType.APP_INTENT -> false
        }

        if (!handled) {
            screenManager.push(
                AutoBridgeShortcutDetailScreen(carContext, shortcut)
            )
        }
    }

    private fun tryStartCarApp(intent: Intent): Boolean {
        return runCatching {
            carContext.startCarApp(intent)
            true
        }.getOrElse {
            CarToast.makeText(
                carContext,
                "Ứng dụng đích chưa hỗ trợ mở trực tiếp từ màn hình xe",
                CarToast.LENGTH_SHORT
            ).show()
            false
        }
    }
}

class AutoBridgeParkedNoticeScreen(
    carContext: CarContext,
    private val shortcut: CarAppShortcutEntity,
    private val onSwitchToParked: () -> Unit
) : Screen(carContext) {
    override fun onGetTemplate(): Template {
        return MessageTemplate.Builder(
            "${shortcut.displayName} — ${carContext.getString(R.string.car_parked_notice_body)}"
        )
            .setTitle(carContext.getString(R.string.car_parked_notice_title))
            .setHeaderAction(Action.BACK)
            .setIcon(
                CarIcon.Builder(
                    IconCompat.createWithResource(carContext, R.drawable.ic_car_park)
                ).setTint(CarColor.YELLOW).build()
            )
            .addAction(
                Action.Builder()
                    .setTitle(carContext.getString(R.string.car_action_switch_park))
                    .setOnClickListener {
                        onSwitchToParked()
                        screenManager.pop()
                    }
                    .build()
            )
            .addAction(
                Action.Builder()
                    .setTitle(carContext.getString(R.string.car_action_back))
                    .setOnClickListener { screenManager.pop() }
                    .build()
            )
            .build()
    }
}

class AutoBridgeShortcutDetailScreen(
    carContext: CarContext,
    private val shortcut: CarAppShortcutEntity
) : Screen(carContext) {
    override fun onGetTemplate(): Template {
        val paneBuilder = Pane.Builder()
            .addRow(
                Row.Builder()
                    .setTitle(shortcut.displayName)
                    .addText(shortcut.subtitle.ifBlank { shortcut.categoryEnum.labelVi })
                    .build()
            )
            .addRow(
                Row.Builder()
                    .setTitle("Trạng thái an toàn")
                    .addText(shortcut.safetyTierEnum.labelVi)
                    .build()
            )
            .addAction(
                Action.Builder()
                    .setTitle(carContext.getString(R.string.car_action_open_phone))
                    .setOnClickListener {
                        val res = IntentLauncher.launchShortcut(carContext, shortcut)
                        val msg = when (res) {
                            is com.example.data.system.LaunchResult.Success -> "Đã chuyển tiếp mở trên điện thoại"
                            is com.example.data.system.LaunchResult.Failure -> res.message
                        }
                        CarToast.makeText(carContext, msg, CarToast.LENGTH_SHORT).show()
                    }
                    .build()
            )

        return PaneTemplate.Builder(paneBuilder.build())
            .setTitle(shortcut.categoryEnum.labelVi)
            .setHeaderAction(Action.BACK)
            .build()
    }
}

private data class CarHomeData(
    val all: List<CarAppShortcutEntity>,
    val pinned: List<CarAppShortcutEntity>,
    val pairs: List<SplitPairEntity>,
    val prefs: UserPreferences
)

class AutoBridgeSplitPairsScreen(
    carContext: CarContext,
    private val pairs: List<SplitPairEntity>,
    private val allShortcuts: List<CarAppShortcutEntity>,
    private val onSelectPair: (SplitPairEntity, CarAppShortcutEntity, CarAppShortcutEntity) -> Unit
) : Screen(carContext) {
    override fun onGetTemplate(): Template {
        if (pairs.isEmpty()) {
            return MessageTemplate.Builder("Chưa có cặp ứng dụng chia đôi. Hãy tạo trong mục Chia đôi trên điện thoại.")
                .setTitle("Chia đôi màn hình")
                .setHeaderAction(Action.BACK)
                .build()
        }

        val listBuilder = ItemList.Builder()
        pairs.take(6).forEach { pair ->
            val p = allShortcuts.firstOrNull { it.id == pair.primaryShortcutId }
            val s = allShortcuts.firstOrNull { it.id == pair.secondaryShortcutId }
            val pct = (pair.splitRatio * 100).toInt()
            listBuilder.addItem(
                Row.Builder()
                    .setTitle(pair.name)
                    .addText("Tỷ lệ $pct/${100 - pct} • ${pair.orientationEnum.labelVi}")
                    .setOnClickListener {
                        if (p != null && s != null) {
                            onSelectPair(pair, p, s)
                        } else {
                            CarToast.makeText(carContext, "Không tìm thấy đủ 2 ứng dụng trong cặp này", CarToast.LENGTH_SHORT).show()
                        }
                    }
                    .build()
            )
        }

        return ListTemplate.Builder()
            .setTitle("Cặp chia đôi màn hình")
            .setHeaderAction(Action.BACK)
            .setSingleList(listBuilder.build())
            .build()
    }
}
