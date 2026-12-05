package com.fall.gamespacex.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM games ORDER BY isFavorite DESC, lastPlayedAt DESC, title ASC")
    fun observeAllGames(): Flow<List<GameEntity>>

    @Query("SELECT * FROM games WHERE packageName = :packageName LIMIT 1")
    suspend fun getGame(packageName: String): GameEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(games: List<GameEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGame(game: GameEntity)

    @Query("UPDATE games SET isFavorite = :isFavorite WHERE packageName = :packageName")
    suspend fun setFavorite(packageName: String, isFavorite: Boolean)

    @Query("UPDATE games SET preferredProfile = :profile WHERE packageName = :packageName")
    suspend fun setPreferredProfile(packageName: String, profile: String)

    @Query("UPDATE games SET launchCount = launchCount + 1, lastPlayedAt = :timestamp WHERE packageName = :packageName")
    suspend fun recordLaunch(packageName: String, timestamp: Long)

    @Query("UPDATE games SET totalPlayTimeMs = totalPlayTimeMs + :durationMs WHERE packageName = :packageName")
    suspend fun addPlayTime(packageName: String, durationMs: Long)

    @Query("DELETE FROM games WHERE packageName = :packageName")
    suspend fun deleteGame(packageName: String)

    @Query("SELECT * FROM game_sessions ORDER BY startedAt DESC LIMIT 50")
    fun observeRecentSessions(): Flow<List<GameSessionEntity>>

    @Insert
    suspend fun insertSession(session: GameSessionEntity)

    @Query("DELETE FROM game_sessions")
    suspend fun clearAllSessions()
}
