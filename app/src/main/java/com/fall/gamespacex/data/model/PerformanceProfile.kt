package com.fall.gamespacex.data.model

enum class PerformanceProfile(
    val id: String,
    val targetBrightnessPercent: Int,
    val enableDndByDefault: Boolean,
    val targetRefreshHintHz: Int
) {
    POWER_SAVING(
        id = "POWER_SAVING",
        targetBrightnessPercent = 50,
        enableDndByDefault = false,
        targetRefreshHintHz = 60
    ),
    BALANCED(
        id = "BALANCED",
        targetBrightnessPercent = 70,
        enableDndByDefault = false,
        targetRefreshHintHz = 90
    ),
    PERFORMANCE(
        id = "PERFORMANCE",
        targetBrightnessPercent = 85,
        enableDndByDefault = true,
        targetRefreshHintHz = 120
    ),
    ULTRA_GAMING(
        id = "ULTRA_GAMING",
        targetBrightnessPercent = 100,
        enableDndByDefault = true,
        targetRefreshHintHz = 144
    );

    companion object {
        fun fromId(id: String?): PerformanceProfile =
            entries.firstOrNull { it.id == id } ?: BALANCED
    }
}
