package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EvStation
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.AppCategory
import com.example.data.local.CarAppShortcutEntity
import com.example.data.local.LaunchActionType
import com.example.data.local.SafetyTier

fun shortcutVector(shortcut: CarAppShortcutEntity): ImageVector {
    val lowerId = shortcut.id.lowercase()
    return when {
        lowerId.contains("ev") -> Icons.Filled.EvStation
        lowerId.contains("gas") -> Icons.Filled.LocalGasStation
        lowerId.contains("parking") -> Icons.Filled.LocalParking
        shortcut.actionTypeEnum == LaunchActionType.TEL_URI -> Icons.Filled.Phone
        shortcut.actionTypeEnum == LaunchActionType.SMS_URI -> Icons.AutoMirrored.Filled.Chat
        shortcut.actionTypeEnum == LaunchActionType.WEB_URI -> Icons.Filled.Language
        shortcut.categoryEnum == AppCategory.NAVIGATION -> Icons.Filled.Navigation
        shortcut.categoryEnum == AppCategory.MEDIA -> Icons.Filled.MusicNote
        shortcut.categoryEnum == AppCategory.COMMUNICATION -> Icons.Filled.Phone
        shortcut.categoryEnum == AppCategory.AA_NATIVE -> Icons.Filled.DirectionsCar
        shortcut.categoryEnum == AppCategory.PARKED_UTILITY -> Icons.Filled.LocalParking
        else -> Icons.Filled.Apps
    }
}

@Composable
fun shortcutAccentColor(shortcut: CarAppShortcutEntity): Color {
    val scheme = MaterialTheme.colorScheme
    return when (shortcut.categoryEnum) {
        AppCategory.NAVIGATION -> scheme.primary
        AppCategory.MEDIA -> Color(0xFF34D399)
        AppCategory.COMMUNICATION -> Color(0xFF60A5FA)
        AppCategory.AA_NATIVE -> scheme.secondary
        AppCategory.PARKED_UTILITY -> scheme.tertiary
    }
}

@Composable
fun AppIconTile(
    shortcut: CarAppShortcutEntity,
    loadDrawable: (String) -> Drawable?,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    isLocked: Boolean = false
) {
    val bitmap = remember(shortcut.packageName) {
        val drawable = loadDrawable(shortcut.packageName) ?: return@remember null
        runCatching {
            val bmp = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            bmp.asImageBitmap()
        }.getOrNull()
    }

    val accent = if (isLocked) MaterialTheme.colorScheme.tertiary else shortcutAccentColor(shortcut)

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(
                Brush.linearGradient(
                    listOf(
                        accent.copy(alpha = 0.24f),
                        accent.copy(alpha = 0.08f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null && !isLocked) {
            Image(
                bitmap = bitmap,
                contentDescription = shortcut.displayName,
                modifier = Modifier
                    .size(size * 0.78f)
                    .clip(RoundedCornerShape(size * 0.22f))
            )
        } else {
            Icon(
                imageVector = if (isLocked) Icons.Filled.Lock else shortcutVector(shortcut),
                contentDescription = shortcut.displayName,
                tint = accent,
                modifier = Modifier.size(size * 0.5f)
            )
        }
    }
}

@Composable
fun SafetyBadge(
    text: String,
    color: Color,
    containerColor: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = containerColor,
        border = BorderStroke(0.5.dp, color.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(12.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ShortcutSafetyBadges(shortcut: CarAppShortcutEntity, isLocked: Boolean = false) {
    val scheme = MaterialTheme.colorScheme
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isLocked) {
            SafetyBadge(
                text = "Khóa khi lái",
                color = scheme.tertiary,
                containerColor = scheme.tertiaryContainer,
                icon = Icons.Filled.Lock
            )
        } else if (shortcut.safetyTierEnum == SafetyTier.DRIVING_SAFE) {
            SafetyBadge(
                text = "An toàn lái",
                color = scheme.secondary,
                containerColor = scheme.secondaryContainer,
                icon = Icons.Filled.Shield
            )
        } else {
            SafetyBadge(
                text = "Chỉ khi đỗ",
                color = scheme.tertiary,
                containerColor = scheme.tertiaryContainer,
                icon = Icons.Filled.LocalParking
            )
        }

        if (shortcut.isCarNativeSupported) {
            SafetyBadge(
                text = "Chuẩn AA",
                color = scheme.primary,
                containerColor = scheme.primaryContainer,
                icon = Icons.Filled.VerifiedUser
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddShortcutBottomSheet(
    onDismiss: () -> Unit,
    onCreate: (
        displayName: String,
        subtitle: String,
        category: AppCategory,
        safetyTier: SafetyTier,
        actionType: LaunchActionType,
        actionUri: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var uriValue by remember { mutableStateOf("geo:0,0?q=") }
    var selectedActionType by remember { mutableStateOf(LaunchActionType.GEO_URI) }
    var selectedCategory by remember { mutableStateOf(AppCategory.NAVIGATION) }
    var selectedSafetyTier by remember { mutableStateOf(SafetyTier.DRIVING_SAFE) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Thêm lối tắt lên màn hình xe",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Tạo phím tắt an toàn dùng giao thức gốc Android (Bản đồ, Điện thoại, Nhắn tin hoặc Web khi đỗ).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Tên hiển thị trên ô tô") },
                placeholder = { Text("VD: Chỉ đường về Nhà") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shortcut_name_input")
            )

            OutlinedTextField(
                value = subtitle,
                onValueChange = { subtitle = it },
                label = { Text("Mô tả ngắn (tùy chọn)") },
                placeholder = { Text("VD: Đường về nhà nhanh nhất") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Loại hành động",
                style = MaterialTheme.typography.titleSmall
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    Triple(LaunchActionType.GEO_URI, "Bản đồ", "geo:0,0?q="),
                    Triple(LaunchActionType.TEL_URI, "Gọi điện", "tel:"),
                    Triple(LaunchActionType.SMS_URI, "Nhắn tin", "smsto:"),
                    Triple(LaunchActionType.WEB_URI, "Web (đỗ xe)", "https://")
                ).forEach { (type, label, sample) ->
                    FilterChip(
                        selected = selectedActionType == type,
                        onClick = {
                            selectedActionType = type
                            uriValue = sample
                            selectedCategory = when (type) {
                                LaunchActionType.GEO_URI -> AppCategory.NAVIGATION
                                LaunchActionType.TEL_URI, LaunchActionType.SMS_URI -> AppCategory.COMMUNICATION
                                else -> AppCategory.PARKED_UTILITY
                            }
                            selectedSafetyTier = if (type == LaunchActionType.WEB_URI) {
                                SafetyTier.PARKED_ONLY
                            } else {
                                SafetyTier.DRIVING_SAFE
                            }
                        },
                        label = { Text(label) }
                    )
                }
            }

            OutlinedTextField(
                value = uriValue,
                onValueChange = { uriValue = it },
                label = { Text("Địa chỉ / Số điện thoại / URI") },
                placeholder = {
                    Text(
                        when (selectedActionType) {
                            LaunchActionType.GEO_URI -> "geo:0,0?q=Hoan+Kiem+Lake"
                            LaunchActionType.TEL_URI -> "tel:0901234567"
                            LaunchActionType.SMS_URI -> "smsto:0901234567"
                            else -> "https://maps.google.com"
                        }
                    )
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shortcut_uri_input")
            )

            Text(
                text = "Mức độ an toàn",
                style = MaterialTheme.typography.titleSmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SafetyTier.entries.forEach { tier ->
                    FilterChip(
                        selected = selectedSafetyTier == tier,
                        onClick = { selectedSafetyTier = tier },
                        label = { Text(tier.labelVi) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Hủy")
                }
                Button(
                    onClick = {
                        onCreate(
                            name,
                            subtitle,
                            selectedCategory,
                            selectedSafetyTier,
                            selectedActionType,
                            uriValue
                        )
                    },
                    enabled = name.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_shortcut_button")
                ) {
                    Spacer(Modifier.width(4.dp))
                    Text("Ghim lên xe")
                }
            }
        }
    }
}
