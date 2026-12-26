package com.example.data

enum class AppLanguage(val code: String) {
    FA("fa"),
    EN("en");

    companion object {
        fun fromCode(code: String): AppLanguage = if (code == "en") EN else FA
    }
}

enum class GameMode(val id: String) {
    LEVELS("levels"),
    ENDLESS("endless"),
    DAILY("daily"),
    TIME_ATTACK("time_attack"),
}

enum class AppScreen {
    SPLASH,
    HOME,
    GAME,
    GAME_OVER,
    SHOP,
    MISSIONS,
    STATS,
    SETTINGS,
    SUPPORT,
}

enum class RotationPattern {
    STEADY,
    WAVE,
    PULSE_PAUSE,
    PENDULUM_REVERSE,
    RATCHET_BURST,
    BOSS,
}

enum class BossShape {
    NONE,
    HEX_CORE,
    SAW_GEAR,
    PRISM_CROSS,
    VOID_TURBINE,
}

enum class PropMotion {
    STEADY,
    BOBBING,
    MICRO_SWAY,
}

enum class TargetPropType(
    val id: String,
    val durability: Int,
    val coins: Int,
    val score: Int,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val accentColorHex: Long,
    val motion: PropMotion,
    val scale: Float,
) {
    WATERMELON("watermelon", 1, 5, 35, 0xFF16A34A, 0xFFEF4444, 0xFF0F172A, PropMotion.STEADY, 1.08f),
    APPLE("apple", 1, 4, 25, 0xFFFF2D55, 0xFFB91C1C, 0xFF34D399, PropMotion.STEADY, 0.96f),
    ORANGE("orange", 1, 4, 25, 0xFFF97316, 0xFFFACC15, 0xFF22C55E, PropMotion.BOBBING, 0.95f),
    BANANA("banana", 1, 4, 30, 0xFFFDE047, 0xFFEAB308, 0xFF713F12, PropMotion.MICRO_SWAY, 1.02f),
    PINEAPPLE("pineapple", 2, 8, 55, 0xFFF59E0B, 0xFFD97706, 0xFF10B981, PropMotion.BOBBING, 1.15f),
    STRAWBERRY("strawberry", 1, 5, 30, 0xFFF43F5E, 0xFFBE123C, 0xFF4ADE80, PropMotion.MICRO_SWAY, 0.90f),
    GRAPE("grape", 1, 5, 35, 0xFF9333EA, 0xFF6B21A8, 0xFF34D399, PropMotion.BOBBING, 1.00f),
    LEMON("lemon", 1, 4, 25, 0xFFFEF08A, 0xFFEAB308, 0xFF84CC16, PropMotion.MICRO_SWAY, 0.90f),
    COCONUT("coconut", 2, 9, 60, 0xFF78350F, 0xFF451A03, 0xFFF8FAFC, PropMotion.STEADY, 1.12f),
    PEACH("peach", 1, 4, 30, 0xFFFB7185, 0xFFFDAD6D, 0xFF4ADE80, PropMotion.BOBBING, 0.94f),
    PEAR("pear", 1, 4, 25, 0xFFA3E635, 0xFF65A30D, 0xFF713F12, PropMotion.MICRO_SWAY, 0.94f),
    POMEGRANATE("pomegranate", 2, 8, 55, 0xFFDC2626, 0xFF7F1D1D, 0xFFFCA5A5, PropMotion.STEADY, 1.06f),
    WOOD_CRATE("wood_crate", 2, 9, 65, 0xFFD97706, 0xFF92400E, 0xFFFDE68A, PropMotion.STEADY, 1.18f),
    CRYSTAL_CORE("crystal_core", 2, 12, 80, 0xFF38BDF8, 0xFFA855F7, 0xFFE0F2FE, PropMotion.BOBBING, 1.16f),
}

enum class KnifeRarity(val labelFa: String, val labelEn: String, val basePrice: Int, val colorHex: Long) {
    COMMON("معمولی", "Common", 55, 0xFF94A3B8),
    UNCOMMON("غیرمعمولی", "Uncommon", 140, 0xFF34D399),
    RARE("کمیاب", "Rare", 380, 0xFF38BDF8),
    EPIC("حماسی", "Epic", 920, 0xFFC084FC),
    MYTHIC("اسطوره‌ای", "Mythic", 2300, 0xFFFF3358),
    LEGENDARY("افسانه‌ای", "Legendary", 5400, 0xFFFBBF24),
}

data class OrigamiKnife(
    val index: Int,
    val id: String,
    val nameFa: String,
    val nameEn: String,
    val rarity: KnifeRarity,
    val price: Int,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val glowColorHex: Long,
    val bladeStyle: Int,
    val notchCount: Int,
    val trailColorHex: Long,
    val facetAngle: Float,
)

enum class TargetSkin(
    val id: String,
    val nameFa: String,
    val nameEn: String,
    val price: Int,
    val coreHex: Long,
    val ringHex: Long,
    val accentHex: Long,
) {
    MONOLITH("monolith", "مونولیت", "Monolith", 0, 0xFF1E143B, 0xFF7C3AED, 0xFF38BDF8),
    ORBITAL("orbital", "مداری", "Orbital", 40, 0xFF0F172A, 0xFF38BDF8, 0xFF818CF8),
    CYBER_GRID("cyber_grid", "شبکه سایبری", "Cyber Grid", 85, 0xFF061B29, 0xFF22D3EE, 0xFFA855F7),
    CORONA("corona", "تاج خورشیدی", "Corona", 130, 0xFF2B1019, 0xFFF97316, 0xFFFBBF24),
    CHRONO_DIAL("chrono_dial", "کرنودایال", "Chrono Dial", 190, 0xFF16132E, 0xFFC084FC, 0xFF34D399),
    SINGULARITY("singularity", "تکینگی", "Singularity", 260, 0xFF0A0118, 0xFFFF3358, 0xFFA855F7),
}

enum class PowerUpType(
    val id: String,
    val nameFa: String,
    val nameEn: String,
    val price: Int,
) {
    SLOW_MO("slow_mo", "حرکت آهسته", "Slow Mo", 20),
    SHIELD("shield", "سپر محافظ", "Shield", 30),
}

enum class DailyMissionType {
    THROW_KNIVES,
    CLOSE_CALLS,
    ROUND_SCORE,
    PLAY_ROUNDS,
}

data class DailyMission(
    val id: String,
    val type: DailyMissionType,
    val target: Int,
    val progress: Int,
    val rewardCoins: Int,
    val claimed: Boolean,
)

enum class AchievementId(
    val target: Int,
    val rewardCoins: Int,
) {
    FIRST_STRIKE(10, 20),
    RAZOR_FOCUS(5, 30),
    BOSS_SLAYER(1, 45),
    ARCHITECT(15, 75),
    COMBO_MASTER(6, 40),
    TIME_BENDER(400, 50),
    COLLECTOR(3, 60),
    RELENTLESS(3, 65),
}

data class PlayerData(
    val coins: Int = 120,
    val highScoreLevels: Int = 0,
    val highScoreEndless: Int = 0,
    val highScoreDaily: Int = 0,
    val highScoreTimeAttack: Int = 0,
    val maxLevelReached: Int = 1,
    val totalKnivesThrown: Int = 0,
    val totalHits: Int = 0,
    val totalCloseCalls: Int = 0,
    val totalPropsSliced: Int = 0,
    val totalBossesDefeated: Int = 0,
    val totalRoundsPlayed: Int = 0,
    val maxCombo: Int = 0,
    val totalPlayTimeSec: Int = 0,
    val ownedKnifeIds: Set<String> = setOf("origami_0"),
    val selectedKnifeId: String = "origami_0",
    val ownedTargetSkins: Set<String> = setOf(TargetSkin.MONOLITH.id),
    val selectedTargetSkin: String = TargetSkin.MONOLITH.id,
    val slowMoCount: Int = 1,
    val shieldCount: Int = 1,
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val hapticEnabled: Boolean = true,
    val language: AppLanguage = AppLanguage.FA,
    val tutorialCompleted: Boolean = false,
    val streakDay: Int = 1,
    val lastLoginEpochDay: Long = 0L,
    val dailyBonusClaimedToday: Boolean = false,
    val missionEpochDay: Long = 0L,
    val missionKnivesThrownToday: Int = 0,
    val missionCloseCallsToday: Int = 0,
    val missionBestRoundScoreToday: Int = 0,
    val missionRoundsPlayedToday: Int = 0,
    val claimedMissionsToday: Set<String> = emptySet(),
    val claimedAchievements: Set<String> = emptySet(),
    val dailyCompletedEpochDay: Long = -1L,
)
