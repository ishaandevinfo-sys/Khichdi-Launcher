package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.LauncherViewModel
import com.example.ui.screens.AppDrawerSettingsScreen
import com.example.ui.screens.AtAGlanceAndSearchSettingsScreen
import com.example.ui.screens.BackupRestoreScreen
import com.example.ui.screens.ContributorsScreen
import com.example.ui.screens.DockSettingsScreen
import com.example.ui.screens.GesturesAndExtrasSettingsScreen
import com.example.ui.screens.HideAppsSettingsScreen
import com.example.ui.screens.HomeGridSettingsScreen
import com.example.ui.screens.HomeLauncherScreen
import com.example.ui.screens.IconsAndPacksSettingsScreen
import com.example.ui.screens.LabFeaturesScreen
import com.example.ui.screens.SettingsHubScreen
import com.example.ui.screens.WallpaperThemeSettingsScreen
import com.example.ui.theme.QuickstepTheme

object QuickstepRoutes {
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val SETTINGS_WALLPAPER = "settings/wallpaper"
    const val SETTINGS_ICONS = "settings/icons"
    const val SETTINGS_HOME_GRID = "settings/home_grid"
    const val SETTINGS_DOCK = "settings/dock"
    const val SETTINGS_APP_DRAWER = "settings/app_drawer"
    const val SETTINGS_HIDE_APPS = "settings/hide_apps"
    const val SETTINGS_AT_A_GLANCE = "settings/at_a_glance"
    const val SETTINGS_GESTURES = "settings/gestures"
    const val SETTINGS_LAB = "settings/lab"
    const val SETTINGS_BACKUP = "settings/backup"
    const val SETTINGS_CONTRIBUTORS = "settings/contributors"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            val viewModel: LauncherViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val externalPackIcons by viewModel.externalPackIcons.collectAsStateWithLifecycle()
            val navController = rememberNavController()
            val lifecycleOwner = LocalLifecycleOwner.current

            val defaultHomeLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) {
                viewModel.refreshDefaultHomeStatus()
            }

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        viewModel.refreshDefaultHomeStatus()
                        viewModel.refreshIfNeeded()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            QuickstepTheme(
                themeMode = uiState.settings.themeMode,
                useDynamicColors = uiState.settings.useDynamicColors,
                accentSeed = uiState.settings.accentSeed
            ) {
                NavHost(
                    navController = navController,
                    startDestination = QuickstepRoutes.HOME,
                    enterTransition = {
                        slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Start,
                            animationSpec = tween(280),
                            initialOffset = { it / 4 }
                        ) + fadeIn(animationSpec = tween(240))
                    },
                    exitTransition = {
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Start,
                            animationSpec = tween(280),
                            targetOffset = { it / 6 }
                        ) + fadeOut(animationSpec = tween(200))
                    },
                    popEnterTransition = {
                        slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.End,
                            animationSpec = tween(280),
                            initialOffset = { it / 6 }
                        ) + fadeIn(animationSpec = tween(240))
                    },
                    popExitTransition = {
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.End,
                            animationSpec = tween(280),
                            targetOffset = { it / 4 }
                        ) + fadeOut(animationSpec = tween(200))
                    }
                ) {
                    composable(QuickstepRoutes.HOME) {
                        HomeLauncherScreen(
                            uiState = uiState,
                            externalPackIcons = externalPackIcons,
                            viewModel = viewModel,
                            onNavigateToSettings = { route ->
                                navController.navigate(route) {
                                    launchSingleTop = true
                                }
                            },
                            onRequestDefaultHome = {
                                runCatching {
                                    defaultHomeLauncher.launch(viewModel.createSetDefaultHomeIntent())
                                }
                            }
                        )
                    }

                    composable(QuickstepRoutes.SETTINGS) {
                        SettingsHubScreen(
                            uiState = uiState,
                            externalPackIcons = externalPackIcons,
                            onBack = { navController.popBackStack() },
                            onNavigate = { route ->
                                navController.navigate(route) {
                                    launchSingleTop = true
                                }
                            },
                            onRequestDefaultLauncher = {
                                runCatching {
                                    defaultHomeLauncher.launch(viewModel.createSetDefaultHomeIntent())
                                }
                            }
                        )
                    }

                    composable(QuickstepRoutes.SETTINGS_WALLPAPER) {
                        WallpaperThemeSettingsScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(QuickstepRoutes.SETTINGS_ICONS) {
                        IconsAndPacksSettingsScreen(
                            uiState = uiState,
                            externalPackIcons = externalPackIcons,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(QuickstepRoutes.SETTINGS_HOME_GRID) {
                        HomeGridSettingsScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(QuickstepRoutes.SETTINGS_DOCK) {
                        DockSettingsScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(QuickstepRoutes.SETTINGS_APP_DRAWER) {
                        AppDrawerSettingsScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(QuickstepRoutes.SETTINGS_HIDE_APPS) {
                        HideAppsSettingsScreen(
                            uiState = uiState,
                            externalPackIcons = externalPackIcons,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(QuickstepRoutes.SETTINGS_AT_A_GLANCE) {
                        AtAGlanceAndSearchSettingsScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(QuickstepRoutes.SETTINGS_GESTURES) {
                        GesturesAndExtrasSettingsScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(QuickstepRoutes.SETTINGS_LAB) {
                        LabFeaturesScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(QuickstepRoutes.SETTINGS_BACKUP) {
                        BackupRestoreScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(QuickstepRoutes.SETTINGS_CONTRIBUTORS) {
                        ContributorsScreen(
                            onBack = { navController.popBackStack() },
                            hapticEnabled = uiState.settings.hapticFeedback
                        )
                    }
                }
            }
        }
    }
}
