package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.GameMode
import com.example.data.PlayerData
import com.example.data.TargetSkin
import com.example.game.GameHudSnapshot
import com.example.game.GameSummary
import com.example.game.NinjaShoViewModel
import com.example.game.OrigamiKnifeCatalog
import com.example.game.ShareCardHelper
import com.example.i18n.AppStrings
import com.example.ui.canvas.drawHorizontalMiniBlade
import com.example.ui.canvas.drawNinjaShoPlayfield
import com.example.ui.components.CosmicBackground
import com.example.ui.components.GlassCard
import com.example.ui.theme.AppleCrimson
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMint
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardHigh
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun GameScreen(
    vm: NinjaShoViewModel,
    hud: GameHudSnapshot,
    data: PlayerData,
    onExitHome: () -> Unit,
    onRestart: () -> Unit,
) {
    val lang = data.language
    val selectedKnife = remember(data.selectedKnifeId) {
        OrigamiKnifeCatalog.getKnifeById(data.selectedKnifeId)
    }
    val selectedSkin = remember(data.selectedTargetSkin) {
        TargetSkin.entries.firstOrNull { it.id == data.selectedTargetSkin } ?: TargetSkin.MONOLITH
    }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dtSec = (frameNanos - lastNanos) / 1_000_000_000f
                    vm.stepGameFrame(dtSec)
                }
                lastNanos = frameNanos
            }
        }
    }

    CosmicBackground {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("game_playfield_canvas")
                .onSizeChanged { size ->
                    vm.canvasWidth = size.width.toFloat().coerceAtLeast(1f)
                    vm.canvasHeight = size.height.toFloat().coerceAtLeast(1f)
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { vm.onTapThrow() },
        ) {
            @Suppress("UNUSED_EXPRESSION")
            vm.canvasFrameTick.longValue
            drawNinjaShoPlayfield(
                sim = vm.sim,
                selectedKnife = selectedKnife,
                targetSkin = selectedSkin,
                shieldActive = hud.shieldActive,
                slowMoActive = hud.slowMoRemainingSec > 0f,
                knivesRemaining = hud.knivesRemaining,
            )
        }

        // Top HUD matching game screenshot
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                IconButton(
                    onClick = { vm.togglePause() },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .testTag("game_pause_button"),
                ) {
                    Icon(Icons.Rounded.Pause, contentDescription = AppStrings.pause(lang), tint = TextPrimary, modifier = Modifier.size(26.dp))
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(Color(0x991E293B))
                        .border(1.dp, if (hud.isBoss) AppleCrimson else OutlineSubtle, CircleShape)
                        .padding(horizontal = 20.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = AppStrings.levelLabel(hud.level, lang).uppercase(),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (hud.isBoss) AppleCrimson else TextPrimary,
                    )
                    if (hud.isBoss) {
                        Text(
                            text = AppStrings.bossBadge(lang),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(AppleCrimson)
                                .padding(horizontal = 5.dp, vertical = 1.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(20.dp))
                    Text(
                        text = "+${AppStrings.num(hud.roundCoins, lang)}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = GoldCoin,
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = AppStrings.num(hud.score, lang),
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 46.sp, fontWeight = FontWeight.ExtraBold),
                color = Color.White,
            )

            // Subtitle motivation line or Time Attack timer / Combo meter
            if (hud.mode == GameMode.TIME_ATTACK) {
                val secs = hud.timeLeftSec.toInt().coerceAtLeast(0)
                Text(
                    text = "${AppStrings.num(secs, lang)}s",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (secs <= 10) AppleCrimson else NeonCyan,
                )
            } else if (hud.combo >= 2) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = AppStrings.comboLabel(hud.combo, lang),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = GoldCoin,
                    )
                    LinearProgressIndicator(
                        progress = { hud.comboTimerRatio },
                        color = GoldCoin,
                        trackColor = SurfaceCardHigh,
                        modifier = Modifier.width(120.dp).height(5.dp).clip(CircleShape),
                    )
                }
            } else {
                Text(
                    text = if (lang == AppLanguage.FA) {
                        "فقط ${AppStrings.num(hud.knivesRemaining, lang)} تیغه تا پایان مرحله"
                    } else {
                        "ONLY ${hud.knivesRemaining} BLADES LEFT TO CLEAR"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp,
                    ),
                    color = TextSecondary.copy(alpha = 0.85f),
                )
            }
        }

        // Tutorial overlay pill if active
        if (hud.tutorialStep >= 0) {
            GlassCard(
                borderColor = NeonCyan.copy(alpha = 0.75f),
                backgroundColor = SurfaceCardHigh.copy(alpha = 0.94f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 148.dp)
                    .fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = AppStrings.tutorialStep(hud.tutorialStep, lang),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = AppStrings.tutorialSkip(lang),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = NeonCyan,
                        modifier = Modifier
                            .testTag("tutorial_skip_button")
                            .clickable { vm.dismissTutorial() }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    )
                }
            }
        }

        // Bottom-left: vertical stack of horizontal mini origami blades (matches screenshot!)
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .navigationBarsPadding()
                .padding(start = 18.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            val bladeColor = Color(selectedKnife.glowColorHex)
            for (i in 0 until hud.knivesTotal) {
                val active = i >= (hud.knivesTotal - hud.knivesRemaining)
                Canvas(
                    modifier = Modifier
                        .width(42.dp)
                        .height(10.dp)
                        .alpha(if (active) 1f else 0.18f),
                ) {
                    drawHorizontalMiniBlade(if (active) bladeColor else TextMuted)
                }
            }
        }

        // Bottom-right: stacked Slow Mo & Shield sleek pill cards (matches screenshot!)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 16.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.End,
        ) {
            HudPowerPill(
                icon = Icons.Rounded.HourglassTop,
                label = if (hud.slowMoRemainingSec > 0f) {
                    "${AppStrings.num(hud.slowMoRemainingSec.toInt() + 1, lang)}s"
                } else {
                    if (lang == AppLanguage.FA) "آهسته (${AppStrings.num(data.slowMoCount, lang)})"
                    else "SLOW MO (${data.slowMoCount})"
                },
                accent = NeonCyan,
                active = hud.slowMoRemainingSec > 0f,
                enabled = data.slowMoCount > 0 || hud.slowMoRemainingSec > 0f,
                tag = "game_slow_mo_button",
                onClick = { vm.activateSlowMo() },
            )
            HudPowerPill(
                icon = Icons.Rounded.Shield,
                label = if (hud.shieldActive) {
                    if (lang == AppLanguage.FA) "سپر فعال" else "SHIELD ON"
                } else {
                    if (lang == AppLanguage.FA) "سپر (${AppStrings.num(data.shieldCount, lang)})"
                    else "SHIELD (${data.shieldCount})"
                },
                accent = NeonMint,
                active = hud.shieldActive,
                enabled = data.shieldCount > 0 || hud.shieldActive,
                tag = "game_shield_button",
                onClick = { vm.activateShield() },
            )
        }

        // Pause dialog
        if (hud.isPaused) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .clickable(enabled = false) {},
                contentAlignment = Alignment.Center,
            ) {
                GlassCard(
                    borderColor = NeonCyan.copy(alpha = 0.6f),
                    backgroundColor = SurfaceCardHigh,
                    modifier = Modifier.fillMaxWidth().widthIn(max = 340.dp).padding(24.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(AppStrings.pause(lang), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        Button(
                            onClick = { vm.togglePause() },
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("pause_resume_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFF04101C))
                            Spacer(Modifier.width(6.dp))
                            Text(AppStrings.resume(lang), color = Color(0xFF04101C), fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onRestart,
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("pause_restart_button"),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = TextPrimary)
                            Spacer(Modifier.width(6.dp))
                            Text(AppStrings.restart(lang), color = TextPrimary)
                        }
                        OutlinedButton(
                            onClick = onExitHome,
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("pause_home_button"),
                        ) {
                            Icon(Icons.Rounded.Home, contentDescription = null, tint = TextSecondary)
                            Spacer(Modifier.width(6.dp))
                            Text(AppStrings.home(lang), color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HudPowerPill(
    icon: ImageVector,
    label: String,
    accent: Color,
    active: Boolean,
    enabled: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .testTag(tag)
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) accent.copy(alpha = 0.30f) else Color(0xAA162238))
            .border(1.3.dp, if (enabled) accent else OutlineSubtle, RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(icon, contentDescription = label, tint = if (enabled) accent else TextMuted, modifier = Modifier.size(19.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = if (enabled) TextPrimary else TextMuted,
        )
    }
}

@Composable
fun GameOverScreen(
    summary: GameSummary,
    lang: AppLanguage,
    onPlayAgain: () -> Unit,
    onHome: () -> Unit,
) {
    val context = LocalContext.current
    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (summary.isNewRecord) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(GoldCoin.copy(alpha = 0.18f))
                        .border(1.dp, GoldCoin, CircleShape)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(18.dp))
                    Text(AppStrings.newRecord(lang), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = GoldCoin)
                }
                Spacer(Modifier.height(10.dp))
            }

            Text(AppStrings.gameOver(lang), style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold), color = AppleCrimson)
            Text(AppStrings.modeTitle(summary.mode, lang), style = MaterialTheme.typography.titleMedium, color = NeonCyan)
            Spacer(Modifier.height(18.dp))

            GlassCard(
                borderColor = NeonCyan.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(AppStrings.scoreLabel(lang), style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                    Text(AppStrings.num(summary.score, lang), style = MaterialTheme.typography.displayLarge.copy(fontSize = 54.sp, fontWeight = FontWeight.ExtraBold), color = TextPrimary)
                    Spacer(Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        SummaryStat(AppStrings.bestLabel(lang), AppStrings.num(summary.bestScore, lang), NeonCyan)
                        SummaryStat(AppStrings.levelLabel(summary.levelReached, lang), "${AppStrings.num(summary.maxCombo, lang)}x", NeonViolet)
                        SummaryStat(AppStrings.coins(lang), "+${AppStrings.num(summary.coinsEarned, lang)}", GoldCoin)
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        SummaryStat(if (lang == AppLanguage.FA) "میوه/شیء" else "Sliced", AppStrings.num(summary.propsSliced, lang), NeonMint)
                        SummaryStat("Close Call", AppStrings.num(summary.closeCalls, lang), GoldCoin)
                        SummaryStat(AppStrings.bossBadge(lang), AppStrings.num(summary.bossesDefeated, lang), AppleCrimson)
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .height(58.dp)
                    .testTag("game_over_play_again_button")
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.horizontalGradient(listOf(NeonCyan, NeonMint)))
                    .clickable(onClick = onPlayAgain),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color(0xFF04101C))
                    Text(AppStrings.playAgain(lang), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = Color(0xFF04101C))
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = {
                        ShareCardHelper.shareResultCard(
                            context = context,
                            score = summary.score,
                            bestScore = summary.bestScore,
                            level = summary.levelReached,
                            mode = summary.mode,
                            coinsEarned = summary.coinsEarned,
                            maxCombo = summary.maxCombo,
                            lang = lang,
                        )
                    },
                    modifier = Modifier.weight(1f).height(52.dp).testTag("game_over_share_button"),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(AppStrings.shareCard(lang), color = TextPrimary, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onHome,
                    modifier = Modifier.weight(1f).height(52.dp).testTag("game_over_home_button"),
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(AppStrings.home(lang), color = TextPrimary, maxLines = 1)
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(AppStrings.madeBy(lang), style = MaterialTheme.typography.labelMedium, color = TextMuted, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun SummaryStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}
