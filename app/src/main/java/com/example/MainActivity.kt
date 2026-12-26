package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppLanguage
import com.example.data.AppScreen
import com.example.data.GameMode
import com.example.game.GameSummary
import com.example.game.NinjaShoViewModel
import com.example.ui.screens.GameOverScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.NinjaShoTheme
import com.example.ui.theme.SurfaceCardHigh
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val vm: NinjaShoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NinjaShoTheme {
                val playerData by vm.playerData.collectAsStateWithLifecycle()
                val screen by vm.currentScreen.collectAsStateWithLifecycle()
                val hud by vm.hud.collectAsStateWithLifecycle()
                val summary by vm.lastSummary.collectAsStateWithLifecycle()
                val toast by vm.toastMessage.collectAsStateWithLifecycle()

                val dir = if (playerData.language == AppLanguage.FA) LayoutDirection.Rtl else LayoutDirection.Ltr

                BackHandler(enabled = screen != AppScreen.HOME && screen != AppScreen.SPLASH) {
                    vm.navigateBack()
                }

                LaunchedEffect(toast) {
                    if (toast != null) {
                        delay(2000L)
                        vm.clearToast()
                    }
                }

                CompositionLocalProvider(LocalLayoutDirection provides dir) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AnimatedContent(
                            targetState = screen,
                            transitionSpec = {
                                val enteringGameplay = targetState == AppScreen.GAME || initialState == AppScreen.GAME
                                val involvingSplash = initialState == AppScreen.SPLASH
                                val returningHome = targetState == AppScreen.HOME && initialState != AppScreen.SPLASH
                                when {
                                    enteringGameplay || involvingSplash -> {
                                        fadeIn(tween(180, easing = FastOutSlowInEasing)) togetherWith
                                            fadeOut(tween(150, easing = FastOutSlowInEasing))
                                    }
                                    returningHome -> {
                                        (fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                                            scaleIn(initialScale = 0.97f, animationSpec = tween(240, easing = FastOutSlowInEasing))) togetherWith
                                            (fadeOut(tween(200)) + slideOutHorizontally(tween(220)) { it / 10 })
                                    }
                                    else -> {
                                        (fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                                            slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { it / 10 }) togetherWith
                                            fadeOut(tween(180))
                                    }
                                }
                            },
                            label = "screen_transition",
                            modifier = Modifier.fillMaxSize(),
                        ) { activeScreen ->
                            when (activeScreen) {
                                AppScreen.SPLASH -> SplashScreen(
                                    lang = playerData.language,
                                    onFinish = { vm.finishSplash() },
                                )

                                AppScreen.HOME -> HomeScreen(
                                    data = playerData,
                                    onPlayMode = { mode -> vm.startGame(mode) },
                                    onNavigate = { target -> vm.navigateTo(target) },
                                )

                                AppScreen.GAME -> GameScreen(
                                    vm = vm,
                                    hud = hud,
                                    data = playerData,
                                    onExitHome = { vm.navigateTo(AppScreen.HOME) },
                                    onRestart = { vm.startGame(hud.mode) },
                                )

                                AppScreen.GAME_OVER -> {
                                    val resolved = summary ?: GameSummary(
                                        mode = GameMode.LEVELS,
                                        score = 0,
                                        bestScore = playerData.highScoreLevels,
                                        isNewRecord = false,
                                        levelReached = 1,
                                        coinsEarned = 0,
                                        maxCombo = 0,
                                        closeCalls = 0,
                                        propsSliced = 0,
                                        bossesDefeated = 0,
                                        hitsLanded = 0,
                                        throwsMade = 0,
                                    )
                                    GameOverScreen(
                                        summary = resolved,
                                        lang = playerData.language,
                                        onPlayAgain = { vm.startGame(resolved.mode) },
                                        onHome = { vm.navigateTo(AppScreen.HOME) },
                                    )
                                }

                                AppScreen.SHOP -> ShopScreen(
                                    data = playerData,
                                    onBack = { vm.navigateBack() },
                                    onBuyOrEquipKnife = { vm.buyOrEquipKnife(it) },
                                    onBuyOrEquipSkin = { vm.buyOrEquipTargetSkin(it) },
                                    onBuyPowerUp = { vm.buyPowerUp(it) },
                                )

                                AppScreen.MISSIONS -> MissionsScreen(
                                    data = playerData,
                                    onBack = { vm.navigateBack() },
                                    onClaimDailyBonus = { vm.claimDailyBonus() },
                                    onClaimMission = { id, reward -> vm.claimMission(id, reward) },
                                    onClaimAchievement = { vm.claimAchievement(it) },
                                )

                                AppScreen.STATS -> StatsScreen(
                                    data = playerData,
                                    onBack = { vm.navigateBack() },
                                )

                                AppScreen.SETTINGS -> SettingsScreen(
                                    data = playerData,
                                    onBack = { vm.navigateBack() },
                                    onMusicChange = { vm.setMusicEnabled(it) },
                                    onSfxChange = { vm.setSfxEnabled(it) },
                                    onHapticChange = { vm.setHapticEnabled(it) },
                                    onLanguageChange = { vm.setLanguage(it) },
                                    onResetTutorial = { vm.resetTutorial() },
                                    onOpenSupport = { vm.navigateTo(AppScreen.SUPPORT) },
                                )

                                AppScreen.SUPPORT -> SupportScreen(
                                    lang = playerData.language,
                                    onBack = { vm.navigateBack() },
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = toast != null,
                            enter = fadeIn(),
                            exit = fadeOut(),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .statusBarsPadding()
                                .padding(top = 66.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(SurfaceCardHigh)
                                    .border(1.dp, NeonViolet.copy(alpha = 0.7f), CircleShape)
                                    .padding(horizontal = 18.dp, vertical = 10.dp),
                            ) {
                                Text(
                                    text = toast.orEmpty(),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        vm.soundEngine.stopMusic()
    }

    override fun onResume() {
        super.onResume()
        if (vm.currentScreen.value == AppScreen.GAME && !vm.hud.value.isPaused && vm.playerData.value.musicEnabled) {
            vm.soundEngine.startMusic()
        }
    }
}
