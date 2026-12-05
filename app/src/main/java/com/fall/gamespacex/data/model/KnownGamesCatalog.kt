package com.fall.gamespacex.data.model

object KnownGamesCatalog {
    data class CatalogEntry(
        val packageName: String,
        val category: GameCategory
    )

    private val entries: Map<String, GameCategory> = mapOf(
        // Battle Royale
        "com.tencent.ig" to GameCategory.BATTLE_ROYALE,          // PUBG Mobile Global
        "com.pubg.imobile" to GameCategory.BATTLE_ROYALE,        // BGMI
        "com.pubg.krmobile" to GameCategory.BATTLE_ROYALE,       // PUBG Mobile KR
        "com.rekoo.pubgm" to GameCategory.BATTLE_ROYALE,         // PUBG Mobile TW
        "com.vng.pubgmobile" to GameCategory.BATTLE_ROYALE,      // PUBG Mobile VN
        "com.dts.freefireth" to GameCategory.BATTLE_ROYALE,      // Free Fire
        "com.dts.freefiremax" to GameCategory.BATTLE_ROYALE,     // Free Fire MAX
        "com.epicgames.fortnite" to GameCategory.BATTLE_ROYALE,  // Fortnite

        // MOBA
        "com.mobile.legends" to GameCategory.MOBA,               // Mobile Legends: Bang Bang
        "com.mobilelegends.mi" to GameCategory.MOBA,             // MLBB Variant
        "com.riotgames.league.wildrift" to GameCategory.MOBA,    // League of Legends: Wild Rift
        "com.ngame.allstar.eu" to GameCategory.MOBA,             // Arena of Valor
        "com.garena.game.kgid" to GameCategory.MOBA,             // AOV ID
        "com.levelinfinite.sgameGlobal" to GameCategory.MOBA,    // Honor of Kings

        // Action RPG
        "com.miHoYo.GenshinImpact" to GameCategory.ACTION_RPG,   // Genshin Impact
        "com.HoYoverse.hkrpgoversea" to GameCategory.ACTION_RPG, // Honkai: Star Rail
        "com.HoYoverse.Nap" to GameCategory.ACTION_RPG,          // Zenless Zone Zero
        "com.kurogame.wutheringwaves.global" to GameCategory.ACTION_RPG, // Wuthering Waves
        "com.miHoYo.bh3global" to GameCategory.ACTION_RPG,       // Honkai Impact 3rd

        // FPS
        "com.activision.callofduty.shooter" to GameCategory.FPS, // COD Mobile Global
        "com.garena.game.codm" to GameCategory.FPS,              // COD Mobile Garena
        "com.axlebolt.standoff2" to GameCategory.FPS,            // Standoff 2
        "com.ea.gp.apexlegendsmobilefps" to GameCategory.FPS,
        "com.netease.newspike" to GameCategory.FPS,              // Blood Strike
        "com.riotgames.valorant" to GameCategory.FPS,            // Valorant Mobile

        // Sandbox
        "com.mojang.minecraftpe" to GameCategory.SANDBOX,        // Minecraft
        "com.roblox.client" to GameCategory.SANDBOX,             // Roblox
        "com.and.games505.TerrariaPaid" to GameCategory.SANDBOX, // Terraria

        // Racing
        "com.gameloft.android.ANMP.GloftA9HM" to GameCategory.RACING, // Asphalt Legends Unite
        "com.ea.games.r3_row" to GameCategory.RACING                  // Real Racing 3
    )

    fun isKnownGame(packageName: String): Boolean = entries.containsKey(packageName)

    fun inferCategory(packageName: String, appLabel: String): GameCategory {
        entries[packageName]?.let { return it }
        val normalized = "$packageName $appLabel".lowercase()
        return when {
            "moba" in normalized || "legends" in normalized || "wildrift" in normalized -> GameCategory.MOBA
            "pubg" in normalized || "freefire" in normalized || "royale" in normalized -> GameCategory.BATTLE_ROYALE
            "genshin" in normalized || "starrail" in normalized || "wuthering" in normalized || "rpg" in normalized -> GameCategory.ACTION_RPG
            "cod" in normalized || "fps" in normalized || "shooter" in normalized || "strike" in normalized -> GameCategory.FPS
            "minecraft" in normalized || "roblox" in normalized || "craft" in normalized -> GameCategory.SANDBOX
            "racing" in normalized || "asphalt" in normalized || "drift" in normalized -> GameCategory.RACING
            else -> GameCategory.OTHER
        }
    }
}
