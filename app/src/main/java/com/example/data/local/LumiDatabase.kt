package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LumiStateEntity::class,
        CheckInEntity::class,
        FocusSessionEntity::class,
        MicroBreakEntity::class,
        MiniTaskEntity::class,
        UnlockedBadgeEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class LumiDatabase : RoomDatabase() {
    abstract fun lumiDao(): LumiDao

    companion object {
        @Volatile
        private var INSTANCE: LumiDatabase? = null

        fun getInstance(context: Context): LumiDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LumiDatabase::class.java,
                    "lumiflow_local_db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
