package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ShotRecordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class OptiqDatabase : RoomDatabase() {
    abstract fun shotRecordDao(): ShotRecordDao

    companion object {
        @Volatile
        private var INSTANCE: OptiqDatabase? = null

        fun getInstance(context: Context): OptiqDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    OptiqDatabase::class.java,
                    "optiq_studio.db"
                ).build().also { INSTANCE = it }
            }
    }
}
