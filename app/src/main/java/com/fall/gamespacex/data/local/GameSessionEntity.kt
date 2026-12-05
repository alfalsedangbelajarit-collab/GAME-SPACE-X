package com.fall.gamespacex.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_sessions")
data class GameSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val packageName: String,
    val gameTitle: String,
    val profileUsed: String,
    val startedAt: Long,
    val endedAt: Long,
    val durationMs: Long,
    val peakBatteryTempC: Float,
    val avgPingMs: Int
)
