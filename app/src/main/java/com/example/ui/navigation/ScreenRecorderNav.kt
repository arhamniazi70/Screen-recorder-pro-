package com.example.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.FiberManualRecord
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RecordingsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.VideoPlayerScreen
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.RecordingRed
import com.example.ui.viewmodel.RecorderViewModel
import com.example.ui.viewmodel.RecordingsViewModel
import com.example.ui.viewmodel.SettingsViewModel

object ScreenRoutes {
    const val SPLASH = "splash"
    const val MAIN = "main"
    const val PLAYER = "player/{recordingId}"

    fun playerRoute(recordingId: Long) = "player/$recordingId"
}

enum class BottomTab(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    RECORD("Record", Icons.Filled.Videocam, Icons.Outlined.Videocam, "nav_tab_record"),
    RECORDINGS("Recordings", Icons.Filled.VideoLibrary, Icons.Outlined.VideoLibrary, "nav_tab_recordings"),
    SETTINGS("Settings", Icons.Filled.Settings, Icons.Outlined.Settings, "nav_tab_settings")
}

@Composable
fun ScreenRecorderAppNav(
    recorderViewModel: RecorderViewModel,
    recordingsViewModel: RecordingsViewModel,
    settingsViewModel: SettingsViewModel,
    onLaunchMediaProjection: () -> Unit
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = ScreenRoutes.SPLASH,
        enterTransition = { fadeIn(animationSpec = tween(250)) },
        exitTransition = { fadeOut(animationSpec = tween(250)) }
    ) {
        // 1. Splash Screen
        composable(ScreenRoutes.SPLASH) {
            SplashScreen(
                onSplashFinished = {
                    navController.navigate(ScreenRoutes.MAIN) {
                        popUpTo(ScreenRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        // 2. Main Screen with Bottom Navigation (Home, Recordings, Settings)
        composable(ScreenRoutes.MAIN) {
            var selectedTab by rememberSaveable { mutableIntStateOf(0) }

            Scaffold(
                bottomBar = {
                    NavigationBar(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .testTag("main_bottom_nav"),
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp
                    ) {
                        BottomTab.values().forEachIndexed { index, tab ->
                            val isSelected = selectedTab == index
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { selectedTab = index },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.title,
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.title,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 12.sp
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = if (tab == BottomTab.RECORD) RecordingRed else CyanAccent,
                                    selectedTextColor = if (tab == BottomTab.RECORD) RecordingRed else CyanAccent,
                                    indicatorColor = if (tab == BottomTab.RECORD) RecordingRed.copy(alpha = 0.18f) else CyanAccent.copy(alpha = 0.18f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                },
                containerColor = MaterialTheme.colorScheme.background
            ) { padding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    when (selectedTab) {
                        0 -> HomeScreen(
                            viewModel = recorderViewModel,
                            onNavigateToRecordings = { selectedTab = 1 },
                            onNavigateToSettings = { selectedTab = 2 },
                            onPlayVideo = { id ->
                                navController.navigate(ScreenRoutes.playerRoute(id))
                            },
                            onLaunchMediaProjection = onLaunchMediaProjection
                        )
                        1 -> RecordingsScreen(
                            viewModel = recordingsViewModel,
                            onPlayVideo = { id ->
                                navController.navigate(ScreenRoutes.playerRoute(id))
                            }
                        )
                        2 -> SettingsScreen(
                            viewModel = settingsViewModel
                        )
                    }
                }
            }
        }

        // 3. Video Player Screen
        composable(
            route = ScreenRoutes.PLAYER,
            arguments = listOf(navArgument("recordingId") { type = NavType.LongType }),
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Up,
                    animationSpec = tween(300)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Down,
                    animationSpec = tween(300)
                )
            }
        ) { backStackEntry ->
            val recordingId = backStackEntry.arguments?.getLong("recordingId") ?: 0L
            VideoPlayerScreen(
                recordingId = recordingId,
                recordingRepository = recorderViewModel.recordingRepository,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
