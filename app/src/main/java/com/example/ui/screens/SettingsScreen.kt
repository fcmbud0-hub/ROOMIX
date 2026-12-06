package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.preferences.AppPreferences
import com.example.model.MeasureUnit
import com.example.model.PerformanceQuality
import com.example.ui.components.GlassChip
import com.example.ui.components.GlassSecondaryButton
import com.example.ui.components.GlassTopBar
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.LavenderGlow
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverMuted
import com.example.ui.theme.SoftPurple

@Composable
fun SettingsScreen(
    preferences: AppPreferences,
    projectCount: Int,
    onSetPerformanceQuality: (PerformanceQuality) -> Unit,
    onSetShowGrid: (Boolean) -> Unit,
    onSetSnapToGrid: (Boolean) -> Unit,
    onSetMeasureUnit: (MeasureUnit) -> Unit,
    onSetAutoSave: (Boolean) -> Unit,
    onReplayOnboarding: () -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        GlassTopBar(
            title = "App Settings",
            subtitle = "Performance, grid & preferences",
            navigationIcon = if (onBack != null) Icons.AutoMirrored.Rounded.ArrowBack else null,
            onNavigationClick = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Graphics Performance for mid/low devices
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Speed, contentDescription = null, tint = SoftPurple)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    "3D Render Quality",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                                Text(
                                    preferences.performanceQuality.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SilverMuted
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PerformanceQuality.entries.forEach { quality ->
                                GlassChip(
                                    label = quality.label.substringBefore(" "),
                                    selected = preferences.performanceQuality == quality,
                                    onClick = { onSetPerformanceQuality(quality) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("quality_${quality.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            // Editor Workspace Controls
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SettingSwitchRow(
                            icon = Icons.Rounded.GridOn,
                            title = "Floor Architectural Grid",
                            subtitle = "Show subtle 1m metric grid in 3D view",
                            checked = preferences.showGrid,
                            onCheckedChange = onSetShowGrid,
                            testTag = "setting_show_grid_switch"
                        )
                        SettingSwitchRow(
                            icon = Icons.Rounded.Straighten,
                            title = "Snap Furniture to Grid",
                            subtitle = "Align dragged objects to 0.25m increments",
                            checked = preferences.snapToGrid,
                            onCheckedChange = onSetSnapToGrid,
                            testTag = "setting_snap_grid_switch"
                        )
                        SettingSwitchRow(
                            icon = Icons.Rounded.Save,
                            title = "Auto-Save Changes",
                            subtitle = "Save edits locally while designing",
                            checked = preferences.autoSave,
                            onCheckedChange = onSetAutoSave,
                            testTag = "setting_auto_save_switch"
                        )
                    }
                }
            }

            // Measurement Units
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Measurement Units",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GlassChip(
                                label = "Meters (m)",
                                selected = preferences.measureUnit == MeasureUnit.METERS,
                                onClick = { onSetMeasureUnit(MeasureUnit.METERS) },
                                modifier = Modifier.weight(1f)
                            )
                            GlassChip(
                                label = "Feet (ft)",
                                selected = preferences.measureUnit == MeasureUnit.FEET,
                                onClick = { onSetMeasureUnit(MeasureUnit.FEET) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Storage & Onboarding
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("ROOMIX Studio", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        Text(
                            "Version 1.0 · Offline WebGL 3D Engine · $projectCount local project(s) stored",
                            style = MaterialTheme.typography.bodySmall,
                            color = SilverMuted
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        GlassSecondaryButton(
                            text = "Replay Onboarding Tour",
                            icon = Icons.Rounded.Replay,
                            tint = LavenderGlow,
                            onClick = onReplayOnboarding,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "setting_replay_onboarding"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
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
            Icon(icon, contentDescription = null, tint = SoftPurple)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = SilverMuted)
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianBlack,
                checkedTrackColor = SoftPurple,
                uncheckedThumbColor = SilverMuted,
                uncheckedTrackColor = PureWhite.copy(alpha = 0.14f)
            )
        )
    }
}
