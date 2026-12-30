package com.example.ui.screens

import android.graphics.drawable.Drawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.CarAppShortcutEntity
import com.example.data.local.SafetyTier
import com.example.ui.components.AppIconTile
import com.example.ui.components.ShortcutSafetyBadges
import com.example.ui.viewmodel.AppFilter
import com.example.ui.viewmodel.AutoBridgeUiState

@Composable
fun AppsHubScreen(
    state: AutoBridgeUiState,
    loadIcon: (String) -> Drawable?,
    onSearchChange: (String) -> Unit,
    onFilterSelect: (AppFilter) -> Unit,
    onRefreshApps: () -> Unit,
    onTogglePin: (CarAppShortcutEntity) -> Unit,
    onToggleSafetyTier: (CarAppShortcutEntity) -> Unit,
    onLaunchShortcut: (CarAppShortcutEntity) -> Unit,
    onDeleteCustom: (CarAppShortcutEntity) -> Unit,
    onAddShortcut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme

    Column(modifier = modifier.fillMaxSize()) {
        // Header + Search + Filters
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Kho ứng dụng ô tô",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "${state.allShortcuts.size} mục khả dụng • ${state.pinnedCount} đang ghim",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onRefreshApps,
                    enabled = !state.isScanningApps,
                    modifier = Modifier.testTag("refresh_apps_button")
                ) {
                    if (state.isScanningApps) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            Icons.Filled.Refresh,
                            contentDescription = stringResource(R.string.btn_refresh_apps),
                            tint = scheme.primary
                        )
                    }
                }
            }

            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text(stringResource(R.string.search_apps_hint)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = stringResource(R.string.cd_clear_search)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("apps_search_input")
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(AppFilter.entries, key = { it.name }) { filter ->
                    FilterChip(
                        selected = state.activeFilter == filter,
                        onClick = { onFilterSelect(filter) },
                        label = { Text(filter.labelVi) },
                        modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}")
                    )
                }
            }
        }

        if (state.filteredShortcuts.isEmpty()) {
            EmptyAppsPlaceholder(
                onAddShortcut = onAddShortcut,
                onResetFilters = {
                    onSearchChange("")
                    onFilterSelect(AppFilter.ALL)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.filteredShortcuts, key = { it.id }) { shortcut ->
                    AppCatalogCard(
                        shortcut = shortcut,
                        isDrivingMode = state.prefs.isDrivingMode && state.prefs.lockParkedWhileDriving,
                        loadIcon = loadIcon,
                        onTogglePin = { onTogglePin(shortcut) },
                        onToggleSafety = { onToggleSafetyTier(shortcut) },
                        onLaunch = { onLaunchShortcut(shortcut) },
                        onDelete = { onDeleteCustom(shortcut) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AppCatalogCard(
    shortcut: CarAppShortcutEntity,
    isDrivingMode: Boolean,
    loadIcon: (String) -> Drawable?,
    onTogglePin: () -> Unit,
    onToggleSafety: () -> Unit,
    onLaunch: () -> Unit,
    onDelete: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val isLocked = isDrivingMode && shortcut.safetyTierEnum == SafetyTier.PARKED_ONLY

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = scheme.surfaceContainer,
        border = BorderStroke(
            width = if (shortcut.isPinned) 1.dp else 0.7.dp,
            color = if (shortcut.isPinned) scheme.primary.copy(alpha = 0.55f) else scheme.outline.copy(alpha = 0.35f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onLaunch)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                AppIconTile(
                    shortcut = shortcut,
                    loadDrawable = loadIcon,
                    size = 50.dp,
                    isLocked = isLocked
                )
                Spacer(Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = shortcut.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = shortcut.subtitle.ifBlank { shortcut.packageName },
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    ShortcutSafetyBadges(shortcut = shortcut, isLocked = isLocked)
                }
                IconButton(
                    onClick = onTogglePin,
                    modifier = Modifier.testTag("pin_toggle_${shortcut.id}")
                ) {
                    Icon(
                        imageVector = if (shortcut.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                        contentDescription = stringResource(R.string.cd_pin_toggle),
                        tint = if (shortcut.isPinned) scheme.primary else scheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onToggleSafety,
                    modifier = Modifier.testTag("safety_toggle_${shortcut.id}")
                ) {
                    Icon(
                        imageVector = if (shortcut.safetyTierEnum == SafetyTier.DRIVING_SAFE) {
                            Icons.Filled.Shield
                        } else {
                            Icons.Filled.LocalParking
                        },
                        contentDescription = null,
                        tint = if (shortcut.safetyTierEnum == SafetyTier.DRIVING_SAFE) {
                            scheme.secondary
                        } else {
                            scheme.tertiary
                        },
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (shortcut.safetyTierEnum == SafetyTier.DRIVING_SAFE) {
                            "Đổi sang Chỉ khi đỗ"
                        } else {
                            "Đổi sang An toàn lái"
                        },
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (shortcut.isCustomShortcut) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_${shortcut.id}")
                        ) {
                            Icon(
                                Icons.Filled.DeleteOutline,
                                contentDescription = "Xóa lối tắt",
                                tint = scheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    IconButton(onClick = onLaunch) {
                        Icon(
                            Icons.Filled.OpenInNew,
                            contentDescription = "Chạy thử ${shortcut.displayName}",
                            tint = scheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyAppsPlaceholder(
    onAddShortcut: () -> Unit,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_apps)
    } else {
        null
    }

    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AsyncImage(
            model = R.drawable.img_empty_apps,
            contentDescription = stringResource(R.string.cd_empty_illustration),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth(0.72f)
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(22.dp))
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.empty_apps_title),
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.empty_apps_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TextButton(onClick = onResetFilters) {
                Text("Xóa bộ lọc")
            }
            Button(onClick = onAddShortcut) {
                Text("Tạo lối tắt")
            }
        }
    }
}
