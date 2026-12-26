package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AchievementId
import com.example.data.AppLanguage
import com.example.data.PlayerData
import com.example.game.GameRules
import com.example.game.MissionsEngine
import com.example.i18n.AppStrings
import com.example.ui.components.CosmicBackground
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonPillSwitch
import com.example.ui.components.ScreenTopBar
import com.example.ui.theme.AppleCrimson
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMint
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCardHigh
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MissionsScreen(
    data: PlayerData,
    onBack: () -> Unit,
    onClaimDailyBonus: () -> Unit,
    onClaimMission: (String, Int) -> Unit,
    onClaimAchievement: (AchievementId) -> Unit,
) {
    val lang = data.language
    val epochDay = remember { MissionsEngine.currentEpochDay() }
    val missions = remember(epochDay, data) { MissionsEngine.dailyMissionsFor(epochDay, data) }
    val dailyBonusReward = GameRules.dailyLoginReward(data.streakDay)

    CosmicBackground {
        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            ScreenTopBar(AppStrings.missions(lang), lang, onBack, coins = data.coins)
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                item {
                    GlassCard(borderColor = GoldCoin.copy(alpha = 0.6f), backgroundColor = SurfaceCardHigh) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Color(0xFFFF8A4C), modifier = Modifier.size(34.dp))
                                Column {
                                    Text(AppStrings.dailyBonusTitle(lang), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                    Text("${AppStrings.streak(lang)}: ${AppStrings.num(data.streakDay, lang)} ${AppStrings.day(lang)} · +${AppStrings.num(dailyBonusReward, lang)}", style = MaterialTheme.typography.bodyMedium, color = GoldCoin)
                                }
                            }
                            Button(
                                onClick = onClaimDailyBonus,
                                enabled = !data.dailyBonusClaimedToday,
                                colors = ButtonDefaults.buttonColors(containerColor = GoldCoin),
                                modifier = Modifier.testTag("claim_daily_bonus_button"),
                            ) {
                                Text(
                                    text = if (data.dailyBonusClaimedToday) AppStrings.claimed(lang) else AppStrings.claim(lang),
                                    color = Color(0xFF04101C),
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                item {
                    Text(AppStrings.dailyMissionsTitle(lang), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = NeonCyan, modifier = Modifier.padding(top = 6.dp))
                }

                items(missions, key = { it.id }) { m ->
                    val done = m.progress >= m.target
                    GlassCard(borderColor = if (done && !m.claimed) NeonMint else NeonCyan.copy(alpha = 0.35f)) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(AppStrings.missionTitle(m.type, m.target, lang), style = MaterialTheme.typography.titleMedium, color = TextPrimary, modifier = Modifier.weight(1f))
                                Text("+${AppStrings.num(m.rewardCoins, lang)}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = GoldCoin)
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { (m.progress.toFloat() / m.target.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                color = if (done) NeonMint else NeonCyan,
                                trackColor = SurfaceCardHigh,
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("${AppStrings.num(m.progress, lang)} / ${AppStrings.num(m.target, lang)}", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                if (m.claimed) {
                                    Text(AppStrings.claimed(lang), style = MaterialTheme.typography.labelLarge, color = NeonMint)
                                } else if (done) {
                                    Button(onClick = { onClaimMission(m.id, m.rewardCoins) }, colors = ButtonDefaults.buttonColors(containerColor = NeonMint), modifier = Modifier.testTag("claim_mission_${m.id}")) {
                                        Text(AppStrings.claim(lang), color = Color(0xFF04101C), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Text(AppStrings.achievementsTitle(lang), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = NeonViolet, modifier = Modifier.padding(top = 10.dp))
                }

                items(AchievementId.entries, key = { it.name }) { ach ->
                    val progress = MissionsEngine.achievementProgress(ach, data).coerceAtMost(ach.target)
                    val done = progress >= ach.target
                    val claimed = ach.name in data.claimedAchievements
                    GlassCard(borderColor = if (done && !claimed) GoldCoin else NeonViolet.copy(alpha = 0.35f)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = if (claimed || done) GoldCoin else TextMuted, modifier = Modifier.size(28.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(AppStrings.achievementTitle(ach, lang), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                Text(AppStrings.achievementDesc(ach, lang), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                Spacer(Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { (progress.toFloat() / ach.target.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                    color = if (done) GoldCoin else NeonViolet,
                                    trackColor = SurfaceCardHigh,
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                                )
                            }
                            if (claimed) {
                                Text(AppStrings.claimed(lang), style = MaterialTheme.typography.labelMedium, color = NeonMint)
                            } else if (done) {
                                Button(onClick = { onClaimAchievement(ach) }, colors = ButtonDefaults.buttonColors(containerColor = GoldCoin), modifier = Modifier.testTag("claim_ach_${ach.name}")) {
                                    Text("+${AppStrings.num(ach.rewardCoins, lang)}", color = Color(0xFF04101C), fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Text("${AppStrings.num(progress, lang)}/${AppStrings.num(ach.target, lang)}", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatsScreen(data: PlayerData, onBack: () -> Unit) {
    val lang = data.language
    val accuracy = if (data.totalKnivesThrown > 0) (data.totalHits * 100 / data.totalKnivesThrown).coerceIn(0, 100) else 0
    val minutes = data.totalPlayTimeSec / 60

    val statRows = listOf(
        Triple(if (lang == AppLanguage.FA) "رکورد مرحله‌ای" else "Levels Best", AppStrings.num(data.highScoreLevels, lang), NeonCyan),
        Triple(if (lang == AppLanguage.FA) "رکورد بی‌نهایت" else "Endless Best", AppStrings.num(data.highScoreEndless, lang), NeonViolet),
        Triple(if (lang == AppLanguage.FA) "رکورد روزانه" else "Daily Best", AppStrings.num(data.highScoreDaily, lang), GoldCoin),
        Triple(if (lang == AppLanguage.FA) "رکورد زمان‌دار" else "Time Attack Best", AppStrings.num(data.highScoreTimeAttack, lang), AppleCrimson),
        Triple(if (lang == AppLanguage.FA) "بالاترین مرحله" else "Max Level", AppStrings.num(data.maxLevelReached, lang), NeonCyan),
        Triple(if (lang == AppLanguage.FA) "بالاترین کمبو" else "Max Combo", "${AppStrings.num(data.maxCombo, lang)}x", GoldCoin),
        Triple(if (lang == AppLanguage.FA) "دقت پرتاب" else "Accuracy", "${AppStrings.num(accuracy, lang)}%", NeonMint),
        Triple(if (lang == AppLanguage.FA) "کل پرتاب‌ها" else "Knives Thrown", AppStrings.num(data.totalKnivesThrown, lang), TextPrimary),
        Triple(if (lang == AppLanguage.FA) "برخورد موفق" else "Hits Landed", AppStrings.num(data.totalHits, lang), TextPrimary),
        Triple(if (lang == AppLanguage.FA) "پرتاب میلی‌متری" else "Close Calls", AppStrings.num(data.totalCloseCalls, lang), GoldCoin),
        Triple(if (lang == AppLanguage.FA) "اشیای بریده‌شده" else "Props Sliced", AppStrings.num(data.totalPropsSliced, lang), NeonMint),
        Triple(if (lang == AppLanguage.FA) "باس‌های شکست‌خورده" else "Bosses Defeated", AppStrings.num(data.totalBossesDefeated, lang), AppleCrimson),
        Triple(if (lang == AppLanguage.FA) "تیغه‌های بازشده" else "Blades Owned", AppStrings.num(data.ownedKnifeIds.size, lang), NeonViolet),
        Triple(if (lang == AppLanguage.FA) "زمان بازی (دقیقه)" else "Play Time (min)", AppStrings.num(minutes, lang), TextSecondary),
    )

    CosmicBackground {
        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            ScreenTopBar(AppStrings.stats(lang), lang, onBack, coins = data.coins)
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(statRows) { (label, value, color) ->
                    GlassCard {
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(label, style = MaterialTheme.typography.titleMedium, color = TextSecondary)
                            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = color)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    data: PlayerData,
    onBack: () -> Unit,
    onMusicChange: (Boolean) -> Unit,
    onSfxChange: (Boolean) -> Unit,
    onHapticChange: (Boolean) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onResetTutorial: () -> Unit,
    onOpenSupport: () -> Unit,
) {
    val lang = data.language
    CosmicBackground {
        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            ScreenTopBar(AppStrings.settings(lang), lang, onBack)
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f),
            ) {
                // Cyan SOUND EFFECTS card
                item {
                    ColorSettingToggleCard(
                        icon = Icons.Rounded.VolumeUp,
                        title = if (lang == AppLanguage.FA) "افکت‌های صوتی" else "SOUND EFFECTS",
                        subtitle = if (lang == AppLanguage.FA) "صداهای برخورد و رابط کاربری" else "Procedural impact & UI audio",
                        accent = NeonCyan,
                        tintBg = Color(0x8815486A),
                        checked = data.sfxEnabled,
                        tag = "setting_sfx_switch",
                        onCheckedChange = onSfxChange,
                    )
                }
                // Purple AMBIENT MUSIC card
                item {
                    ColorSettingToggleCard(
                        icon = Icons.Rounded.MusicNote,
                        title = if (lang == AppLanguage.FA) "موسیقی متن" else "AMBIENT MUSIC",
                        subtitle = if (lang == AppLanguage.FA) "ضرب‌آهنگ سینث آفلاین" else "Upbeat offline synth pulse",
                        accent = NeonViolet,
                        tintBg = Color(0x882E2664),
                        checked = data.musicEnabled,
                        tag = "setting_music_switch",
                        onCheckedChange = onMusicChange,
                    )
                }
                // Mint Emerald VIBRATION card
                item {
                    ColorSettingToggleCard(
                        icon = Icons.Rounded.Vibration,
                        title = if (lang == AppLanguage.FA) "لرزش (ویبره)" else "VIBRATION",
                        subtitle = if (lang == AppLanguage.FA) "بازخورد لمسی هنگام برخورد" else "Tactile haptics on impact",
                        accent = NeonMint,
                        tintBg = Color(0x8814484B),
                        checked = data.hapticEnabled,
                        tag = "setting_haptic_switch",
                        onCheckedChange = onHapticChange,
                    )
                }
                // LANGUAGE card with dual side-by-side buttons
                item {
                    GlassCard(
                        borderColor = OutlineSubtle.copy(alpha = 0.72f),
                        backgroundColor = Color(0x88262B47),
                        cornerRadius = 22,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Icon(Icons.Rounded.Language, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(26.dp))
                                Column {
                                    Text(
                                        text = if (lang == AppLanguage.FA) "زبان بازی" else "LANGUAGE",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = TextPrimary,
                                    )
                                    Text(
                                        text = if (lang == AppLanguage.FA) "تغییر بین فارسی (RTL) و انگلیسی" else "Switch Persian (RTL) / English",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                LanguageSelectPill(
                                    label = "فارسی",
                                    selected = lang == AppLanguage.FA,
                                    tag = "lang_fa_chip",
                                    modifier = Modifier.weight(1f),
                                    onClick = { onLanguageChange(AppLanguage.FA) },
                                )
                                LanguageSelectPill(
                                    label = "English",
                                    selected = lang == AppLanguage.EN,
                                    tag = "lang_en_chip",
                                    modifier = Modifier.weight(1f),
                                    onClick = { onLanguageChange(AppLanguage.EN) },
                                )
                            }
                        }
                    }
                }
                // REPLAY TUTORIAL card with mint GO
                item {
                    ActionGoCard(
                        icon = Icons.Rounded.School,
                        title = if (lang == AppLanguage.FA) "تکرار آموزش" else "REPLAY TUTORIAL",
                        subtitle = if (lang == AppLanguage.FA) "تمرین زمان‌بندی و قدرت‌ها" else "Practice timing & power-ups",
                        accent = NeonMint,
                        tag = "reset_tutorial_button",
                        goLabel = if (lang == AppLanguage.FA) "شروع" else "GO",
                        onClick = onResetTutorial,
                    )
                }
                // CREATOR & SUPPORT card with rose pink GO
                item {
                    ActionGoCard(
                        icon = Icons.Rounded.SupportAgent,
                        title = if (lang == AppLanguage.FA) "سازنده و پشتیبانی" else "CREATOR & SUPPORT",
                        subtitle = if (lang == AppLanguage.FA) "تلگرام، روبیکا، ربات‌ها و پرامپت‌ها" else "Telegram, Rubika, Bots & Prompts",
                        accent = Color(0xFFFB7185),
                        tag = "settings_support_button",
                        goLabel = if (lang == AppLanguage.FA) "مشاهده" else "GO",
                        onClick = onOpenSupport,
                    )
                }
                item {
                    Spacer(Modifier.height(6.dp))
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(AppStrings.offlineBadge(lang), style = MaterialTheme.typography.labelLarge, color = NeonCyan)
                        Text(AppStrings.madeBy(lang), style = MaterialTheme.typography.labelMedium, color = TextMuted)
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorSettingToggleCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    tintBg: Color,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(listOf(Color(0x99232946), tintBg))
            )
            .border(1.4.dp, if (checked) accent.copy(alpha = 0.8f) else OutlineSubtle, RoundedCornerShape(22.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 18.dp, vertical = 18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            NeonPillSwitch(checked = checked, accent = accent, tag = tag, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun LanguageSelectPill(
    label: String,
    selected: Boolean,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .testTag(tag)
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Color(0x66831843) else Color(0x6636415E))
            .border(1.4.dp, if (selected) Color(0xFFF43F5E) else OutlineSubtle.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = if (selected) Color(0xFFFB7185) else TextPrimary,
        )
    }
}

@Composable
private fun ActionGoCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    tag: String,
    goLabel: String,
    onClick: () -> Unit,
) {
    GlassCard(
        borderColor = OutlineSubtle.copy(alpha = 0.68f),
        backgroundColor = Color(0x88242B48),
        cornerRadius = 22,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().testTag(tag),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            Text(
                text = goLabel,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = accent,
            )
        }
    }
}

@Composable
fun SupportScreen(
    lang: AppLanguage,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val links = listOf(
        Triple(if (lang == AppLanguage.FA) "پشتیبانی تلگرام" else "Telegram Support", AppStrings.LINK_SUPPORT_TELEGRAM, Icons.Rounded.SupportAgent),
        Triple(if (lang == AppLanguage.FA) "پشتیبانی روبیکا" else "Rubika Support", AppStrings.LINK_SUPPORT_RUBIKA, Icons.Rounded.Forum),
        Triple(if (lang == AppLanguage.FA) "کانال تلگرام Dr Force" else "Dr Force Telegram", AppStrings.LINK_CHANNEL_TELEGRAM, Icons.Rounded.Send),
        Triple(if (lang == AppLanguage.FA) "کانال ForcePrompt" else "ForcePrompt Channel", AppStrings.LINK_PROMPT_CHANNEL, Icons.Rounded.Send),
        Triple(if (lang == AppLanguage.FA) "گیت‌هاب Dr Force" else "Dr Force GitHub", AppStrings.LINK_GITHUB, Icons.Rounded.Code),
    )

    CosmicBackground {
        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            ScreenTopBar(AppStrings.supportTitle(lang), lang, onBack)
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(links) { (title, url, icon) ->
                    GlassCard(
                        borderColor = NeonViolet.copy(alpha = 0.45f),
                        onClick = {
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            } catch (_: Throwable) {
                            }
                        },
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Box(
                                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(NeonViolet.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(icon, contentDescription = null, tint = NeonViolet, modifier = Modifier.size(22.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                Text(url, style = MaterialTheme.typography.labelMedium, color = NeonCyan)
                            }
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = title, tint = TextSecondary)
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(16.dp))
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("NinjaSho v1.0", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        Text(AppStrings.madeBy(lang), style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                    }
                }
            }
        }
    }
}
