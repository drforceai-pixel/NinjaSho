package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.OrigamiKnife
import com.example.i18n.AppStrings
import com.example.ui.canvas.drawOrigamiKnifeAt
import com.example.ui.theme.DeepPurpleBg
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VoidBg

@Composable
fun CosmicBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF060B1E), DeepPurpleBg, Color(0xFF0A1028), VoidBg),
                )
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Top-right cyan/teal nebula bloom
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonCyan.copy(alpha = 0.24f), NeonCyan.copy(alpha = 0.06f), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.16f),
                    radius = size.width * 0.78f,
                ),
                radius = size.width * 0.78f,
                center = Offset(size.width * 0.88f, size.height * 0.16f),
            )
            // Mid/lower-left magenta-violet nebula bloom
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF9333EA).copy(alpha = 0.24f), Color(0xFFBE185D).copy(alpha = 0.08f), Color.Transparent),
                    center = Offset(size.width * 0.16f, size.height * 0.74f),
                    radius = size.width * 0.85f,
                ),
                radius = size.width * 0.85f,
                center = Offset(size.width * 0.16f, size.height * 0.74f),
            )
            // Soft purple upper-left glow for depth
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonViolet.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width * 0.20f, size.height * 0.28f),
                    radius = size.width * 0.62f,
                ),
                radius = size.width * 0.62f,
                center = Offset(size.width * 0.20f, size.height * 0.28f),
            )
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = OutlineSubtle.copy(alpha = 0.75f),
    backgroundColor: Color = SurfaceCard,
    cornerRadius: Int = 20,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius.dp)
    val base = modifier
        .clip(shape)
        .background(backgroundColor)
        .border(1.2.dp, borderColor, shape)
    Box(
        modifier = if (onClick != null) base.clickable(onClick = onClick) else base,
        content = content,
    )
}

@Composable
fun CoinPill(
    coins: Int,
    lang: AppLanguage,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .height(38.dp)
            .clip(CircleShape)
            .background(Color(0x991E2438))
            .border(1.2.dp, GoldCoin.copy(alpha = 0.55f), CircleShape)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(horizontal = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.MonetizationOn,
            contentDescription = AppStrings.coins(lang),
            tint = GoldCoin,
            modifier = Modifier.size(19.dp),
        )
        Text(
            text = AppStrings.num(coins, lang),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = TextPrimary,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
fun StreakPill(
    streakDay: Int,
    lang: AppLanguage,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .height(38.dp)
            .clip(CircleShape)
            .background(Color(0x883A1C3A))
            .border(1.2.dp, Color(0xFFF43F5E).copy(alpha = 0.5f), CircleShape)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.LocalFireDepartment,
            contentDescription = AppStrings.streak(lang),
            tint = Color(0xFFFB7185),
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = if (lang == AppLanguage.FA) "${AppStrings.num(streakDay, lang)} روز" else "${streakDay}D STREAK",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = TextPrimary,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
fun ScreenTopBar(
    title: String,
    lang: AppLanguage,
    onBack: () -> Unit,
    coins: Int? = null,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .testTag("top_bar_back"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = AppStrings.back(lang),
                tint = TextPrimary,
                modifier = Modifier.size(25.dp),
            )
        }
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.Center),
        )
        if (coins != null) {
            CoinPill(
                coins = coins,
                lang = lang,
                modifier = Modifier.align(Alignment.CenterEnd),
            )
        } else {
            Spacer(Modifier.width(48.dp).align(Alignment.CenterEnd))
        }
    }
}

@Composable
fun NeonPillSwitch(
    checked: Boolean,
    accent: Color,
    tag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) accent.copy(alpha = 0.25f) else Color(0x401E293B),
        label = "switch_track",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 24.dp else 4.dp,
        animationSpec = spring(dampingRatio = 0.72f),
        label = "switch_thumb",
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) accent else Color(0xFF475569),
        label = "switch_border",
    )
    Box(
        modifier = Modifier
            .testTag(tag)
            .width(54.dp)
            .height(30.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(1.4.dp, borderColor, CircleShape)
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(22.dp)
                .clip(CircleShape)
                .background(if (checked) accent else Color(0xFF64748B)),
        )
    }
}

@Composable
fun OrigamiKnifePreview(
    knife: OrigamiKnife,
    rotationDeg: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val len = size.minDimension * 0.74f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(knife.glowColorHex).copy(alpha = 0.28f), Color.Transparent),
                center = Offset(cx, cy),
                radius = size.minDimension * 0.46f,
            ),
            radius = size.minDimension * 0.46f,
            center = Offset(cx, cy),
        )
        rotate(degrees = rotationDeg, pivot = Offset(cx, cy)) {
            drawOrigamiKnifeAt(
                cx = cx,
                tipY = cy - len * 0.5f,
                length = len,
                knife = knife,
                pointingUp = true,
            )
        }
    }
}
