package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProfileEntity::class,
        PillarProgressEntity::class,
        PathStepEntity::class,
        ChallengeEntity::class,
        BadgeEntity::class,
        SessionEntity::class,
        LinkedChildEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class RaedDatabase : RoomDatabase() {
    abstract fun raedDao(): RaedDao

    companion object {
        @Volatile
        private var instance: RaedDatabase? = null

        fun getInstance(context: Context): RaedDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    RaedDatabase::class.java,
                    "raed_cache.db",
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
