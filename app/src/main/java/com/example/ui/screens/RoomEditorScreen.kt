package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.RotateLeft
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Chair
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Roofing
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.preferences.AppPreferences
import com.example.engine.Room3DController
import com.example.engine.Room3DEngineView
import com.example.model.CameraPreset
import com.example.model.RoomDesignState
import com.example.model.RoomSizePreset
import com.example.ui.components.ColorSwatchRow
import com.example.ui.components.GlassChip
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.GlassBorderPurple
import com.example.ui.theme.GlassFillDark
import com.example.ui.theme.LavenderGlow
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseDanger
import com.example.ui.theme.SilverMuted
import com.example.ui.theme.SoftPurple
import kotlin.math.roundToInt

@Composable
fun RoomEditorScreen(
    projectName: String,
    designState: RoomDesignState,
    sceneJson: String,
    selectedFurnitureId: String?,
    preferences: AppPreferences,
    controller: Room3DController,
    isEngineLoading: Boolean,
    engineError: String?,
    isCapturingExport: Boolean,
    hasUnsavedChanges: Boolean,
    canUndo: Boolean,
    canRedo: Boolean,
    onEngineReady: () -> Unit,
    onEngineError: (String) -> Unit,
    onFurnitureSelected: (String) -> Unit,
    onFurnitureMoved: (String, Float, Float) -> Unit,
    onScreenshotCaptured: (String) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSaveProject: () -> Unit,
    onRotateSelected: (Float) -> Unit,
    onScaleSelected: (Float) -> Unit,
    onColorSelected: (String) -> Unit,
    onDeleteSelected: () -> Unit,
    onDeselect: () -> Unit,
    onUpdateRoomDimensions: (Float, Float, Float) -> Unit,
    onToggleCeiling: () -> Unit,
    onToggleDayNight: () -> Unit,
    onOpenFurnitureLibrary: () -> Unit,
    onOpenMaterialSelection: () -> Unit,
    onOpenLightingSettings: () -> Unit,
    onExportClick: () -> Unit,
    onBack: () -> Unit
) {
    var showRoomSizeSheet by remember { mutableStateOf(false) }
    var activeCameraPreset by remember { mutableStateOf(CameraPreset.ISOMETRIC) }

    val selectedItem = remember(designState.furniture, selectedFurnitureId) {
        designState.furniture.firstOrNull { it.id == selectedFurnitureId }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        // 1. Live Interactive WebGL 3D Viewport
        Room3DEngineView(
            controller = controller,
            sceneJson = sceneJson,
            selectedId = selectedFurnitureId,
            showGrid = preferences.showGrid,
            snapToGrid = preferences.snapToGrid,
            pixelRatioCap = preferences.performanceQuality.pixelRatioCap,
            onEngineReady = onEngineReady,
            onFurnitureSelected = onFurnitureSelected,
            onFurnitureMoved = onFurnitureMoved,
            onScreenshotCaptured = onScreenshotCaptured,
            onEngineError = onEngineError,
            modifier = Modifier
                .fillMaxSize()
                .testTag("room_3d_canvas")
        )

        // Loading / Error States
        if (isEngineLoading || isCapturingExport) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBlack.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center
            ) {
                LiquidGlassCard(contentPadding = PaddingValues(24.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = SoftPurple)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isCapturingExport) "Rendering 3D PNG Snapshot..." else "Initializing 3D Studio...",
                            style = MaterialTheme.typography.titleSmall,
                            color = PureWhite
                        )
                    }
                }
            }
        }

        if (engineError != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBlack.copy(alpha = 0.85f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                LiquidGlassCard(contentPadding = PaddingValues(24.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("3D Viewport Unavailable", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(engineError, style = MaterialTheme.typography.bodyMedium, color = SilverMuted)
                        Spacer(modifier = Modifier.height(16.dp))
                        GlassPrimaryButton(text = "Back to Dashboard", onClick = onBack)
                    }
                }
            }
        }

        // 2. Top Floating Liquid Glass Toolbar
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    GlassIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBack,
                        testTag = "editor_back_button"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    LiquidGlassCard(
                        shape = RoundedCornerShape(18.dp),
                        darkBackdrop = true,
                        onClick = { showRoomSizeSheet = !showRoomSizeSheet },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = projectName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (hasUnsavedChanges) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(SoftPurple)
                                    )
                                }
                            }
                            Text(
                                text = "${formatDim(designState.widthMeters, preferences.measureUnit)} × ${formatDim(designState.depthMeters, preferences.measureUnit)} · ${designState.furniture.size} objs",
                                style = MaterialTheme.typography.labelSmall,
                                color = LavenderGlow
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GlassIconButton(
                        icon = Icons.AutoMirrored.Rounded.Undo,
                        contentDescription = "Undo",
                        onClick = onUndo,
                        tint = if (canUndo) PureWhite else SilverMuted.copy(alpha = 0.4f),
                        size = 44.dp,
                        testTag = "editor_undo_button"
                    )
                    GlassIconButton(
                        icon = Icons.AutoMirrored.Rounded.Redo,
                        contentDescription = "Redo",
                        onClick = onRedo,
                        tint = if (canRedo) PureWhite else SilverMuted.copy(alpha = 0.4f),
                        size = 44.dp,
                        testTag = "editor_redo_button"
                    )
                    GlassIconButton(
                        icon = Icons.Rounded.Save,
                        contentDescription = "Save Project",
                        onClick = onSaveProject,
                        selected = hasUnsavedChanges,
                        size = 44.dp,
                        testTag = "editor_save_button"
                    )
                    GlassIconButton(
                        icon = Icons.Rounded.CameraAlt,
                        contentDescription = "Export PNG",
                        onClick = onExportClick,
                        selected = true,
                        size = 44.dp,
                        testTag = "editor_export_button"
                    )
                }
            }

            // Camera Presets & Interaction Hint Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CameraPreset.entries.forEach { preset ->
                    GlassChip(
                        label = preset.label,
                        selected = activeCameraPreset == preset,
                        onClick = {
                            activeCameraPreset = preset
                            controller.applyCameraPreset(preset)
                        },
                        testTag = "camera_preset_${preset.name.lowercase()}"
                    )
                }
            }
        }

        // 3. Right Floating Camera & Quick Environment Rail
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GlassIconButton(
                icon = Icons.Rounded.Add,
                contentDescription = "Zoom In",
                onClick = { controller.zoomIn() },
                size = 44.dp,
                testTag = "editor_zoom_in"
            )
            GlassIconButton(
                icon = Icons.Rounded.Remove,
                contentDescription = "Zoom Out",
                onClick = { controller.zoomOut() },
                size = 44.dp,
                testTag = "editor_zoom_out"
            )
            GlassIconButton(
                icon = Icons.Rounded.CenterFocusStrong,
                contentDescription = "Reset Camera",
                onClick = {
                    activeCameraPreset = CameraPreset.ISOMETRIC
                    controller.resetCamera()
                },
                size = 44.dp,
                testTag = "editor_reset_camera"
            )
            GlassIconButton(
                icon = Icons.Rounded.Roofing,
                contentDescription = "Toggle Ceiling",
                selected = designState.showCeiling,
                onClick = onToggleCeiling,
                size = 44.dp,
                testTag = "editor_toggle_ceiling"
            )
            GlassIconButton(
                icon = if (designState.lighting.isDayMode) Icons.Rounded.WbSunny else Icons.Rounded.DarkMode,
                contentDescription = "Toggle Day/Night",
                selected = designState.lighting.isDayMode,
                onClick = onToggleDayNight,
                size = 44.dp,
                testTag = "editor_toggle_day_night"
            )
        }

        // 4. Bottom Stack: Selected Object Inspector / Room Size Sheet + Main Studio Dock
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Room Dimensions Real-Time Sheet
            AnimatedVisibility(
                visible = showRoomSizeSheet && selectedItem == null,
                enter = slideInVertically { it / 2 } + fadeIn(),
                exit = slideOutVertically { it / 2 } + fadeOut()
            ) {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    darkBackdrop = true,
                    highlighted = true,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Room Dimensions", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                            GlassIconButton(
                                icon = Icons.Rounded.Close,
                                contentDescription = "Close",
                                onClick = { showRoomSizeSheet = false },
                                size = 36.dp
                            )
                        }

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RoomSizePreset.entries.forEach { preset ->
                                GlassChip(
                                    label = preset.label.substringBefore(" "),
                                    selected = false,
                                    onClick = {
                                        onUpdateRoomDimensions(preset.widthMeters, preset.depthMeters, preset.heightMeters)
                                    }
                                )
                            }
                        }

                        DimensionSliderRow(
                            label = "Width",
                            valueDisplay = formatDim(designState.widthMeters, preferences.measureUnit),
                            value = designState.widthMeters,
                            range = 2.8f..8.5f,
                            onChange = { w -> onUpdateRoomDimensions(w, designState.depthMeters, designState.heightMeters) }
                        )
                        DimensionSliderRow(
                            label = "Depth",
                            valueDisplay = formatDim(designState.depthMeters, preferences.measureUnit),
                            value = designState.depthMeters,
                            range = 2.8f..8.5f,
                            onChange = { d -> onUpdateRoomDimensions(designState.widthMeters, d, designState.heightMeters) }
                        )
                        DimensionSliderRow(
                            label = "Ceiling Height",
                            valueDisplay = formatDim(designState.heightMeters, preferences.measureUnit),
                            value = designState.heightMeters,
                            range = 2.2f..4.0f,
                            onChange = { h -> onUpdateRoomDimensions(designState.widthMeters, designState.depthMeters, h) }
                        )
                    }
                }
            }

            // Selected Furniture Transform HUD
            AnimatedVisibility(
                visible = selectedItem != null,
                enter = slideInVertically { it / 2 } + fadeIn(),
                exit = slideOutVertically { it / 2 } + fadeOut()
            ) {
                selectedItem?.let { item ->
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("selected_furniture_inspector"),
                        darkBackdrop = true,
                        highlighted = true,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${item.name} Selected",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite
                                    )
                                    Text(
                                        text = "Drag object directly in 3D to move · Rot ${item.rotationY.roundToInt()}° · ${String.format("%.2fx", item.scale)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LavenderGlow
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    GlassIconButton(
                                        icon = Icons.AutoMirrored.Rounded.RotateLeft,
                                        contentDescription = "Rotate Left 45°",
                                        onClick = { onRotateSelected(-45f) },
                                        size = 40.dp,
                                        testTag = "inspector_rotate_left"
                                    )
                                    GlassIconButton(
                                        icon = Icons.AutoMirrored.Rounded.RotateRight,
                                        contentDescription = "Rotate Right 45°",
                                        onClick = { onRotateSelected(45f) },
                                        size = 40.dp,
                                        testTag = "inspector_rotate_right"
                                    )
                                    GlassIconButton(
                                        icon = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete Object",
                                        tint = RoseDanger,
                                        onClick = onDeleteSelected,
                                        size = 40.dp,
                                        testTag = "inspector_delete"
                                    )
                                    GlassIconButton(
                                        icon = Icons.Rounded.Close,
                                        contentDescription = "Done",
                                        onClick = onDeselect,
                                        size = 40.dp
                                    )
                                }
                            }

                            // Scale slider
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Size", style = MaterialTheme.typography.labelLarge, color = SilverMuted)
                                Slider(
                                    value = item.scale,
                                    onValueChange = onScaleSelected,
                                    valueRange = 0.6f..1.65f,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("inspector_scale_slider"),
                                    colors = SliderDefaults.colors(
                                        thumbColor = SoftPurple,
                                        activeTrackColor = SoftPurple,
                                        inactiveTrackColor = PureWhite.copy(alpha = 0.18f)
                                    )
                                )
                            }

                            // Quick Color Variants
                            ColorSwatchRow(
                                colors = listOf("#655B8A", "#D8D6E4", "#8C6747", "#2F3040", "#4EA874", "#A88BFF", "#C97A63"),
                                selectedHex = item.colorHex,
                                onSelect = onColorSelected
                            )
                        }
                    }
                }
            }

            // Main Liquid Glass Editor Dock
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(GlassFillDark)
                    .border(1.dp, GlassBorderPurple, RoundedCornerShape(24.dp))
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                EditorDockAction(
                    icon = Icons.Rounded.Chair,
                    label = "Furniture",
                    onClick = onOpenFurnitureLibrary,
                    testTag = "dock_furniture_button",
                    modifier = Modifier.weight(1f)
                )
                EditorDockAction(
                    icon = Icons.Rounded.Palette,
                    label = "Materials",
                    onClick = onOpenMaterialSelection,
                    testTag = "dock_materials_button",
                    modifier = Modifier.weight(1f)
                )
                EditorDockAction(
                    icon = Icons.Rounded.WbSunny,
                    label = "Lighting",
                    onClick = onOpenLightingSettings,
                    testTag = "dock_lighting_button",
                    modifier = Modifier.weight(1f)
                )
                EditorDockAction(
                    icon = Icons.Rounded.AspectRatio,
                    label = "Room Size",
                    active = showRoomSizeSheet,
                    onClick = {
                        onDeselect()
                        showRoomSizeSheet = !showRoomSizeSheet
                    },
                    testTag = "dock_room_size_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun EditorDockAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    testTag: String? = null
) {
    Column(
        modifier = modifier
            .let { if (testTag != null) it.testTag(testTag) else it }
            .clip(RoundedCornerShape(16.dp))
            .background(if (active) SoftPurple.copy(alpha = 0.22f) else PureWhite.copy(alpha = 0.0f))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) LavenderGlow else PureWhite,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = if (active) LavenderGlow else SilverMuted,
            maxLines = 1
        )
    }
}

@Composable
private fun DimensionSliderRow(
    label: String,
    valueDisplay: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = SilverMuted)
            Text(valueDisplay, style = MaterialTheme.typography.labelMedium, color = LavenderGlow)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = SoftPurple,
                activeTrackColor = SoftPurple,
                inactiveTrackColor = PureWhite.copy(alpha = 0.16f)
            )
        )
    }
}
