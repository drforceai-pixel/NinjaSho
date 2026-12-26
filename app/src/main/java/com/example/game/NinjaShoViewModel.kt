package com.example.game

import android.app.Application
import androidx.compose.runtime.mutableLongStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.AchievementId
import com.example.data.AppLanguage
import com.example.data.AppScreen
import com.example.data.GameMode
import com.example.data.NinjaShoPreferencesRepository
import com.example.data.PlayerData
import com.example.data.PowerUpType
import com.example.data.PropMotion
import com.example.data.TargetPropType
import com.example.data.TargetSkin
import com.example.i18n.AppStrings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class NinjaShoViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val prefsRepo = NinjaShoPreferencesRepository(application.applicationContext)
    val soundEngine = SoundEngine()
    val hapticEngine = HapticEngine(application.applicationContext)

    val sim = GameSimulationBuffer()

    // Dedicated lightweight tick read ONLY inside Canvas DrawScope so 60-120fps frames
    // never recompose the surrounding HUD buttons, text, or Compose layout tree.
    val canvasFrameTick = mutableLongStateOf(0L)

    private val _playerData = MutableStateFlow(PlayerData())
    val playerData: StateFlow<PlayerData> = _playerData.asStateFlow()

    private val _currentScreen = MutableStateFlow(AppScreen.SPLASH)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _hud = MutableStateFlow(GameHudSnapshot())
    val hud: StateFlow<GameHudSnapshot> = _hud.asStateFlow()

    private val _lastSummary = MutableStateFlow<GameSummary?>(null)
    val lastSummary: StateFlow<GameSummary?> = _lastSummary.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val screenBackStack = ArrayDeque<AppScreen>()
    private var currentLevelSpec: LevelSpec = LevelGenerator.generate(1, GameMode.LEVELS)
    private var roundSeed: Long = 0L
    private var roundCoinsEarned = 0
    private var roundScore = 0
    private var roundMaxCombo = 0
    private var roundCloseCalls = 0
    private var roundPropsSliced = 0
    private var roundBossesDefeated = 0
    private var roundHits = 0
    private var roundThrows = 0
    private var combo = 0
    private var comboTimerSec = 0f
    private var timeLeftSec = GameRules.TIME_ATTACK_DURATION_SEC
    private var slowMoRemainingSec = 0f
    private var shieldActive = false
    private var roundStartMillis = 0L
    private var rng = Random(System.nanoTime())
    private var existingAnglesScratch = ArrayList<Float>(40)
    private var slicedPropsScratch = ArrayList<TargetPropType>(6)
    private var isPaused = false
    private var tutorialStep = -1
    private var frameTickCounter = 0L

    // Logical canvas reference dimensions updated by GameCanvas for particle spawn positions
    var canvasWidth: Float = 1080f
    var canvasHeight: Float = 1920f
    val targetCenterX: Float get() = canvasWidth * 0.5f
    val targetCenterY: Float get() = canvasHeight * 0.37f
    val targetRadius: Float get() = (canvasWidth.coerceAtMost(canvasHeight) * 0.21f).coerceIn(130f, 240f)

    init {
        viewModelScope.launch {
            val loaded = prefsRepo.playerDataFlow.first()
            val today = MissionsEngine.currentEpochDay()
            val normalized = syncDailyLoginState(loaded, today)
            _playerData.value = normalized
            if (normalized != loaded) {
                prefsRepo.update { normalized }
            }
            applyAudioSettings(normalized)

            // Restore paused mid-game state if Android killed the process
            val savedModeId = savedStateHandle.get<String>(KEY_ACTIVE_MODE)
            if (savedModeId != null) {
                val restoredMode = GameMode.entries.firstOrNull { it.id == savedModeId } ?: GameMode.LEVELS
                val restoredLevel = savedStateHandle.get<Int>(KEY_ACTIVE_LEVEL) ?: 1
                val restoredScore = savedStateHandle.get<Int>(KEY_ACTIVE_SCORE) ?: 0
                startGame(restoredMode, restoredLevel, restoredScore)
                isPaused = true
                publishHud()
            }
        }
        viewModelScope.launch {
            prefsRepo.playerDataFlow.collect { data ->
                _playerData.value = data
                applyAudioSettings(data)
            }
        }
    }

    private fun applyAudioSettings(data: PlayerData) {
        soundEngine.sfxEnabled = data.sfxEnabled
        soundEngine.musicEnabled = data.musicEnabled
        hapticEngine.enabled = data.hapticEnabled
        if (data.musicEnabled && _currentScreen.value == AppScreen.GAME && !isPaused) {
            soundEngine.startMusic()
        } else if (!data.musicEnabled) {
            soundEngine.stopMusic()
        }
    }

    private fun syncDailyLoginState(data: PlayerData, today: Long): PlayerData {
        var next = data
        if (next.lastLoginEpochDay == 0L) {
            next = next.copy(lastLoginEpochDay = today, streakDay = 1, dailyBonusClaimedToday = false)
        } else if (today > next.lastLoginEpochDay) {
            val diff = today - next.lastLoginEpochDay
            val newStreak = if (diff == 1L) next.streakDay + 1 else 1
            next = next.copy(
                lastLoginEpochDay = today,
                streakDay = newStreak,
                dailyBonusClaimedToday = false,
            )
        }
        if (next.missionEpochDay != today) {
            next = next.copy(
                missionEpochDay = today,
                missionKnivesThrownToday = 0,
                missionCloseCallsToday = 0,
                missionBestRoundScoreToday = 0,
                missionRoundsPlayedToday = 0,
                claimedMissionsToday = emptySet(),
            )
        }
        return next
    }

    fun finishSplash() {
        if (_currentScreen.value == AppScreen.SPLASH) {
            _currentScreen.value = AppScreen.HOME
        }
    }

    fun navigateTo(screen: AppScreen) {
        soundEngine.playUiClick()
        hapticEngine.lightTap()
        val curr = _currentScreen.value
        if (curr != screen) {
            if (curr != AppScreen.SPLASH && curr != AppScreen.GAME_OVER && screen != AppScreen.HOME) {
                screenBackStack.addLast(curr)
            } else if (screen == AppScreen.HOME) {
                screenBackStack.clear()
            }
            _currentScreen.value = screen
            if (screen != AppScreen.GAME) {
                soundEngine.stopMusic()
                savedStateHandle.remove<String>(KEY_ACTIVE_MODE)
            }
        }
    }

    fun navigateBack(): Boolean {
        return when {
            _currentScreen.value == AppScreen.GAME -> {
                togglePause()
                true
            }
            screenBackStack.isNotEmpty() -> {
                soundEngine.playUiClick()
                _currentScreen.value = screenBackStack.removeLast()
                true
            }
            _currentScreen.value != AppScreen.HOME && _currentScreen.value != AppScreen.SPLASH -> {
                soundEngine.playUiClick()
                _currentScreen.value = AppScreen.HOME
                true
            }
            else -> false
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun bestScoreForMode(mode: GameMode, data: PlayerData = _playerData.value): Int = when (mode) {
        GameMode.LEVELS -> data.highScoreLevels
        GameMode.ENDLESS -> data.highScoreEndless
        GameMode.DAILY -> data.highScoreDaily
        GameMode.TIME_ATTACK -> data.highScoreTimeAttack
    }

    fun startGame(mode: GameMode, initialLevel: Int = 1, initialScore: Int = 0) {
        soundEngine.playUiClick()
        roundSeed = System.currentTimeMillis()
        roundStartMillis = roundSeed
        roundCoinsEarned = 0
        roundScore = initialScore
        roundMaxCombo = 0
        roundCloseCalls = 0
        roundPropsSliced = 0
        roundBossesDefeated = 0
        roundHits = 0
        roundThrows = 0
        combo = 0
        comboTimerSec = 0f
        timeLeftSec = GameRules.TIME_ATTACK_DURATION_SEC
        slowMoRemainingSec = 0f
        shieldActive = false
        isPaused = false
        tutorialStep = if (!_playerData.value.tutorialCompleted && mode == GameMode.LEVELS) 0 else -1

        sim.clearEffects()
        loadStage(initialLevel, mode)
        screenBackStack.clear()
        _currentScreen.value = AppScreen.GAME
        if (_playerData.value.musicEnabled) soundEngine.startMusic()
        saveActiveRunState()
        publishHud()
    }

    private fun saveActiveRunState() {
        savedStateHandle[KEY_ACTIVE_MODE] = currentLevelSpecMode.id
        savedStateHandle[KEY_ACTIVE_LEVEL] = currentLevelSpec.level
        savedStateHandle[KEY_ACTIVE_SCORE] = roundScore
    }

    private var currentLevelSpecMode: GameMode = GameMode.LEVELS
    private var knivesRemaining: Int = 5

    private fun loadStage(level: Int, mode: GameMode) {
        currentLevelSpecMode = mode
        val today = MissionsEngine.currentEpochDay()
        currentLevelSpec = LevelGenerator.generate(level, mode, dailyEpochDay = today, roundSeed = roundSeed)
        knivesRemaining = currentLevelSpec.knivesRequired

        sim.clearBladesAndProps()
        sim.targetAngleDeg = 0f
        sim.targetRecoil = 0f
        sim.targetFlash = 0f
        sim.targetVisible = true
        sim.bossShape = currentLevelSpec.bossShape
        sim.knifeInFlight = false
        sim.knifeFlightProgress = 0f
        sim.stageTimeSec = 0f
        sim.hitStopTimer = 0f
        sim.transitionTimer = 0f
        sim.isStageClearing = false
        sim.isDefeatAnimating = false

        var bIdx = 0
        for (angle in currentLevelSpec.obstacleAnglesDeg) {
            if (bIdx < sim.maxBlades) {
                val blade = sim.blades[bIdx++]
                blade.angleDeg = angle
                blade.isObstacle = true
                blade.knifeId = "obstacle"
                blade.active = true
            }
        }
        var pIdx = 0
        for (prop in currentLevelSpec.props) {
            if (pIdx < sim.maxProps) {
                val ap = sim.props[pIdx++]
                ap.id = prop.id
                ap.type = prop.type
                ap.baseAngleDeg = prop.baseAngleDeg
                ap.currentAngleDeg = prop.baseAngleDeg
                ap.hp = prop.type.durability
                ap.maxHp = prop.type.durability
                ap.motionPhase = prop.motionPhase
                ap.bobOffset = 0f
                ap.hitFlash = 0f
                ap.active = true
            }
        }
        saveActiveRunState()
        publishHud()
    }

    fun togglePause() {
        if (_currentScreen.value != AppScreen.GAME || sim.isDefeatAnimating) return
        soundEngine.playUiClick()
        isPaused = !isPaused
        if (isPaused) soundEngine.stopMusic() else if (_playerData.value.musicEnabled) soundEngine.startMusic()
        publishHud()
    }

    fun dismissTutorial() {
        if (tutorialStep >= 0) {
            tutorialStep = -1
            viewModelScope.launch {
                prefsRepo.update { it.copy(tutorialCompleted = true) }
            }
            publishHud()
        }
    }

    fun onTapThrow() {
        if (_currentScreen.value != AppScreen.GAME || isPaused) return
        if (sim.isStageClearing || sim.isDefeatAnimating) return
        if (sim.knifeInFlight || knivesRemaining <= 0) return

        sim.knifeInFlight = true
        sim.knifeFlightProgress = 0f
        roundThrows++
        soundEngine.playThrow()
        hapticEngine.lightTap()

        if (tutorialStep == 0) tutorialStep = 1
        publishHud()
    }

    fun activateSlowMo() {
        if (_currentScreen.value != AppScreen.GAME || isPaused || sim.isDefeatAnimating) return
        if (slowMoRemainingSec > 0.2f) return
        val data = _playerData.value
        if (data.slowMoCount <= 0) {
            showToast(AppStrings.notEnoughCoins(data.language))
            return
        }
        slowMoRemainingSec = GameRules.SLOW_MO_DURATION_SEC
        soundEngine.playShieldSave()
        hapticEngine.lightTap()
        spawnShockwave(targetCenterX, targetCenterY, targetRadius * 2.1f, 0xFF38BDF8L)
        viewModelScope.launch {
            prefsRepo.update { it.copy(slowMoCount = (it.slowMoCount - 1).coerceAtLeast(0)) }
        }
        publishHud()
    }

    fun activateShield() {
        if (_currentScreen.value != AppScreen.GAME || isPaused || sim.isDefeatAnimating) return
        if (shieldActive) return
        val data = _playerData.value
        if (data.shieldCount <= 0) {
            showToast(AppStrings.notEnoughCoins(data.language))
            return
        }
        shieldActive = true
        soundEngine.playShieldSave()
        hapticEngine.solidHit()
        spawnShockwave(targetCenterX, targetCenterY, targetRadius * 1.7f, 0xFFA855F7L)
        viewModelScope.launch {
            prefsRepo.update { it.copy(shieldCount = (it.shieldCount - 1).coerceAtLeast(0)) }
        }
        publishHud()
    }

    fun stepGameFrame(rawDtSec: Float) {
        if (_currentScreen.value != AppScreen.GAME || isPaused) return
        val dt = rawDtSec.coerceIn(0f, 0.05f)

        if (sim.shakeTimer > 0f) {
            sim.shakeTimer = (sim.shakeTimer - dt).coerceAtLeast(0f)
        }

        // Update visual effects even during hitstop (slowed down slightly for juicy feel)
        val fxDt = if (sim.hitStopTimer > 0f) dt * 0.25f else dt
        updateEffects(fxDt)

        if (sim.hitStopTimer > 0f) {
            sim.hitStopTimer = (sim.hitStopTimer - dt).coerceAtLeast(0f)
            canvasFrameTick.longValue = ++frameTickCounter
            return
        }

        // Handle stage clear / defeat transitions
        if (sim.isStageClearing) {
            sim.transitionTimer -= dt
            if (sim.transitionTimer <= 0f) {
                loadStage(currentLevelSpec.level + 1, currentLevelSpecMode)
            }
            canvasFrameTick.longValue = ++frameTickCounter
            return
        }
        if (sim.isDefeatAnimating) {
            sim.transitionTimer -= dt
            if (sim.transitionTimer <= 0f) {
                finalizeGameOver()
            }
            canvasFrameTick.longValue = ++frameTickCounter
            return
        }

        var hudDirty = false

        // Slow Mo & Combo timers
        if (slowMoRemainingSec > 0f) {
            val prevSec = slowMoRemainingSec.toInt()
            slowMoRemainingSec = (slowMoRemainingSec - dt).coerceAtLeast(0f)
            if (slowMoRemainingSec.toInt() != prevSec || slowMoRemainingSec == 0f) hudDirty = true
        }
        if (combo > 0) {
            comboTimerSec -= dt
            if (comboTimerSec <= 0f) {
                combo = 0
                comboTimerSec = 0f
                hudDirty = true
            } else if (combo >= 2 && (frameTickCounter % 3L == 0L)) {
                hudDirty = true
            }
        }

        // Time Attack countdown
        if (currentLevelSpecMode == GameMode.TIME_ATTACK) {
            val prevSec = timeLeftSec.toInt()
            timeLeftSec = (timeLeftSec - dt).coerceAtLeast(0f)
            if (timeLeftSec.toInt() != prevSec) hudDirty = true
            if (timeLeftSec <= 0f) {
                triggerDefeat(isTimeout = true)
                return
            }
        }

        // Rotate target according to pattern curve & slow mo multiplier
        val timeScale = if (slowMoRemainingSec > 0f) GameRules.SLOW_MO_SPEED_MULTIPLIER else 1f
        sim.stageTimeSec += dt * timeScale
        val omega = LevelGenerator.angularVelocity(currentLevelSpec, sim.stageTimeSec)
        sim.targetAngleDeg = GameRules.normalizeAngleDeg(sim.targetAngleDeg + omega * dt * timeScale)

        // Recover recoil & flash
        sim.targetRecoil *= (1f - (dt * 18f).coerceAtMost(1f))
        sim.targetFlash = (sim.targetFlash - dt * 5f).coerceAtLeast(0f)

        // Update prop motion (STEADY / BOBBING / MICRO_SWAY)
        for (i in sim.props.indices) {
            val p = sim.props[i]
            if (!p.active) continue
            p.hitFlash = (p.hitFlash - dt * 6f).coerceAtLeast(0f)
            when (p.type.motion) {
                PropMotion.STEADY -> {
                    p.currentAngleDeg = p.baseAngleDeg
                    p.bobOffset = 0f
                }
                PropMotion.BOBBING -> {
                    p.currentAngleDeg = p.baseAngleDeg
                    p.bobOffset = sin(sim.stageTimeSec * 4.2f + p.motionPhase) * 9f
                }
                PropMotion.MICRO_SWAY -> {
                    p.currentAngleDeg = GameRules.normalizeAngleDeg(
                        p.baseAngleDeg + sin(sim.stageTimeSec * 3.1f + p.motionPhase) * 5.5f
                    )
                    p.bobOffset = 0f
                }
            }
        }

        // Advance flying knife projectile (ultra-snappy high-velocity feel)
        if (sim.knifeInFlight) {
            sim.knifeFlightProgress += dt * 9.4f
            if (sim.knifeFlightProgress >= 1f) {
                sim.knifeFlightProgress = 0f
                sim.knifeInFlight = false
                resolveKnifeImpact()
                hudDirty = true
            }
        }

        canvasFrameTick.longValue = ++frameTickCounter
        if (hudDirty) publishHud()
    }

    private fun resolveKnifeImpact() {
        val lang = _playerData.value.language
        // Knife arrives from straight below (180° in canvas coordinates where 0° = top, 180° = bottom)
        val impactLocalAngle = GameRules.normalizeAngleDeg(180f - sim.targetAngleDeg)
        val impactX = targetCenterX
        val impactY = targetCenterY + targetRadius

        existingAnglesScratch.clear()
        for (i in sim.blades.indices) {
            val b = sim.blades[i]
            if (b.active) existingAnglesScratch.add(b.angleDeg)
        }

        // 1. Check collision with existing blades/obstacles (< 11.5°)
        if (GameRules.isBladeCollision(impactLocalAngle, existingAnglesScratch)) {
            if (shieldActive) {
                shieldActive = false
                soundEngine.playShieldSave()
                hapticEngine.closeCall()
                sim.shakeTimer = 0.25f
                sim.shakeMagnitude = 16f
                sim.hitStopTimer = 0.06f
                spawnShockwave(impactX, impactY, 210f, 0xFFA855F7L)
                spawnCallout(impactX, impactY - 60f, AppStrings.shieldSavedText(lang), 0xFFC084FCL, 1.25f)
                spawnBurst(impactX, impactY, 18, 0xFFC084FCL, 380f)
                publishHud()
                return
            }

            if (currentLevelSpecMode == GameMode.TIME_ATTACK) {
                timeLeftSec = (timeLeftSec - GameRules.TIME_ATTACK_COLLISION_PENALTY_SEC).coerceAtLeast(0f)
                soundEngine.playCollision()
                hapticEngine.heavyCrash()
                sim.shakeTimer = 0.28f
                sim.shakeMagnitude = 22f
                sim.hitStopTimer = 0.07f
                spawnBurst(impactX, impactY, 22, 0xFFFF3358L, 440f)
                spawnCallout(impactX, impactY - 60f, "-${AppStrings.num(5, lang)}s", 0xFFFF3358L, 1.35f)
                if (timeLeftSec <= 0f) triggerDefeat(isTimeout = true)
                publishHud()
                return
            }

            triggerDefeat(isTimeout = false)
            return
        }

        // 2. Successful stick!
        val isCloseCall = GameRules.isCloseCall(impactLocalAngle, existingAnglesScratch)
        stickBlade(impactLocalAngle, _playerData.value.selectedKnifeId)
        knivesRemaining = (knivesRemaining - 1).coerceAtLeast(0)
        roundHits++

        combo++
        comboTimerSec = GameRules.COMBO_TIMEOUT_SEC
        if (combo > roundMaxCombo) roundMaxCombo = combo
        if (isCloseCall) roundCloseCalls++

        // 3. Check props hit
        slicedPropsScratch.clear()
        var crackedCount = 0
        for (i in sim.props.indices) {
            val p = sim.props[i]
            if (!p.active) continue
            if (GameRules.isPropHit(impactLocalAngle, p.currentAngleDeg, p.type.scale)) {
                p.hp--
                p.hitFlash = 1f
                if (p.hp <= 0) {
                    p.active = false
                    slicedPropsScratch.add(p.type)
                    roundPropsSliced++
                    spawnFruitHalves(impactX, impactY, p.type)
                    spawnBurst(impactX, impactY, 16, p.type.primaryColorHex, 420f)
                    if (currentLevelSpecMode == GameMode.TIME_ATTACK) {
                        timeLeftSec += GameRules.TIME_ATTACK_PROP_SLICE_BONUS_SEC
                    }
                } else {
                    crackedCount++
                    spawnBurst(impactX, impactY, 10, p.type.accentColorHex, 260f)
                }
            }
        }

        val reward = GameRules.calculateThrowReward(
            combo = combo,
            isCloseCall = isCloseCall,
            slicedProps = slicedPropsScratch,
            crackedPropCount = crackedCount,
        )
        roundScore += reward.score
        roundCoinsEarned += reward.coins

        // Visual & audio punch
        sim.targetRecoil = 18f
        sim.targetFlash = 0.7f
        val knifeColor = OrigamiKnifeCatalog.getKnifeById(_playerData.value.selectedKnifeId).glowColorHex
        spawnBurst(impactX, impactY, if (isCloseCall) 18 else 11, knifeColor, if (isCloseCall) 430f else 310f)
        spawnShockwave(impactX, impactY, if (isCloseCall) 150f else 95f, if (isCloseCall) 0xFFFBBF24L else knifeColor)

        if (slicedPropsScratch.isNotEmpty()) {
            soundEngine.playSlice()
            hapticEngine.slice()
            sim.hitStopTimer = 0.045f
            sim.shakeTimer = 0.16f
            sim.shakeMagnitude = 12f
            spawnCallout(impactX, impactY - 82f, "${AppStrings.slicedText(lang)} +${AppStrings.num(reward.score, lang)}", 0xFF34D399L, 1.2f)
            if (tutorialStep == 1) tutorialStep = 2
        } else if (crackedCount > 0) {
            soundEngine.playCrack()
            hapticEngine.solidHit()
            sim.shakeTimer = 0.12f
            sim.shakeMagnitude = 9f
            spawnCallout(impactX, impactY - 70f, AppStrings.crackedText(lang), 0xFFFBBF24L, 1.1f)
        } else if (isCloseCall) {
            soundEngine.playCloseCall()
            hapticEngine.closeCall()
            sim.hitStopTimer = 0.038f
            sim.shakeTimer = 0.14f
            sim.shakeMagnitude = 11f
            spawnCallout(impactX, impactY - 76f, AppStrings.closeCallText(lang), 0xFFFBBF24L, 1.25f)
        } else {
            soundEngine.playHit()
            hapticEngine.solidHit()
            sim.shakeTimer = 0.08f
            sim.shakeMagnitude = 6f
            spawnCallout(impactX, impactY - 56f, "+${AppStrings.num(reward.score, lang)}", 0xFFE2E8F0L, 1.0f)
            if (tutorialStep == 2) dismissTutorial()
        }

        saveActiveRunState()

        // 4. Stage clear check
        if (knivesRemaining <= 0) {
            handleStageClear()
        }
    }

    private fun handleStageClear() {
        val lang = _playerData.value.language
        val isBoss = currentLevelSpec.isBoss
        val bonusScore = GameRules.calculateStageClearScore(currentLevelSpec.level, isBoss)
        val bonusCoins = GameRules.calculateStageClearCoins(currentLevelSpec.level, isBoss)
        roundScore += bonusScore
        roundCoinsEarned += bonusCoins
        if (isBoss) roundBossesDefeated++

        if (currentLevelSpecMode == GameMode.TIME_ATTACK) {
            timeLeftSec += if (isBoss) {
                GameRules.TIME_ATTACK_BOSS_CLEAR_BONUS_SEC
            } else {
                GameRules.TIME_ATTACK_STAGE_CLEAR_BONUS_SEC
            }
        }

        sim.targetVisible = false
        sim.isStageClearing = true
        sim.transitionTimer = if (isBoss) 1.05f else 0.78f
        sim.hitStopTimer = 0.085f
        sim.shakeTimer = 0.34f
        sim.shakeMagnitude = if (isBoss) 26f else 18f

        spawnTargetShatter(isBoss)
        spawnShockwave(targetCenterX, targetCenterY, targetRadius * 2.5f, if (isBoss) 0xFFFF3358L else 0xFFA855F7L)
        spawnCallout(
            targetCenterX,
            targetCenterY - 24f,
            if (isBoss) AppStrings.bossDefeatedText(lang) else AppStrings.stageClearText(lang),
            if (isBoss) 0xFFFBBF24L else 0xFF38BDF8L,
            1.4f,
        )
        spawnCallout(
            targetCenterX,
            targetCenterY + 46f,
            "+${AppStrings.num(bonusScore, lang)}  +${AppStrings.num(bonusCoins, lang)}",
            0xFFFBBF24L,
            1.15f,
        )

        if (isBoss) soundEngine.playBossClear() else soundEngine.playStageClear()
        hapticEngine.stageClear()
        if (tutorialStep >= 0) dismissTutorial()
        saveActiveRunState()
    }

    private fun triggerDefeat(isTimeout: Boolean) {
        val lang = _playerData.value.language
        val impactX = targetCenterX
        val impactY = targetCenterY + targetRadius
        sim.isDefeatAnimating = true
        sim.transitionTimer = 0.65f
        sim.hitStopTimer = 0.1f
        sim.shakeTimer = 0.36f
        sim.shakeMagnitude = 28f
        spawnBurst(impactX, impactY, 32, 0xFFFF3358L, 520f)
        spawnShockwave(impactX, impactY, 220f, 0xFFFF3358L)
        if (isTimeout) {
            spawnCallout(targetCenterX, targetCenterY, AppStrings.gameOver(lang), 0xFFFF3358L, 1.4f)
        }
        soundEngine.playCollision()
        hapticEngine.heavyCrash()
    }

    private fun finalizeGameOver() {
        soundEngine.stopMusic()
        savedStateHandle.remove<String>(KEY_ACTIVE_MODE)
        val durationSec = ((System.currentTimeMillis() - roundStartMillis) / 1000L).toInt().coerceAtLeast(1)
        val currBest = bestScoreForMode(currentLevelSpecMode)
        val isNewRecord = roundScore > currBest
        val finalBest = if (isNewRecord) roundScore else currBest
        val mode = currentLevelSpecMode
        val reached = currentLevelSpec.level

        _lastSummary.value = GameSummary(
            mode = mode,
            score = roundScore,
            bestScore = finalBest,
            isNewRecord = isNewRecord,
            levelReached = reached,
            coinsEarned = roundCoinsEarned,
            maxCombo = roundMaxCombo,
            closeCalls = roundCloseCalls,
            propsSliced = roundPropsSliced,
            bossesDefeated = roundBossesDefeated,
            hitsLanded = roundHits,
            throwsMade = roundThrows,
        )

        val today = MissionsEngine.currentEpochDay()
        viewModelScope.launch {
            prefsRepo.update { d ->
                val base = syncDailyLoginState(d, today)
                base.copy(
                    coins = base.coins + roundCoinsEarned,
                    highScoreLevels = if (mode == GameMode.LEVELS) maxOf(base.highScoreLevels, roundScore) else base.highScoreLevels,
                    highScoreEndless = if (mode == GameMode.ENDLESS) maxOf(base.highScoreEndless, roundScore) else base.highScoreEndless,
                    highScoreDaily = if (mode == GameMode.DAILY) maxOf(base.highScoreDaily, roundScore) else base.highScoreDaily,
                    highScoreTimeAttack = if (mode == GameMode.TIME_ATTACK) maxOf(base.highScoreTimeAttack, roundScore) else base.highScoreTimeAttack,
                    maxLevelReached = maxOf(base.maxLevelReached, reached),
                    totalKnivesThrown = base.totalKnivesThrown + roundThrows,
                    totalHits = base.totalHits + roundHits,
                    totalCloseCalls = base.totalCloseCalls + roundCloseCalls,
                    totalPropsSliced = base.totalPropsSliced + roundPropsSliced,
                    totalBossesDefeated = base.totalBossesDefeated + roundBossesDefeated,
                    totalRoundsPlayed = base.totalRoundsPlayed + 1,
                    maxCombo = maxOf(base.maxCombo, roundMaxCombo),
                    totalPlayTimeSec = base.totalPlayTimeSec + durationSec,
                    missionEpochDay = today,
                    missionKnivesThrownToday = base.missionKnivesThrownToday + roundThrows,
                    missionCloseCallsToday = base.missionCloseCallsToday + roundCloseCalls,
                    missionBestRoundScoreToday = maxOf(base.missionBestRoundScoreToday, roundScore),
                    missionRoundsPlayedToday = base.missionRoundsPlayedToday + 1,
                    dailyCompletedEpochDay = if (mode == GameMode.DAILY && roundScore > 0) today else base.dailyCompletedEpochDay,
                )
            }
        }
        _currentScreen.value = AppScreen.GAME_OVER
    }

    private fun stickBlade(angleDeg: Float, knifeId: String) {
        for (i in sim.blades.indices) {
            if (!sim.blades[i].active) {
                sim.blades[i].angleDeg = angleDeg
                sim.blades[i].isObstacle = false
                sim.blades[i].knifeId = knifeId
                sim.blades[i].active = true
                return
            }
        }
    }

    private fun spawnBurst(x: Float, y: Float, count: Int, colorHex: Long, speed: Float) {
        var spawned = 0
        for (i in sim.particles.indices) {
            val p = sim.particles[i]
            if (p.active) continue
            val angle = rng.nextFloat() * 2f * PI.toFloat()
            val spd = speed * (0.35f + rng.nextFloat() * 0.85f)
            p.x = x
            p.y = y
            p.vx = cos(angle) * spd
            p.vy = sin(angle) * spd - 90f
            p.size = 5f + rng.nextFloat() * 9f
            p.maxLife = 0.28f + rng.nextFloat() * 0.42f
            p.life = p.maxLife
            p.colorHex = colorHex
            p.rotation = rng.nextFloat() * 360f
            p.vr = (rng.nextFloat() - 0.5f) * 480f
            p.active = true
            spawned++
            if (spawned >= count) break
        }
    }

    private fun spawnShockwave(x: Float, y: Float, maxRadius: Float, colorHex: Long) {
        for (i in sim.shockwaves.indices) {
            val sw = sim.shockwaves[i]
            if (sw.active) continue
            sw.x = x
            sw.y = y
            sw.radius = 18f
            sw.maxRadius = maxRadius
            sw.maxLife = 0.34f
            sw.life = sw.maxLife
            sw.colorHex = colorHex
            sw.active = true
            return
        }
    }

    private fun spawnCallout(x: Float, y: Float, text: String, colorHex: Long, scale: Float) {
        for (i in sim.callouts.indices) {
            val c = sim.callouts[i]
            if (c.active) continue
            c.x = x
            c.y = y
            c.vy = -125f
            c.text = text
            c.colorHex = colorHex
            c.maxLife = 0.88f
            c.life = c.maxLife
            c.scale = scale
            c.active = true
            return
        }
    }

    private fun spawnFruitHalves(x: Float, y: Float, type: TargetPropType) {
        for (side in 0..1) {
            for (i in sim.fruitHalves.indices) {
                val h = sim.fruitHalves[i]
                if (h.active) continue
                val dir = if (side == 0) -1f else 1f
                h.x = x + dir * 10f
                h.y = y
                h.vx = dir * (160f + rng.nextFloat() * 140f)
                h.vy = -260f - rng.nextFloat() * 120f
                h.rotation = rng.nextFloat() * 40f * dir
                h.vr = dir * (220f + rng.nextFloat() * 180f)
                h.colorHex = type.primaryColorHex
                h.innerHex = type.secondaryColorHex
                h.radius = 22f * type.scale
                h.isLeft = side == 0
                h.maxLife = 0.85f
                h.life = h.maxLife
                h.active = true
                break
            }
        }
    }

    private fun spawnTargetShatter(isBoss: Boolean) {
        val skin = TargetSkin.entries.firstOrNull { it.id == _playerData.value.selectedTargetSkin } ?: TargetSkin.MONOLITH
        val count = if (isBoss) 16 else 10
        var spawned = 0
        for (i in sim.shards.indices) {
            val s = sim.shards[i]
            if (s.active) continue
            val angle = (2f * PI.toFloat() * spawned / count) + (rng.nextFloat() - 0.5f) * 0.25f
            val spd = 290f + rng.nextFloat() * 280f
            s.x = targetCenterX + cos(angle) * (targetRadius * 0.45f)
            s.y = targetCenterY + sin(angle) * (targetRadius * 0.45f)
            s.vx = cos(angle) * spd
            s.vy = sin(angle) * spd - 140f
            s.rotation = rng.nextFloat() * 360f
            s.vr = (rng.nextFloat() - 0.5f) * 620f
            s.size = 30f + rng.nextFloat() * 26f
            s.colorHex = if (spawned % 2 == 0) skin.ringHex else if (isBoss) 0xFFFF3358L else skin.accentHex
            s.maxLife = 0.88f
            s.life = s.maxLife
            s.active = true
            spawned++
            if (spawned >= count) break
        }
    }

    private fun updateEffects(dt: Float) {
        for (i in sim.particles.indices) {
            val p = sim.particles[i]
            if (!p.active) continue
            p.life -= dt
            if (p.life <= 0f) {
                p.active = false
                continue
            }
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.vy += 860f * dt
            p.rotation += p.vr * dt
        }
        for (i in sim.shockwaves.indices) {
            val sw = sim.shockwaves[i]
            if (!sw.active) continue
            sw.life -= dt
            if (sw.life <= 0f) {
                sw.active = false
                continue
            }
            val p = 1f - (sw.life / sw.maxLife)
            sw.radius = 18f + (sw.maxRadius - 18f) * p
        }
        for (i in sim.callouts.indices) {
            val c = sim.callouts[i]
            if (!c.active) continue
            c.life -= dt
            if (c.life <= 0f) {
                c.active = false
                continue
            }
            c.y += c.vy * dt
            c.vy *= (1f - (dt * 2.5f).coerceAtMost(0.5f))
        }
        for (i in sim.fruitHalves.indices) {
            val h = sim.fruitHalves[i]
            if (!h.active) continue
            h.life -= dt
            if (h.life <= 0f) {
                h.active = false
                continue
            }
            h.x += h.vx * dt
            h.y += h.vy * dt
            h.vy += 1100f * dt
            h.rotation += h.vr * dt
        }
        for (i in sim.shards.indices) {
            val s = sim.shards[i]
            if (!s.active) continue
            s.life -= dt
            if (s.life <= 0f) {
                s.active = false
                continue
            }
            s.x += s.vx * dt
            s.y += s.vy * dt
            s.vy += 1050f * dt
            s.rotation += s.vr * dt
        }
    }

    private fun publishHud() {
        _hud.value = GameHudSnapshot(
            mode = currentLevelSpecMode,
            level = currentLevelSpec.level,
            isBoss = currentLevelSpec.isBoss,
            bossShape = currentLevelSpec.bossShape,
            score = roundScore,
            bestScore = maxOf(bestScoreForMode(currentLevelSpecMode), roundScore),
            roundCoins = roundCoinsEarned,
            knivesRemaining = knivesRemaining,
            knivesTotal = currentLevelSpec.knivesRequired,
            combo = combo,
            comboTimerRatio = (comboTimerSec / GameRules.COMBO_TIMEOUT_SEC).coerceIn(0f, 1f),
            timeLeftSec = timeLeftSec,
            slowMoRemainingSec = slowMoRemainingSec,
            shieldActive = shieldActive,
            isPaused = isPaused,
            tutorialStep = tutorialStep,
            frameTick = frameTickCounter,
        )
    }

    // Shop actions
    fun buyOrEquipKnife(knifeId: String) {
        val knife = OrigamiKnifeCatalog.getKnifeById(knifeId)
        val data = _playerData.value
        if (knifeId in data.ownedKnifeIds || knife.price == 0) {
            soundEngine.playUiClick()
            hapticEngine.lightTap()
            viewModelScope.launch {
                prefsRepo.update { it.copy(selectedKnifeId = knifeId, ownedKnifeIds = it.ownedKnifeIds + knifeId) }
            }
            return
        }
        if (data.coins < knife.price) {
            showToast(AppStrings.notEnoughCoins(data.language))
            return
        }
        soundEngine.playCoin()
        hapticEngine.solidHit()
        viewModelScope.launch {
            prefsRepo.update {
                if (it.coins >= knife.price) {
                    it.copy(
                        coins = it.coins - knife.price,
                        ownedKnifeIds = it.ownedKnifeIds + knifeId,
                        selectedKnifeId = knifeId,
                    )
                } else it
            }
        }
    }

    fun buyOrEquipTargetSkin(skin: TargetSkin) {
        val data = _playerData.value
        if (skin.id in data.ownedTargetSkins || skin.price == 0) {
            soundEngine.playUiClick()
            hapticEngine.lightTap()
            viewModelScope.launch {
                prefsRepo.update { it.copy(selectedTargetSkin = skin.id, ownedTargetSkins = it.ownedTargetSkins + skin.id) }
            }
            return
        }
        if (data.coins < skin.price) {
            showToast(AppStrings.notEnoughCoins(data.language))
            return
        }
        soundEngine.playCoin()
        hapticEngine.solidHit()
        viewModelScope.launch {
            prefsRepo.update {
                if (it.coins >= skin.price) {
                    it.copy(
                        coins = it.coins - skin.price,
                        ownedTargetSkins = it.ownedTargetSkins + skin.id,
                        selectedTargetSkin = skin.id,
                    )
                } else it
            }
        }
    }

    fun buyPowerUp(type: PowerUpType) {
        val data = _playerData.value
        if (data.coins < type.price) {
            showToast(AppStrings.notEnoughCoins(data.language))
            return
        }
        soundEngine.playCoin()
        hapticEngine.solidHit()
        viewModelScope.launch {
            prefsRepo.update {
                if (it.coins < type.price) return@update it
                when (type) {
                    PowerUpType.SLOW_MO -> it.copy(coins = it.coins - type.price, slowMoCount = it.slowMoCount + 1)
                    PowerUpType.SHIELD -> it.copy(coins = it.coins - type.price, shieldCount = it.shieldCount + 1)
                }
            }
        }
    }

    // Missions, streak & achievements
    fun claimDailyBonus() {
        val data = _playerData.value
        if (data.dailyBonusClaimedToday) return
        val reward = GameRules.dailyLoginReward(data.streakDay)
        soundEngine.playCoin()
        hapticEngine.stageClear()
        viewModelScope.launch {
            prefsRepo.update {
                if (it.dailyBonusClaimedToday) it
                else it.copy(coins = it.coins + reward, dailyBonusClaimedToday = true)
            }
        }
    }

    fun claimMission(missionId: String, rewardCoins: Int) {
        val today = MissionsEngine.currentEpochDay()
        soundEngine.playCoin()
        hapticEngine.solidHit()
        viewModelScope.launch {
            prefsRepo.update {
                val base = syncDailyLoginState(it, today)
                if (missionId in base.claimedMissionsToday) base
                else base.copy(
                    coins = base.coins + rewardCoins,
                    claimedMissionsToday = base.claimedMissionsToday + missionId,
                )
            }
        }
    }

    fun claimAchievement(id: AchievementId) {
        soundEngine.playBossClear()
        hapticEngine.stageClear()
        viewModelScope.launch {
            prefsRepo.update {
                if (id.name in it.claimedAchievements) it
                else it.copy(
                    coins = it.coins + id.rewardCoins,
                    claimedAchievements = it.claimedAchievements + id.name,
                )
            }
        }
    }

    // Settings
    fun setMusicEnabled(enabled: Boolean) {
        soundEngine.musicEnabled = enabled
        if (!enabled) soundEngine.stopMusic()
        viewModelScope.launch { prefsRepo.update { it.copy(musicEnabled = enabled) } }
    }

    fun setSfxEnabled(enabled: Boolean) {
        soundEngine.sfxEnabled = enabled
        viewModelScope.launch { prefsRepo.update { it.copy(sfxEnabled = enabled) } }
    }

    fun setHapticEnabled(enabled: Boolean) {
        hapticEngine.enabled = enabled
        if (enabled) hapticEngine.lightTap()
        viewModelScope.launch { prefsRepo.update { it.copy(hapticEnabled = enabled) } }
    }

    fun setLanguage(lang: AppLanguage) {
        soundEngine.playUiClick()
        viewModelScope.launch { prefsRepo.update { it.copy(language = lang) } }
    }

    fun resetTutorial() {
        soundEngine.playUiClick()
        viewModelScope.launch { prefsRepo.update { it.copy(tutorialCompleted = false) } }
        showToast(AppStrings.tutorialResetToast(_playerData.value.language))
    }

    override fun onCleared() {
        soundEngine.release()
        super.onCleared()
    }

    companion object {
        private const val KEY_ACTIVE_MODE = "active_mode"
        private const val KEY_ACTIVE_LEVEL = "active_level"
        private const val KEY_ACTIVE_SCORE = "active_score"
    }
}
