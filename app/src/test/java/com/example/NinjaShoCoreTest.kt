package com.example

import com.example.data.BossShape
import com.example.data.GameMode
import com.example.data.KnifeRarity
import com.example.data.PlayerData
import com.example.data.RotationPattern
import com.example.data.TargetPropType
import com.example.game.GameRules
import com.example.game.LevelGenerator
import com.example.game.MissionsEngine
import com.example.game.OrigamiKnifeCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NinjaShoCoreTest {

    @Test
    fun collisionAndCloseCallThresholdsMatchSpec() {
        val stuck = listOf(180f)
        // < 11.5 deg => collision
        assertTrue(GameRules.isBladeCollision(191.4f, stuck))
        assertTrue(GameRules.isBladeCollision(168.6f, stuck))
        // >= 11.5 deg => safe
        assertFalse(GameRules.isBladeCollision(191.5f, stuck))
        // Close call: 11.5 .. 20.5 deg
        assertTrue(GameRules.isCloseCall(191.5f, stuck))
        assertTrue(GameRules.isCloseCall(200.5f, stuck))
        assertFalse(GameRules.isCloseCall(200.6f, stuck))
        // Wrap-around check at 0/360 boundary
        assertTrue(GameRules.isBladeCollision(355f, listOf(5f)))
        assertTrue(GameRules.isCloseCall(345f, listOf(3f)))
    }

    @Test
    fun propHitThresholdRespectsScaleClamp() {
        assertEquals(16f * 0.82f, GameRules.propHitThresholdDeg(0.4f), 0.001f)
        assertEquals(16f * 1.32f, GameRules.propHitThresholdDeg(2.0f), 0.001f)
        assertEquals(16f * 1.08f, GameRules.propHitThresholdDeg(1.08f), 0.001f)
    }

    @Test
    fun throwAndStageClearScoringMatchExactFormulas() {
        // Basic throw combo 2, no close call, no prop
        val r1 = GameRules.calculateThrowReward(combo = 2, isCloseCall = false, slicedProps = emptyList(), crackedPropCount = 0)
        assertEquals(20, r1.score)
        assertEquals(1, r1.coins)

        // Combo 3, close call, slice apple (score 25, coins 4), crack 1 wood crate
        val r2 = GameRules.calculateThrowReward(
            combo = 3,
            isCloseCall = true,
            slicedProps = listOf(TargetPropType.APPLE),
            crackedPropCount = 1,
        )
        // score = 3*10 + 3*25 + (15+25) + 15 = 30 + 75 + 40 + 15 = 160
        assertEquals(160, r2.score)
        // coins = 1 + 1(combo>=3) + 1(closeCall) + 4(apple) + 2(crack) = 9
        assertEquals(9, r2.coins)

        // Stage clear bonuses
        assertEquals(125, GameRules.calculateStageClearScore(level = 5, isBoss = false))
        assertEquals(225, GameRules.calculateStageClearScore(level = 5, isBoss = true))
        assertEquals(6, GameRules.calculateStageClearCoins(level = 5, isBoss = false))
        assertEquals(21, GameRules.calculateStageClearCoins(level = 5, isBoss = true))
        assertEquals(25, GameRules.calculateStageClearCoins(level = 90, isBoss = false))
    }

    @Test
    fun dailyLoginStreakBonusMatchesFormula() {
        assertEquals(20, GameRules.dailyLoginReward(1))
        assertEquals(30, GameRules.dailyLoginReward(2))
        assertEquals(100, GameRules.dailyLoginReward(9))
        assertEquals(100, GameRules.dailyLoginReward(20))
    }

    @Test
    fun handcraftedLevelsAndBossesMatchSpec() {
        val l1 = LevelGenerator.generate(1, GameMode.LEVELS)
        assertEquals(5, l1.knivesRequired)
        assertEquals(0, l1.obstacleCount)
        assertEquals(2, l1.propCount)
        assertEquals(84f, l1.baseSpeedDegPerSec, 0.01f)
        assertEquals(RotationPattern.STEADY, l1.pattern)

        val l5 = LevelGenerator.generate(5, GameMode.LEVELS)
        assertEquals(9, l5.knivesRequired)
        assertEquals(BossShape.HEX_CORE, l5.bossShape)
        assertTrue(l5.isBoss)

        val l10 = LevelGenerator.generate(10, GameMode.LEVELS)
        assertEquals(BossShape.SAW_GEAR, l10.bossShape)

        val l15 = LevelGenerator.generate(15, GameMode.LEVELS)
        assertEquals(BossShape.PRISM_CROSS, l15.bossShape)

        val l20 = LevelGenerator.generate(20, GameMode.LEVELS)
        assertEquals(BossShape.VOID_TURBINE, l20.bossShape)

        // Procedural level 25 must be a boss stage
        val l25 = LevelGenerator.generate(25, GameMode.LEVELS)
        assertTrue(l25.isBoss)

        // Daily mode must be deterministic for same epochDay
        val d1 = LevelGenerator.generate(3, GameMode.DAILY, dailyEpochDay = 20000L)
        val d2 = LevelGenerator.generate(3, GameMode.DAILY, dailyEpochDay = 20000L)
        assertEquals(d1.obstacleAnglesDeg, d2.obstacleAnglesDeg)
        assertEquals(d1.props.map { it.type }, d2.props.map { it.type })
    }

    @Test
    fun origamiKnifeRarityPricingAndDeterminism() {
        assertEquals(KnifeRarity.COMMON, OrigamiKnifeCatalog.rarityForIndex(0))
        assertEquals(KnifeRarity.COMMON, OrigamiKnifeCatalog.rarityForIndex(2))
        assertEquals(KnifeRarity.UNCOMMON, OrigamiKnifeCatalog.rarityForIndex(3))
        assertEquals(KnifeRarity.RARE, OrigamiKnifeCatalog.rarityForIndex(6))
        assertEquals(KnifeRarity.EPIC, OrigamiKnifeCatalog.rarityForIndex(10))
        assertEquals(KnifeRarity.MYTHIC, OrigamiKnifeCatalog.rarityForIndex(15))
        assertEquals(KnifeRarity.LEGENDARY, OrigamiKnifeCatalog.rarityForIndex(21))

        assertEquals(0, OrigamiKnifeCatalog.priceForIndex(0))
        assertTrue(OrigamiKnifeCatalog.priceForIndex(1) % 10 == 0)
        assertTrue(OrigamiKnifeCatalog.priceForIndex(21) > OrigamiKnifeCatalog.priceForIndex(10))

        // Deterministic generation
        val k7a = OrigamiKnifeCatalog.getKnife(7)
        val k7b = OrigamiKnifeCatalog.getKnife(7)
        assertEquals(k7a, k7b)
        assertNotEquals(k7a.nameFa, OrigamiKnifeCatalog.getKnife(8).nameFa + k7a.id)
    }

    @Test
    fun dailyMissionsAreDeterministicByEpochDay() {
        val m1 = MissionsEngine.dailyMissionsFor(20500L, PlayerData())
        val m2 = MissionsEngine.dailyMissionsFor(20500L, PlayerData())
        assertEquals(3, m1.size)
        assertEquals(m1.map { it.id to it.target }, m2.map { it.id to it.target })
        assertEquals(25, m1[0].rewardCoins)
        assertEquals(35, m1[1].rewardCoins)
    }
}
