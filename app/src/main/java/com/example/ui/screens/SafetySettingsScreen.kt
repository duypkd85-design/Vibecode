package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.DriveProfileEntity
import com.example.data.preferences.ThemeMode
import com.example.ui.viewmodel.AutoBridgeUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SafetySettingsScreen(
    state: AutoBridgeUiState,
    onApplyProfile: (DriveProfileEntity) -> Unit,
    onMaxGridChange: (Int) -> Unit,
    onLockParkedChange: (Boolean) -> Unit,
    onVoiceReminderChange: (Boolean) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onOpenAaSettings: () -> Unit,
    onClearLogs: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "An toàn & Cài đặt",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Tùy chỉnh giới hạn chống phân tâm, hồ sơ lái xe và kiểm tra kết nối Android Auto.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant
                )
            }
        }

        // Drive Profiles
        item {
            Text(
                text = "Hồ sơ lái xe",
                style = MaterialTheme.typography.titleLarge
            )
        }
        items(state.profiles, key = { it.id }) { profile ->
            val selected = state.prefs.activeProfileId == profile.id
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (selected) scheme.primaryContainer.copy(alpha = 0.65f) else scheme.surfaceContainer,
                border = BorderStroke(
                    width = if (selected) 1.2.dp else 0.7.dp,
                    color = if (selected) scheme.primary else scheme.outline.copy(alpha = 0.35f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onApplyProfile(profile) }
                    .testTag("profile_card_${profile.id}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (selected) Icons.Filled.CheckCircle else Icons.Filled.DirectionsCar,
                        contentDescription = null,
                        tint = if (selected) scheme.primary else scheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(text = profile.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = profile.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "${profile.maxGridItems} ô",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) scheme.primary else scheme.onSurfaceVariant
                    )
                }
            }
        }

        // Distraction Optimization Settings
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = scheme.surfaceContainer,
                border = BorderStroke(0.8.dp, scheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = scheme.secondary)
                        Text("Tối ưu chống phân tâm", style = MaterialTheme.typography.titleMedium)
                    }

                    // Max Grid Items Stepper
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Số ô tối đa trên màn hình xe", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "Khuyến nghị 4–6 ô để dễ bấm khi lái xe",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onMaxGridChange(state.prefs.maxCarGridItems - 2) },
                                enabled = state.prefs.maxCarGridItems > 4,
                                modifier = Modifier.testTag("grid_limit_minus")
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "Giảm số ô")
                            }
                            Text(
                                text = "${state.prefs.maxCarGridItems}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = { onMaxGridChange(state.prefs.maxCarGridItems + 2) },
                                enabled = state.prefs.maxCarGridItems < 8,
                                modifier = Modifier.testTag("grid_limit_plus")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Tăng số ô")
                            }
                        }
                    }

                    // Lock Parked Switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text("Khóa ứng dụng đỗ xe khi di chuyển", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "Chặn mở trình duyệt/tiện ích phụ khi đang lái",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.prefs.lockParkedWhileDriving,
                            onCheckedChange = onLockParkedChange,
                            modifier = Modifier.testTag("switch_lock_parked")
                        )
                    }

                    // Voice Reminder Switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text("Gợi ý điều khiển giọng nói", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "Ưu tiên rảnh tay với trợ lý giọng nói trên vô lăng",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.prefs.voiceConfirmationReminder,
                            onCheckedChange = onVoiceReminderChange
                        )
                    }
                }
            }
        }

        // Theme Mode
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = scheme.surfaceContainer,
                border = BorderStroke(0.8.dp, scheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Palette, contentDescription = null, tint = scheme.primary)
                        Text("Giao diện buồng lái", style = MaterialTheme.typography.titleMedium)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = state.prefs.themeMode == mode,
                                onClick = { onThemeModeChange(mode) },
                                label = { Text(mode.labelVi) },
                                modifier = Modifier.testTag("theme_chip_${mode.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        // Connection Setup Guide
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = scheme.surfaceContainer,
                border = BorderStroke(0.8.dp, scheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Cable, contentDescription = null, tint = scheme.primary)
                        Text("Hướng dẫn kết nối Android Auto", style = MaterialTheme.typography.titleMedium)
                    }
                    GuideStep("1", "Kết nối điện thoại với màn hình ô tô bằng cáp USB dữ liệu chất lượng cao hoặc Android Auto không dây.")
                    GuideStep("2", "Chọn các ứng dụng an toàn & lối tắt trong mục Ứng dụng, sau đó ghim lên màn hình xe.")
                    GuideStep("3", "Trên màn hình ô tô, mở biểu tượng AutoBridge để truy cập nhanh mọi lối tắt đã đồng bộ.")
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = onOpenAaSettings,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_open_aa_button")
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Mở Cài đặt Android Auto")
                    }
                }
            }
        }

        // Transparency & Play Compliance Badge
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = scheme.secondaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(0.8.dp, scheme.secondary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = scheme.secondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Kiến trúc sạch & Bảo mật tuyệt đối",
                            style = MaterialTheme.typography.titleMedium,
                            color = scheme.onSurface
                        )
                        Text(
                            "AutoBridge không dùng quyền Trợ năng (Accessibility), không vẽ đè màn hình (Overlay) và không đọc toàn bộ danh sách ứng dụng (QUERY_ALL_PACKAGES). Mọi dữ liệu cấu hình đều lưu trữ cục bộ an toàn trên điện thoại của bạn.",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Activity History
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = scheme.onSurfaceVariant)
                    Text("Hoạt động gần đây", style = MaterialTheme.typography.titleLarge)
                }
                if (state.recentLogs.isNotEmpty()) {
                    TextButton(onClick = onClearLogs) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Xóa")
                    }
                }
            }
        }

        if (state.recentLogs.isEmpty()) {
            item {
                Text(
                    text = "Chưa có lịch sử thao tác nào.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
        } else {
            items(state.recentLogs.take(8), key = { it.id }) { log ->
                val timeStr = SimpleDateFormat("HH:mm dd/MM", Locale.getDefault()).format(Date(log.timestamp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = scheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(log.detail, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                        }
                        Text(timeStr, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun GuideStep(number: String, text: String) {
    val scheme = MaterialTheme.colorScheme
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = scheme.primaryContainer
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}
