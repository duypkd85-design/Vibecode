package com.example.ui.screens

import android.graphics.drawable.Drawable
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.CarAppShortcutEntity
import com.example.data.local.SafetyTier
import com.example.ui.components.AppIconTile
import com.example.ui.components.ShortcutSafetyBadges
import com.example.ui.viewmodel.AutoBridgeUiState

@Composable
fun DashboardScreen(
    state: AutoBridgeUiState,
    loadIcon: (String) -> Drawable?,
    onOpenPreview: () -> Unit,
    onOpenApps: () -> Unit,
    onOpenSplit: () -> Unit,
    onOpenAaSettings: () -> Unit,
    onToggleDrivingMode: (Boolean) -> Unit,
    onLaunchShortcut: (CarAppShortcutEntity) -> Unit,
    onLaunchActiveSplit: (CarAppShortcutEntity, CarAppShortcutEntity) -> Unit,
    onTogglePin: (CarAppShortcutEntity) -> Unit,
    onMoveItem: (Int, Int) -> Unit,
    onAddShortcut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val maxShown = state.prefs.maxCarGridItems

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = scheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.app_tagline),
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = scheme.primaryContainer,
                    border = BorderStroke(0.5.dp, scheme.primary.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DirectionsCar,
                            contentDescription = null,
                            tint = scheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = state.activeProfile?.name ?: "Đi làm",
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.onPrimaryContainer,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Hero Cockpit Card with live CarConnection status
        item {
            ConnectionHeroCard(
                statusLabel = state.connectionStatus.labelVi,
                statusDesc = state.connectionStatus.descriptionVi,
                isConnected = state.connectionStatus.isConnected,
                onOpenPreview = onOpenPreview,
                onOpenAaSettings = onOpenAaSettings
            )
        }

        // 3 Telemetry Stat Tiles
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CockpitStatTile(
                    label = stringResource(R.string.stat_pinned),
                    value = "${state.pinnedCount}/$maxShown",
                    accent = scheme.primary,
                    icon = Icons.Filled.PushPin,
                    modifier = Modifier.weight(1f)
                )
                CockpitStatTile(
                    label = stringResource(R.string.stat_aa_ready),
                    value = "${state.aaNativeCount}",
                    accent = scheme.secondary,
                    icon = Icons.Filled.VerifiedUser,
                    modifier = Modifier.weight(1f)
                )
                CockpitStatTile(
                    label = stringResource(R.string.stat_safe_mode),
                    value = if (state.prefs.isDrivingMode) "Lái" else "Đỗ",
                    accent = if (state.prefs.isDrivingMode) scheme.secondary else scheme.tertiary,
                    icon = if (state.prefs.isDrivingMode) Icons.Filled.Shield else Icons.Filled.LocalParking,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Driving vs Parked Safety Mode Switcher
        item {
            SafetyModeSwitcher(
                isDrivingMode = state.prefs.isDrivingMode,
                lockEnabled = state.prefs.lockParkedWhileDriving,
                onSelectMode = onToggleDrivingMode
            )
        }

        // Split Screen Active Pair Quick Card
        if (state.splitPrimaryShortcut != null && state.splitSecondaryShortcut != null) {
            item {
                val p = state.splitPrimaryShortcut!!
                val s = state.splitSecondaryShortcut!!
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = scheme.surfaceContainer,
                    border = BorderStroke(0.8.dp, scheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenSplit)
                        .testTag("dashboard_split_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            AppIconTile(shortcut = p, loadDrawable = loadIcon, size = 38.dp)
                            AppIconTile(shortcut = s, loadDrawable = loadIcon, size = 38.dp)
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Chia đôi màn hình",
                                style = MaterialTheme.typography.titleSmall,
                                color = scheme.primary
                            )
                            Text(
                                text = "${p.displayName} + ${s.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = { onLaunchActiveSplit(p, s) },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("dashboard_launch_split_button")
                        ) {
                            Icon(Icons.Filled.Splitscreen, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Mở", maxLines = 1)
                        }
                    }
                }
            }
        }

        // Quick Actions Horizontal Strip
        if (state.pinnedShortcuts.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.section_quick_actions),
                            style = MaterialTheme.typography.titleLarge
                        )
                        TextButton(
                            onClick = onAddShortcut,
                            modifier = Modifier.testTag("dashboard_add_shortcut_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.btn_add_shortcut))
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.pinnedShortcuts.take(6), key = { "quick_${it.id}" }) { item ->
                            val locked = state.prefs.isDrivingMode &&
                                state.prefs.lockParkedWhileDriving &&
                                item.safetyTierEnum == SafetyTier.PARKED_ONLY
                            QuickActionChipCard(
                                shortcut = item,
                                isLocked = locked,
                                loadIcon = loadIcon,
                                onClick = { onLaunchShortcut(item) }
                            )
                        }
                    }
                }
            }
        }

        // Pinned Apps Reorderable Section Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.section_pinned_apps),
                    style = MaterialTheme.typography.titleLarge
                )
                TextButton(
                    onClick = onOpenApps,
                    modifier = Modifier.testTag("dashboard_manage_apps_button")
                ) {
                    Text(stringResource(R.string.btn_manage_all))
                }
            }
        }

        if (state.pinnedShortcuts.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = scheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Chưa có ứng dụng nào được ghim",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Chuyển sang mục Ứng dụng để chọn các app bản đồ, âm nhạc hoặc tạo lối tắt riêng cho màn hình xe.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Button(onClick = onOpenApps) {
                            Text("Chọn ứng dụng ngay")
                        }
                    }
                }
            }
        } else {
            itemsIndexed(
                items = state.pinnedShortcuts,
                key = { _, item -> item.id }
            ) { index, shortcut ->
                val isLocked = state.prefs.isDrivingMode &&
                    state.prefs.lockParkedWhileDriving &&
                    shortcut.safetyTierEnum == SafetyTier.PARKED_ONLY
                val exceedsPageLimit = index >= maxShown

                PinnedShortcutRowCard(
                    shortcut = shortcut,
                    position = index + 1,
                    isFirst = index == 0,
                    isLast = index == state.pinnedShortcuts.lastIndex,
                    isLocked = isLocked,
                    exceedsLimit = exceedsPageLimit,
                    loadIcon = loadIcon,
                    onMoveUp = { onMoveItem(index, index - 1) },
                    onMoveDown = { onMoveItem(index, index + 1) },
                    onLaunch = { onLaunchShortcut(shortcut) },
                    onUnpin = { onTogglePin(shortcut) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun ConnectionHeroCard(
    statusLabel: String,
    statusDesc: String,
    isConnected: Boolean,
    onOpenPreview: () -> Unit,
    onOpenAaSettings: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_cockpit_hero)
    } else {
        null
    }

    val pulseTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(950),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )
    val dotColor = if (isConnected) scheme.secondary else scheme.primary

    Card(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, if (isConnected) scheme.secondary.copy(alpha = 0.5f) else scheme.outline.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9.2f)
        ) {
            AsyncImage(
                model = R.drawable.img_cockpit_hero,
                contentDescription = stringResource(R.string.cd_cockpit_hero),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF070B12).copy(alpha = 0.55f),
                                Color(0xFF070B12).copy(alpha = 0.85f),
                                Color(0xFF070B12).copy(alpha = 0.96f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF0B131E).copy(alpha = 0.82f),
                    border = BorderStroke(0.8.dp, dotColor.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .alpha(pulseAlpha)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        Text(
                            text = if (isConnected) "Đã đồng bộ xe" else "Sẵn sàng kết nối",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = statusDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onOpenPreview,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = scheme.primary,
                                contentColor = Color(0xFF041C2B)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hero_open_preview_button")
                        ) {
                            Icon(Icons.Filled.Speed, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.btn_open_preview),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenAaSettings,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("hero_open_aa_settings_button")
                        ) {
                            Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("AA", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CockpitStatTile(
    label: String,
    value: String,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SafetyModeSwitcher(
    isDrivingMode: Boolean,
    lockEnabled: Boolean,
    onSelectMode: (Boolean) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = scheme.surfaceContainer,
        border = BorderStroke(0.8.dp, scheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Chế độ bảo vệ người lái",
                    style = MaterialTheme.typography.titleSmall,
                    color = scheme.onSurface
                )
                Text(
                    text = if (isDrivingMode && lockEnabled) "Đang khóa mục đỗ xe" else "Đang mở đầy đủ",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isDrivingMode) scheme.secondary else scheme.tertiary
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val driveBg by animateColorAsState(
                    if (isDrivingMode) scheme.secondaryContainer else scheme.surfaceContainerHigh,
                    label = "driveBg"
                )
                val parkBg by animateColorAsState(
                    if (!isDrivingMode) scheme.tertiaryContainer else scheme.surfaceContainerHigh,
                    label = "parkBg"
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = driveBg,
                    border = if (isDrivingMode) BorderStroke(1.dp, scheme.secondary) else null,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectMode(true) }
                        .testTag("mode_driving_button")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Shield,
                            contentDescription = null,
                            tint = if (isDrivingMode) scheme.secondary else scheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.mode_driving),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isDrivingMode) scheme.onSecondaryContainer else scheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = parkBg,
                    border = if (!isDrivingMode) BorderStroke(1.dp, scheme.tertiary) else null,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectMode(false) }
                        .testTag("mode_parked_button")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.LocalParking,
                            contentDescription = null,
                            tint = if (!isDrivingMode) scheme.tertiary else scheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.mode_parked),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (!isDrivingMode) scheme.onTertiaryContainer else scheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionChipCard(
    shortcut: CarAppShortcutEntity,
    isLocked: Boolean,
    loadIcon: (String) -> Drawable?,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = scheme.surfaceContainer,
        border = BorderStroke(
            0.8.dp,
            if (isLocked) scheme.tertiary.copy(alpha = 0.4f) else scheme.outline.copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .width(126.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("quick_action_${shortcut.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppIconTile(
                shortcut = shortcut,
                loadDrawable = loadIcon,
                size = 42.dp,
                isLocked = isLocked
            )
            Text(
                text = shortcut.displayName,
                style = MaterialTheme.typography.titleSmall,
                color = scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isLocked) "Khóa khi lái" else shortcut.categoryEnum.labelVi,
                style = MaterialTheme.typography.labelSmall,
                color = if (isLocked) scheme.tertiary else scheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PinnedShortcutRowCard(
    shortcut: CarAppShortcutEntity,
    position: Int,
    isFirst: Boolean,
    isLast: Boolean,
    isLocked: Boolean,
    exceedsLimit: Boolean,
    loadIcon: (String) -> Drawable?,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onLaunch: () -> Unit,
    onUnpin: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = scheme.surfaceContainer,
        border = BorderStroke(
            0.8.dp,
            when {
                isLocked -> scheme.tertiary.copy(alpha = 0.45f)
                exceedsLimit -> scheme.outline.copy(alpha = 0.2f)
                else -> scheme.outline.copy(alpha = 0.45f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (exceedsLimit) 0.72f else 1f)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onLaunch)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$position",
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.width(18.dp)
            )
            AppIconTile(
                shortcut = shortcut,
                loadDrawable = loadIcon,
                size = 46.dp,
                isLocked = isLocked
            )
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = shortcut.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                ShortcutSafetyBadges(shortcut = shortcut, isLocked = isLocked)
                if (exceedsLimit) {
                    Text(
                        text = "Nằm ngoài giới hạn trang đầu màn hình xe",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
            Column {
                IconButton(
                    onClick = onMoveUp,
                    enabled = !isFirst,
                    modifier = Modifier.testTag("move_up_${shortcut.id}")
                ) {
                    Icon(
                        Icons.Filled.ArrowUpward,
                        contentDescription = "Di chuyển lên",
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onMoveDown,
                    enabled = !isLast,
                    modifier = Modifier.testTag("move_down_${shortcut.id}")
                ) {
                    Icon(
                        Icons.Filled.ArrowDownward,
                        contentDescription = "Di chuyển xuống",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            IconButton(
                onClick = onLaunch,
                modifier = Modifier.testTag("launch_${shortcut.id}")
            ) {
                Icon(
                    Icons.Filled.OpenInNew,
                    contentDescription = "Mở ${shortcut.displayName}",
                    tint = scheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
