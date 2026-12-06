package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "room_projects")
data class RoomProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val presetLabel: String,
    val widthMeters: Float,
    val depthMeters: Float,
    val furnitureCount: Int,
    val wallColorHex: String,
    val sceneJson: String,
    val thumbnailBase64: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)
