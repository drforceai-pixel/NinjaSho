package com.example.game

import com.example.data.TargetPropType
import kotlin.math.abs
import kotlin.math.min

object GameRules {
    const val COLLISION_THRESHOLD_DEG = 11.5f
    const val CLOSE_CALL_THRESHOLD_DEG = 20.5f
    const val PROP_BASE_HIT_DEG = 16.0f
    const val PROP_SCALE_MIN = 0.82f
    const val PROP_SCALE_MAX = 1.32f
    const val COMBO_TIMEOUT_SEC = 2.0f

    const val TIME_ATTACK_DURATION_SEC = 60.0f
    const val TIME_ATTACK_COLLISION_PENALTY_SEC = 5.0f
    const val TIME_ATTACK_STAGE_CLEAR_BONUS_SEC = 6.0f
    const val TIME_ATTACK_BOSS_CLEAR_BONUS_SEC = 10.0f
    const val TIME_ATTACK_PROP_SLICE_BONUS_SEC = 1.5f

    const val SLOW_MO_DURATION_SEC = 5.0f
    const val SLOW_MO_SPEED_MULTIPLIER = 0.42f
    const val SLOW_MO_PRICE = 20
    const val SHIELD_PRICE = 30

    const val SCORE_PER_COMBO = 10
    const val CLOSE_CALL_BONUS_PER_COMBO = 25
    const val PROP_BASE_ACTION_SCORE = 15
    const val PROP_CRACK_COINS = 2

    fun normalizeAngleDeg(angle: Float): Float {
        var a = angle % 360f
        if (a < 0f) a += 360f
        return a
    }

    fun angularDistanceDeg(a: Float, b: Float): Float {
        val diff = abs(normalizeAngleDeg(a) - normalizeAngleDeg(b))
        return min(diff, 360f - diff)
    }

    fun isBladeCollision(hitAngleDeg: Float, existingAngles: List<Float>): Boolean {
        for (i in existingAngles.indices) {
            if (angularDistanceDeg(hitAngleDeg, existingAngles[i]) < COLLISION_THRESHOLD_DEG) {
                return true
            }
        }
        return false
    }

    fun isCloseCall(hitAngleDeg: Float, existingAngles: List<Float>): Boolean {
        var minDist = Float.MAX_VALUE
        for (i in existingAngles.indices) {
            val d = angularDistanceDeg(hitAngleDeg, existingAngles[i])
            if (d < minDist) minDist = d
        }
        return minDist >= COLLISION_THRESHOLD_DEG && minDist <= CLOSE_CALL_THRESHOLD_DEG
    }

    fun propHitThresholdDeg(propScale: Float): Float {
        return PROP_BASE_HIT_DEG * propScale.coerceIn(PROP_SCALE_MIN, PROP_SCALE_MAX)
    }

    fun isPropHit(hitAngleDeg: Float, propAngleDeg: Float, propScale: Float): Boolean {
        return angularDistanceDeg(hitAngleDeg, propAngleDeg) <= propHitThresholdDeg(propScale)
    }

    data class ThrowReward(val score: Int, val coins: Int)

    fun calculateThrowReward(
        combo: Int,
        isCloseCall: Boolean,
        slicedProps: List<TargetPropType>,
        crackedPropCount: Int,
    ): ThrowReward {
        var score = combo * SCORE_PER_COMBO
        var coins = 1
        if (combo >= 3) coins += 1
        if (isCloseCall) {
            score += combo * CLOSE_CALL_BONUS_PER_COMBO
            coins += 1
        }
        for (i in slicedProps.indices) {
            score += PROP_BASE_ACTION_SCORE + slicedProps[i].score
            coins += slicedProps[i].coins
        }
        if (crackedPropCount > 0) {
            score += crackedPropCount * PROP_BASE_ACTION_SCORE
            coins += crackedPropCount * PROP_CRACK_COINS
        }
        return ThrowReward(score = score, coins = coins)
    }

    fun calculateStageClearScore(level: Int, isBoss: Boolean): Int {
        return level * 25 + if (isBoss) 100 else 0
    }

    fun calculateStageClearCoins(level: Int, isBoss: Boolean): Int {
        return min(level / 3, 20) + 5 + if (isBoss) 15 else 0
    }

    fun dailyLoginReward(day: Int): Int {
        val safeDay = day.coerceAtLeast(1)
        return min(20 + (safeDay - 1) * 10, 100)
    }
}
