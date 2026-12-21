package com.picpocket.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ShotRecordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PicPocketDatabase : RoomDatabase() {
    abstract fun shotRecordDao(): ShotRecordDao

    companion object {
        @Volatile
        private var INSTANCE: PicPocketDatabase? = null

        fun getInstance(context: Context): PicPocketDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PicPocketDatabase::class.java,
                    "picpocket_studio.db"
                ).build().also { INSTANCE = it }
            }
    }
}
