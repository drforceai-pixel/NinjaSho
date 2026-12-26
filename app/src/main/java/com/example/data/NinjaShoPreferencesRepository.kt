package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ninjashoDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "vexis_prefs"
)

class NinjaShoPreferencesRepository(private val context: Context) {

    private object Keys {
        val COINS = intPreferencesKey("coins")
        val HIGH_SCORE_LEVELS = intPreferencesKey("high_score_levels")
        val HIGH_SCORE_ENDLESS = intPreferencesKey("high_score_endless")
        val HIGH_SCORE_DAILY = intPreferencesKey("high_score_daily")
        val HIGH_SCORE_TIME_ATTACK = intPreferencesKey("high_score_time_attack")
        val MAX_LEVEL = intPreferencesKey("max_level_reached")
        val TOTAL_KNIVES_THROWN = intPreferencesKey("total_knives_thrown")
        val TOTAL_HITS = intPreferencesKey("total_hits")
        val TOTAL_CLOSE_CALLS = intPreferencesKey("total_close_calls")
        val TOTAL_PROPS_SLICED = intPreferencesKey("total_props_sliced")
        val TOTAL_BOSSES_DEFEATED = intPreferencesKey("total_bosses_defeated")
        val TOTAL_ROUNDS_PLAYED = intPreferencesKey("total_rounds_played")
        val MAX_COMBO = intPreferencesKey("max_combo")
        val TOTAL_PLAY_TIME_SEC = intPreferencesKey("total_play_time_sec")
        val OWNED_KNIVES = stringSetPreferencesKey("owned_knife_ids")
        val SELECTED_KNIFE = stringPreferencesKey("selected_knife_id")
        val OWNED_TARGET_SKINS = stringSetPreferencesKey("owned_target_skins")
        val SELECTED_TARGET_SKIN = stringPreferencesKey("selected_target_skin")
        val SLOW_MO_COUNT = intPreferencesKey("slow_mo_count")
        val SHIELD_COUNT = intPreferencesKey("shield_count")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val LANGUAGE = stringPreferencesKey("language_code")
        val TUTORIAL_COMPLETED = booleanPreferencesKey("tutorial_completed")
        val STREAK_DAY = intPreferencesKey("streak_day")
        val LAST_LOGIN_DAY = longPreferencesKey("last_login_epoch_day")
        val DAILY_BONUS_CLAIMED = booleanPreferencesKey("daily_bonus_claimed_today")
        val MISSION_DAY = longPreferencesKey("mission_epoch_day")
        val MISSION_KNIVES = intPreferencesKey("mission_knives_today")
        val MISSION_CLOSE_CALLS = intPreferencesKey("mission_close_calls_today")
        val MISSION_BEST_SCORE = intPreferencesKey("mission_best_score_today")
        val MISSION_ROUNDS = intPreferencesKey("mission_rounds_today")
        val CLAIMED_MISSIONS = stringSetPreferencesKey("claimed_missions_today")
        val CLAIMED_ACHIEVEMENTS = stringSetPreferencesKey("claimed_achievements")
        val DAILY_COMPLETED_DAY = longPreferencesKey("daily_completed_epoch_day")
    }

    val playerDataFlow: Flow<PlayerData> = context.ninjashoDataStore.data.map { prefs ->
        PlayerData(
            coins = prefs[Keys.COINS] ?: 120,
            highScoreLevels = prefs[Keys.HIGH_SCORE_LEVELS] ?: 0,
            highScoreEndless = prefs[Keys.HIGH_SCORE_ENDLESS] ?: 0,
            highScoreDaily = prefs[Keys.HIGH_SCORE_DAILY] ?: 0,
            highScoreTimeAttack = prefs[Keys.HIGH_SCORE_TIME_ATTACK] ?: 0,
            maxLevelReached = prefs[Keys.MAX_LEVEL] ?: 1,
            totalKnivesThrown = prefs[Keys.TOTAL_KNIVES_THROWN] ?: 0,
            totalHits = prefs[Keys.TOTAL_HITS] ?: 0,
            totalCloseCalls = prefs[Keys.TOTAL_CLOSE_CALLS] ?: 0,
            totalPropsSliced = prefs[Keys.TOTAL_PROPS_SLICED] ?: 0,
            totalBossesDefeated = prefs[Keys.TOTAL_BOSSES_DEFEATED] ?: 0,
            totalRoundsPlayed = prefs[Keys.TOTAL_ROUNDS_PLAYED] ?: 0,
            maxCombo = prefs[Keys.MAX_COMBO] ?: 0,
            totalPlayTimeSec = prefs[Keys.TOTAL_PLAY_TIME_SEC] ?: 0,
            ownedKnifeIds = prefs[Keys.OWNED_KNIVES] ?: setOf("origami_0"),
            selectedKnifeId = prefs[Keys.SELECTED_KNIFE] ?: "origami_0",
            ownedTargetSkins = prefs[Keys.OWNED_TARGET_SKINS] ?: setOf(TargetSkin.MONOLITH.id),
            selectedTargetSkin = prefs[Keys.SELECTED_TARGET_SKIN] ?: TargetSkin.MONOLITH.id,
            slowMoCount = prefs[Keys.SLOW_MO_COUNT] ?: 1,
            shieldCount = prefs[Keys.SHIELD_COUNT] ?: 1,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            sfxEnabled = prefs[Keys.SFX_ENABLED] ?: true,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: "fa"),
            tutorialCompleted = prefs[Keys.TUTORIAL_COMPLETED] ?: false,
            streakDay = prefs[Keys.STREAK_DAY] ?: 1,
            lastLoginEpochDay = prefs[Keys.LAST_LOGIN_DAY] ?: 0L,
            dailyBonusClaimedToday = prefs[Keys.DAILY_BONUS_CLAIMED] ?: false,
            missionEpochDay = prefs[Keys.MISSION_DAY] ?: 0L,
            missionKnivesThrownToday = prefs[Keys.MISSION_KNIVES] ?: 0,
            missionCloseCallsToday = prefs[Keys.MISSION_CLOSE_CALLS] ?: 0,
            missionBestRoundScoreToday = prefs[Keys.MISSION_BEST_SCORE] ?: 0,
            missionRoundsPlayedToday = prefs[Keys.MISSION_ROUNDS] ?: 0,
            claimedMissionsToday = prefs[Keys.CLAIMED_MISSIONS] ?: emptySet(),
            claimedAchievements = prefs[Keys.CLAIMED_ACHIEVEMENTS] ?: emptySet(),
            dailyCompletedEpochDay = prefs[Keys.DAILY_COMPLETED_DAY] ?: -1L,
        )
    }

    suspend fun update(transform: (PlayerData) -> PlayerData) {
        context.ninjashoDataStore.edit { prefs ->
            val current = PlayerData(
                coins = prefs[Keys.COINS] ?: 120,
                highScoreLevels = prefs[Keys.HIGH_SCORE_LEVELS] ?: 0,
                highScoreEndless = prefs[Keys.HIGH_SCORE_ENDLESS] ?: 0,
                highScoreDaily = prefs[Keys.HIGH_SCORE_DAILY] ?: 0,
                highScoreTimeAttack = prefs[Keys.HIGH_SCORE_TIME_ATTACK] ?: 0,
                maxLevelReached = prefs[Keys.MAX_LEVEL] ?: 1,
                totalKnivesThrown = prefs[Keys.TOTAL_KNIVES_THROWN] ?: 0,
                totalHits = prefs[Keys.TOTAL_HITS] ?: 0,
                totalCloseCalls = prefs[Keys.TOTAL_CLOSE_CALLS] ?: 0,
                totalPropsSliced = prefs[Keys.TOTAL_PROPS_SLICED] ?: 0,
                totalBossesDefeated = prefs[Keys.TOTAL_BOSSES_DEFEATED] ?: 0,
                totalRoundsPlayed = prefs[Keys.TOTAL_ROUNDS_PLAYED] ?: 0,
                maxCombo = prefs[Keys.MAX_COMBO] ?: 0,
                totalPlayTimeSec = prefs[Keys.TOTAL_PLAY_TIME_SEC] ?: 0,
                ownedKnifeIds = prefs[Keys.OWNED_KNIVES] ?: setOf("origami_0"),
                selectedKnifeId = prefs[Keys.SELECTED_KNIFE] ?: "origami_0",
                ownedTargetSkins = prefs[Keys.OWNED_TARGET_SKINS] ?: setOf(TargetSkin.MONOLITH.id),
                selectedTargetSkin = prefs[Keys.SELECTED_TARGET_SKIN] ?: TargetSkin.MONOLITH.id,
                slowMoCount = prefs[Keys.SLOW_MO_COUNT] ?: 1,
                shieldCount = prefs[Keys.SHIELD_COUNT] ?: 1,
                musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
                sfxEnabled = prefs[Keys.SFX_ENABLED] ?: true,
                hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
                language = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: "fa"),
                tutorialCompleted = prefs[Keys.TUTORIAL_COMPLETED] ?: false,
                streakDay = prefs[Keys.STREAK_DAY] ?: 1,
                lastLoginEpochDay = prefs[Keys.LAST_LOGIN_DAY] ?: 0L,
                dailyBonusClaimedToday = prefs[Keys.DAILY_BONUS_CLAIMED] ?: false,
                missionEpochDay = prefs[Keys.MISSION_DAY] ?: 0L,
                missionKnivesThrownToday = prefs[Keys.MISSION_KNIVES] ?: 0,
                missionCloseCallsToday = prefs[Keys.MISSION_CLOSE_CALLS] ?: 0,
                missionBestRoundScoreToday = prefs[Keys.MISSION_BEST_SCORE] ?: 0,
                missionRoundsPlayedToday = prefs[Keys.MISSION_ROUNDS] ?: 0,
                claimedMissionsToday = prefs[Keys.CLAIMED_MISSIONS] ?: emptySet(),
                claimedAchievements = prefs[Keys.CLAIMED_ACHIEVEMENTS] ?: emptySet(),
                dailyCompletedEpochDay = prefs[Keys.DAILY_COMPLETED_DAY] ?: -1L,
            )
            val next = transform(current)
            prefs[Keys.COINS] = next.coins
            prefs[Keys.HIGH_SCORE_LEVELS] = next.highScoreLevels
            prefs[Keys.HIGH_SCORE_ENDLESS] = next.highScoreEndless
            prefs[Keys.HIGH_SCORE_DAILY] = next.highScoreDaily
            prefs[Keys.HIGH_SCORE_TIME_ATTACK] = next.highScoreTimeAttack
            prefs[Keys.MAX_LEVEL] = next.maxLevelReached
            prefs[Keys.TOTAL_KNIVES_THROWN] = next.totalKnivesThrown
            prefs[Keys.TOTAL_HITS] = next.totalHits
            prefs[Keys.TOTAL_CLOSE_CALLS] = next.totalCloseCalls
            prefs[Keys.TOTAL_PROPS_SLICED] = next.totalPropsSliced
            prefs[Keys.TOTAL_BOSSES_DEFEATED] = next.totalBossesDefeated
            prefs[Keys.TOTAL_ROUNDS_PLAYED] = next.totalRoundsPlayed
            prefs[Keys.MAX_COMBO] = next.maxCombo
            prefs[Keys.TOTAL_PLAY_TIME_SEC] = next.totalPlayTimeSec
            prefs[Keys.OWNED_KNIVES] = next.ownedKnifeIds
            prefs[Keys.SELECTED_KNIFE] = next.selectedKnifeId
            prefs[Keys.OWNED_TARGET_SKINS] = next.ownedTargetSkins
            prefs[Keys.SELECTED_TARGET_SKIN] = next.selectedTargetSkin
            prefs[Keys.SLOW_MO_COUNT] = next.slowMoCount
            prefs[Keys.SHIELD_COUNT] = next.shieldCount
            prefs[Keys.MUSIC_ENABLED] = next.musicEnabled
            prefs[Keys.SFX_ENABLED] = next.sfxEnabled
            prefs[Keys.HAPTIC_ENABLED] = next.hapticEnabled
            prefs[Keys.LANGUAGE] = next.language.code
            prefs[Keys.TUTORIAL_COMPLETED] = next.tutorialCompleted
            prefs[Keys.STREAK_DAY] = next.streakDay
            prefs[Keys.LAST_LOGIN_DAY] = next.lastLoginEpochDay
            prefs[Keys.DAILY_BONUS_CLAIMED] = next.dailyBonusClaimedToday
            prefs[Keys.MISSION_DAY] = next.missionEpochDay
            prefs[Keys.MISSION_KNIVES] = next.missionKnivesThrownToday
            prefs[Keys.MISSION_CLOSE_CALLS] = next.missionCloseCallsToday
            prefs[Keys.MISSION_BEST_SCORE] = next.missionBestRoundScoreToday
            prefs[Keys.MISSION_ROUNDS] = next.missionRoundsPlayedToday
            prefs[Keys.CLAIMED_MISSIONS] = next.claimedMissionsToday
            prefs[Keys.CLAIMED_ACHIEVEMENTS] = next.claimedAchievements
            prefs[Keys.DAILY_COMPLETED_DAY] = next.dailyCompletedEpochDay
        }
    }
}
