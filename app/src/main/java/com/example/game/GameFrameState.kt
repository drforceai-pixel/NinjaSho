package com.example.game

import com.example.data.BossShape
import com.example.data.GameMode
import com.example.data.TargetPropType

class ActiveBlade(
    var angleDeg: Float = 0f,
    var isObstacle: Boolean = false,
    var knifeId: String = "origami_0",
    var active: Boolean = false,
)

class ActiveProp(
    var id: Int = 0,
    var type: TargetPropType = TargetPropType.APPLE,
    var baseAngleDeg: Float = 0f,
    var currentAngleDeg: Float = 0f,
    var hp: Int = 1,
    var maxHp: Int = 1,
    var motionPhase: Float = 0f,
    var bobOffset: Float = 0f,
    var hitFlash: Float = 0f,
    var active: Boolean = false,
)

class Particle(
    var x: Float = 0f,
    var y: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var size: Float = 4f,
    var life: Float = 0f,
    var maxLife: Float = 0.5f,
    var colorHex: Long = 0xFFFFFFFFL,
    var rotation: Float = 0f,
    var vr: Float = 0f,
    var active: Boolean = false,
)

class Shockwave(
    var x: Float = 0f,
    var y: Float = 0f,
    var radius: Float = 10f,
    var maxRadius: Float = 120f,
    var life: Float = 0f,
    var maxLife: Float = 0.35f,
    var colorHex: Long = 0xFF38BDF8L,
    var active: Boolean = false,
)

class FloatingCallout(
    var x: Float = 0f,
    var y: Float = 0f,
    var vy: Float = -110f,
    var text: String = "",
    var colorHex: Long = 0xFFFFFFFFL,
    var life: Float = 0f,
    var maxLife: Float = 0.85f,
    var scale: Float = 1f,
    var active: Boolean = false,
)

class FruitHalf(
    var x: Float = 0f,
    var y: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var rotation: Float = 0f,
    var vr: Float = 0f,
    var colorHex: Long = 0xFFFF2D55L,
    var innerHex: Long = 0xFFFF8FA3L,
    var radius: Float = 18f,
    var isLeft: Boolean = true,
    var life: Float = 0f,
    var maxLife: Float = 0.8f,
    var active: Boolean = false,
)

class ShatterShard(
    var x: Float = 0f,
    var y: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var rotation: Float = 0f,
    var vr: Float = 0f,
    var size: Float = 36f,
    var colorHex: Long = 0xFFA855F7L,
    var life: Float = 0f,
    var maxLife: Float = 0.9f,
    var active: Boolean = false,
)

data class GameSummary(
    val mode: GameMode,
    val score: Int,
    val bestScore: Int,
    val isNewRecord: Boolean,
    val levelReached: Int,
    val coinsEarned: Int,
    val maxCombo: Int,
    val closeCalls: Int,
    val propsSliced: Int,
    val bossesDefeated: Int,
    val hitsLanded: Int,
    val throwsMade: Int,
)

/**
 * Mutable pooled simulation state rendered directly on Canvas at 60fps without per-frame object allocations.
 * Compose observes [frameTick] inside the Canvas draw block so only drawing updates each frame.
 */
class GameSimulationBuffer {
    val maxBlades = 40
    val blades = Array(maxBlades) { ActiveBlade() }
    val maxProps = 12
    val props = Array(maxProps) { ActiveProp() }
    val maxParticles = 140
    val particles = Array(maxParticles) { Particle() }
    val maxShockwaves = 12
    val shockwaves = Array(maxShockwaves) { Shockwave() }
    val maxCallouts = 16
    val callouts = Array(maxCallouts) { FloatingCallout() }
    val maxFruitHalves = 20
    val fruitHalves = Array(maxFruitHalves) { FruitHalf() }
    val maxShards = 24
    val shards = Array(maxShards) { ShatterShard() }

    var targetAngleDeg: Float = 0f
    var targetRecoil: Float = 0f
    var targetFlash: Float = 0f
    var targetVisible: Boolean = true
    var bossShape: BossShape = BossShape.NONE

    var knifeInFlight: Boolean = false
    var knifeFlightProgress: Float = 0f // 0 = spawn, 1 = impact

    var shakeTimer: Float = 0f
    var shakeMagnitude: Float = 0f
    var stageTimeSec: Float = 0f
    var hitStopTimer: Float = 0f
    var transitionTimer: Float = 0f
    var isStageClearing: Boolean = false
    var isDefeatAnimating: Boolean = false

    fun clearEffects() {
        for (i in particles.indices) particles[i].active = false
        for (i in shockwaves.indices) shockwaves[i].active = false
        for (i in callouts.indices) callouts[i].active = false
        for (i in fruitHalves.indices) fruitHalves[i].active = false
        for (i in shards.indices) shards[i].active = false
    }

    fun clearBladesAndProps() {
        for (i in blades.indices) blades[i].active = false
        for (i in props.indices) props[i].active = false
    }
}

data class GameHudSnapshot(
    val mode: GameMode = GameMode.LEVELS,
    val level: Int = 1,
    val isBoss: Boolean = false,
    val bossShape: BossShape = BossShape.NONE,
    val score: Int = 0,
    val bestScore: Int = 0,
    val roundCoins: Int = 0,
    val knivesRemaining: Int = 5,
    val knivesTotal: Int = 5,
    val combo: Int = 0,
    val comboTimerRatio: Float = 0f,
    val timeLeftSec: Float = 60f,
    val slowMoRemainingSec: Float = 0f,
    val shieldActive: Boolean = false,
    val isPaused: Boolean = false,
    val tutorialStep: Int = -1, // -1 hidden, 0..2 active steps
    val frameTick: Long = 0L,
)
