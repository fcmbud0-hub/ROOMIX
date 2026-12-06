package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [RoomProjectEntity::class],
    version = 1,
    exportSchema = false
)
abstract class RoomixDatabase : RoomDatabase() {
    abstract fun roomProjectDao(): RoomProjectDao

    companion object {
        @Volatile
        private var INSTANCE: RoomixDatabase? = null

        fun getInstance(context: Context): RoomixDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RoomixDatabase::class.java,
                    "roomix_local_db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
