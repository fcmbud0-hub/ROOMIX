package com.example.model

import com.squareup.moshi.JsonClass
import java.util.UUID

enum class FurnitureCategory(val label: String) {
    ALL("All"),
    SLEEP_SEATING("Seating & Sleep"),
    STORAGE_MEDIA("Storage & Media"),
    DECOR_STRUCTURE("Decor & Structure")
}

enum class FurnitureType(
    val displayName: String,
    val category: FurnitureCategory,
    val defaultWidth: Float,
    val defaultHeight: Float,
    val defaultDepth: Float,
    val defaultColorHex: String,
    val description: String
) {
    BED(
        displayName = "Bed",
        category = FurnitureCategory.SLEEP_SEATING,
        defaultWidth = 1.8f,
        defaultHeight = 0.85f,
        defaultDepth = 2.1f,
        defaultColorHex = "#4C4466",
        description = "Platform bed with headboard and dual pillows"
    ),
    SOFA(
        displayName = "Sofa",
        category = FurnitureCategory.SLEEP_SEATING,
        defaultWidth = 2.1f,
        defaultHeight = 0.82f,
        defaultDepth = 0.92f,
        defaultColorHex = "#655B8A",
        description = "Modern low-profile lounge sofa with cushions"
    ),
    DESK(
        displayName = "Desk",
        category = FurnitureCategory.STORAGE_MEDIA,
        defaultWidth = 1.45f,
        defaultHeight = 0.76f,
        defaultDepth = 0.72f,
        defaultColorHex = "#8C6747",
        description = "Minimalist studio desk with tapered legs"
    ),
    CHAIR(
        displayName = "Chair",
        category = FurnitureCategory.SLEEP_SEATING,
        defaultWidth = 0.58f,
        defaultHeight = 0.85f,
        defaultDepth = 0.58f,
        defaultColorHex = "#D8D6E4",
        description = "Sculpted ergonomic accent chair"
    ),
    WARDROBE(
        displayName = "Wardrobe",
        category = FurnitureCategory.STORAGE_MEDIA,
        defaultWidth = 1.5f,
        defaultHeight = 2.15f,
        defaultDepth = 0.62f,
        defaultColorHex = "#343545",
        description = "Tall double-door architectural closet"
    ),
    TV(
        displayName = "TV",
        category = FurnitureCategory.STORAGE_MEDIA,
        defaultWidth = 1.55f,
        defaultHeight = 1.1f,
        defaultDepth = 0.42f,
        defaultColorHex = "#1E202B",
        description = "Slim OLED screen on floating media console"
    ),
    BOOKSHELF(
        displayName = "Bookshelf",
        category = FurnitureCategory.STORAGE_MEDIA,
        defaultWidth = 1.15f,
        defaultHeight = 1.85f,
        defaultDepth = 0.36f,
        defaultColorHex = "#6E523A",
        description = "Open 4-tier shelving unit with styled books"
    ),
    LAMP(
        displayName = "Lamp",
        category = FurnitureCategory.DECOR_STRUCTURE,
        defaultWidth = 0.42f,
        defaultHeight = 1.68f,
        defaultDepth = 0.42f,
        defaultColorHex = "#E7D5FF",
        description = "Warm architectural standing floor lamp"
    ),
    CARPET(
        displayName = "Carpet",
        category = FurnitureCategory.DECOR_STRUCTURE,
        defaultWidth = 2.3f,
        defaultHeight = 0.03f,
        defaultDepth = 1.6f,
        defaultColorHex = "#5A4D7A",
        description = "Soft woven geometric area rug"
    ),
    PLANTS(
        displayName = "Plants",
        category = FurnitureCategory.DECOR_STRUCTURE,
        defaultWidth = 0.48f,
        defaultHeight = 1.15f,
        defaultDepth = 0.48f,
        defaultColorHex = "#4EA874",
        description = "Indoor potted botanical greenery"
    ),
    WINDOW(
        displayName = "Window",
        category = FurnitureCategory.DECOR_STRUCTURE,
        defaultWidth = 1.55f,
        defaultHeight = 1.35f,
        defaultDepth = 0.14f,
        defaultColorHex = "#8EC5FC",
        description = "Floor-to-frame architectural glass window"
    ),
    DOOR(
        displayName = "Door",
        category = FurnitureCategory.DECOR_STRUCTURE,
        defaultWidth = 0.95f,
        defaultHeight = 2.1f,
        defaultDepth = 0.14f,
        defaultColorHex = "#5C4738",
        description = "Flush interior architectural door & frame"
    )
}

enum class MaterialCategory(val label: String) {
    WOOD("Wood"),
    MARBLE("Marble"),
    CONCRETE("Concrete"),
    CERAMIC("Ceramic")
}

enum class FloorMaterial(
    val id: String,
    val displayName: String,
    val category: MaterialCategory,
    val patternType: String,
    val defaultColorHex: String,
    val secondaryColorHex: String
) {
    WOOD_OAK(
        id = "wood_oak",
        displayName = "Warm Oak",
        category = MaterialCategory.WOOD,
        patternType = "wood",
        defaultColorHex = "#9B714D",
        secondaryColorHex = "#7A5536"
    ),
    WOOD_WALNUT(
        id = "wood_walnut",
        displayName = "Dark Walnut",
        category = MaterialCategory.WOOD,
        patternType = "wood",
        defaultColorHex = "#563B2A",
        secondaryColorHex = "#3E291C"
    ),
    WOOD_ASH(
        id = "wood_ash",
        displayName = "Nordic Ash",
        category = MaterialCategory.WOOD,
        patternType = "wood",
        defaultColorHex = "#C2AB92",
        secondaryColorHex = "#A38B72"
    ),
    MARBLE_CARRARA(
        id = "marble_carrara",
        displayName = "Carrara White",
        category = MaterialCategory.MARBLE,
        patternType = "marble",
        defaultColorHex = "#E4E6EC",
        secondaryColorHex = "#9FA4B5"
    ),
    MARBLE_OBSIDIAN(
        id = "marble_obsidian",
        displayName = "Obsidian Vein",
        category = MaterialCategory.MARBLE,
        patternType = "marble",
        defaultColorHex = "#242430",
        secondaryColorHex = "#A88BFF"
    ),
    MARBLE_PEARL(
        id = "marble_pearl",
        displayName = "Pearl Slate",
        category = MaterialCategory.MARBLE,
        patternType = "marble",
        defaultColorHex = "#7E8294",
        secondaryColorHex = "#B9BDCB"
    ),
    CONCRETE_SLATE(
        id = "concrete_slate",
        displayName = "Polished Slate",
        category = MaterialCategory.CONCRETE,
        patternType = "concrete",
        defaultColorHex = "#484A57",
        secondaryColorHex = "#353742"
    ),
    CONCRETE_RAW(
        id = "concrete_raw",
        displayName = "Raw Loft",
        category = MaterialCategory.CONCRETE,
        patternType = "concrete",
        defaultColorHex = "#7B7D88",
        secondaryColorHex = "#62646E"
    ),
    CERAMIC_IVORY(
        id = "ceramic_ivory",
        displayName = "Ivory Grid",
        category = MaterialCategory.CERAMIC,
        patternType = "ceramic",
        defaultColorHex = "#D8D6CE",
        secondaryColorHex = "#A7A49C"
    ),
    CERAMIC_CHARCOAL(
        id = "ceramic_charcoal",
        displayName = "Charcoal Matte",
        category = MaterialCategory.CERAMIC,
        patternType = "ceramic",
        defaultColorHex = "#2B2D38",
        secondaryColorHex = "#1A1B24"
    ),
    CERAMIC_TERRACOTTA(
        id = "ceramic_terracotta",
        displayName = "Warm Stone",
        category = MaterialCategory.CERAMIC,
        patternType = "ceramic",
        defaultColorHex = "#9C6955",
        secondaryColorHex = "#774D3E"
    );

    companion object {
        fun fromId(id: String): FloorMaterial =
            entries.firstOrNull { it.id == id } ?: WOOD_OAK
    }
}

enum class RoomSizePreset(
    val label: String,
    val widthMeters: Float,
    val depthMeters: Float,
    val heightMeters: Float
) {
    COMPACT("Compact Studio", 4.0f, 3.8f, 2.7f),
    STANDARD("Modern Bedroom", 5.0f, 4.5f, 2.8f),
    LOUNGE("Spacious Lounge", 6.2f, 5.2f, 3.0f),
    PENTHOUSE("Grand Suite", 7.4f, 6.0f, 3.2f)
}

enum class CameraPreset(val label: String, val yawDeg: Float, val pitchDeg: Float, val zoom: Float) {
    ISOMETRIC("Isometric", 42f, 34f, 1.0f),
    FRONT("Front", 0f, 22f, 1.05f),
    TOP_DOWN("Top Plan", 0f, 82f, 1.15f),
    CORNER("Corner", -48f, 28f, 0.95f)
}

enum class PerformanceQuality(val label: String, val pixelRatioCap: Float, val description: String) {
    ECO("Eco (Battery)", 1.0f, "Optimized for entry-level devices"),
    BALANCED("Balanced", 1.5f, "Smooth 60fps for mid-range devices"),
    HIGH("Ultra Crisp", 2.0f, "Native resolution rendering")
}

enum class MeasureUnit(val suffix: String, val multiplier: Float) {
    METERS("m", 1.0f),
    FEET("ft", 3.28084f)
}

@JsonClass(generateAdapter = true)
data class FurnitureItem(
    val id: String = UUID.randomUUID().toString(),
    val type: String,
    val name: String,
    val x: Float = 0f,
    val z: Float = 0f,
    val rotationY: Float = 0f,
    val scale: Float = 1.0f,
    val colorHex: String
) {
    fun furnitureType(): FurnitureType =
        FurnitureType.entries.firstOrNull { it.name == type } ?: FurnitureType.CHAIR
}

@JsonClass(generateAdapter = true)
data class RoomLighting(
    val isDayMode: Boolean = false,
    val ambientIntensity: Float = 0.58f,
    val ambientColorHex: String = "#DFD8FF",
    val lampEnabled: Boolean = true,
    val lampIntensity: Float = 0.90f,
    val lampColorHex: String = "#FFE2BA",
    val softShadows: Boolean = true
)

@JsonClass(generateAdapter = true)
data class RoomDesignState(
    val widthMeters: Float = 5.0f,
    val depthMeters: Float = 4.5f,
    val heightMeters: Float = 2.8f,
    val wallColorHex: String = "#272736",
    val floorMaterialId: String = FloorMaterial.WOOD_OAK.id,
    val floorColorHex: String = FloorMaterial.WOOD_OAK.defaultColorHex,
    val ceilingColorHex: String = "#1B1B26",
    val showCeiling: Boolean = false,
    val lighting: RoomLighting = RoomLighting(),
    val furniture: List<FurnitureItem> = emptyList()
)

data class RoomTemplate(
    val id: String,
    val name: String,
    val subtitle: String,
    val state: RoomDesignState
)

object RoomTemplates {
    val presets: List<RoomTemplate> = listOf(
        RoomTemplate(
            id = "obsidian_loft",
            name = "Obsidian Purple Suite",
            subtitle = "5.2 × 4.6 m · Modern Bedroom",
            state = RoomDesignState(
                widthMeters = 5.2f,
                depthMeters = 4.6f,
                heightMeters = 2.9f,
                wallColorHex = "#242333",
                floorMaterialId = FloorMaterial.WOOD_WALNUT.id,
                floorColorHex = FloorMaterial.WOOD_WALNUT.defaultColorHex,
                ceilingColorHex = "#171722",
                showCeiling = false,
                lighting = RoomLighting(
                    isDayMode = false,
                    ambientIntensity = 0.52f,
                    ambientColorHex = "#C9B8FF",
                    lampEnabled = true,
                    lampIntensity = 0.95f,
                    lampColorHex = "#FFD5A6"
                ),
                furniture = listOf(
                    FurnitureItem(type = FurnitureType.CARPET.name, name = "Carpet", x = -0.35f, z = 0.15f, rotationY = 0f, scale = 1.15f, colorHex = "#483D6B"),
                    FurnitureItem(type = FurnitureType.BED.name, name = "Bed", x = -0.55f, z = -1.05f, rotationY = 0f, scale = 1.0f, colorHex = "#5A4E7D"),
                    FurnitureItem(type = FurnitureType.WARDROBE.name, name = "Wardrobe", x = -1.8f, z = -1.85f, rotationY = 0f, scale = 1.0f, colorHex = "#2F3040"),
                    FurnitureItem(type = FurnitureType.DESK.name, name = "Desk", x = 1.55f, z = -1.55f, rotationY = 0f, scale = 1.0f, colorHex = "#7A583E"),
                    FurnitureItem(type = FurnitureType.CHAIR.name, name = "Chair", x = 1.55f, z = -0.82f, rotationY = 180f, scale = 1.0f, colorHex = "#D7D4E8"),
                    FurnitureItem(type = FurnitureType.LAMP.name, name = "Lamp", x = 2.15f, z = -1.85f, rotationY = 0f, scale = 1.0f, colorHex = "#D8C6FF"),
                    FurnitureItem(type = FurnitureType.PLANTS.name, name = "Plants", x = -2.1f, z = 1.55f, rotationY = 0f, scale = 1.05f, colorHex = "#4EA874"),
                    FurnitureItem(type = FurnitureType.WINDOW.name, name = "Window", x = 0.4f, z = -2.23f, rotationY = 0f, scale = 1.0f, colorHex = "#8EC5FC"),
                    FurnitureItem(type = FurnitureType.DOOR.name, name = "Door", x = 2.53f, z = 1.3f, rotationY = 90f, scale = 1.0f, colorHex = "#4F3D31")
                )
            )
        ),
        RoomTemplate(
            id = "nordic_lounge",
            name = "Nordic Studio Lounge",
            subtitle = "6.0 × 5.0 m · Living Room",
            state = RoomDesignState(
                widthMeters = 6.0f,
                depthMeters = 5.0f,
                heightMeters = 3.0f,
                wallColorHex = "#343746",
                floorMaterialId = FloorMaterial.WOOD_ASH.id,
                floorColorHex = FloorMaterial.WOOD_ASH.defaultColorHex,
                ceilingColorHex = "#242632",
                showCeiling = false,
                lighting = RoomLighting(
                    isDayMode = true,
                    ambientIntensity = 0.78f,
                    ambientColorHex = "#F4F6FF",
                    lampEnabled = true,
                    lampIntensity = 0.65f,
                    lampColorHex = "#FFE8C7"
                ),
                furniture = listOf(
                    FurnitureItem(type = FurnitureType.CARPET.name, name = "Carpet", x = 0.0f, z = 0.35f, rotationY = 0f, scale = 1.25f, colorHex = "#625B7A"),
                    FurnitureItem(type = FurnitureType.SOFA.name, name = "Sofa", x = 0.0f, z = 1.35f, rotationY = 180f, scale = 1.05f, colorHex = "#7A6FA3"),
                    FurnitureItem(type = FurnitureType.TV.name, name = "TV", x = 0.0f, z = -2.1f, rotationY = 0f, scale = 1.1f, colorHex = "#1E202B"),
                    FurnitureItem(type = FurnitureType.BOOKSHELF.name, name = "Bookshelf", x = -2.15f, z = -2.1f, rotationY = 0f, scale = 1.0f, colorHex = "#8B694C"),
                    FurnitureItem(type = FurnitureType.LAMP.name, name = "Lamp", x = 1.6f, z = 1.45f, rotationY = 0f, scale = 1.0f, colorHex = "#FFE3BA"),
                    FurnitureItem(type = FurnitureType.PLANTS.name, name = "Plants", x = 2.25f, z = -1.95f, rotationY = 0f, scale = 1.1f, colorHex = "#4EA874"),
                    FurnitureItem(type = FurnitureType.WINDOW.name, name = "Window", x = -2.93f, z = 0.2f, rotationY = 90f, scale = 1.1f, colorHex = "#A2D2FF")
                )
            )
        ),
        RoomTemplate(
            id = "creator_workspace",
            name = "Minimalist Creator Studio",
            subtitle = "4.2 × 4.0 m · Compact Office",
            state = RoomDesignState(
                widthMeters = 4.2f,
                depthMeters = 4.0f,
                heightMeters = 2.8f,
                wallColorHex = "#20222E",
                floorMaterialId = FloorMaterial.CONCRETE_SLATE.id,
                floorColorHex = FloorMaterial.CONCRETE_SLATE.defaultColorHex,
                ceilingColorHex = "#161820",
                showCeiling = false,
                lighting = RoomLighting(
                    isDayMode = false,
                    ambientIntensity = 0.55f,
                    ambientColorHex = "#C2B5FF",
                    lampEnabled = true,
                    lampIntensity = 0.92f,
                    lampColorHex = "#BFA8FF"
                ),
                furniture = listOf(
                    FurnitureItem(type = FurnitureType.DESK.name, name = "Desk", x = 0.0f, z = -1.38f, rotationY = 0f, scale = 1.1f, colorHex = "#3A3C4C"),
                    FurnitureItem(type = FurnitureType.CHAIR.name, name = "Chair", x = 0.0f, z = -0.58f, rotationY = 180f, scale = 1.0f, colorHex = "#8D75E6"),
                    FurnitureItem(type = FurnitureType.BOOKSHELF.name, name = "Bookshelf", x = -1.55f, z = -0.1f, rotationY = 90f, scale = 0.95f, colorHex = "#333645"),
                    FurnitureItem(type = FurnitureType.CARPET.name, name = "Carpet", x = 0.0f, z = 0.1f, rotationY = 0f, scale = 0.95f, colorHex = "#443B63"),
                    FurnitureItem(type = FurnitureType.LAMP.name, name = "Lamp", x = 1.45f, z = -1.45f, rotationY = 0f, scale = 1.0f, colorHex = "#C4B5FD"),
                    FurnitureItem(type = FurnitureType.PLANTS.name, name = "Plants", x = 1.55f, z = 1.35f, rotationY = 0f, scale = 1.0f, colorHex = "#4EA874")
                )
            )
        )
    )
}
