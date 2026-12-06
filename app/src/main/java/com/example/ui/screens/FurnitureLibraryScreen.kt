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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.Chair
import androidx.compose.material.icons.rounded.Desk
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.DoorSliding
import androidx.compose.material.icons.rounded.Light
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Rectangle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Weekend
import androidx.compose.material.icons.rounded.Window
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.model.FurnitureCategory
import com.example.model.FurnitureType
import com.example.ui.components.GlassChip
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.GlassTopBar
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.LavenderGlow
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverMuted
import com.example.ui.theme.SoftPurple

@Composable
fun FurnitureLibraryScreen(
    onAddFurniture: (FurnitureType) -> Unit,
    onBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf(FurnitureCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    val items = remember(selectedCategory, searchQuery) {
        FurnitureType.entries.filter { type ->
            val matchCat = selectedCategory == FurnitureCategory.ALL || type.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val matchQuery = q.isEmpty() || type.displayName.lowercase().contains(q) || type.description.lowercase().contains(q)
            matchCat && matchQuery
        }
    }

    LiquidGlassBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            GlassTopBar(
                title = "Furniture Library",
                subtitle = "12 low-poly 3D interior objects",
                navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
                onNavigationClick = onBack
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search bed, sofa, lamp, window...", color = SilverMuted) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = SilverMuted) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("furniture_search_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SoftPurple,
                    unfocusedBorderColor = GlassBorderBright,
                    focusedTextColor = PureWhite,
                    unfocusedTextColor = PureWhite,
                    focusedContainerColor = CharcoalSurface.copy(alpha = 0.65f),
                    unfocusedContainerColor = CharcoalSurface.copy(alpha = 0.45f)
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FurnitureCategory.entries.forEach { cat ->
                    GlassChip(
                        label = cat.label,
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 162.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items, key = { it.name }) { type ->
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("furniture_card_${type.name.lowercase()}"),
                        onClick = { onAddFurniture(type) },
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(parseColorSafe(type.defaultColorHex).copy(alpha = 0.35f))
                                        .border(1.dp, GlassBorderBright, RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = iconForFurniture(type),
                                        contentDescription = type.displayName,
                                        tint = PureWhite,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Text(
                                    text = "${type.defaultWidth}×${type.defaultDepth}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LavenderGlow
                                )
                            }

                            Column {
                                Text(
                                    text = type.displayName,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = PureWhite,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = type.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SilverMuted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            GlassPrimaryButton(
                                text = "Add to 3D",
                                icon = Icons.Rounded.Add,
                                onClick = { onAddFurniture(type) },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "add_furniture_${type.name.lowercase()}"
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun iconForFurniture(type: FurnitureType): ImageVector = when (type) {
    FurnitureType.BED -> Icons.Rounded.Bed
    FurnitureType.SOFA -> Icons.Rounded.Weekend
    FurnitureType.DESK -> Icons.Rounded.Desk
    FurnitureType.CHAIR -> Icons.Rounded.Chair
    FurnitureType.WARDROBE -> Icons.Rounded.DoorSliding
    FurnitureType.TV -> Icons.Rounded.Tv
    FurnitureType.BOOKSHELF -> Icons.Rounded.MenuBook
    FurnitureType.LAMP -> Icons.Rounded.Light
    FurnitureType.CARPET -> Icons.Rounded.Rectangle
    FurnitureType.PLANTS -> Icons.Rounded.LocalFlorist
    FurnitureType.WINDOW -> Icons.Rounded.Window
    FurnitureType.DOOR -> Icons.Rounded.DoorFront
}
