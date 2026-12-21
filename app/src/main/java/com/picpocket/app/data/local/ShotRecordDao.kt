package com.picpocket.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ShotRecordDao {

    @Query("SELECT * FROM shot_records ORDER BY createdAtMs DESC")
    fun observeAll(): Flow<List<ShotRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: ShotRecordEntity): Long

    @Query("UPDATE shot_records SET exportedCount = exportedCount + 1 WHERE id = :id")
    suspend fun incrementExportCount(id: Long)

    @Delete
    suspend fun delete(record: ShotRecordEntity)
}
