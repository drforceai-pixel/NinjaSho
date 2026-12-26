package com.example.game

import com.example.data.BossShape
import com.example.data.GameMode
import com.example.data.RotationPattern
import com.example.data.TargetPropType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

data class LevelSpec(
    val level: Int,
    val knivesRequired: Int,
    val obstacleCount: Int,
    val propCount: Int,
    val baseSpeedDegPerSec: Float,
    val pattern: RotationPattern,
    val bossShape: BossShape,
    val obstacleAnglesDeg: List<Float>,
    val props: List<SpawnedPropSpec>,
    val direction: Float,
) {
    val isBoss: Boolean get() = pattern == RotationPattern.BOSS && bossShape != BossShape.NONE
}

data class SpawnedPropSpec(
    val id: Int,
    val type: TargetPropType,
    val baseAngleDeg: Float,
    val motionPhase: Float,
)

object LevelGenerator {
    private data class HandcraftedLevel(
        val knives: Int,
        val obstacles: Int,
        val props: Int,
        val speed: Float,
        val pattern: RotationPattern,
        val bossShape: BossShape = BossShape.NONE,
    )

    private val handcraftedLevels = listOf(
        HandcraftedLevel(5, 0, 2, 84f, RotationPattern.STEADY),
        HandcraftedLevel(6, 1, 2, 94f, RotationPattern.WAVE),
        HandcraftedLevel(7, 1, 3, 104f, RotationPattern.PULSE_PAUSE),
        HandcraftedLevel(8, 2, 3, 116f, RotationPattern.PENDULUM_REVERSE),
        HandcraftedLevel(9, 2, 4, 132f, RotationPattern.BOSS, BossShape.HEX_CORE),
        HandcraftedLevel(8, 2, 3, 124f, RotationPattern.WAVE),
        HandcraftedLevel(9, 2, 3, 132f, RotationPattern.PULSE_PAUSE),
        HandcraftedLevel(9, 3, 3, 142f, RotationPattern.RATCHET_BURST),
        HandcraftedLevel(10, 3, 4, 150f, RotationPattern.PENDULUM_REVERSE),
        HandcraftedLevel(10, 3, 4, 162f, RotationPattern.BOSS, BossShape.SAW_GEAR),
        HandcraftedLevel(10, 3, 3, 156f, RotationPattern.WAVE),
        HandcraftedLevel(10, 3, 4, 164f, RotationPattern.RATCHET_BURST),
        HandcraftedLevel(11, 4, 4, 172f, RotationPattern.PULSE_PAUSE),
        HandcraftedLevel(11, 4, 4, 180f, RotationPattern.PENDULUM_REVERSE),
        HandcraftedLevel(11, 3, 5, 190f, RotationPattern.BOSS, BossShape.PRISM_CROSS),
        HandcraftedLevel(11, 4, 4, 184f, RotationPattern.RATCHET_BURST),
        HandcraftedLevel(12, 4, 4, 192f, RotationPattern.PULSE_PAUSE),
        HandcraftedLevel(12, 4, 4, 198f, RotationPattern.PENDULUM_REVERSE),
        HandcraftedLevel(12, 5, 5, 205f, RotationPattern.RATCHET_BURST),
        HandcraftedLevel(12, 4, 5, 216f, RotationPattern.BOSS, BossShape.VOID_TURBINE),
    )

    private val bossRotation = listOf(
        BossShape.HEX_CORE,
        BossShape.SAW_GEAR,
        BossShape.PRISM_CROSS,
        BossShape.VOID_TURBINE,
    )

    private val patternRotation = listOf(
        RotationPattern.WAVE,
        RotationPattern.PULSE_PAUSE,
        RotationPattern.PENDULUM_REVERSE,
        RotationPattern.RATCHET_BURST,
    )

    private val earlyProps = listOf(
        TargetPropType.APPLE,
        TargetPropType.ORANGE,
        TargetPropType.BANANA,
        TargetPropType.STRAWBERRY,
        TargetPropType.LEMON,
        TargetPropType.PEACH,
        TargetPropType.PEAR,
    )

    private val midProps = earlyProps + listOf(
        TargetPropType.WATERMELON,
        TargetPropType.GRAPE,
    )

    private val allProps = TargetPropType.entries

    fun generate(
        level: Int,
        mode: GameMode,
        dailyEpochDay: Long = 0L,
        roundSeed: Long = 0L,
    ): LevelSpec {
        val safeLevel = level.coerceAtLeast(1)
        val seed = when (mode) {
            GameMode.DAILY -> dailyEpochDay * 1009L + safeLevel * 7919L + 42L
            GameMode.TIME_ATTACK -> roundSeed + safeLevel * 3571L + 777L
            GameMode.ENDLESS -> roundSeed + safeLevel * 2971L + 1337L
            GameMode.LEVELS -> safeLevel * 9973L + 2026L
        }
        val rng = Random(seed)

        val baseSpec = if (safeLevel <= handcraftedLevels.size) {
            handcraftedLevels[safeLevel - 1]
        } else {
            val isBoss = safeLevel % 5 == 0
            val tier = (safeLevel - 20)
            val bossIndex = ((safeLevel / 5) - 1) % bossRotation.size
            val knives = min(14, 11 + (tier / 6) + if (isBoss) 1 else 0)
            val obstacles = min(5, 3 + (tier % 3))
            val props = min(6, 4 + if (isBoss || rng.nextFloat() > 0.5f) 1 else 0)
            val speed = min(285f, 212f + tier * 3.8f + if (isBoss) 12f else 0f)
            val pattern = if (isBoss) {
                RotationPattern.BOSS
            } else {
                patternRotation[(safeLevel + rng.nextInt(patternRotation.size)) % patternRotation.size]
            }
            val shape = if (isBoss) bossRotation[bossIndex] else BossShape.NONE
            HandcraftedLevel(knives, obstacles, props, speed, pattern, shape)
        }

        val speedFactor = when (mode) {
            GameMode.ENDLESS -> 1.08f
            GameMode.TIME_ATTACK -> 1.12f
            GameMode.DAILY -> 1.04f
            GameMode.LEVELS -> 1.0f
        }
        val knivesAdjusted = when (mode) {
            GameMode.TIME_ATTACK -> (baseSpec.knives - 1).coerceAtLeast(4)
            else -> baseSpec.knives
        }

        val obstacleAngles = mutableListOf<Float>()
        val minObstacleGap = 38f
        if (baseSpec.obstacles > 0) {
            val baseStep = 360f / baseSpec.obstacles
            val offset = rng.nextFloat() * 360f
            for (i in 0 until baseSpec.obstacles) {
                val jitter = (rng.nextFloat() - 0.5f) * (baseStep * 0.28f)
                var candidate = GameRules.normalizeAngleDeg(offset + i * baseStep + jitter)
                var tries = 0
                while (obstacleAngles.any { GameRules.angularDistanceDeg(candidate, it) < minObstacleGap } && tries < 24) {
                    candidate = GameRules.normalizeAngleDeg(candidate + 17f)
                    tries++
                }
                obstacleAngles.add(candidate)
            }
        }

        val pool = when {
            safeLevel <= 3 -> earlyProps
            safeLevel <= 8 -> midProps
            else -> allProps
        }
        val propSpecs = mutableListOf<SpawnedPropSpec>()
        val minPropToObsGap = 24f
        val minPropToPropGap = 36f
        for (i in 0 until baseSpec.props) {
            var angle = GameRules.normalizeAngleDeg(rng.nextFloat() * 360f)
            var tries = 0
            while (tries < 60) {
                val clearOfObs = obstacleAngles.all { GameRules.angularDistanceDeg(angle, it) >= minPropToObsGap }
                val clearOfProps = propSpecs.all { GameRules.angularDistanceDeg(angle, it.baseAngleDeg) >= minPropToPropGap }
                if (clearOfObs && clearOfProps) break
                angle = GameRules.normalizeAngleDeg(angle + 19f)
                tries++
            }
            val type = if (baseSpec.pattern == RotationPattern.BOSS && i == 0 && safeLevel >= 5) {
                if (safeLevel >= 15) TargetPropType.CRYSTAL_CORE else TargetPropType.POMEGRANATE
            } else {
                pool[rng.nextInt(pool.size)]
            }
            propSpecs.add(
                SpawnedPropSpec(
                    id = i + 1,
                    type = type,
                    baseAngleDeg = angle,
                    motionPhase = rng.nextFloat() * (2f * PI.toFloat()),
                )
            )
        }

        val dir = if (safeLevel % 2 == 0) -1f else 1f
        return LevelSpec(
            level = safeLevel,
            knivesRequired = knivesAdjusted,
            obstacleCount = baseSpec.obstacles,
            propCount = baseSpec.props,
            baseSpeedDegPerSec = baseSpec.speed * speedFactor,
            pattern = baseSpec.pattern,
            bossShape = baseSpec.bossShape,
            obstacleAnglesDeg = obstacleAngles,
            props = propSpecs,
            direction = dir,
        )
    }

    /**
     * Computes instantaneous angular velocity (deg/s) for the rotating target based on its pattern.
     */
    fun angularVelocity(spec: LevelSpec, stageTimeSec: Float): Float {
        val base = spec.baseSpeedDegPerSec * spec.direction
        return when (spec.pattern) {
            RotationPattern.STEADY -> base
            RotationPattern.WAVE -> {
                base * (0.68f + 0.58f * sin(stageTimeSec * 2.1f))
            }
            RotationPattern.PULSE_PAUSE -> {
                val cycle = stageTimeSec % 2.6f
                when {
                    cycle < 0.42f -> base * 0.14f
                    cycle < 1.15f -> base * 1.45f
                    else -> base * 0.92f
                }
            }
            RotationPattern.PENDULUM_REVERSE -> {
                base * sin(stageTimeSec * 1.35f) * 1.35f
            }
            RotationPattern.RATCHET_BURST -> {
                val step = stageTimeSec % 1.45f
                if (step < 0.30f) {
                    base * 2.05f
                } else if (step < 0.52f) {
                    -base * 0.25f
                } else {
                    base * 0.55f
                }
            }
            RotationPattern.BOSS -> {
                val phase = stageTimeSec % 4.6f
                when {
                    phase < 1.6f -> base * (0.95f + 0.45f * sin(stageTimeSec * 3.1f))
                    phase < 2.2f -> base * 0.22f
                    phase < 3.4f -> -base * 1.25f
                    else -> base * (1.28f + 0.30f * cos(stageTimeSec * 4.2f))
                }
            }
        }
    }
}
