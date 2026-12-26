package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SplashScreen(
    lang: AppLanguage,
    onFinish: () -> Unit,
) {
    LaunchedEffect(Unit) {
        delay(1400L)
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
        targetValue = 0.85f,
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
                        .size(210.dp)
                        .alpha(glowAlpha)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(NeonCyan.copy(alpha = 0.50f), NeonViolet.copy(alpha = 0.32f), Color.Transparent)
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
    val inf = rememberInfiniteTransition(label = "home_target")
    val spinDeg by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(22000, easing = LinearEasing), RepeatMode.Restart),
        label = "emblem_spin",
    )

    CosmicBackground {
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
            // Top bar matching screenshot: Coins + Streak | Trophy(dot) + Stats + Settings
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(top = 6.dp, bottom = 8.dp),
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
                        onClick = { onNavigate(AppScreen.SETTINGS) },
                        modifier = Modifier.testTag("nav_settings"),
                    ) {
                        Icon(
                            Icons.Rounded.Settings,
                            contentDescription = AppStrings.settings(lang),
                            tint = TextPrimary,
                            modifier = Modifier.size(23.dp),
                        )
                    }
                }
            }

            // Clean Hero Emblem: rotating neon hexagon + stuck origami blades + NinjaSho icon core (NO overlapping text!)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier.size(196.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width * 0.5f
                        val cy = size.height * 0.5f
                        val r = size.minDimension * 0.30f

                        // Soft volumetric bloom behind hero
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(NeonCyan.copy(alpha = 0.28f), NeonViolet.copy(alpha = 0.14f), Color.Transparent),
                                center = Offset(cx, cy),
                                radius = r * 1.9f,
                            ),
                            radius = r * 1.9f,
                            center = Offset(cx, cy),
                        )
                        // Outer subtle orbital ring
                        drawCircle(
                            color = NeonCyan.copy(alpha = 0.18f),
                            radius = r * 1.56f,
                            center = Offset(cx, cy),
                            style = Stroke(1.6f),
                        )
                        rotate(degrees = spinDeg, pivot = Offset(cx, cy)) {
                            // Orbiting neon energy arcs
                            drawArc(
                                color = NeonCyan.copy(alpha = 0.72f),
                                startAngle = 0f,
                                sweepAngle = 68f,
                                useCenter = false,
                                topLeft = Offset(cx - r * 1.32f, cy - r * 1.32f),
                                size = androidx.compose.ui.geometry.Size(r * 2.64f, r * 2.64f),
                                style = Stroke(3.2f),
                            )
                            drawArc(
                                color = NeonVioletBright.copy(alpha = 0.65f),
                                startAngle = 180f,
                                sweepAngle = 68f,
                                useCenter = false,
                                topLeft = Offset(cx - r * 1.32f, cy - r * 1.32f),
                                size = androidx.compose.ui.geometry.Size(r * 2.64f, r * 2.64f),
                                style = Stroke(3.2f),
                            )
                            // Stuck origami blades
                            rotate(degrees = 26f, pivot = Offset(cx, cy)) {
                                drawOrigamiKnifeAt(cx, cy - r + 14f, r * 0.85f, selectedKnife, pointingUp = false)
                            }
                            rotate(degrees = -104f, pivot = Offset(cx, cy)) {
                                drawOrigamiKnifeAt(cx, cy - r + 14f, r * 0.85f, selectedKnife, pointingUp = false)
                            }
                            rotate(degrees = 152f, pivot = Offset(cx, cy)) {
                                drawOrigamiKnifeAt(cx, cy - r + 14f, r * 0.85f, selectedKnife, pointingUp = false)
                            }
                            // Glowing hexagon armor shell
                            drawPolygon(cx, cy, r * 1.05f, sides = 6, fill = Color.Transparent, stroke = NeonCyan.copy(alpha = 0.28f), strokeWidth = 14f)
                            drawPolygon(cx, cy, r, sides = 6, fill = Color(0xFF0E1B3E), stroke = NeonCyan, strokeWidth = 7f)
                        }
                    }
                    // Centered crisp NinjaSho apple-dagger icon inside the rotating hexagon
                    Image(
                        painter = painterResource(R.drawable.ninjasho_icon),
                        contentDescription = "NinjaSho",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .border(2.dp, NeonCyan.copy(alpha = 0.72f), CircleShape),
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

            Spacer(Modifier.height(10.dp))

            // 3-stat summary bar (BEST | BLADES | TOP LVL)
            GlassCard(
                borderColor = NeonViolet.copy(alpha = 0.42f),
                backgroundColor = Color(0x99231E4A),
                cornerRadius = 22,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp, horizontal = 12.dp),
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

            Spacer(Modifier.height(14.dp))

            // 2×2 Mode Cards matching screenshot colors & typography
            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ModeTileCard(
                    title = if (lang == AppLanguage.FA) "مرحله‌ای" else "LEVELS",
                    subtitle = if (lang == AppLanguage.FA) "نامحدود • مرحله ${AppStrings.num(data.maxLevelReached, lang)}" else "Unlimited • Level ${data.maxLevelReached}",
                    score = data.highScoreLevels,
                    icon = Icons.Rounded.Layers,
                    accent = NeonCyan,
                    borderColor = NeonCyan.copy(alpha = 0.65f),
                    bgColor = Color(0xB8112D4E),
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
                    borderColor = OutlineSubtle.copy(alpha = 0.65f),
                    bgColor = Color(0x991E2440),
                    lang = lang,
                    modifier = Modifier.weight(1f).testTag("mode_endless_card"),
                    onClick = { onPlayMode(GameMode.ENDLESS) },
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ModeTileCard(
                    title = if (lang == AppLanguage.FA) "چالش روزانه" else "DAILY CHALLENGE",
                    subtitle = if (lang == AppLanguage.FA) "سید امروز • $dateTag" else "Global seed • $dateTag",
                    score = data.highScoreDaily,
                    icon = Icons.Rounded.CalendarToday,
                    accent = GoldCoin,
                    borderColor = OutlineSubtle.copy(alpha = 0.65f),
                    bgColor = Color(0x991E2440),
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
                    borderColor = OutlineSubtle.copy(alpha = 0.65f),
                    bgColor = Color(0x991E2440),
                    lang = lang,
                    modifier = Modifier.weight(1f).testTag("mode_time_attack_card"),
                    onClick = { onPlayMode(GameMode.TIME_ATTACK) },
                )
            }

            Spacer(Modifier.height(14.dp))

            // Primary vibrant Cyan → Mint gradient CTA button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .height(60.dp)
                    .testTag("home_play_levels_button")
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.horizontalGradient(listOf(NeonCyan, NeonMint)))
                    .clickable { onPlayMode(GameMode.LEVELS) },
                contentAlignment = Alignment.Center,
            ) {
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
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Gold-bordered ARMORY card
            GlassCard(
                borderColor = GoldCoin.copy(alpha = 0.55f),
                backgroundColor = Color(0x88322E30),
                cornerRadius = 18,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .testTag("nav_shop"),
                onClick = { onNavigate(AppScreen.SHOP) },
            ) {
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
                        modifier = Modifier.size(24.dp),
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

            // Pink-bordered CREATOR & SUPPORT card
            GlassCard(
                borderColor = Color(0xFFF472B6).copy(alpha = 0.5f),
                backgroundColor = Color(0x8830203E),
                cornerRadius = 18,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .testTag("nav_support"),
                onClick = { onNavigate(AppScreen.SUPPORT) },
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
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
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
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = valueColor,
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
    GlassCard(
        modifier = modifier.height(114.dp),
        borderColor = borderColor,
        backgroundColor = bgColor,
        cornerRadius = 18,
        onClick = onClick,
    ) {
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
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                Text(
                    text = AppStrings.num(score, lang),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (score > 0) accent else TextMuted,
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
