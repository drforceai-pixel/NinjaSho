package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.example.R
import com.example.data.AppLanguage
import com.example.data.AppScreen
import com.example.data.GameMode
import com.example.data.PlayerData
import com.example.data.TargetSkin
import com.example.game.OrigamiKnifeCatalog
import com.example.i18n.AppStrings
import com.example.ui.canvas.drawOrigamiKnifeAt
import com.example.ui.canvas.drawPolygon
import com.example.ui.components.CoinPill
import com.example.ui.components.CosmicBackground
import com.example.ui.components.GlassCard
import com.example.ui.components.StreakPill
import com.example.ui.theme.AppleCrimson
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMint
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.NeonVioletBright
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sin

// Pre-allocated dust ember coordinates for zero-allocation Home backdrop animation
private const val HOME_EMBER_COUNT = 24
private val homeEmberX = FloatArray(HOME_EMBER_COUNT) { ((it * 43 + 11) % 100) / 100f }
private val homeEmberY = FloatArray(HOME_EMBER_COUNT) { ((it * 67 + 19) % 100) / 100f }
private val homeEmberR = FloatArray(HOME_EMBER_COUNT) { 1.6f + (it % 4) * 1.15f }
private val homeEmberSpeed = FloatArray(HOME_EMBER_COUNT) { 0.4f + (it % 5) * 0.22f }

private data class HomeMotionState(
    val spinDeg: Float = 0f,
    val ambientPhase: Float = 0f,
    val heroBob: Float = 0f,
    val playBreath: Float = 1f,
    val playGlow: Float = 0.35f,
    val shimmerSweep: Float = -0.5f,
    val storeGleam: Float = 0.55f,
)

@Composable
private fun rememberHomeMotion(isActive: Boolean): HomeMotionState {
    if (!isActive) return HomeMotionState()
    val inf = rememberInfiniteTransition(label = "home_ambient")
    val spinDeg by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(24000, easing = LinearEasing), RepeatMode.Restart),
        label = "emblem_spin",
    )
    val ambientPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(11000, easing = LinearEasing), RepeatMode.Restart),
        label = "ember_phase",
    )
    val heroBob by inf.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hero_bob",
    )
    val playBreath by inf.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.022f,
        animationSpec = infiniteRepeatable(tween(1850, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "play_breath",
    )
    val playGlow by inf.animateFloat(
        initialValue = 0.24f,
        targetValue = 0.56f,
        animationSpec = infiniteRepeatable(tween(1850, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "play_glow",
    )
    val shimmerSweep by inf.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(tween(3400, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "shimmer_sweep",
    )
    val storeGleam by inf.animateFloat(
        initialValue = 0.38f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "store_gleam",
    )
    return HomeMotionState(
        spinDeg = spinDeg,
        ambientPhase = ambientPhase,
        heroBob = heroBob,
        playBreath = playBreath,
        playGlow = playGlow,
        shimmerSweep = shimmerSweep,
        storeGleam = storeGleam,
    )
}

@Composable
fun SplashScreen(
    lang: AppLanguage,
    onFinish: () -> Unit,
) {
    LaunchedEffect(Unit) {
        delay(1350L)
        onFinish()
    }
    val inf = rememberInfiniteTransition(label = "splash_pulse")
    val scale by inf.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "icon_scale",
    )
    val glowAlpha by inf.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow_alpha",
    )

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(216.dp)
                        .alpha(glowAlpha)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(NeonCyan.copy(alpha = 0.52f), NeonViolet.copy(alpha = 0.32f), Color.Transparent)
                            )
                        )
                )
                Image(
                    painter = painterResource(R.drawable.ninjasho_icon),
                    contentDescription = "NinjaSho",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(164.dp)
                        .scale(scale)
                        .clip(RoundedCornerShape(36.dp))
                        .border(2.dp, NeonCyan.copy(alpha = 0.65f), RoundedCornerShape(36.dp)),
                )
            }
            Spacer(Modifier.height(28.dp))
            Text(
                text = "NinjaSho",
                style = MaterialTheme.typography.displayLarge.copy(letterSpacing = 1.sp),
                color = TextPrimary,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (lang == AppLanguage.FA) "آرکید دقیق و رنگارنگ" else "COLORFUL PRECISION ARCADE",
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
                color = NeonCyan,
            )
            Spacer(Modifier.height(48.dp))
            Text(
                text = AppStrings.madeBy(lang),
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
            )
        }
    }
}

@Composable
fun HomeScreen(
    data: PlayerData,
    onPlayMode: (GameMode) -> Unit,
    onNavigate: (AppScreen) -> Unit,
) {
    val lang = data.language
    val selectedKnife = remember(data.selectedKnifeId) {
        OrigamiKnifeCatalog.getKnifeById(data.selectedKnifeId)
    }
    val selectedSkin = remember(data.selectedTargetSkin) {
        TargetSkin.entries.firstOrNull { it.id == data.selectedTargetSkin } ?: TargetSkin.MONOLITH
    }
    val bestOverall = maxOf(
        data.highScoreLevels,
        data.highScoreEndless,
        data.highScoreDaily,
        data.highScoreTimeAttack,
    )
    val dateTag = remember {
        SimpleDateFormat("MMM d", Locale.US).format(Date()).uppercase(Locale.US)
    }

    // Lifecycle check so ambient Home animations pause automatically in background (zero battery drain)
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val isActive = lifecycleState.isAtLeast(Lifecycle.State.RESUMED)

    // Smooth staggered entrance reveal
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    // Smooth calm gear rotation on Settings interaction
    val settingsSpin = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    // Lightweight infinite animations active only while resumed
    val motion = rememberHomeMotion(isActive)
    val spinDeg = motion.spinDeg
    val ambientPhase = motion.ambientPhase
    val heroBob = motion.heroBob
    val playBreath = motion.playBreath
    val playGlow = motion.playGlow
    val shimmerSweep = motion.shimmerSweep
    val storeGleam = motion.storeGleam

    CosmicBackground {
        // Multi-layered cinematic 3D dojo depth backdrop (volumetric beams, horizon reflection, floating embers)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val beamOriginY = h * 0.20f

            // Subtle diagonal volumetric light shaft behind hero emblem
            val beamPath = Path().apply {
                moveTo(cx - w * 0.16f, 0f)
                lineTo(cx + w * 0.16f, 0f)
                lineTo(cx + w * 0.48f, h * 0.62f)
                lineTo(cx - w * 0.48f, h * 0.62f)
                close()
            }
            drawPath(
                path = beamPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        NeonCyan.copy(alpha = 0.08f),
                        NeonViolet.copy(alpha = 0.045f),
                        Color.Transparent,
                    ),
                    startY = 0f,
                    endY = h * 0.62f,
                ),
            )

            // Soft 3D perspective reflection horizon ring
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonCyan.copy(alpha = 0.12f),
                        NeonViolet.copy(alpha = 0.05f),
                        Color.Transparent,
                    ),
                    center = Offset(cx, beamOriginY + h * 0.15f),
                    radius = w * 0.46f,
                ),
                topLeft = Offset(cx - w * 0.46f, beamOriginY + h * 0.10f),
                size = Size(w * 0.92f, h * 0.11f),
            )

            // Subtle floating diagonal katana glint accents (depth atmosphere)
            for (i in 0 until HOME_EMBER_COUNT) {
                val p = (ambientPhase * homeEmberSpeed[i] + homeEmberY[i]) % 1f
                val y = (1f - p) * h
                val x = (homeEmberX[i] * w) + sin((p * 6.28f) + i) * 14f
                val alpha = (0.14f + 0.36f * sin(p * 3.14159f)).coerceIn(0f, 0.55f)
                val color = when (i % 4) {
                    0 -> NeonCyan
                    1 -> NeonVioletBright
                    2 -> NeonMint
                    else -> AppleCrimson
                }
                drawCircle(
                    color = color.copy(alpha = alpha),
                    radius = homeEmberR[i],
                    center = Offset(x, y),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(6.dp))
            // Top bar: Coins + Streak | Trophy(dot) + Stats + rotating Settings gear
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(top = 6.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CoinPill(
                        coins = data.coins,
                        lang = lang,
                        modifier = Modifier.testTag("home_coins_pill"),
                        onClick = { onNavigate(AppScreen.SHOP) },
                    )
                    StreakPill(
                        streakDay = data.streakDay,
                        lang = lang,
                        modifier = Modifier.testTag("home_streak_pill"),
                        onClick = { onNavigate(AppScreen.MISSIONS) },
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        IconButton(
                            onClick = { onNavigate(AppScreen.MISSIONS) },
                            modifier = Modifier.testTag("nav_missions"),
                        ) {
                            Icon(
                                Icons.Rounded.EmojiEvents,
                                contentDescription = AppStrings.missions(lang),
                                tint = GoldCoin,
                                modifier = Modifier.size(23.dp),
                            )
                        }
                        if (!data.dailyBonusClaimedToday) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-10).dp, y = 10.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(AppleCrimson)
                            )
                        }
                    }
                    IconButton(
                        onClick = { onNavigate(AppScreen.STATS) },
                        modifier = Modifier.testTag("nav_stats"),
                    ) {
                        Icon(
                            Icons.Rounded.BarChart,
                            contentDescription = AppStrings.stats(lang),
                            tint = NeonCyan,
                            modifier = Modifier.size(23.dp),
                        )
                    }
                    IconButton(
                        onClick = {
                            scope.launch {
                                settingsSpin.snapTo(0f)
                                settingsSpin.animateTo(180f, tween(340, easing = FastOutSlowInEasing))
                                onNavigate(AppScreen.SETTINGS)
                            }
                        },
                        modifier = Modifier.testTag("nav_settings"),
                    ) {
                        Icon(
                            Icons.Rounded.Settings,
                            contentDescription = AppStrings.settings(lang),
                            tint = TextPrimary,
                            modifier = Modifier
                                .size(23.dp)
                                .rotate(settingsSpin.value),
                        )
                    }
                }
            }

            // Clean 3D Floating Hero Emblem (NO overlapping text!)
            AnimatedVisibility(
                visible = entered,
                enter = fadeIn(tween(420)) + slideInVertically(tween(420)) { -it / 4 },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(204.dp)
                            .graphicsLayer { translationY = heroBob },
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width * 0.5f
                            val cy = size.height * 0.48f
                            val r = size.minDimension * 0.29f

                            // 3D volumetric floor shadow disc beneath floating emblem
                            drawOval(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent),
                                    center = Offset(cx, size.height * 0.92f),
                                    radius = r * 1.45f,
                                ),
                                topLeft = Offset(cx - r * 1.25f, size.height * 0.85f),
                                size = Size(r * 2.5f, r * 0.38f),
                            )

                            // Layered neon glow aura
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(NeonCyan.copy(alpha = 0.34f), NeonViolet.copy(alpha = 0.16f), Color.Transparent),
                                    center = Offset(cx, cy),
                                    radius = r * 2.0f,
                                ),
                                radius = r * 2.0f,
                                center = Offset(cx, cy),
                            )
                            drawCircle(
                                color = NeonCyan.copy(alpha = 0.20f),
                                radius = r * 1.56f,
                                center = Offset(cx, cy),
                                style = Stroke(1.6f),
                            )

                            // Counter-rotating outer plasma ring
                            rotate(degrees = -spinDeg * 1.4f, pivot = Offset(cx, cy)) {
                                drawArc(
                                    color = NeonMint.copy(alpha = 0.48f),
                                    startAngle = 45f,
                                    sweepAngle = 52f,
                                    useCenter = false,
                                    topLeft = Offset(cx - r * 1.46f, cy - r * 1.46f),
                                    size = Size(r * 2.92f, r * 2.92f),
                                    style = Stroke(2.2f),
                                )
                                drawArc(
                                    color = AppleCrimson.copy(alpha = 0.42f),
                                    startAngle = 225f,
                                    sweepAngle = 52f,
                                    useCenter = false,
                                    topLeft = Offset(cx - r * 1.46f, cy - r * 1.46f),
                                    size = Size(r * 2.92f, r * 2.92f),
                                    style = Stroke(2.2f),
                                )
                            }

                            rotate(degrees = spinDeg, pivot = Offset(cx, cy)) {
                                drawArc(
                                    color = NeonCyan.copy(alpha = 0.80f),
                                    startAngle = 0f,
                                    sweepAngle = 68f,
                                    useCenter = false,
                                    topLeft = Offset(cx - r * 1.32f, cy - r * 1.32f),
                                    size = Size(r * 2.64f, r * 2.64f),
                                    style = Stroke(3.4f),
                                )
                                drawArc(
                                    color = NeonVioletBright.copy(alpha = 0.72f),
                                    startAngle = 180f,
                                    sweepAngle = 68f,
                                    useCenter = false,
                                    topLeft = Offset(cx - r * 1.32f, cy - r * 1.32f),
                                    size = Size(r * 2.64f, r * 2.64f),
                                    style = Stroke(3.4f),
                                )
                                rotate(degrees = 26f, pivot = Offset(cx, cy)) {
                                    drawOrigamiKnifeAt(cx, cy - r + 14f, r * 0.86f, selectedKnife, pointingUp = false)
                                }
                                rotate(degrees = -104f, pivot = Offset(cx, cy)) {
                                    drawOrigamiKnifeAt(cx, cy - r + 14f, r * 0.86f, selectedKnife, pointingUp = false)
                                }
                                rotate(degrees = 152f, pivot = Offset(cx, cy)) {
                                    drawOrigamiKnifeAt(cx, cy - r + 14f, r * 0.86f, selectedKnife, pointingUp = false)
                                }
                                // 3D bevel hexagon shell
                                drawPolygon(cx, cy, r * 1.06f, sides = 6, fill = Color.Transparent, stroke = NeonCyan.copy(alpha = 0.28f), strokeWidth = 14f)
                                drawPolygon(cx, cy, r, sides = 6, fill = Color(0xFF0E1B3E), stroke = NeonCyan, strokeWidth = 7f)
                                drawPolygon(cx, cy, r * 0.86f, sides = 6, fill = Color.Transparent, stroke = Color.White.copy(alpha = 0.22f), strokeWidth = 1.6f)
                            }
                        }
                        // Crisp NinjaSho emblem inside rotating hexagon
                        Image(
                            painter = painterResource(R.drawable.ninjasho_icon),
                            contentDescription = "NinjaSho",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .offset(y = (-4).dp)
                                .size(86.dp)
                                .clip(CircleShape)
                                .border(2.2.dp, NeonCyan.copy(alpha = 0.82f), CircleShape),
                        )
                    }
                    Text(
                        text = if (lang == AppLanguage.FA) "آرکید دقیق و رنگارنگ" else "COLORFUL PRECISION ARCADE",
                        style = MaterialTheme.typography.labelLarge.copy(
                            letterSpacing = 1.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = NeonCyan,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // 3-stat summary bar (BEST | BLADES | TOP LVL) with top specular bevel
            AnimatedVisibility(
                visible = entered,
                enter = fadeIn(tween(480, delayMillis = 60)) + slideInVertically(tween(480, delayMillis = 60)) { it / 5 },
            ) {
                GlassCard(
                    borderColor = NeonViolet.copy(alpha = 0.48f),
                    backgroundColor = Color(0xAA211D47),
                    cornerRadius = 22,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.08f), Color.Transparent)
                                )
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 15.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            HeroSummaryStat(
                                label = if (lang == AppLanguage.FA) "بهترین" else "BEST",
                                value = AppStrings.num(bestOverall, lang),
                                valueColor = NeonCyan,
                            )
                            HeroSummaryStat(
                                label = if (lang == AppLanguage.FA) "تیغه‌ها" else "BLADES",
                                value = AppStrings.num(data.totalHits, lang),
                                valueColor = NeonMint,
                            )
                            HeroSummaryStat(
                                label = if (lang == AppLanguage.FA) "بالاترین" else "TOP LVL",
                                value = AppStrings.num(data.maxLevelReached, lang),
                                valueColor = GoldCoin,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // 2×2 Mode Cards with press-scale spring feedback & 3D specular highlight
            AnimatedVisibility(
                visible = entered,
                enter = fadeIn(tween(500, delayMillis = 120)) + slideInVertically(tween(500, delayMillis = 120)) { it / 4 },
            ) {
                Column(modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ModeTileCard(
                            title = if (lang == AppLanguage.FA) "مرحله‌ای" else "LEVELS",
                            subtitle = if (lang == AppLanguage.FA) "نامحدود • مرحله ${AppStrings.num(data.maxLevelReached, lang)}" else "Unlimited • Level ${data.maxLevelReached}",
                            score = data.highScoreLevels,
                            icon = Icons.Rounded.Layers,
                            accent = NeonCyan,
                            borderColor = NeonCyan.copy(alpha = 0.68f),
                            bgColor = Color(0xC2112D4E),
                            lang = lang,
                            modifier = Modifier.weight(1f).testTag("mode_levels_card"),
                            onClick = { onPlayMode(GameMode.LEVELS) },
                        )
                        ModeTileCard(
                            title = if (lang == AppLanguage.FA) "بی‌نهایت" else "ENDLESS",
                            subtitle = if (lang == AppLanguage.FA) "بقای بی‌پایان پرسرعت" else "Survive escalating chaos",
                            score = data.highScoreEndless,
                            icon = Icons.Rounded.AllInclusive,
                            accent = NeonVioletBright,
                            borderColor = NeonViolet.copy(alpha = 0.36f),
                            bgColor = Color(0xA81E2440),
                            lang = lang,
                            modifier = Modifier.weight(1f).testTag("mode_endless_card"),
                            onClick = { onPlayMode(GameMode.ENDLESS) },
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ModeTileCard(
                            title = if (lang == AppLanguage.FA) "چالش روزانه" else "DAILY CHALLENGE",
                            subtitle = if (lang == AppLanguage.FA) "سید امروز • $dateTag" else "Global seed • $dateTag",
                            score = data.highScoreDaily,
                            icon = Icons.Rounded.CalendarToday,
                            accent = GoldCoin,
                            borderColor = GoldCoin.copy(alpha = 0.32f),
                            bgColor = Color(0xA81E2440),
                            lang = lang,
                            modifier = Modifier.weight(1f).testTag("mode_daily_card"),
                            onClick = { onPlayMode(GameMode.DAILY) },
                        )
                        ModeTileCard(
                            title = if (lang == AppLanguage.FA) "زمان‌دار" else "TIME ATTACK",
                            subtitle = if (lang == AppLanguage.FA) "۶۰ ثانیه سرعتی" else "60s speed blitz",
                            score = data.highScoreTimeAttack,
                            icon = Icons.Rounded.Bolt,
                            accent = AppleCrimson,
                            borderColor = AppleCrimson.copy(alpha = 0.35f),
                            bgColor = Color(0xA81E2440),
                            lang = lang,
                            modifier = Modifier.weight(1f).testTag("mode_time_attack_card"),
                            onClick = { onPlayMode(GameMode.TIME_ATTACK) },
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Primary PLAY / CONTINUE LEVEL Button: calm breathing scale + soft aura + sweeping sheen light
            val playInteraction = remember { MutableInteractionSource() }
            val playPressed by playInteraction.collectIsPressedAsState()
            val playPressScale by animateFloatAsState(
                targetValue = if (playPressed) 0.955f else 1f,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = 460f),
                label = "play_press_scale",
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .graphicsLayer {
                        val s = playBreath * playPressScale
                        scaleX = s
                        scaleY = s
                    }
                    .drawBehind {
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                listOf(NeonCyan.copy(alpha = playGlow), NeonMint.copy(alpha = playGlow))
                            ),
                            topLeft = Offset(8f, 10f),
                            size = Size(size.width - 16f, size.height),
                            cornerRadius = CornerRadius(24f, 24f),
                        )
                    }
                    .height(60.dp)
                    .testTag("home_play_levels_button")
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.horizontalGradient(listOf(NeonCyan, NeonMint)))
                    .border(1.2.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                    .clickable(
                        interactionSource = playInteraction,
                        indication = null,
                    ) { onPlayMode(GameMode.LEVELS) },
                contentAlignment = Alignment.Center,
            ) {
                // Soft sweeping diagonal sheen across Play CTA
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val x = shimmerSweep * size.width
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.34f), Color.Transparent),
                            start = Offset(x - 70f, 0f),
                            end = Offset(x + 70f, size.height),
                        ),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color(0xFF04101C),
                        modifier = Modifier.size(28.dp),
                    )
                    Text(
                        text = if (lang == AppLanguage.FA) {
                            "ادامه مرحله ${AppStrings.num(data.maxLevelReached, lang)}"
                        } else {
                            "CONTINUE LEVEL ${data.maxLevelReached}"
                        },
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp,
                        ),
                        color = Color(0xFF04101C),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            Spacer(Modifier.height(13.dp))

            // Gold-bordered ARMORY card with periodic shimmer gleam & press-scale feedback
            val storeInteraction = remember { MutableInteractionSource() }
            val storePressed by storeInteraction.collectIsPressedAsState()
            val storeScale by animateFloatAsState(
                targetValue = if (storePressed) 0.965f else 1f,
                animationSpec = spring(dampingRatio = 0.7f, stiffness = 440f),
                label = "store_press_scale",
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .graphicsLayer {
                        scaleX = storeScale
                        scaleY = storeScale
                    }
                    .testTag("nav_shop")
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0x99322C32))
                    .border(1.3.dp, GoldCoin.copy(alpha = storeGleam), RoundedCornerShape(18.dp))
                    .clickable(
                        interactionSource = storeInteraction,
                        indication = null,
                    ) { onNavigate(AppScreen.SHOP) },
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val gx = shimmerSweep * size.width
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.Transparent, GoldCoin.copy(alpha = 0.14f), Color.Transparent),
                            start = Offset(gx - 80f, 0f),
                            end = Offset(gx + 80f, size.height),
                        )
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Storefront,
                        contentDescription = null,
                        tint = GoldCoin,
                        modifier = Modifier
                            .size(25.dp)
                            .graphicsLayer { translationY = heroBob * 0.35f },
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (lang == AppLanguage.FA) "زرادخانه (فروشگاه)" else "ARMORY",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = TextPrimary,
                        )
                        val knifeName = if (lang == AppLanguage.FA) selectedKnife.nameFa else selectedKnife.nameEn
                        val skinName = (if (lang == AppLanguage.FA) selectedSkin.nameFa else selectedSkin.nameEn).uppercase()
                        Text(
                            text = "$knifeName • $skinName",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                            maxLines = 1,
                        )
                    }
                    Text(
                        text = "${AppStrings.num(data.ownedKnifeIds.size, lang)} / ∞",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = GoldCoin,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Pink-bordered CREATOR & SUPPORT card with press-scale feedback
            val supportInteraction = remember { MutableInteractionSource() }
            val supportPressed by supportInteraction.collectIsPressedAsState()
            val supportScale by animateFloatAsState(
                targetValue = if (supportPressed) 0.965f else 1f,
                animationSpec = spring(dampingRatio = 0.7f, stiffness = 440f),
                label = "support_press_scale",
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .graphicsLayer {
                        scaleX = supportScale
                        scaleY = supportScale
                    }
                    .testTag("nav_support")
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0x9930203E))
                    .border(1.2.dp, Color(0xFFF472B6).copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                    .clickable(
                        interactionSource = supportInteraction,
                        indication = null,
                    ) { onNavigate(AppScreen.SUPPORT) },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = Color(0xFFF472B6),
                        modifier = Modifier.size(23.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (lang == AppLanguage.FA) "سازنده و پشتیبانی" else "CREATOR & SUPPORT",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = TextPrimary,
                        )
                        Text(
                            text = if (lang == AppLanguage.FA) "تلگرام، روبیکا، ربات‌ها و پرامپت‌ها" else "Telegram, Rubika, Bots & Prompts",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = AppStrings.madeBy(lang),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun HeroSummaryStat(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
            color = TextMuted,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = valueColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun ModeTileCard(
    title: String,
    subtitle: String,
    score: Int,
    icon: ImageVector,
    accent: Color,
    borderColor: Color,
    bgColor: Color,
    lang: AppLanguage,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.955f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 460f),
        label = "mode_press_scale",
    )

    Box(
        modifier = modifier
            .height(114.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(listOf(bgColor.copy(alpha = 0.95f), bgColor.copy(alpha = 0.72f)))
            )
            .border(1.3.dp, if (pressed) accent else borderColor, RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
    ) {
        // Subtle 3D top specular highlight bevel
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.08f), Color.Transparent)))
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                }
                Text(
                    text = AppStrings.num(score, lang),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (score > 0) accent else TextMuted,
                    maxLines = 1,
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = TextPrimary,
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}
