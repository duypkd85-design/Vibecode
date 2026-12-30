package com.example.ui.screens

import android.graphics.drawable.Drawable
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.filled.ViewQuilt
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.CarAppShortcutEntity
import com.example.data.local.SafetyTier
import com.example.data.preferences.CarPreviewLayout
import com.example.ui.components.AppIconTile
import com.example.ui.viewmodel.AutoBridgeUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CarPreviewScreen(
    state: AutoBridgeUiState,
    loadIcon: (String) -> Drawable?,
    onSelectLayout: (CarPreviewLayout) -> Unit,
    onTogglePreviewDark: (Boolean) -> Unit,
    onToggleDrivingMode: (Boolean) -> Unit,
    onLaunchShortcut: (CarAppShortcutEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    var selectedMessage by remember { mutableStateOf<String?>(null) }

    val visibleItems = remember(state.pinnedShortcuts, state.prefs.maxCarGridItems) {
        state.pinnedShortcuts.take(state.prefs.maxCarGridItems.coerceIn(4, 8))
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Mô phỏng màn hình ô tô",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Xem trước giao diện Android Auto theo thời gian thực trước khi cắm cáp lên xe.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant
                )
            }
        }

        // Controls Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CarPreviewLayout.entries.forEach { layout ->
                    FilterChip(
                        selected = state.prefs.previewLayout == layout,
                        onClick = { onSelectLayout(layout) },
                        leadingIcon = {
                            Icon(
                                imageVector = when (layout) {
                                    CarPreviewLayout.COOLWALK -> Icons.Filled.ViewQuilt
                                    CarPreviewLayout.GRID -> Icons.Filled.GridView
                                    CarPreviewLayout.LIST -> Icons.Filled.ViewList
                                },
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(layout.labelVi) },
                        modifier = Modifier.testTag("preview_layout_${layout.name.lowercase()}")
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.prefs.previewDarkMode,
                    onClick = { onTogglePreviewDark(!state.prefs.previewDarkMode) },
                    leadingIcon = {
                        Icon(
                            if (state.prefs.previewDarkMode) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(if (state.prefs.previewDarkMode) "Ban đêm" else "Ban ngày") },
                    modifier = Modifier.testTag("preview_theme_toggle")
                )
                FilterChip(
                    selected = state.prefs.isDrivingMode,
                    onClick = { onToggleDrivingMode(!state.prefs.isDrivingMode) },
                    leadingIcon = {
                        Icon(
                            if (state.prefs.isDrivingMode) Icons.Filled.Shield else Icons.Filled.LocalParking,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(if (state.prefs.isDrivingMode) "Đang lái xe" else "Đang đỗ xe") },
                    modifier = Modifier.testTag("preview_drive_mode_toggle")
                )
            }
        }

        // Interactive Widescreen Head-Unit Simulator Frame
        item {
            val isDark = state.prefs.previewDarkMode
            val bezelBg = Color(0xFF05070B)
            val cardBg = if (isDark) Color(0xFF131D2B).copy(alpha = 0.88f) else Color(0xFFF8FAFC).copy(alpha = 0.94f)
            val railBg = if (isDark) Color(0xFF090F17).copy(alpha = 0.96f) else Color(0xFFE2E8F0).copy(alpha = 0.96f)
            val onScreen = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
            val onScreenMuted = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_car_preview_bg)
            } else {
                null
            }
            val timeText = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = bezelBg,
                border = BorderStroke(2.5.dp, Color(0xFF273449)),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (isDark) {
                        AsyncImage(
                            model = R.drawable.img_car_preview_bg,
                            contentDescription = stringResource(R.string.cd_preview_bg),
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFFDBEAFE), Color(0xFFE2E8F0), Color(0xFFCFFAFE))
                                    )
                                )
                        )
                    }

                    Row(modifier = Modifier.fillMaxSize()) {
                        // Left Car Status Dock Rail
                        Column(
                            modifier = Modifier
                                .width(44.dp)
                                .fillMaxHeight()
                                .background(railBg)
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = timeText,
                                    color = onScreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Icon(Icons.Filled.Wifi, contentDescription = null, tint = onScreenMuted, modifier = Modifier.size(10.dp))
                                    Icon(Icons.Filled.SignalCellularAlt, contentDescription = null, tint = onScreenMuted, modifier = Modifier.size(10.dp))
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(scheme.primary.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.Mic,
                                        contentDescription = "Lệnh giọng nói",
                                        tint = scheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Icon(
                                    if (state.prefs.isDrivingMode) Icons.Filled.Shield else Icons.Filled.LocalParking,
                                    contentDescription = null,
                                    tint = if (state.prefs.isDrivingMode) scheme.secondary else scheme.tertiary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // Main Head-Unit Content Area
                        AnimatedContent(
                            targetState = state.prefs.previewLayout,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(10.dp),
                            label = "carPreviewLayout"
                        ) { layout ->
                            when (layout) {
                                CarPreviewLayout.COOLWALK -> {
                                    CoolwalkSplitView(
                                        items = visibleItems,
                                        primaryShortcut = state.splitPrimaryShortcut,
                                        secondaryShortcut = state.splitSecondaryShortcut,
                                        splitRatio = state.prefs.splitRatio,
                                        cardBg = cardBg,
                                        onScreen = onScreen,
                                        onScreenMuted = onScreenMuted,
                                        isDrivingLocked = state.prefs.isDrivingMode && state.prefs.lockParkedWhileDriving,
                                        loadIcon = loadIcon,
                                        onTap = { item, locked ->
                                            selectedMessage = if (locked) {
                                                "Đã khóa \"${item.displayName}\" khi đang lái xe."
                                            } else {
                                                "Sẵn sàng mở \"${item.displayName}\" trên Android Auto."
                                            }
                                            if (!locked) onLaunchShortcut(item)
                                        }
                                    )
                                }
                                CarPreviewLayout.GRID -> {
                                    CarGridTemplateView(
                                        items = visibleItems,
                                        cardBg = cardBg,
                                        onScreen = onScreen,
                                        onScreenMuted = onScreenMuted,
                                        isDrivingLocked = state.prefs.isDrivingMode && state.prefs.lockParkedWhileDriving,
                                        loadIcon = loadIcon,
                                        onTap = { item, locked ->
                                            selectedMessage = if (locked) {
                                                "Đã khóa \"${item.displayName}\" — chuyển sang Đang đỗ xe để mở."
                                            } else {
                                                "Đang chạy \"${item.displayName}\""
                                            }
                                            if (!locked) onLaunchShortcut(item)
                                        }
                                    )
                                }
                                CarPreviewLayout.LIST -> {
                                    CarListTemplateView(
                                        items = visibleItems,
                                        cardBg = cardBg,
                                        onScreen = onScreen,
                                        onScreenMuted = onScreenMuted,
                                        isDrivingLocked = state.prefs.isDrivingMode && state.prefs.lockParkedWhileDriving,
                                        loadIcon = loadIcon,
                                        onTap = { item, locked ->
                                            selectedMessage = if (locked) {
                                                "Bị hạn chế khi xe di chuyển: \"${item.displayName}\""
                                            } else {
                                                "Khởi chạy: \"${item.displayName}\""
                                            }
                                            if (!locked) onLaunchShortcut(item)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Simulator Feedback Banner
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = scheme.surfaceContainer,
                border = BorderStroke(0.8.dp, scheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (state.prefs.isDrivingMode) Icons.Filled.Shield else Icons.Filled.LocalParking,
                        contentDescription = null,
                        tint = if (state.prefs.isDrivingMode) scheme.secondary else scheme.tertiary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = selectedMessage
                            ?: "Chạm vào bất kỳ biểu tượng nào trên màn hình mô phỏng để kiểm tra hành vi khởi chạy an toàn.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
        }

        // Technical Note Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = scheme.surfaceContainerLow,
                border = BorderStroke(0.8.dp, scheme.primary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Đồng bộ trực tiếp với CarAppService",
                        style = MaterialTheme.typography.titleMedium,
                        color = scheme.primary
                    )
                    Text(
                        text = "AutoBridge sử dụng Android for Cars App Library chính thức (GridTemplate, MessageTemplate, PaneTemplate). Khi bạn ghim hoặc đổi thứ tự ứng dụng trên điện thoại, màn hình Android Auto trên xe sẽ tự động cập nhật ngay lập tức.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun CoolwalkSplitView(
    items: List<CarAppShortcutEntity>,
    primaryShortcut: CarAppShortcutEntity?,
    secondaryShortcut: CarAppShortcutEntity?,
    splitRatio: Float,
    cardBg: Color,
    onScreen: Color,
    onScreenMuted: Color,
    isDrivingLocked: Boolean,
    loadIcon: (String) -> Drawable?,
    onTap: (CarAppShortcutEntity, Boolean) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val leftWeight = splitRatio.coerceIn(0.38f, 0.68f)
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Left stylized Navigation / Primary Split Card
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = cardBg,
            modifier = Modifier
                .weight(leftWeight)
                .fillMaxHeight()
                .clip(RoundedCornerShape(14.dp))
                .clickable {
                    val p = primaryShortcut ?: return@clickable
                    val locked = isDrivingLocked && p.safetyTierEnum == SafetyTier.PARKED_ONLY
                    onTap(p, locked)
                }
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    for (i in 1..4) {
                        val y = h * i / 5f
                        drawLine(
                            color = scheme.primary.copy(alpha = 0.08f),
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1f
                        )
                    }
                    val path = Path().apply {
                        moveTo(w * 0.22f, h * 0.92f)
                        lineTo(w * 0.22f, h * 0.48f)
                        quadraticTo(w * 0.22f, h * 0.3f, w * 0.48f, h * 0.3f)
                        lineTo(w * 0.82f, h * 0.3f)
                    }
                    drawPath(
                        path = path,
                        color = scheme.primary.copy(alpha = 0.8f),
                        style = Stroke(width = 8f, cap = StrokeCap.Round)
                    )
                    drawCircle(color = scheme.secondary, radius = 9f, center = Offset(w * 0.22f, h * 0.78f))
                    drawCircle(color = Color.White, radius = 4f, center = Offset(w * 0.22f, h * 0.78f))
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF065F46).copy(alpha = 0.92f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.Navigation, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                    Text(
                        text = primaryShortcut?.displayName ?: "250 m • Rẽ phải",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = "Khung 1 • ${(leftWeight * 100).toInt()}%",
                    color = onScreenMuted,
                    fontSize = 9.sp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                )
            }
        }

        // Right Dock + Secondary Split App
        Column(
            modifier = Modifier
                .weight(1f - leftWeight)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (secondaryShortcut != null) {
                val secLocked = isDrivingLocked && secondaryShortcut.safetyTierEnum == SafetyTier.PARKED_ONLY
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = cardBg,
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onTap(secondaryShortcut, secLocked) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppIconTile(
                            shortcut = secondaryShortcut,
                            loadDrawable = loadIcon,
                            size = 30.dp,
                            isLocked = secLocked
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = secondaryShortcut.displayName,
                                color = onScreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (secLocked) "Khóa khi lái" else "Khung 2 • ${(100 - leftWeight * 100).toInt()}%",
                                color = onScreenMuted,
                                fontSize = 8.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = cardBg,
                modifier = Modifier
                    .weight(1.15f)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "AutoBridge Dock",
                        color = onScreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        items.take(3).forEach { item ->
                            val locked = isDrivingLocked && item.safetyTierEnum == SafetyTier.PARKED_ONLY
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onTap(item, locked) }
                                    .padding(2.dp)
                            ) {
                                AppIconTile(
                                    shortcut = item,
                                    loadDrawable = loadIcon,
                                    size = 26.dp,
                                    isLocked = locked
                                )
                                Text(
                                    text = item.displayName,
                                    color = onScreen,
                                    fontSize = 8.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CarGridTemplateView(
    items: List<CarAppShortcutEntity>,
    cardBg: Color,
    onScreen: Color,
    onScreenMuted: Color,
    isDrivingLocked: Boolean,
    loadIcon: (String) -> Drawable?,
    onTap: (CarAppShortcutEntity, Boolean) -> Unit
) {
    val chunked = items.take(6).chunked(3)
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        chunked.forEach { rowItems ->
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { item ->
                    val locked = isDrivingLocked && item.safetyTierEnum == SafetyTier.PARKED_ONLY
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = cardBg,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onTap(item, locked) }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            AppIconTile(
                                shortcut = item,
                                loadDrawable = loadIcon,
                                size = 32.dp,
                                isLocked = locked
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = item.displayName,
                                color = onScreen,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (locked) "Chỉ khi đỗ" else item.categoryEnum.labelVi,
                                color = onScreenMuted,
                                fontSize = 8.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
                repeat(3 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CarListTemplateView(
    items: List<CarAppShortcutEntity>,
    cardBg: Color,
    onScreen: Color,
    onScreenMuted: Color,
    isDrivingLocked: Boolean,
    loadIcon: (String) -> Drawable?,
    onTap: (CarAppShortcutEntity, Boolean) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items.take(4).forEach { item ->
            val locked = isDrivingLocked && item.safetyTierEnum == SafetyTier.PARKED_ONLY
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = cardBg,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onTap(item, locked) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppIconTile(
                        shortcut = item,
                        loadDrawable = loadIcon,
                        size = 28.dp,
                        isLocked = locked
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.displayName,
                            color = onScreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (locked) "Khóa khi đang lái xe" else item.subtitle.ifBlank { item.categoryEnum.labelVi },
                            color = onScreenMuted,
                            fontSize = 8.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (locked) {
                        Icon(
                            Icons.Filled.Lock,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}
