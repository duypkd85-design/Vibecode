package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Splitscreen
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.AddShortcutBottomSheet
import com.example.ui.screens.AppsHubScreen
import com.example.ui.screens.CarPreviewScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.SafetySettingsScreen
import com.example.ui.screens.SplitScreenScreen
import com.example.ui.theme.AutoBridgeTheme
import com.example.ui.viewmodel.AutoBridgeViewModel

private enum class AutoBridgeDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    DASHBOARD("dashboard", R.string.nav_dashboard, Icons.Filled.Speed, Icons.Outlined.Speed),
    APPS("apps", R.string.nav_apps, Icons.Filled.Apps, Icons.Outlined.Apps),
    SPLIT("split", R.string.nav_split, Icons.Filled.Splitscreen, Icons.Outlined.Splitscreen),
    PREVIEW("preview", R.string.nav_preview, Icons.Filled.DirectionsCar, Icons.Outlined.DirectionsCar),
    SETTINGS("settings", R.string.nav_settings, Icons.Filled.Shield, Icons.Outlined.Shield)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as AutoBridgeApp).container.repository

        setContent {
            val viewModel: AutoBridgeViewModel = viewModel(
                factory = AutoBridgeViewModel.Factory(repository)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            AutoBridgeTheme(themeMode = uiState.prefs.themeMode) {
                AutoBridgeRootScaffold(
                    viewModel = viewModel,
                    state = uiState
                )
            }
        }
    }
}

@Composable
private fun AutoBridgeRootScaffold(
    viewModel: AutoBridgeViewModel,
    state: com.example.ui.viewmodel.AutoBridgeUiState
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route ?: AutoBridgeDestination.DASHBOARD.route

    LaunchedEffect(viewModel) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navigateTo: (AutoBridgeDestination) -> Unit = { dest ->
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideLayout = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!isWideLayout) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        AutoBridgeDestination.entries.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (currentRoute == AutoBridgeDestination.APPS.route) {
                    ExtendedFloatingActionButton(
                        onClick = { viewModel.setShowAddShortcutSheet(true) },
                        icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                        text = { Text(stringResource(R.string.btn_add_shortcut)) },
                        modifier = Modifier.testTag("fab_add_shortcut")
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideLayout) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AutoBridgeDestination.entries.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = AutoBridgeDestination.DASHBOARD.route,
                        enterTransition = { fadeIn() },
                        exitTransition = { fadeOut() },
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                    ) {
                        composable(AutoBridgeDestination.DASHBOARD.route) {
                            DashboardScreen(
                                state = state,
                                loadIcon = viewModel::loadAppIcon,
                                onOpenPreview = { navigateTo(AutoBridgeDestination.PREVIEW) },
                                onOpenApps = { navigateTo(AutoBridgeDestination.APPS) },
                                onOpenSplit = { navigateTo(AutoBridgeDestination.SPLIT) },
                                onOpenAaSettings = { viewModel.openAndroidAutoSettings(context) },
                                onToggleDrivingMode = viewModel::setDrivingMode,
                                onLaunchShortcut = { viewModel.launchShortcut(context, it, "Điện thoại") },
                                onLaunchActiveSplit = { p, s -> viewModel.launchSplitPair(context, p, s) },
                                onTogglePin = viewModel::togglePin,
                                onMoveItem = viewModel::movePinnedItem,
                                onAddShortcut = { viewModel.setShowAddShortcutSheet(true) }
                            )
                        }
                        composable(AutoBridgeDestination.APPS.route) {
                            AppsHubScreen(
                                state = state,
                                loadIcon = viewModel::loadAppIcon,
                                onSearchChange = viewModel::setSearchQuery,
                                onFilterSelect = viewModel::setFilter,
                                onRefreshApps = viewModel::refreshApps,
                                onTogglePin = viewModel::togglePin,
                                onToggleSafetyTier = viewModel::toggleSafetyTier,
                                onLaunchShortcut = { viewModel.launchShortcut(context, it, "Kho ứng dụng") },
                                onDeleteCustom = viewModel::deleteCustomShortcut,
                                onAddShortcut = { viewModel.setShowAddShortcutSheet(true) }
                            )
                        }
                        composable(AutoBridgeDestination.SPLIT.route) {
                            SplitScreenScreen(
                                state = state,
                                loadIcon = viewModel::loadAppIcon,
                                onSelectPrimary = viewModel::selectSplitPrimary,
                                onSelectSecondary = viewModel::selectSplitSecondary,
                                onSwapApps = viewModel::swapSplitApps,
                                onSetRatio = viewModel::setSplitRatio,
                                onSetSideBySide = viewModel::setSplitSideBySide,
                                onToggleDrivingMode = viewModel::setDrivingMode,
                                onLaunchSingle = { viewModel.launchShortcut(context, it, "Chia đôi màn hình") },
                                onLaunchPair = { p, s, pairId -> viewModel.launchSplitPair(context, p, s, pairId) },
                                onApplyPair = viewModel::applySplitPair,
                                onSavePair = viewModel::saveCurrentSplitPair,
                                onDeletePair = viewModel::deleteSplitPair
                            )
                        }
                        composable(AutoBridgeDestination.PREVIEW.route) {
                            CarPreviewScreen(
                                state = state,
                                loadIcon = viewModel::loadAppIcon,
                                onSelectLayout = viewModel::setPreviewLayout,
                                onTogglePreviewDark = viewModel::setPreviewDarkMode,
                                onToggleDrivingMode = viewModel::setDrivingMode,
                                onLaunchShortcut = { viewModel.launchShortcut(context, it, "Mô phỏng xe") }
                            )
                        }
                        composable(AutoBridgeDestination.SETTINGS.route) {
                            SafetySettingsScreen(
                                state = state,
                                onApplyProfile = viewModel::applyProfile,
                                onMaxGridChange = viewModel::setMaxCarGridItems,
                                onLockParkedChange = viewModel::setLockParkedWhileDriving,
                                onVoiceReminderChange = viewModel::setVoiceReminder,
                                onThemeModeChange = viewModel::setThemeMode,
                                onOpenAaSettings = { viewModel.openAndroidAutoSettings(context) },
                                onClearLogs = viewModel::clearLogs
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.showAddShortcutSheet) {
        AddShortcutBottomSheet(
            onDismiss = { viewModel.setShowAddShortcutSheet(false) },
            onCreate = viewModel::addCustomShortcut
        )
    }
}
