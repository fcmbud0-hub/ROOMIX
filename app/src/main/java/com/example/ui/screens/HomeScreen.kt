package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Chair
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.RoomProjectEntity
import com.example.model.MeasureUnit
import com.example.model.RoomSizePreset
import com.example.model.RoomTemplate
import com.example.model.RoomTemplates
import com.example.ui.components.GlassChip
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassBorderPurple
import com.example.ui.theme.LavenderGlow
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverMuted
import com.example.ui.theme.SoftPurple
import java.util.Locale

@Composable
fun HomeScreen(
    projects: List<RoomProjectEntity>,
    measureUnit: MeasureUnit,
    onCreateRoom: (String, RoomSizePreset) -> Unit,
    onCreateFromTemplate: (RoomTemplate) -> Unit,
    onOpenProject: (String) -> Unit,
    onOpenAllProjects: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedPresetForDialog by remember { mutableStateOf(RoomSizePreset.STANDARD) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Brand Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(SoftPurple)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ROOMIX STUDIO",
                            style = MaterialTheme.typography.labelMedium,
                            color = LavenderGlow
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Design Your 3D Space",
                        style = MaterialTheme.typography.headlineLarge,
                        color = PureWhite
                    )
                }
                GlassIconButton(
                    icon = Icons.Rounded.Tune,
                    contentDescription = "App Settings",
                    onClick = onOpenSettings,
                    testTag = "home_settings_button"
                )
            }
        }

        // Hero Banner Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(215.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .border(1.dp, GlassBorderPurple, RoundedCornerShape(28.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_roomix_hero_1796563176241),
                    contentDescription = "3D Room Studio Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianBlack.copy(alpha = 0.25f),
                                    ObsidianBlack.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    Text(
                        text = "Interactive WebGL 3D Editor",
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Build rooms, arrange 12 low-poly furniture pieces, tune lighting, and export PNGs offline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SilverMuted
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassPrimaryButton(
                            text = "New 3D Room",
                            icon = Icons.Rounded.Add,
                            onClick = {
                                selectedPresetForDialog = RoomSizePreset.STANDARD
                                showCreateDialog = true
                            },
                            testTag = "home_new_room_button"
                        )
                    }
                }
            }
        }

        // Quick Stats Strip
        item {
            val totalObjects = remember(projects) { projects.sumOf { it.furnitureCount } }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LiquidGlassCard(
                    modifier = Modifier.weight(1f),
                    onClick = onOpenAllProjects,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.FolderOpen,
                            contentDescription = null,
                            tint = SoftPurple,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "${projects.size}",
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite
                            )
                            Text(
                                text = "Saved Rooms",
                                style = MaterialTheme.typography.bodySmall,
                                color = SilverMuted
                            )
                        }
                    }
                }
                LiquidGlassCard(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Chair,
                            contentDescription = null,
                            tint = LavenderGlow,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "$totalObjects",
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite
                            )
                            Text(
                                text = "3D Objects",
                                style = MaterialTheme.typography.bodySmall,
                                color = SilverMuted
                            )
                        }
                    }
                }
            }
        }

        // Quick Room Size Presets
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Quick Room Dimensions",
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(RoomSizePreset.entries) { preset ->
                        val w = formatDim(preset.widthMeters, measureUnit)
                        val d = formatDim(preset.depthMeters, measureUnit)
                        LiquidGlassCard(
                            modifier = Modifier
                                .width(164.dp)
                                .testTag("preset_card_${preset.name.lowercase()}"),
                            onClick = {
                                selectedPresetForDialog = preset
                                showCreateDialog = true
                            },
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Column {
                                Icon(
                                    imageVector = Icons.Rounded.Architecture,
                                    contentDescription = null,
                                    tint = SoftPurple,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "$w × $d",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = LavenderGlow
                                )
                            }
                        }
                    }
                }
            }
        }

        // Starter Templates
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = SoftPurple,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Curated 3D Templates",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(RoomTemplates.presets) { template ->
                        LiquidGlassCard(
                            modifier = Modifier
                                .width(230.dp)
                                .testTag("template_card_${template.id}"),
                            highlighted = true,
                            onClick = { onCreateFromTemplate(template) },
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(SoftPurple.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ViewInAr,
                                            contentDescription = null,
                                            tint = LavenderGlow,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    Text(
                                        text = "${template.state.furniture.size} items",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LavenderGlow
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = template.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = template.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SilverMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Projects
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Projects",
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite
                )
                TextButton(onClick = onOpenAllProjects) {
                    Text("View All", color = LavenderGlow)
                }
            }
        }

        if (projects.isEmpty()) {
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("No projects yet", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Tap New 3D Room above to build your first space.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SilverMuted
                        )
                    }
                }
            }
        } else {
            items(projects.take(4), key = { it.id }) { project ->
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_project_${project.id}"),
                    onClick = { onOpenProject(project.id) },
                    contentPadding = PaddingValues(14.dp)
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
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(parseColorSafe(project.wallColorHex))
                                    .border(1.dp, GlassBorderBright, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ViewInAr,
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = project.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${formatDim(project.widthMeters, measureUnit)} × ${formatDim(project.depthMeters, measureUnit)} · ${project.furnitureCount} objects",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SilverMuted,
                                    maxLines = 1
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Open Project",
                            tint = LavenderGlow
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateRoomDialog(
            initialPreset = selectedPresetForDialog,
            measureUnit = measureUnit,
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, preset ->
                showCreateDialog = false
                onCreateRoom(name, preset)
            }
        )
    }
}

@Composable
fun CreateRoomDialog(
    initialPreset: RoomSizePreset,
    measureUnit: MeasureUnit,
    onDismiss: () -> Unit,
    onConfirm: (String, RoomSizePreset) -> Unit
) {
    var name by remember { mutableStateOf("My ${initialPreset.label}") }
    var chosenPreset by remember { mutableStateOf(initialPreset) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        titleContentColor = PureWhite,
        textContentColor = SilverMuted,
        title = { Text("Create 3D Room", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Project Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_room_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SoftPurple,
                        unfocusedBorderColor = GlassBorderBright,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        focusedLabelColor = LavenderGlow,
                        unfocusedLabelColor = SilverMuted
                    )
                )
                Text("Room Size Preset", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RoomSizePreset.entries.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { preset ->
                                val w = formatDim(preset.widthMeters, measureUnit)
                                val d = formatDim(preset.depthMeters, measureUnit)
                                GlassChip(
                                    label = "${preset.label.substringBefore(" ")} $w×$d",
                                    selected = chosenPreset == preset,
                                    onClick = { chosenPreset = preset },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name.ifBlank { "Untitled Room" }, chosenPreset) },
                modifier = Modifier.testTag("confirm_create_room_button")
            ) {
                Text("Create & Open", color = SoftPurple, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SilverMuted)
            }
        }
    )
}

fun formatDim(meters: Float, unit: MeasureUnit): String {
    val value = meters * unit.multiplier
    return String.format(Locale.US, "%.1f%s", value, unit.suffix)
}

fun parseColorSafe(hex: String): Color {
    return runCatching {
        Color(android.graphics.Color.parseColor(hex))
    }.getOrElse { Color(0xFF28283A) }
}
