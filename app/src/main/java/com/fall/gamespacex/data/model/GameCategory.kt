package com.fall.gamespacex.data.model

enum class GameCategory(val id: String) {
    ALL("ALL"),
    MOBA("MOBA"),
    BATTLE_ROYALE("BATTLE_ROYALE"),
    ACTION_RPG("ACTION_RPG"),
    FPS("FPS"),
    SANDBOX("SANDBOX"),
    RACING("RACING"),
    OTHER("OTHER");

    companion object {
        fun fromId(id: String?): GameCategory =
            entries.firstOrNull { it.id == id } ?: OTHER
    }
}
