package com.example.data.repository

import com.example.data.local.RoomProjectDao
import com.example.data.local.RoomProjectEntity
import com.example.model.RoomDesignState
import com.example.model.RoomTemplates
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.UUID

class ProjectRepository(private val dao: RoomProjectDao) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val stateAdapter = moshi.adapter(RoomDesignState::class.java)

    val allProjects: Flow<List<RoomProjectEntity>> = dao.observeAllProjects()

    fun encodeState(state: RoomDesignState): String = stateAdapter.toJson(state)

    fun decodeState(json: String): RoomDesignState {
        return runCatching { stateAdapter.fromJson(json) }.getOrNull() ?: RoomDesignState()
    }

    suspend fun getProject(projectId: String): RoomProjectEntity? = withContext(Dispatchers.IO) {
        dao.getProjectById(projectId)
    }

    suspend fun createProject(
        name: String,
        presetLabel: String,
        initialState: RoomDesignState
    ): RoomProjectEntity = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val entity = RoomProjectEntity(
            id = UUID.randomUUID().toString(),
            name = name.trim().ifBlank { "Untitled Room" },
            presetLabel = presetLabel,
            widthMeters = initialState.widthMeters,
            depthMeters = initialState.depthMeters,
            furnitureCount = initialState.furniture.size,
            wallColorHex = initialState.wallColorHex,
            sceneJson = encodeState(initialState),
            thumbnailBase64 = null,
            createdAt = now,
            updatedAt = now
        )
        dao.upsertProject(entity)
        entity
    }

    suspend fun saveProjectState(
        projectId: String,
        name: String,
        state: RoomDesignState,
        thumbnailBase64: String? = null
    ) = withContext(Dispatchers.IO) {
        val existing = dao.getProjectById(projectId)
        val now = System.currentTimeMillis()
        val updated = RoomProjectEntity(
            id = projectId,
            name = name.trim().ifBlank { existing?.name ?: "Untitled Room" },
            presetLabel = existing?.presetLabel ?: "${state.widthMeters} × ${state.depthMeters} m",
            widthMeters = state.widthMeters,
            depthMeters = state.depthMeters,
            furnitureCount = state.furniture.size,
            wallColorHex = state.wallColorHex,
            sceneJson = encodeState(state),
            thumbnailBase64 = thumbnailBase64 ?: existing?.thumbnailBase64,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now
        )
        dao.upsertProject(updated)
    }

    suspend fun renameProject(projectId: String, newName: String) = withContext(Dispatchers.IO) {
        val trimmed = newName.trim()
        if (trimmed.isNotEmpty()) {
            dao.renameProject(projectId, trimmed, System.currentTimeMillis())
        }
    }

    suspend fun duplicateProject(projectId: String): RoomProjectEntity? = withContext(Dispatchers.IO) {
        val source = dao.getProjectById(projectId) ?: return@withContext null
        val now = System.currentTimeMillis()
        val copy = source.copy(
            id = UUID.randomUUID().toString(),
            name = "${source.name} (Copy)",
            createdAt = now,
            updatedAt = now
        )
        dao.upsertProject(copy)
        copy
    }

    suspend fun deleteProject(projectId: String) = withContext(Dispatchers.IO) {
        dao.deleteProjectById(projectId)
    }

    suspend fun seedStarterProjectsIfEmpty() = withContext(Dispatchers.IO) {
        if (dao.getProjectCount() == 0) {
            val now = System.currentTimeMillis()
            RoomTemplates.presets.take(2).forEachIndexed { index, template ->
                dao.upsertProject(
                    RoomProjectEntity(
                        id = "starter_${template.id}",
                        name = template.name,
                        presetLabel = template.subtitle,
                        widthMeters = template.state.widthMeters,
                        depthMeters = template.state.depthMeters,
                        furnitureCount = template.state.furniture.size,
                        wallColorHex = template.state.wallColorHex,
                        sceneJson = encodeState(template.state),
                        thumbnailBase64 = null,
                        createdAt = now - (index * 60_000L),
                        updatedAt = now - (index * 60_000L)
                    )
                )
            }
        }
    }
}
