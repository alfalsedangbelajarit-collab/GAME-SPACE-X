package com.fall.gamespacex.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [GameEntity::class, GameSessionEntity::class],
    version = 1,
    exportSchema = true
)
abstract class GameSpaceDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var INSTANCE: GameSpaceDatabase? = null

        fun getInstance(context: Context): GameSpaceDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GameSpaceDatabase::class.java,
                    "game_space_x.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
