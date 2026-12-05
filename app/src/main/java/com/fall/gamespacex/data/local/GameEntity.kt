package com.fall.gamespacex.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.fall.gamespacex.data.model.GameCategory
import com.fall.gamespacex.data.model.PerformanceProfile

@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey
    val packageName: String,
    val title: String,
    val category: String = GameCategory.OTHER.id,
    val isFavorite: Boolean = false,
    val preferredProfile: String = PerformanceProfile.BALANCED.id,
    val totalPlayTimeMs: Long = 0L,
    val launchCount: Int = 0,
    val lastPlayedAt: Long = 0L,
    val addedManually: Boolean = false
)
