package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.RoomixViewModel
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.LiquidGlassCard
import com.example.ui.screens.ExportPreviewScreen
import com.example.ui.screens.FurnitureLibraryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LightingSettingsScreen
import com.example.ui.screens.MaterialSelectionScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.RoomEditorScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.GlassBorderPurple
import com.example.ui.theme.GlassFillDark
import com.example.ui.theme.LavenderGlow
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoomixTheme
import com.example.ui.theme.SilverMuted
import com.example.ui.theme.SoftPurple
import kotlinx.coroutines.delay

object RoomixRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val PROJECTS = "projects"
    const val EDITOR = "editor"
    const val FURNITURE_LIBRARY = "furniture_library"
    const val MATERIALS = "materials"
    const val LIGHTING = "lighting"
    const val EXPORT = "export"
    const val SETTINGS = "settings"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RoomixTheme {
                RoomixAppRoot()
            }
        }
    }
}

@Composable
fun RoomixAppRoot(
    viewModel: RoomixViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val activeProjectName by viewModel.activeProjectName.collectAsStateWithLifecycle()
    val designState by viewModel.designState.collectAsStateWithLifecycle()
    val sceneJson by viewModel.sceneJson.collectAsStateWithLifecycle()
    val selectedFurnitureId by viewModel.selectedFurnitureId.collectAsStateWithLifecycle()
    val isEngineLoading by viewModel.isEngineLoading.collectAsStateWithLifecycle()
    val engineError by viewModel.engineError.collectAsStateWithLifecycle()
    val isCapturingExport by viewModel.isCapturingExport.collectAsStateWithLifecycle()
    val exportedBitmap by viewModel.exportedBitmap.collectAsStateWithLifecycle()
    val hasUnsavedChanges by viewModel.hasUnsavedChanges.collectAsStateWithLifecycle()
    val canUndo by viewModel.canUndo.collectAsStateWithLifecycle()
    val canRedo by viewModel.canRedo.collectAsStateWithLifecycle()
    val statusToast by viewModel.statusToast.collectAsStateWithLifecycle()

    LaunchedEffect(statusToast) {
        if (statusToast != null) {
            delay(2200)
            viewModel.clearToast()
        }
    }

    val showBottomNav = currentRoute in setOf(
        RoomixRoutes.HOME,
        RoomixRoutes.PROJECTS,
        RoomixRoutes.SETTINGS
    )

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = RoomixRoutes.SPLASH,
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            composable(RoomixRoutes.SPLASH) {
                SplashScreen(
                    onboardingCompleted = preferences.onboardingCompleted,
                    onFinished = { completed ->
                        val next = if (completed) RoomixRoutes.HOME else RoomixRoutes.ONBOARDING
                        navController.navigate(next) {
                            popUpTo(RoomixRoutes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(RoomixRoutes.ONBOARDING) {
                OnboardingScreen(
                    onFinish = {
                        viewModel.completeOnboarding()
                        navController.navigate(RoomixRoutes.HOME) {
                            popUpTo(RoomixRoutes.ONBOARDING) { inclusive = true }
                        }
                    }
                )
            }

            composable(RoomixRoutes.HOME) {
                LiquidGlassBackground {
                    HomeScreen(
                        projects = projects,
                        measureUnit = preferences.measureUnit,
                        onCreateRoom = { name, preset ->
                            viewModel.createProjectFromPreset(name, preset) {
                                navController.navigate(RoomixRoutes.EDITOR)
                            }
                        },
                        onCreateFromTemplate = { template ->
                            viewModel.createProjectFromTemplate(template) {
                                navController.navigate(RoomixRoutes.EDITOR)
                            }
                        },
                        onOpenProject = { id ->
                            viewModel.openProject(id) {
                                navController.navigate(RoomixRoutes.EDITOR)
                            }
                        },
                        onOpenAllProjects = {
                            navController.navigate(RoomixRoutes.PROJECTS) {
                                launchSingleTop = true
                            }
                        },
                        onOpenSettings = {
                            navController.navigate(RoomixRoutes.SETTINGS) {
                                launchSingleTop = true
                            }
                        },
                        modifier = Modifier
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    )
                }
            }

            composable(RoomixRoutes.PROJECTS) {
                LiquidGlassBackground {
                    ProjectsScreen(
                        projects = projects,
                        measureUnit = preferences.measureUnit,
                        onOpenProject = { id ->
                            viewModel.openProject(id) {
                                navController.navigate(RoomixRoutes.EDITOR)
                            }
                        },
                        onCreateProject = { name, preset ->
                            viewModel.createProjectFromPreset(name, preset) {
                                navController.navigate(RoomixRoutes.EDITOR)
                            }
                        },
                        onRenameProject = viewModel::renameProject,
                        onDuplicateProject = viewModel::duplicateProject,
                        onDeleteProject = viewModel::deleteProject,
                        modifier = Modifier
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    )
                }
            }

            composable(RoomixRoutes.EDITOR) {
                RoomEditorScreen(
                    projectName = activeProjectName,
                    designState = designState,
                    sceneJson = sceneJson,
                    selectedFurnitureId = selectedFurnitureId,
                    preferences = preferences,
                    controller = viewModel.room3DController,
                    isEngineLoading = isEngineLoading,
                    engineError = engineError,
                    isCapturingExport = isCapturingExport,
                    hasUnsavedChanges = hasUnsavedChanges,
                    canUndo = canUndo,
                    canRedo = canRedo,
                    onEngineReady = viewModel::onEngineReady,
                    onEngineError = viewModel::onEngineError,
                    onFurnitureSelected = viewModel::onFurnitureSelected,
                    onFurnitureMoved = viewModel::onFurnitureMovedFrom3D,
                    onScreenshotCaptured = viewModel::onScreenshotCaptured,
                    onUndo = viewModel::undo,
                    onRedo = viewModel::redo,
                    onSaveProject = { viewModel.saveCurrentProject(showFeedback = true) },
                    onRotateSelected = viewModel::rotateSelectedFurniture,
                    onScaleSelected = viewModel::setSelectedFurnitureScale,
                    onColorSelected = viewModel::setSelectedFurnitureColor,
                    onDeleteSelected = viewModel::deleteSelectedFurniture,
                    onDeselect = { viewModel.onFurnitureSelected("") },
                    onUpdateRoomDimensions = viewModel::updateRoomDimensions,
                    onToggleCeiling = viewModel::toggleCeiling,
                    onToggleDayNight = viewModel::toggleDayNightMode,
                    onOpenFurnitureLibrary = { navController.navigate(RoomixRoutes.FURNITURE_LIBRARY) },
                    onOpenMaterialSelection = { navController.navigate(RoomixRoutes.MATERIALS) },
                    onOpenLightingSettings = { navController.navigate(RoomixRoutes.LIGHTING) },
                    onExportClick = {
                        viewModel.requestExportCapture {
                            navController.navigate(RoomixRoutes.EXPORT)
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(RoomixRoutes.FURNITURE_LIBRARY) {
                FurnitureLibraryScreen(
                    onAddFurniture = { type ->
                        viewModel.addFurniture(type)
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(RoomixRoutes.MATERIALS) {
                MaterialSelectionScreen(
                    designState = designState,
                    onSetWallColor = viewModel::setWallColor,
                    onSetFloorMaterial = viewModel::setFloorMaterial,
                    onSetFloorCustomColor = viewModel::setFloorCustomColor,
                    onSetCeilingColor = viewModel::setCeilingColor,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(RoomixRoutes.LIGHTING) {
                LightingSettingsScreen(
                    lighting = designState.lighting,
                    onUpdateLighting = viewModel::updateLighting,
                    onToggleDayNight = viewModel::toggleDayNightMode,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(RoomixRoutes.EXPORT) {
                ExportPreviewScreen(
                    projectName = activeProjectName,
                    exportedBitmap = exportedBitmap,
                    onSavePng = viewModel::saveExportedPng,
                    onSharePng = viewModel::shareExportedPng,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(RoomixRoutes.SETTINGS) {
                LiquidGlassBackground {
                    SettingsScreen(
                        preferences = preferences,
                        projectCount = projects.size,
                        onSetPerformanceQuality = viewModel::setPerformanceQuality,
                        onSetShowGrid = viewModel::setShowGrid,
                        onSetSnapToGrid = viewModel::setSnapToGrid,
                        onSetMeasureUnit = viewModel::setMeasureUnit,
                        onSetAutoSave = viewModel::setAutoSave,
                        onReplayOnboarding = {
                            viewModel.resetOnboarding()
                            navController.navigate(RoomixRoutes.ONBOARDING)
                        },
                        modifier = Modifier
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    )
                }
            }
        }

        // Floating Liquid Glass Bottom Navigation Bar on top-level tabs
        AnimatedVisibility(
            visible = showBottomNav,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            LiquidGlassBottomBar(
                currentRoute = currentRoute,
                onNavigate = { route ->
                    if (route == RoomixRoutes.EDITOR) {
                        viewModel.ensureActiveProjectLoaded {
                            navController.navigate(RoomixRoutes.EDITOR)
                        }
                    } else if (route != currentRoute) {
                        navController.navigate(route) {
                            popUpTo(RoomixRoutes.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }

        // Global Floating Liquid Glass Toast Feedback
        AnimatedVisibility(
            visible = statusToast != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp, start = 24.dp, end = 24.dp)
        ) {
            LiquidGlassCard(
                shape = RoundedCornerShape(18.dp),
                darkBackdrop = true,
                highlighted = true,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = statusToast.orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    color = PureWhite
                )
            }
        }
    }
}

@Composable
private fun LiquidGlassBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = GlassFillDark,
        border = BorderStroke(1.dp, GlassBorderPurple),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomBarItem(
                icon = Icons.Rounded.Home,
                label = "Home",
                selected = currentRoute == RoomixRoutes.HOME,
                onClick = { onNavigate(RoomixRoutes.HOME) },
                testTag = "nav_home",
                modifier = Modifier.weight(1f)
            )
            BottomBarItem(
                icon = Icons.Rounded.FolderOpen,
                label = "Projects",
                selected = currentRoute == RoomixRoutes.PROJECTS,
                onClick = { onNavigate(RoomixRoutes.PROJECTS) },
                testTag = "nav_projects",
                modifier = Modifier.weight(1f)
            )
            BottomBarItem(
                icon = Icons.Rounded.ViewInAr,
                label = "3D Studio",
                selected = currentRoute == RoomixRoutes.EDITOR,
                onClick = { onNavigate(RoomixRoutes.EDITOR) },
                testTag = "nav_editor",
                modifier = Modifier.weight(1f)
            )
            BottomBarItem(
                icon = Icons.Rounded.Settings,
                label = "Settings",
                selected = currentRoute == RoomixRoutes.SETTINGS,
                onClick = { onNavigate(RoomixRoutes.SETTINGS) },
                testTag = "nav_settings",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BottomBarItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) SoftPurple else SilverMuted,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            ),
            color = if (selected) LavenderGlow else SilverMuted,
            maxLines = 1
        )
    }
}
