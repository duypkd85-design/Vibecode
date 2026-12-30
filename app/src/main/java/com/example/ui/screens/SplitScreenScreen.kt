package com.example.ui.screens

import android.graphics.drawable.Drawable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewWeek
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CarAppShortcutEntity
import com.example.data.local.LaunchActionType
import com.example.data.local.SafetyTier
import com.example.data.local.SplitPairEntity
import com.example.ui.components.AppIconTile
import com.example.ui.components.ShortcutSafetyBadges
import com.example.ui.viewmodel.AutoBridgeUiState

@Composable
fun SplitScreenScreen(
    state: AutoBridgeUiState,
    loadIcon: (String) -> Drawable?,
    onSelectPrimary: (CarAppShortcutEntity) -> Unit,
    onSelectSecondary: (CarAppShortcutEntity) -> Unit,
    onSwapApps: () -> Unit,
    onSetRatio: (Float) -> Unit,
    onSetSideBySide: (Boolean) -> Unit,
    onToggleDrivingMode: (Boolean) -> Unit,
    onLaunchSingle: (CarAppShortcutEntity) -> Unit,
    onLaunchPair: (CarAppShortcutEntity, CarAppShortcutEntity, String) -> Unit,
    onApplyPair: (SplitPairEntity) -> Unit,
    onSavePair: (String) -> Unit,
    onDeletePair: (SplitPairEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val primary = state.splitPrimaryShortcut
    val secondary = state.splitSecondaryShortcut
    val sideBySide = state.prefs.splitSideBySide
    val lockActive = state.prefs.isDrivingMode && state.prefs.lockParkedWhileDriving

    var pickingSlot by remember { mutableStateOf<Int?>(null) } // 1 = primary, 2 = secondary
    var showSaveDialog by remember { mutableStateOf(false) }

    val animatedRatio by animateFloatAsState(
        targetValue = state.prefs.splitRatio.coerceIn(0.3f, 0.7f),
        animationSpec = spring(stiffness = 380f),
        label = "splitRatio"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Chia đôi màn hình",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Chạy và điều khiển song song 2 ứng dụng mượt mà trên điện thoại, máy tính bảng và màn hình ô tô.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant
                )
            }
        }

        // Orientation + Ratio Controls
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = sideBySide,
                        onClick = { onSetSideBySide(true) },
                        leadingIcon = {
                            Icon(Icons.Filled.ViewWeek, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("Ngang") },
                        modifier = Modifier.testTag("split_orient_horizontal")
                    )
                    FilterChip(
                        selected = !sideBySide,
                        onClick = { onSetSideBySide(false) },
                        leadingIcon = {
                            Icon(Icons.Filled.ViewAgenda, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("Dọc") },
                        modifier = Modifier.testTag("split_orient_vertical")
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "${(animatedRatio * 100).toInt()} / ${100 - (animatedRatio * 100).toInt()}",
                        style = MaterialTheme.typography.labelLarge,
                        color = scheme.primary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0.4f to "40/60", 0.5f to "50/50", 0.6f to "60/40", 0.7f to "70/30").forEach { (ratio, label) ->
                        val active = kotlin.math.abs(state.prefs.splitRatio - ratio) < 0.04f
                        FilterChip(
                            selected = active,
                            onClick = { onSetRatio(ratio) },
                            label = { Text(label) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("split_ratio_${label.replace("/", "_")}")
                        )
                    }
                }
            }
        }

        // Interactive Dual-App Stage
        if (primary != null && secondary != null) {
            item {
                val primaryLocked = lockActive && primary.safetyTierEnum == SafetyTier.PARKED_ONLY
                val secondaryLocked = lockActive && secondary.safetyTierEnum == SafetyTier.PARKED_ONLY

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF070B12),
                    border = BorderStroke(1.5.dp, scheme.outline.copy(alpha = 0.55f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (sideBySide) 310.dp else 440.dp)
                ) {
                    if (sideBySide) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SplitAppPane(
                                shortcut = primary,
                                slotLabel = "Khung 1",
                                isLocked = primaryLocked,
                                loadIcon = loadIcon,
                                onChangeApp = { pickingSlot = 1 },
                                onOpenApp = { onLaunchSingle(primary) },
                                onUnlockParked = { onToggleDrivingMode(false) },
                                modifier = Modifier
                                    .weight(animatedRatio)
                                    .fillMaxHeight()
                            )

                            // Divider + Swap Control
                            Column(
                                modifier = Modifier
                                    .padding(horizontal = 2.dp)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .weight(1f)
                                        .background(scheme.primary.copy(alpha = 0.25f))
                                )
                                IconButton(
                                    onClick = onSwapApps,
                                    modifier = Modifier.testTag("split_swap_button")
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = scheme.primaryContainer,
                                        border = BorderStroke(1.dp, scheme.primary.copy(alpha = 0.55f))
                                    ) {
                                        Icon(
                                            Icons.Filled.SwapHoriz,
                                            contentDescription = "Hoán đổi 2 ứng dụng",
                                            tint = scheme.primary,
                                            modifier = Modifier
                                                .padding(6.dp)
                                                .size(18.dp)
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .weight(1f)
                                        .background(scheme.primary.copy(alpha = 0.25f))
                                )
                            }

                            SplitAppPane(
                                shortcut = secondary,
                                slotLabel = "Khung 2",
                                isLocked = secondaryLocked,
                                loadIcon = loadIcon,
                                onChangeApp = { pickingSlot = 2 },
                                onOpenApp = { onLaunchSingle(secondary) },
                                onUnlockParked = { onToggleDrivingMode(false) },
                                modifier = Modifier
                                    .weight(1f - animatedRatio)
                                    .fillMaxHeight()
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            SplitAppPane(
                                shortcut = primary,
                                slotLabel = "Khung 1",
                                isLocked = primaryLocked,
                                loadIcon = loadIcon,
                                onChangeApp = { pickingSlot = 1 },
                                onOpenApp = { onLaunchSingle(primary) },
                                onUnlockParked = { onToggleDrivingMode(false) },
                                modifier = Modifier
                                    .weight(animatedRatio)
                                    .fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .height(2.dp)
                                        .weight(1f)
                                        .background(scheme.primary.copy(alpha = 0.25f))
                                )
                                IconButton(
                                    onClick = onSwapApps,
                                    modifier = Modifier.testTag("split_swap_button")
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = scheme.primaryContainer,
                                        border = BorderStroke(1.dp, scheme.primary.copy(alpha = 0.55f))
                                    ) {
                                        Icon(
                                            Icons.Filled.SwapVert,
                                            contentDescription = "Hoán đổi 2 ứng dụng",
                                            tint = scheme.primary,
                                            modifier = Modifier
                                                .padding(6.dp)
                                                .size(18.dp)
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .height(2.dp)
                                        .weight(1f)
                                        .background(scheme.primary.copy(alpha = 0.25f))
                                )
                            }

                            SplitAppPane(
                                shortcut = secondary,
                                slotLabel = "Khung 2",
                                isLocked = secondaryLocked,
                                loadIcon = loadIcon,
                                onChangeApp = { pickingSlot = 2 },
                                onOpenApp = { onLaunchSingle(secondary) },
                                onUnlockParked = { onToggleDrivingMode(false) },
                                modifier = Modifier
                                    .weight(1f - animatedRatio)
                                    .fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Primary Split Launch + Save Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onLaunchPair(primary, secondary, "") },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("launch_split_pair_button")
                    ) {
                        Icon(Icons.Filled.Splitscreen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Mở chia đôi ngay", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = { showSaveDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("save_split_pair_button")
                    ) {
                        Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Lưu cặp")
                    }
                }
            }
        }

        // Info Hint Card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = scheme.surfaceContainerLow,
                border = BorderStroke(0.8.dp, scheme.primary.copy(alpha = 0.28f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (lockActive) Icons.Filled.Shield else Icons.Filled.LocalParking,
                        contentDescription = null,
                        tint = if (lockActive) scheme.secondary else scheme.tertiary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Nút \"Mở chia đôi ngay\" sử dụng cơ chế đa cửa sổ gốc của Android (FLAG_ACTIVITY_LAUNCH_ADJACENT) để mở 2 ứng dụng cạnh nhau mượt mà, không cần quyền Trợ năng hay vẽ đè màn hình.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
        }

        // Saved Split Pairs
        item {
            Text(
                text = "Cặp ứng dụng đã lưu (${state.splitPairs.size})",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (state.splitPairs.isEmpty()) {
            item {
                Text(
                    text = "Chưa có cặp ứng dụng nào. Hãy chọn 2 ứng dụng ở trên rồi nhấn \"Lưu cặp\".",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
        } else {
            items(state.splitPairs, key = { it.id }) { pair ->
                val p = state.allShortcuts.firstOrNull { it.id == pair.primaryShortcutId }
                val s = state.allShortcuts.firstOrNull { it.id == pair.secondaryShortcutId }
                SavedSplitPairCard(
                    pair = pair,
                    primary = p,
                    secondary = s,
                    loadIcon = loadIcon,
                    onApply = { onApplyPair(pair) },
                    onLaunch = {
                        if (p != null && s != null) {
                            onLaunchPair(p, s, pair.id)
                        }
                    },
                    onDelete = { onDeletePair(pair) }
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (pickingSlot != null) {
        AppPickerBottomSheet(
            title = if (pickingSlot == 1) "Chọn ứng dụng cho Khung 1" else "Chọn ứng dụng cho Khung 2",
            shortcuts = state.allShortcuts,
            loadIcon = loadIcon,
            onDismiss = { pickingSlot = null },
            onSelect = { chosen ->
                if (pickingSlot == 1) onSelectPrimary(chosen) else onSelectSecondary(chosen)
                pickingSlot = null
            }
        )
    }

    if (showSaveDialog && primary != null && secondary != null) {
        var pairName by remember {
            mutableStateOf("${primary.displayName} + ${secondary.displayName}")
        }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Lưu cặp chia đôi") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Lưu cấu hình hiện tại (${(state.prefs.splitRatio * 100).toInt()}/${100 - (state.prefs.splitRatio * 100).toInt()} • ${if (sideBySide) "Ngang" else "Dọc"}) để mở lại nhanh chỉ với 1 chạm.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = pairName,
                        onValueChange = { pairName = it },
                        label = { Text("Tên cặp ứng dụng") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSavePair(pairName)
                    showSaveDialog = false
                }) {
                    Text("Lưu")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }
}

@Composable
private fun SplitAppPane(
    shortcut: CarAppShortcutEntity,
    slotLabel: String,
    isLocked: Boolean,
    loadIcon: (String) -> Drawable?,
    onChangeApp: () -> Unit,
    onOpenApp: () -> Unit,
    onUnlockParked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isLocked) Color(0xFF1F160A) else Color(0xFF111A27),
        border = BorderStroke(
            0.8.dp,
            if (isLocked) scheme.tertiary.copy(alpha = 0.55f) else scheme.primary.copy(alpha = 0.35f)
        ),
        modifier = modifier
    ) {
        if (isLocked) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Filled.Lock,
                    contentDescription = null,
                    tint = scheme.tertiary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = shortcut.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Khóa khi lái xe",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.tertiary
                )
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onUnlockParked) {
                    Text("Chuyển Đỗ xe", fontSize = 11.sp)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Pane Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        AppIconTile(
                            shortcut = shortcut,
                            loadDrawable = loadIcon,
                            size = 34.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = slotLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.primary
                            )
                            Text(
                                text = shortcut.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(onClick = onOpenApp) {
                        Icon(
                            Icons.Filled.OpenInNew,
                            contentDescription = "Mở ${shortcut.displayName}",
                            tint = scheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Contextual mini workspace inside the pane
                PaneContextualBody(
                    shortcut = shortcut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 6.dp)
                )

                // Footer switch button
                OutlinedButton(
                    onClick = onChangeApp,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                ) {
                    Text(
                        text = "Đổi ứng dụng",
                        fontSize = 11.sp,
                        color = Color(0xFFE2E8F0),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun PaneContextualBody(
    shortcut: CarAppShortcutEntity,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A111B), Color(0xFF0E1B2B))
                )
            )
            .padding(8.dp)
    ) {
        when (shortcut.actionTypeEnum) {
            LaunchActionType.GEO_URI -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    for (i in 1..3) {
                        drawLine(
                            color = scheme.primary.copy(alpha = 0.1f),
                            start = Offset(0f, h * i / 4f),
                            end = Offset(w, h * i / 4f),
                            strokeWidth = 1f
                        )
                    }
                    val path = Path().apply {
                        moveTo(w * 0.2f, h * 0.9f)
                        lineTo(w * 0.2f, h * 0.5f)
                        quadraticTo(w * 0.2f, h * 0.28f, w * 0.5f, h * 0.28f)
                        lineTo(w * 0.85f, h * 0.28f)
                    }
                    drawPath(
                        path = path,
                        color = scheme.primary.copy(alpha = 0.85f),
                        style = Stroke(width = 6f, cap = StrokeCap.Round)
                    )
                    drawCircle(scheme.secondary, radius = 7f, center = Offset(w * 0.2f, h * 0.78f))
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF064E3B).copy(alpha = 0.9f))
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.Navigation, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                    Text("Dẫn đường", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            LaunchActionType.TEL_URI -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Quay số rảnh tay",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Chạm biểu tượng ↗ để mở bàn phím gọi",
                        color = Color(0xFF94A3B8),
                        fontSize = 9.sp,
                        maxLines = 2
                    )
                }
            }
            LaunchActionType.SMS_URI -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Tin nhắn an toàn",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Ưu tiên trả lời bằng giọng nói khi lái xe",
                        color = Color(0xFF94A3B8),
                        fontSize = 9.sp,
                        maxLines = 2
                    )
                }
            }
            else -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        shortcut.subtitle.ifBlank { shortcut.categoryEnum.labelVi },
                        color = Color(0xFFCBD5E1),
                        fontSize = 10.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    ShortcutSafetyBadges(shortcut = shortcut)
                }
            }
        }
    }
}

@Composable
private fun SavedSplitPairCard(
    pair: SplitPairEntity,
    primary: CarAppShortcutEntity?,
    secondary: CarAppShortcutEntity?,
    loadIcon: (String) -> Drawable?,
    onApply: () -> Unit,
    onLaunch: () -> Unit,
    onDelete: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = scheme.surfaceContainer,
        border = BorderStroke(0.8.dp, scheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onApply)
            .testTag("saved_pair_${pair.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (primary != null && secondary != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    AppIconTile(shortcut = primary, loadDrawable = loadIcon, size = 34.dp)
                    AppIconTile(shortcut = secondary, loadDrawable = loadIcon, size = 34.dp)
                }
            } else {
                Icon(Icons.Filled.Splitscreen, contentDescription = null, tint = scheme.primary)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = pair.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${(pair.splitRatio * 100).toInt()}/${100 - (pair.splitRatio * 100).toInt()} • ${pair.orientationEnum.labelVi}",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onLaunch,
                modifier = Modifier.testTag("launch_pair_${pair.id}")
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "Mở cặp chia đôi", tint = scheme.primary)
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_pair_${pair.id}")
            ) {
                Icon(
                    Icons.Filled.DeleteOutline,
                    contentDescription = "Xóa cặp",
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppPickerBottomSheet(
    title: String,
    shortcuts: List<CarAppShortcutEntity>,
    loadIcon: (String) -> Drawable?,
    onDismiss: () -> Unit,
    onSelect: (CarAppShortcutEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(shortcuts, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelect(item) }
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AppIconTile(shortcut = item, loadDrawable = loadIcon, size = 40.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.displayName, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                Text(
                                    item.subtitle.ifBlank { item.categoryEnum.labelVi },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                            ShortcutSafetyBadges(shortcut = item)
                        }
                    }
                }
            }
        }
    }
}
