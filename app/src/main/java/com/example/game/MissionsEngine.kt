package com.example.game

import com.example.data.AchievementId
import com.example.data.DailyMission
import com.example.data.DailyMissionType
import com.example.data.PlayerData
import kotlin.random.Random

object MissionsEngine {
    private val throwTargets = intArrayOf(20, 30, 40)
    private val closeCallTargets = intArrayOf(2, 3, 5)
    private val scoreTargets = intArrayOf(250, 350, 450)

    fun currentEpochDay(): Long = System.currentTimeMillis() / 86_400_000L

    fun dailyMissionsFor(epochDay: Long, data: PlayerData): List<DailyMission> {
        val seed = epochDay * 31L + 7L
        val rng = Random(seed)

        val throwGoal = throwTargets[rng.nextInt(throwTargets.size)]
        val closeCallGoal = closeCallTargets[rng.nextInt(closeCallTargets.size)]
        val useScoreMission = rng.nextBoolean()
        val scoreGoal = scoreTargets[rng.nextInt(scoreTargets.size)]

        val m1Id = "m_${epochDay}_throw"
        val m2Id = "m_${epochDay}_close"
        val m3Id = if (useScoreMission) "m_${epochDay}_score" else "m_${epochDay}_rounds"

        val knivesProg = if (data.missionEpochDay == epochDay) data.missionKnivesThrownToday else 0
        val closeProg = if (data.missionEpochDay == epochDay) data.missionCloseCallsToday else 0
        val scoreProg = if (data.missionEpochDay == epochDay) data.missionBestRoundScoreToday else 0
        val roundsProg = if (data.missionEpochDay == epochDay) data.missionRoundsPlayedToday else 0
        val claimed = if (data.missionEpochDay == epochDay) data.claimedMissionsToday else emptySet()

        return listOf(
            DailyMission(
                id = m1Id,
                type = DailyMissionType.THROW_KNIVES,
                target = throwGoal,
                progress = knivesProg.coerceAtMost(throwGoal),
                rewardCoins = 25,
                claimed = m1Id in claimed,
            ),
            DailyMission(
                id = m2Id,
                type = DailyMissionType.CLOSE_CALLS,
                target = closeCallGoal,
                progress = closeProg.coerceAtMost(closeCallGoal),
                rewardCoins = 35,
                claimed = m2Id in claimed,
            ),
            if (useScoreMission) {
                DailyMission(
                    id = m3Id,
                    type = DailyMissionType.ROUND_SCORE,
                    target = scoreGoal,
                    progress = scoreProg.coerceAtMost(scoreGoal),
                    rewardCoins = 45,
                    claimed = m3Id in claimed,
                )
            } else {
                DailyMission(
                    id = m3Id,
                    type = DailyMissionType.PLAY_ROUNDS,
                    target = 3,
                    progress = roundsProg.coerceAtMost(3),
                    rewardCoins = 30,
                    claimed = m3Id in claimed,
                )
            },
        )
    }

    fun achievementProgress(id: AchievementId, data: PlayerData): Int = when (id) {
        AchievementId.FIRST_STRIKE -> data.totalHits
        AchievementId.RAZOR_FOCUS -> data.totalCloseCalls
        AchievementId.BOSS_SLAYER -> data.totalBossesDefeated
        AchievementId.ARCHITECT -> data.maxLevelReached
        AchievementId.COMBO_MASTER -> data.maxCombo
        AchievementId.TIME_BENDER -> data.highScoreTimeAttack
        AchievementId.COLLECTOR -> data.ownedTargetSkins.size
        AchievementId.RELENTLESS -> data.streakDay
    }
}
