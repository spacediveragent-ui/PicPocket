package com.picpocket.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shot_records")
data class ShotRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val verticalId: String,
    val verticalTitle: String,
    val archetype: String,
    val imagePath: String,
    val overallScore: Int,
    val verdict: String,
    val criteriaJson: String,
    val retakeTip: String,
    val strengthsJson: String,
    val zoomUsed: Float,
    val evUsed: Float,
    val pitchDeg: Float,
    val rollDeg: Float,
    val exportedCount: Int = 0,
    val isImported: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis()
)
