package com.example.ui.screens

import android.graphics.BitmapFactory
import android.util.Base64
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.RoomProjectEntity
import com.example.model.MeasureUnit
import com.example.model.RoomSizePreset
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.GlassSecondaryButton
import com.example.ui.components.GlassTopBar
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.LavenderGlow
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseDanger
import com.example.ui.theme.SilverMuted
import com.example.ui.theme.SoftPurple
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProjectsScreen(
    projects: List<RoomProjectEntity>,
    measureUnit: MeasureUnit,
    onOpenProject: (String) -> Unit,
    onCreateProject: (String, RoomSizePreset) -> Unit,
    onRenameProject: (String, String) -> Unit,
    onDuplicateProject: (String) -> Unit,
    onDeleteProject: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var projectToRename by remember { mutableStateOf<RoomProjectEntity?>(null) }
    var projectToDelete by remember { mutableStateOf<RoomProjectEntity?>(null) }

    val filteredProjects = remember(projects, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) projects else projects.filter {
            it.name.lowercase().contains(q) || it.presetLabel.lowercase().contains(q)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        GlassTopBar(
            title = "My Projects",
            subtitle = "${projects.size} saved locally on device",
            actions = {
                GlassIconButton(
                    icon = Icons.Rounded.Add,
                    contentDescription = "New Project",
                    onClick = { showCreateDialog = true },
                    selected = true,
                    testTag = "projects_add_button"
                )
            }
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search rooms...", color = SilverMuted) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = SilverMuted) },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("projects_search_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SoftPurple,
                unfocusedBorderColor = GlassBorderBright,
                focusedTextColor = PureWhite,
                unfocusedTextColor = PureWhite,
                focusedContainerColor = CharcoalSurface.copy(alpha = 0.65f),
                unfocusedContainerColor = CharcoalSurface.copy(alpha = 0.45f)
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredProjects.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(28.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FolderOff,
                            contentDescription = null,
                            tint = SoftPurple,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (searchQuery.isBlank()) "No Saved Projects" else "No Matching Rooms",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Create a new 3D room design to start decorating.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SilverMuted
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        GlassPrimaryButton(
                            text = "Create 3D Room",
                            icon = Icons.Rounded.Add,
                            onClick = { showCreateDialog = true }
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredProjects, key = { it.id }) { project ->
                    ProjectManagementCard(
                        project = project,
                        measureUnit = measureUnit,
                        onOpen = { onOpenProject(project.id) },
                        onRename = { projectToRename = project },
                        onDuplicate = { onDuplicateProject(project.id) },
                        onDelete = { projectToDelete = project }
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateRoomDialog(
            initialPreset = RoomSizePreset.STANDARD,
            measureUnit = measureUnit,
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, preset ->
                showCreateDialog = false
                onCreateProject(name, preset)
            }
        )
    }

    projectToRename?.let { target ->
        var newName by remember(target.id) { mutableStateOf(target.name) }
        AlertDialog(
            onDismissRequest = { projectToRename = null },
            containerColor = CharcoalSurface,
            titleContentColor = PureWhite,
            title = { Text("Rename Project") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    singleLine = true,
                    label = { Text("Project Name") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SoftPurple,
                        unfocusedBorderColor = GlassBorderBright,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRenameProject(target.id, newName)
                        projectToRename = null
                    }
                ) {
                    Text("Save", color = SoftPurple, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { projectToRename = null }) {
                    Text("Cancel", color = SilverMuted)
                }
            }
        )
    }

    projectToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { projectToDelete = null },
            containerColor = CharcoalSurface,
            titleContentColor = PureWhite,
            textContentColor = SilverMuted,
            title = { Text("Delete Project?") },
            text = { Text("Remove \"${target.name}\" permanently from local storage?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteProject(target.id)
                        projectToDelete = null
                    }
                ) {
                    Text("Delete", color = RoseDanger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { projectToDelete = null }) {
                    Text("Cancel", color = SilverMuted)
                }
            }
        )
    }
}

@Composable
private fun ProjectManagementCard(
    project: RoomProjectEntity,
    measureUnit: MeasureUnit,
    onOpen: () -> Unit,
    onRename: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    val thumbBitmap = remember(project.thumbnailBase64) {
        project.thumbnailBase64?.let { b64 ->
            runCatching {
                val bytes = Base64.decode(b64, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }.getOrNull()
        }
    }
    val dateStr = remember(project.updatedAt) {
        SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(project.updatedAt))
    }

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("project_card_${project.id}"),
        onClick = onOpen,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(parseColorSafe(project.wallColorHex))
                        .border(1.dp, GlassBorderBright, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (thumbBitmap != null) {
                        Image(
                            bitmap = thumbBitmap,
                            contentDescription = project.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.ViewInAr,
                            contentDescription = null,
                            tint = LavenderGlow,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = project.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${formatDim(project.widthMeters, measureUnit)} × ${formatDim(project.depthMeters, measureUnit)} · ${project.furnitureCount} objects",
                        style = MaterialTheme.typography.bodySmall,
                        color = LavenderGlow
                    )
                    Text(
                        text = "Updated $dateStr",
                        style = MaterialTheme.typography.labelSmall,
                        color = SilverMuted
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassSecondaryButton(
                    text = "Open 3D",
                    icon = Icons.Rounded.PlayArrow,
                    tint = LavenderGlow,
                    onClick = onOpen,
                    modifier = Modifier.weight(1f),
                    testTag = "project_open_${project.id}"
                )
                GlassIconButton(
                    icon = Icons.Rounded.Edit,
                    contentDescription = "Rename project",
                    onClick = onRename,
                    testTag = "project_rename_${project.id}"
                )
                GlassIconButton(
                    icon = Icons.Rounded.ContentCopy,
                    contentDescription = "Duplicate project",
                    onClick = onDuplicate,
                    testTag = "project_duplicate_${project.id}"
                )
                GlassIconButton(
                    icon = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete project",
                    tint = RoseDanger,
                    onClick = onDelete,
                    testTag = "project_delete_${project.id}"
                )
            }
        }
    }
}
