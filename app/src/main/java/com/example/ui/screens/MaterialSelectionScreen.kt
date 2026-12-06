package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.FloorMaterial
import com.example.model.MaterialCategory
import com.example.model.RoomDesignState
import com.example.ui.components.ColorSwatchRow
import com.example.ui.components.CustomHsvColorPicker
import com.example.ui.components.GlassChip
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.GlassTopBar
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.LavenderGlow
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverMuted
import com.example.ui.theme.SoftPurple

@Composable
fun MaterialSelectionScreen(
    designState: RoomDesignState,
    onSetWallColor: (String) -> Unit,
    onSetFloorMaterial: (FloorMaterial) -> Unit,
    onSetFloorCustomColor: (String) -> Unit,
    onSetCeilingColor: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Walls, 1 = Floor, 2 = Ceiling
    var selectedMaterialCategory by remember { mutableStateOf(MaterialCategory.WOOD) }

    val wallSwatches = remember {
        listOf("#242333", "#343746", "#1C1D26", "#EAECEF", "#D4CEC3", "#4E456E", "#2C3A47", "#3D302D")
    }
    val ceilingSwatches = remember {
        listOf("#171722", "#222430", "#EAECEF", "#CFCAD8", "#2B2540", "#111118")
    }

    LiquidGlassBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            GlassTopBar(
                title = "Materials & Colors",
                subtitle = "Real-time walls, floor textures & custom picker",
                navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
                onNavigationClick = onBack
            )

            // Surface Target Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassChip(
                    label = "Walls",
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.weight(1f).testTag("material_tab_walls")
                )
                GlassChip(
                    label = "Floor",
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.weight(1f).testTag("material_tab_floor")
                )
                GlassChip(
                    label = "Ceiling",
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    modifier = Modifier.weight(1f).testTag("material_tab_ceiling")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (selectedTab == 0) {
                    item {
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Wall Color Presets", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                ColorSwatchRow(
                                    colors = wallSwatches,
                                    selectedHex = designState.wallColorHex,
                                    onSelect = onSetWallColor
                                )
                            }
                        }
                    }
                    item {
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                            CustomHsvColorPicker(
                                selectedHex = designState.wallColorHex,
                                onColorSelected = onSetWallColor
                            )
                        }
                    }
                } else if (selectedTab == 1) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MaterialCategory.entries.forEach { cat ->
                                GlassChip(
                                    label = cat.label,
                                    selected = selectedMaterialCategory == cat,
                                    onClick = { selectedMaterialCategory = cat },
                                    testTag = "floor_cat_${cat.name.lowercase()}"
                                )
                            }
                        }
                    }
                    item {
                        val materials = FloorMaterial.entries.filter { it.category == selectedMaterialCategory }
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            materials.forEach { mat ->
                                val isSelected = designState.floorMaterialId == mat.id
                                LiquidGlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("floor_material_${mat.id}"),
                                    highlighted = isSelected,
                                    onClick = { onSetFloorMaterial(mat) },
                                    contentPadding = PaddingValues(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(
                                                        Brush.linearGradient(
                                                            listOf(
                                                                parseColorSafe(mat.defaultColorHex),
                                                                parseColorSafe(mat.secondaryColorHex)
                                                            )
                                                        )
                                                    )
                                                    .border(1.dp, GlassBorderBright, RoundedCornerShape(14.dp))
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(mat.displayName, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                                Text("${mat.category.label} Texture", style = MaterialTheme.typography.bodySmall, color = LavenderGlow)
                                            }
                                        }
                                        if (isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(SoftPurple),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = ObsidianBlack, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item {
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Custom Floor Tint", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                Text("Fine-tune the tone of your selected floor texture.", style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                                CustomHsvColorPicker(
                                    selectedHex = designState.floorColorHex,
                                    onColorSelected = onSetFloorCustomColor
                                )
                            }
                        }
                    }
                } else {
                    item {
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Ceiling Presets", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                ColorSwatchRow(
                                    colors = ceilingSwatches,
                                    selectedHex = designState.ceilingColorHex,
                                    onSelect = onSetCeilingColor
                                )
                            }
                        }
                    }
                    item {
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                            CustomHsvColorPicker(
                                selectedHex = designState.ceilingColorHex,
                                onColorSelected = onSetCeilingColor
                            )
                        }
                    }
                }
            }

            Box(modifier = Modifier.padding(16.dp)) {
                GlassPrimaryButton(
                    text = "Apply & Return to 3D",
                    icon = Icons.Rounded.Check,
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "materials_apply_button"
                )
            }
        }
    }
}
