package com.example.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.RoomLighting
import com.example.ui.components.ColorSwatchRow
import com.example.ui.components.CustomHsvColorPicker
import com.example.ui.components.GlassChip
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.GlassTopBar
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.LavenderGlow
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverMuted
import com.example.ui.theme.SoftPurple
import kotlin.math.roundToInt

@Composable
fun LightingSettingsScreen(
    lighting: RoomLighting,
    onUpdateLighting: ((RoomLighting) -> RoomLighting) -> Unit,
    onToggleDayNight: () -> Unit,
    onBack: () -> Unit
) {
    val lampPresets = remember {
        listOf("#FFE2BA", "#FFF5E4", "#FFFFFF", "#C4B5FD", "#FFB4A2", "#9BF6FF")
    }
    val ambientPresets = remember {
        listOf("#DFD8FF", "#F4F6FF", "#FFE8D6", "#9DA8D6", "#B8A6FF")
    }

    LiquidGlassBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            GlassTopBar(
                title = "Lighting System",
                subtitle = "Ambient light, room lamps & day/night mood",
                navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
                onNavigationClick = onBack
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Day / Night Mode
                item {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), highlighted = true) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Environment Mode", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                GlassChip(
                                    label = "Daylight",
                                    icon = Icons.Rounded.WbSunny,
                                    selected = lighting.isDayMode,
                                    onClick = { if (!lighting.isDayMode) onToggleDayNight() },
                                    modifier = Modifier.weight(1f).testTag("lighting_day_chip")
                                )
                                GlassChip(
                                    label = "Night Studio",
                                    icon = Icons.Rounded.DarkMode,
                                    selected = !lighting.isDayMode,
                                    onClick = { if (lighting.isDayMode) onToggleDayNight() },
                                    modifier = Modifier.weight(1f).testTag("lighting_night_chip")
                                )
                            }
                        }
                    }
                }

                // Room Lamp Control
                item {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = SoftPurple)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("Room Lamp Light", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                        Text("Illuminates from floor lamp or ceiling fixture", style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                                    }
                                }
                                Switch(
                                    checked = lighting.lampEnabled,
                                    onCheckedChange = { enabled ->
                                        onUpdateLighting { it.copy(lampEnabled = enabled) }
                                    },
                                    modifier = Modifier.testTag("lighting_lamp_switch"),
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = ObsidianBlack,
                                        checkedTrackColor = SoftPurple
                                    )
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Lamp Intensity", style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                                Text("${(lighting.lampIntensity * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = LavenderGlow)
                            }
                            Slider(
                                value = lighting.lampIntensity,
                                onValueChange = { v -> onUpdateLighting { it.copy(lampIntensity = v) } },
                                valueRange = 0.1f..1.5f,
                                enabled = lighting.lampEnabled,
                                colors = SliderDefaults.colors(
                                    thumbColor = SoftPurple,
                                    activeTrackColor = SoftPurple,
                                    inactiveTrackColor = PureWhite.copy(alpha = 0.16f)
                                )
                            )

                            Text("Lamp Color Temperature", style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                            ColorSwatchRow(
                                colors = lampPresets,
                                selectedHex = lighting.lampColorHex,
                                onSelect = { hex -> onUpdateLighting { it.copy(lampColorHex = hex) } }
                            )

                            CustomHsvColorPicker(
                                selectedHex = lighting.lampColorHex,
                                onColorSelected = { hex -> onUpdateLighting { it.copy(lampColorHex = hex) } }
                            )
                        }
                    }
                }

                // Ambient Lighting
                item {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Ambient Lighting", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                Text("${(lighting.ambientIntensity * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = LavenderGlow)
                            }
                            Slider(
                                value = lighting.ambientIntensity,
                                onValueChange = { v -> onUpdateLighting { it.copy(ambientIntensity = v) } },
                                valueRange = 0.15f..1.2f,
                                colors = SliderDefaults.colors(
                                    thumbColor = SoftPurple,
                                    activeTrackColor = SoftPurple,
                                    inactiveTrackColor = PureWhite.copy(alpha = 0.16f)
                                )
                            )
                            Text("Ambient Tint", style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                            ColorSwatchRow(
                                colors = ambientPresets,
                                selectedHex = lighting.ambientColorHex,
                                onSelect = { hex -> onUpdateLighting { it.copy(ambientColorHex = hex) } }
                            )
                        }
                    }
                }

                // Contact Shadows toggle
                item {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Soft Contact Shadows", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                Text("Disable on older phones for extra FPS", style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                            }
                            Switch(
                                checked = lighting.softShadows,
                                onCheckedChange = { s -> onUpdateLighting { it.copy(softShadows = s) } },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = ObsidianBlack,
                                    checkedTrackColor = SoftPurple
                                )
                            )
                        }
                    }
                }
            }

            Box(modifier = Modifier.padding(16.dp)) {
                GlassPrimaryButton(
                    text = "Done & Preview in 3D",
                    icon = Icons.Rounded.Check,
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "lighting_done_button"
                )
            }
        }
    }
}
