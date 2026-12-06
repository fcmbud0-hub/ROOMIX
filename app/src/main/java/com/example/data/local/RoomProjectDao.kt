package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RoomProjectDao {
    @Query("SELECT * FROM room_projects ORDER BY updatedAt DESC")
    fun observeAllProjects(): Flow<List<RoomProjectEntity>>

    @Query("SELECT * FROM room_projects WHERE id = :projectId LIMIT 1")
    suspend fun getProjectById(projectId: String): RoomProjectEntity?

    @Query("SELECT COUNT(*) FROM room_projects")
    suspend fun getProjectCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(project: RoomProjectEntity)

    @Update
    suspend fun updateProject(project: RoomProjectEntity)

    @Query("UPDATE room_projects SET name = :newName, updatedAt = :updatedAt WHERE id = :projectId")
    suspend fun renameProject(projectId: String, newName: String, updatedAt: Long)

    @Query("DELETE FROM room_projects WHERE id = :projectId")
    suspend fun deleteProjectById(projectId: String)
}
