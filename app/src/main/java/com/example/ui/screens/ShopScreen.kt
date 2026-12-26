package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.OrigamiKnife
import com.example.data.PlayerData
import com.example.data.PowerUpType
import com.example.data.TargetSkin
import com.example.game.OrigamiKnifeCatalog
import com.example.i18n.AppStrings
import com.example.ui.components.CosmicBackground
import com.example.ui.components.GlassCard
import com.example.ui.components.OrigamiKnifePreview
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
import kotlinx.coroutines.launch

@Composable
fun ShopScreen(
    data: PlayerData,
    onBack: () -> Unit,
    onBuyOrEquipKnife: (String) -> Unit,
    onBuyOrEquipSkin: (TargetSkin) -> Unit,
    onBuyPowerUp: (PowerUpType) -> Unit,
) {
    val lang = data.language
    var selectedTab by remember { mutableIntStateOf(0) }
    var showOwnedOnly by remember { mutableStateOf(false) }
    var loadedKnifeCount by remember { mutableIntStateOf(30) }
    var previewKnifeId by remember(data.selectedKnifeId) { mutableStateOf(data.selectedKnifeId) }

    var dragAngle by remember { mutableFloatStateOf(90f) }
    val spinAnim = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
        ) {
            ScreenTopBar(
                title = if (lang == AppLanguage.FA) "زرادخانه" else "ARMORY",
                lang = lang,
                onBack = onBack,
                coins = data.coins,
            )

            // Interactive 360° Drag & Tap Showcase Card (matches screenshot!)
            val previewKnife = remember(previewKnifeId) { OrigamiKnifeCatalog.getKnifeById(previewKnifeId) }
            val rarityLabel = (if (lang == AppLanguage.FA) previewKnife.rarity.labelFa else previewKnife.rarity.labelEn).uppercase()
            val rarityColor = Color(previewKnife.rarity.colorHex)

            GlassCard(
                borderColor = OutlineSubtle.copy(alpha = 0.72f),
                backgroundColor = Color(0x88242B48),
                cornerRadius = 24,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .height(198.dp)
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { _, dragAmount ->
                            dragAngle += dragAmount * 0.85f
                        }
                    }
                    .clickable {
                        scope.launch {
                            spinAnim.snapTo(0f)
                            spinAnim.animateTo(360f, animationSpec = tween(680, easing = FastOutSlowInEasing))
                        }
                    },
            ) {
                // Subtle orbital circle + sparkle dots behind knife
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.42f
                    val r = size.minDimension * 0.36f
                    drawCircle(Color.White.copy(alpha = 0.14f), r, Offset(cx, cy), style = Stroke(1.6f))
                    drawCircle(Color.White.copy(alpha = 0.25f), 3f, Offset(cx - r * 0.75f, cy - r * 0.35f))
                    drawCircle(Color.White.copy(alpha = 0.35f), 3.5f, Offset(cx + r * 0.65f, cy - r * 0.55f))
                    drawCircle(Color.White.copy(alpha = 0.25f), 2.8f, Offset(cx + r * 0.52f, cy + r * 0.62f))
                }
                Column(
                    modifier = Modifier.fillMaxSize().padding(vertical = 12.dp, horizontal = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    OrigamiKnifePreview(
                        knife = previewKnife,
                        rotationDeg = dragAngle + spinAnim.value,
                        modifier = Modifier.size(116.dp),
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = if (lang == AppLanguage.FA) previewKnife.nameFa else previewKnife.nameEn,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = TextPrimary,
                            )
                            Text(
                                text = rarityLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextSecondary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x553B486B))
                                    .border(1.dp, rarityColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = if (lang == AppLanguage.FA) {
                                "برای چرخش ۳۶۰° بکشید • برای چرخاندن ضربه بزنید"
                            } else {
                                "DRAG TO ROTATE 360° • TAP TO SPIN"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
                            color = TextMuted,
                        )
                    }
                }
            }

            // 3 Rounded Pill Tabs (ORIGAMI KNIVES | TARGETS | BOOSTS)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ShopPillTab(
                    label = if (lang == AppLanguage.FA) "تیغه‌ها" else "ORIGAMI KNIVES",
                    selected = selectedTab == 0,
                    accent = NeonCyan,
                    tag = "shop_tab_blades",
                    modifier = Modifier.weight(1.25f),
                    onClick = { selectedTab = 0 },
                )
                ShopPillTab(
                    label = if (lang == AppLanguage.FA) "هدف‌ها" else "TARGETS",
                    selected = selectedTab == 1,
                    accent = NeonCyan,
                    tag = "shop_tab_targets",
                    modifier = Modifier.weight(0.95f),
                    onClick = { selectedTab = 1 },
                )
                ShopPillTab(
                    label = if (lang == AppLanguage.FA) "قدرت‌ها" else "BOOSTS",
                    selected = selectedTab == 2,
                    accent = NeonCyan,
                    tag = "shop_tab_powers",
                    modifier = Modifier.weight(0.85f),
                    onClick = { selectedTab = 2 },
                )
            }

            when (selectedTab) {
                0 -> {
                    val allKnives = remember(loadedKnifeCount) { OrigamiKnifeCatalog.getRange(0, loadedKnifeCount) }
                    val filtered = remember(allKnives, showOwnedOnly, data.ownedKnifeIds) {
                        if (showOwnedOnly) allKnives.filter { it.id in data.ownedKnifeIds || it.price == 0 } else allKnives
                    }

                    // Filter row: ALL | OWNED (n)  .....  SHOWN: 30 / ∞
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterPillChip(
                                label = if (lang == AppLanguage.FA) "همه" else "ALL",
                                selected = !showOwnedOnly,
                                tag = "shop_filter_all",
                                onClick = { showOwnedOnly = false },
                            )
                            FilterPillChip(
                                label = if (lang == AppLanguage.FA) {
                                    "دارم (${AppStrings.num(data.ownedKnifeIds.size, lang)})"
                                } else {
                                    "OWNED (${data.ownedKnifeIds.size})"
                                },
                                selected = showOwnedOnly,
                                tag = "shop_filter_owned",
                                onClick = { showOwnedOnly = true },
                            )
                        }
                        Text(
                            text = if (lang == AppLanguage.FA) {
                                "نمایش: ${AppStrings.num(filtered.size, lang)} / ∞"
                            } else {
                                "SHOWN: ${filtered.size} / ∞"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = GoldCoin,
                        )
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        items(filtered, key = { it.id }) { knife ->
                            KnifeRowCard(
                                knife = knife,
                                isOwned = knife.id in data.ownedKnifeIds || knife.price == 0,
                                isEquipped = knife.id == data.selectedKnifeId,
                                isPreviewed = knife.id == previewKnifeId,
                                lang = lang,
                                onSelect = { previewKnifeId = knife.id },
                                onAction = {
                                    previewKnifeId = knife.id
                                    onBuyOrEquipKnife(knife.id)
                                },
                            )
                        }
                        if (!showOwnedOnly) {
                            item {
                                OutlinedButton(
                                    onClick = { loadedKnifeCount += 24 },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                        .height(50.dp)
                                        .testTag("shop_load_more_button"),
                                ) {
                                    Text(
                                        text = AppStrings.loadMore24(lang),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = NeonCyan,
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        items(TargetSkin.entries, key = { it.id }) { skin ->
                            val isOwned = skin.id in data.ownedTargetSkins || skin.price == 0
                            val isEquipped = skin.id == data.selectedTargetSkin
                            GlassCard(
                                borderColor = if (isEquipped) NeonMint else Color(skin.ringHex).copy(alpha = 0.55f),
                                onClick = { onBuyOrEquipSkin(skin) },
                                modifier = Modifier.testTag("shop_skin_${skin.id}"),
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Canvas(modifier = Modifier.size(72.dp)) {
                                        val c = Offset(size.width / 2f, size.height / 2f)
                                        drawCircle(Color(skin.coreHex), size.minDimension * 0.42f, c)
                                        drawCircle(Color(skin.ringHex), size.minDimension * 0.42f, c, style = Stroke(8f))
                                        drawCircle(Color(skin.accentHex), size.minDimension * 0.16f, c)
                                    }
                                    Text(
                                        text = if (lang == AppLanguage.FA) skin.nameFa else skin.nameEn,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = when {
                                            isEquipped -> AppStrings.equipped(lang)
                                            isOwned -> AppStrings.equip(lang)
                                            else -> "${AppStrings.num(skin.price, lang)} ${AppStrings.coins(lang)}"
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (isEquipped) NeonMint else if (isOwned) NeonCyan else GoldCoin,
                                    )
                                }
                            }
                        }
                    }
                }

                2 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        items(PowerUpType.entries, key = { it.id }) { power ->
                            val count = if (power == PowerUpType.SLOW_MO) data.slowMoCount else data.shieldCount
                            val accent = if (power == PowerUpType.SLOW_MO) NeonCyan else NeonMint
                            GlassCard(
                                borderColor = accent.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth().testTag("shop_power_${power.id}"),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(accent.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = if (power == PowerUpType.SLOW_MO) Icons.Rounded.HourglassTop else Icons.Rounded.Shield,
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(28.dp),
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (lang == AppLanguage.FA) power.nameFa else power.nameEn,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = TextPrimary,
                                        )
                                        Text(
                                            text = AppStrings.powerDesc(power.id, lang),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary,
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "${AppStrings.owned(lang)}: ${AppStrings.num(count, lang)}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = accent,
                                        )
                                    }
                                    Button(
                                        onClick = { onBuyPowerUp(power) },
                                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                                        modifier = Modifier.testTag("shop_buy_${power.id}"),
                                    ) {
                                        Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = Color(0xFF04101C), modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            AppStrings.num(power.price, lang),
                                            color = Color(0xFF04101C),
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopPillTab(
    label: String,
    selected: Boolean,
    accent: Color,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .testTag(tag)
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Color(0xAA16344E) else Color(0x881A223D))
            .border(if (selected) 1.6.dp else 1.dp, if (selected) accent else OutlineSubtle.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = if (selected) accent else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun FilterPillChip(
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .testTag(tag)
            .height(36.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) Color(0xAA16344E) else Color(0x771E2640))
            .border(1.2.dp, if (selected) NeonCyan else OutlineSubtle.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = if (selected) NeonCyan else TextSecondary,
        )
    }
}

@Composable
private fun KnifeRowCard(
    knife: OrigamiKnife,
    isOwned: Boolean,
    isEquipped: Boolean,
    isPreviewed: Boolean,
    lang: AppLanguage,
    onSelect: () -> Unit,
    onAction: () -> Unit,
) {
    val rarityColor = Color(knife.rarity.colorHex)
    val rarityLabel = (if (lang == AppLanguage.FA) knife.rarity.labelFa else knife.rarity.labelEn).uppercase()
    val craftDesc = remember(knife, lang) {
        OrigamiKnifeCatalog.craftDetails(knife, lang == AppLanguage.FA)
    }

    GlassCard(
        borderColor = when {
            isPreviewed -> Color(0xFF94A3B8)
            isEquipped -> NeonMint.copy(alpha = 0.7f)
            else -> OutlineSubtle.copy(alpha = 0.62f)
        },
        backgroundColor = if (isPreviewed) SurfaceCardHigh else Color(0xAA202845),
        cornerRadius = 18,
        onClick = onSelect,
        modifier = Modifier.fillMaxWidth().testTag("knife_card_${knife.index}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OrigamiKnifePreview(
                knife = knife,
                rotationDeg = 0f,
                modifier = Modifier.size(56.dp),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = if (lang == AppLanguage.FA) knife.nameFa else knife.nameEn,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = rarityLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (knife.rarity.name == "COMMON") TextSecondary else rarityColor,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(rarityColor.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                    Text(
                        text = "#${AppStrings.num(knife.index + 1, lang)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextMuted,
                    )
                }
                Text(
                    text = craftDesc,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Right Action Pill Button (matches screenshot: UNEQUIP / EQUIP / Lock + price)
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        when {
                            isEquipped -> Color(0x557F1D48)
                            isOwned -> NeonCyan.copy(alpha = 0.22f)
                            else -> Color(0x663B486B)
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = when {
                            isEquipped -> AppleCrimson.copy(alpha = 0.65f)
                            isOwned -> NeonCyan.copy(alpha = 0.6f)
                            else -> Color.Transparent
                        },
                        shape = RoundedCornerShape(12.dp),
                    )
                    .clickable(onClick = onAction)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    when {
                        isEquipped -> {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = Color(0xFFFB7185), modifier = Modifier.size(14.dp))
                            Text(
                                text = if (lang == AppLanguage.FA) "فعال" else "EQUIPPED",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color(0xFFFB7185),
                            )
                        }
                        isOwned -> {
                            Text(
                                text = AppStrings.equip(lang).uppercase(),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = NeonCyan,
                            )
                        }
                        else -> {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                            Text(
                                text = AppStrings.num(knife.price, lang),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = TextPrimary,
                            )
                        }
                    }
                }
            }
        }
    }
}
