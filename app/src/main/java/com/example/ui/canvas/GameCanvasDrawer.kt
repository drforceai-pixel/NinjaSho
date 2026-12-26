package com.example.ui.canvas

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import com.example.data.BossShape
import com.example.data.OrigamiKnife
import com.example.data.TargetPropType
import com.example.data.TargetSkin
import com.example.game.GameSimulationBuffer
import com.example.game.OrigamiKnifeCatalog
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val sharedTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    textAlign = Paint.Align.CENTER
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
}

private val bladePathCache = Path()
private val bladeFacetPathCache = Path()
private val shapePathCache = Path()
private val dashedAimEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 12f), 0f)
private val dashedRingEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 10f), 0f)

// Pre-allocated cosmic parallax dust coordinates (zero GC allocation per frame)
private const val AMBIENT_DOT_COUNT = 34
private val ambientDotsX = FloatArray(AMBIENT_DOT_COUNT) { ((it * 37 + 13) % 100) / 100f }
private val ambientDotsY = FloatArray(AMBIENT_DOT_COUNT) { ((it * 61 + 29) % 100) / 100f }
private val ambientDotsR = FloatArray(AMBIENT_DOT_COUNT) { 1.8f + (it % 4) * 1.1f }
private val ambientDotsSpeed = FloatArray(AMBIENT_DOT_COUNT) { 0.018f + (it % 5) * 0.008f }

fun DrawScope.drawNinjaShoPlayfield(
    sim: GameSimulationBuffer,
    selectedKnife: OrigamiKnife,
    targetSkin: TargetSkin,
    shieldActive: Boolean,
    slowMoActive: Boolean,
    knivesRemaining: Int,
) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val baseCy = h * 0.355f
    val cy = baseCy - sim.targetRecoil
    val radius = (w.coerceAtMost(h) * 0.205f).coerceIn(130f, 235f)
    val launchY = h * 0.82f
    val tAnim = sim.stageTimeSec

    // Drifting ambient cosmic energy dust for rich alive depth
    for (i in 0 until AMBIENT_DOT_COUNT) {
        val driftY = ((ambientDotsY[i] - tAnim * ambientDotsSpeed[i]) % 1f).let { if (it < 0f) it + 1f else it }
        val driftX = ambientDotsX[i] + sin(tAnim * 0.6f + i) * 0.012f
        val dotColor = if (i % 3 == 0) Color(0xFF22D3EE) else if (i % 3 == 1) Color(0xFFA855F7) else Color(0xFF2EE59D)
        val twinkle = 0.22f + 0.32f * (0.5f + 0.5f * sin(tAnim * 2.2f + i * 1.3f))
        drawCircle(
            color = dotColor.copy(alpha = twinkle),
            radius = ambientDotsR[i],
            center = Offset(driftX * w, driftY * h),
        )
    }

    // Subtle full-screen impact flash on slice/clear
    if (sim.targetFlash > 0.35f) {
        drawRect(
            color = Color(selectedKnife.glowColorHex).copy(alpha = (sim.targetFlash - 0.35f) * 0.14f),
        )
    }

    // Screen shake offset
    val sx: Float
    val sy: Float
    if (sim.shakeTimer > 0f) {
        val m = sim.shakeMagnitude * (sim.shakeTimer / 0.35f).coerceIn(0f, 1f)
        sx = sin(tAnim * 97f + sim.shakeTimer * 180f) * m
        sy = cos(tAnim * 113f + sim.shakeTimer * 210f) * m
    } else {
        sx = 0f
        sy = 0f
    }

    translate(left = sx, top = sy) {
        val auraColor = when {
            slowMoActive -> Color(0xFF22D3EE)
            shieldActive -> Color(0xFF2EE59D)
            sim.bossShape != BossShape.NONE -> Color(0xFFF43F5E)
            else -> Color(0xFF22D3EE)
        }

        // Rich multi-layer volumetric bloom behind target
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(auraColor.copy(alpha = 0.34f), auraColor.copy(alpha = 0.10f), Color.Transparent),
                center = Offset(cx, baseCy),
                radius = radius * 2.45f,
            ),
            radius = radius * 2.45f,
            center = Offset(cx, baseCy),
        )

        // Concentric orbital guide rings + rotating neon energy arcs
        drawCircle(
            color = auraColor.copy(alpha = 0.18f),
            radius = radius * 1.48f,
            center = Offset(cx, baseCy),
            style = Stroke(width = 1.8f),
        )
        drawCircle(
            color = auraColor.copy(alpha = 0.14f),
            radius = radius * 1.98f,
            center = Offset(cx, baseCy),
            style = Stroke(width = 1.5f, pathEffect = dashedRingEffect),
        )
        rotate(degrees = -tAnim * 24f, pivot = Offset(cx, baseCy)) {
            val arcR = radius * 1.36f
            drawArc(
                color = auraColor.copy(alpha = 0.45f),
                startAngle = 0f,
                sweepAngle = 58f,
                useCenter = false,
                topLeft = Offset(cx - arcR, baseCy - arcR),
                size = Size(arcR * 2f, arcR * 2f),
                style = Stroke(width = 3.2f),
            )
            drawArc(
                color = Color(0xFFA855F7).copy(alpha = 0.42f),
                startAngle = 180f,
                sweepAngle = 58f,
                useCenter = false,
                topLeft = Offset(cx - arcR, baseCy - arcR),
                size = Size(arcR * 2f, arcR * 2f),
                style = Stroke(width = 3.2f),
            )
        }

        // Slow Mo frosted time-dilation pulse ring
        if (slowMoActive) {
            val pulse = (tAnim * 1.5f) % 1f
            drawCircle(
                color = Color(0xFF38BDF8).copy(alpha = (1f - pulse) * 0.48f),
                radius = radius * (1.1f + pulse * 1.2f),
                center = Offset(cx, baseCy),
                style = Stroke(width = 4f),
            )
        }

        // Vertical glowing dashed trajectory aiming guide line
        if (!sim.isStageClearing && !sim.isDefeatAnimating && knivesRemaining > 0) {
            drawLine(
                color = Color(selectedKnife.glowColorHex).copy(alpha = 0.36f),
                start = Offset(cx, baseCy + radius + 14f),
                end = Offset(cx, launchY - radius * 0.44f),
                strokeWidth = 2.4f,
                pathEffect = dashedAimEffect,
            )
            // Subtle target impact reticle dot right beneath rim
            val pulseR = 6f + sin(tAnim * 8f) * 2f
            drawCircle(
                color = Color(selectedKnife.glowColorHex).copy(alpha = 0.55f),
                radius = pulseR,
                center = Offset(cx, baseCy + radius + 6f),
            )
        }

        // Shockwaves
        for (i in sim.shockwaves.indices) {
            val sw = sim.shockwaves[i]
            if (!sw.active) continue
            val alpha = (sw.life / sw.maxLife).coerceIn(0f, 1f)
            drawCircle(
                color = Color(sw.colorHex).copy(alpha = alpha * 0.92f),
                radius = sw.radius,
                center = Offset(sw.x, sw.y),
                style = Stroke(width = 3f + alpha * 9f),
            )
        }

        if (sim.targetVisible) {
            // 1. Stuck & obstacle blades behind target rim
            for (i in sim.blades.indices) {
                val b = sim.blades[i]
                if (!b.active) continue
                val worldDeg = b.angleDeg + sim.targetAngleDeg
                rotate(degrees = worldDeg, pivot = Offset(cx, cy)) {
                    val bladeLength = radius * 0.80f
                    if (b.isObstacle) {
                        drawObstacleBlade(cx, cy - radius - bladeLength * 0.72f, bladeLength)
                    } else {
                        val k = OrigamiKnifeCatalog.getKnifeById(b.knifeId)
                        drawOrigamiKnifeAt(
                            cx = cx,
                            tipY = cy - radius + 18f,
                            length = bladeLength,
                            knife = k,
                            pointingUp = false,
                        )
                    }
                }
            }

            // 2. Attached fruits / props with soft translucent neon circle backing
            for (i in sim.props.indices) {
                val p = sim.props[i]
                if (!p.active) continue
                val worldDeg = p.currentAngleDeg + sim.targetAngleDeg
                rotate(degrees = worldDeg, pivot = Offset(cx, cy)) {
                    val propDist = radius + 24f * p.type.scale + p.bobOffset
                    drawTargetProp(
                        cx = cx,
                        cy = cy - propDist,
                        type = p.type,
                        cracked = p.hp < p.maxHp,
                        flash = p.hitFlash,
                    )
                }
            }

            // 3. Rotating Target Disc / Boss Shape
            rotate(degrees = sim.targetAngleDeg, pivot = Offset(cx, cy)) {
                if (sim.bossShape != BossShape.NONE) {
                    drawBossTarget(cx, cy, radius, sim.bossShape, targetSkin, sim.targetFlash)
                } else {
                    drawSkinTarget(cx, cy, radius, targetSkin, sim.targetFlash)
                }
            }

            // 4. Spinning emerald hexagonal Shield barrier
            if (shieldActive) {
                rotate(degrees = -tAnim * 42f, pivot = Offset(cx, cy)) {
                    drawPolygon(
                        cx = cx,
                        cy = cy,
                        radius = radius + 26f,
                        sides = 6,
                        fill = Color(0xFF2EE59D).copy(alpha = 0.08f),
                        stroke = Color(0xFF2EE59D).copy(alpha = 0.88f),
                        strokeWidth = 4.5f,
                    )
                }
            }
        }

        // Flying knife with bright comet trail or ready knife with subtle launch pad glow
        val impactTipY = cy + radius - 14f
        val knifeLength = radius * 0.88f
        if (sim.knifeInFlight) {
            val t = sim.knifeFlightProgress.coerceIn(0f, 1f)
            val eased = t * t * (1.28f - 0.28f * t)
            val currTipY = launchY + (impactTipY - launchY) * eased
            drawLine(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.9f), Color(selectedKnife.trailColorHex).copy(alpha = 0.72f), Color.Transparent),
                    startY = currTipY + 14f,
                    endY = currTipY + knifeLength * 1.9f,
                ),
                start = Offset(cx, currTipY + 14f),
                end = Offset(cx, currTipY + knifeLength * 1.9f),
                strokeWidth = 11f,
            )
            drawOrigamiKnifeAt(cx, currTipY, knifeLength, selectedKnife, pointingUp = true)
        } else if (knivesRemaining > 0 && !sim.isStageClearing && !sim.isDefeatAnimating) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(selectedKnife.glowColorHex).copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(cx, launchY),
                    radius = knifeLength * 0.65f,
                ),
                radius = knifeLength * 0.65f,
                center = Offset(cx, launchY),
            )
            val bobY = sin(tAnim * 4.5f) * 4f
            drawOrigamiKnifeAt(cx, launchY - knifeLength * 0.42f + bobY, knifeLength, selectedKnife, pointingUp = true)
        }

        // Fruit slice halves
        for (i in sim.fruitHalves.indices) {
            val fh = sim.fruitHalves[i]
            if (!fh.active) continue
            val alpha = (fh.life / fh.maxLife).coerceIn(0f, 1f)
            rotate(degrees = fh.rotation, pivot = Offset(fh.x, fh.y)) {
                drawArc(
                    color = Color(fh.colorHex).copy(alpha = alpha),
                    startAngle = if (fh.isLeft) 90f else -90f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(fh.x - fh.radius, fh.y - fh.radius),
                    size = Size(fh.radius * 2f, fh.radius * 2f),
                )
                drawArc(
                    color = Color(fh.innerHex).copy(alpha = alpha * 0.9f),
                    startAngle = if (fh.isLeft) 90f else -90f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(fh.x - fh.radius * 0.7f, fh.y - fh.radius * 0.7f),
                    size = Size(fh.radius * 1.4f, fh.radius * 1.4f),
                )
            }
        }

        // Target shatter shards
        for (i in sim.shards.indices) {
            val sh = sim.shards[i]
            if (!sh.active) continue
            val alpha = (sh.life / sh.maxLife).coerceIn(0f, 1f)
            rotate(degrees = sh.rotation, pivot = Offset(sh.x, sh.y)) {
                shapePathCache.reset()
                shapePathCache.moveTo(sh.x, sh.y - sh.size * 0.6f)
                shapePathCache.lineTo(sh.x + sh.size * 0.55f, sh.y + sh.size * 0.4f)
                shapePathCache.lineTo(sh.x - sh.size * 0.48f, sh.y + sh.size * 0.5f)
                shapePathCache.close()
                drawPath(shapePathCache, color = Color(sh.colorHex).copy(alpha = alpha))
                drawPath(shapePathCache, color = Color.White.copy(alpha = alpha * 0.55f), style = Stroke(2f))
            }
        }

        // Particles
        for (i in sim.particles.indices) {
            val p = sim.particles[i]
            if (!p.active) continue
            val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
            rotate(degrees = p.rotation, pivot = Offset(p.x, p.y)) {
                drawRect(
                    color = Color(p.colorHex).copy(alpha = alpha),
                    topLeft = Offset(p.x - p.size * 0.5f, p.y - p.size * 0.5f),
                    size = Size(p.size, p.size * 1.35f),
                )
            }
        }

        // Floating callouts
        val nc = drawContext.canvas.nativeCanvas
        for (i in sim.callouts.indices) {
            val c = sim.callouts[i]
            if (!c.active) continue
            val alpha = (c.life / c.maxLife).coerceIn(0f, 1f)
            val argb = (c.colorHex and 0x00FFFFFFL) or ((alpha * 255).toLong() shl 24)
            sharedTextPaint.color = argb.toInt()
            sharedTextPaint.textSize = (38f * c.scale)
            sharedTextPaint.setShadowLayer(12f, 0f, 0f, ((alpha * 200).toInt() shl 24))
            nc.drawText(c.text, c.x, c.y, sharedTextPaint)
        }
    }
}

private fun DrawScope.drawSkinTarget(
    cx: Float,
    cy: Float,
    radius: Float,
    skin: TargetSkin,
    flash: Float,
) {
    val ring = if (skin == TargetSkin.MONOLITH) Color(0xFF22E4FF) else Color(skin.ringHex)
    val accent = if (skin == TargetSkin.MONOLITH) Color(0xFF38BDF8) else Color(skin.accentHex)
    val body = if (skin == TargetSkin.MONOLITH) Color(0xFF101F44) else Color(skin.coreHex)

    // Outer neon cyan glow ring
    drawCircle(
        color = ring.copy(alpha = 0.25f),
        radius = radius + 6f,
        center = Offset(cx, cy),
        style = Stroke(width = 16f),
    )
    drawCircle(color = body, radius = radius, center = Offset(cx, cy))
    drawCircle(color = ring, radius = radius, center = Offset(cx, cy), style = Stroke(width = 11f))

    // Inner segmented radial turbine disc (matches game & home screenshots!)
    val innerR = radius * 0.64f
    drawCircle(
        color = accent.copy(alpha = 0.22f),
        radius = innerR,
        center = Offset(cx, cy),
    )
    drawCircle(
        color = accent.copy(alpha = 0.65f),
        radius = innerR,
        center = Offset(cx, cy),
        style = Stroke(width = 3.5f),
    )
    val spokes = when (skin) {
        TargetSkin.CHRONO_DIAL -> 12
        TargetSkin.CORONA -> 8
        TargetSkin.ORBITAL -> 3
        else -> 6
    }
    for (k in 0 until spokes) {
        val a = (k * 360f / spokes) * PI / 180.0
        drawLine(
            color = accent.copy(alpha = 0.55f),
            start = Offset(cx + cos(a).toFloat() * radius * 0.26f, cy + sin(a).toFloat() * radius * 0.26f),
            end = Offset(cx + cos(a).toFloat() * innerR, cy + sin(a).toFloat() * innerR),
            strokeWidth = 3f,
        )
    }

    // Center white core with crisp cyan ring
    drawCircle(color = Color(0xFF0A142E), radius = radius * 0.24f, center = Offset(cx, cy))
    drawCircle(color = ring, radius = radius * 0.24f, center = Offset(cx, cy), style = Stroke(width = 4.5f))
    drawCircle(color = Color.White, radius = radius * 0.10f, center = Offset(cx, cy))

    if (flash > 0.01f) {
        drawCircle(color = Color.White.copy(alpha = flash * 0.35f), radius = radius, center = Offset(cx, cy))
    }
}

private fun DrawScope.drawBossTarget(
    cx: Float,
    cy: Float,
    radius: Float,
    shape: BossShape,
    skin: TargetSkin,
    flash: Float,
) {
    val core = Color(0xFF1D0D30)
    val rim = Color(0xFFF43F5E)
    val accent = Color(skin.accentHex)
    when (shape) {
        BossShape.HEX_CORE -> {
            drawPolygon(cx, cy, radius * 1.04f, sides = 6, fill = core, stroke = Color(0xFF22E4FF), strokeWidth = 11f)
            drawPolygon(cx, cy, radius * 0.68f, sides = 6, fill = Color(0xFF111A3A), stroke = rim, strokeWidth = 4f)
        }
        BossShape.SAW_GEAR -> {
            drawStarGear(cx, cy, radius * 1.08f, radius * 0.86f, teeth = 10, fill = core, stroke = rim)
            drawCircle(accent, radius * 0.56f, Offset(cx, cy), style = Stroke(5f))
        }
        BossShape.PRISM_CROSS -> {
            drawPolygon(cx, cy, radius * 1.05f, sides = 4, fill = core, stroke = Color(0xFFA855F7), strokeWidth = 10f)
            rotate(degrees = 45f, pivot = Offset(cx, cy)) {
                drawPolygon(cx, cy, radius * 0.94f, sides = 4, fill = Color.Transparent, stroke = rim, strokeWidth = 6f)
            }
        }
        BossShape.VOID_TURBINE -> {
            drawStarGear(cx, cy, radius * 1.10f, radius * 0.82f, teeth = 8, fill = Color(0xFF0A0D22), stroke = Color(0xFF22D3EE))
            drawPolygon(cx, cy, radius * 0.62f, sides = 8, fill = core, stroke = rim, strokeWidth = 6f)
        }
        BossShape.NONE -> drawSkinTarget(cx, cy, radius, skin, flash)
    }
    drawCircle(rim, radius * 0.22f, Offset(cx, cy))
    drawCircle(Color.White.copy(alpha = 0.9f), radius * 0.08f, Offset(cx, cy))
    if (flash > 0.01f) {
        drawCircle(Color.White.copy(alpha = flash * 0.42f), radius, Offset(cx, cy))
    }
}

fun DrawScope.drawPolygon(
    cx: Float,
    cy: Float,
    radius: Float,
    sides: Int,
    fill: Color,
    stroke: Color,
    strokeWidth: Float,
) {
    shapePathCache.reset()
    val step = (2.0 * PI) / sides
    val startOffset = -PI / 2.0 + step / 2.0
    for (i in 0 until sides) {
        val a = startOffset + i * step
        val px = cx + (cos(a) * radius).toFloat()
        val py = cy + (sin(a) * radius).toFloat()
        if (i == 0) shapePathCache.moveTo(px, py) else shapePathCache.lineTo(px, py)
    }
    shapePathCache.close()
    if (fill != Color.Transparent) drawPath(shapePathCache, color = fill)
    if (strokeWidth > 0f && stroke != Color.Transparent) {
        drawPath(shapePathCache, color = stroke, style = Stroke(width = strokeWidth))
    }
}

private fun DrawScope.drawStarGear(
    cx: Float,
    cy: Float,
    outerR: Float,
    innerR: Float,
    teeth: Int,
    fill: Color,
    stroke: Color,
) {
    shapePathCache.reset()
    val pts = teeth * 2
    val step = (2.0 * PI) / pts
    for (i in 0 until pts) {
        val r = if (i % 2 == 0) outerR else innerR
        val a = -PI / 2.0 + i * step
        val px = cx + (cos(a) * r).toFloat()
        val py = cy + (sin(a) * r).toFloat()
        if (i == 0) shapePathCache.moveTo(px, py) else shapePathCache.lineTo(px, py)
    }
    shapePathCache.close()
    drawPath(shapePathCache, color = fill)
    drawPath(shapePathCache, color = stroke, style = Stroke(width = 7f))
}

/**
 * Hollow glowing coral-red obstacle blade matching the game screenshot.
 */
private fun DrawScope.drawObstacleBlade(cx: Float, topY: Float, length: Float) {
    val hw = length * 0.085f
    bladePathCache.reset()
    bladePathCache.moveTo(cx, topY)
    bladePathCache.lineTo(cx + hw * 1.15f, topY + length * 0.16f)
    bladePathCache.lineTo(cx + hw * 0.85f, topY + length * 0.56f)
    bladePathCache.lineTo(cx + hw * 1.1f, topY + length * 0.88f)
    bladePathCache.lineTo(cx - hw * 1.1f, topY + length * 0.88f)
    bladePathCache.lineTo(cx - hw * 0.85f, topY + length * 0.56f)
    bladePathCache.lineTo(cx - hw * 1.15f, topY + length * 0.16f)
    bladePathCache.close()
    drawPath(bladePathCache, color = Color(0xFF45141A).copy(alpha = 0.85f))
    drawPath(bladePathCache, color = Color(0xFFF87171), style = Stroke(width = 4.2f))
}

/**
 * Distinct multi-style origami blade drawer (Crane dagger, Sakura zigzag, Mist diamond kite, Lotus twin-tail lance).
 */
fun DrawScope.drawOrigamiKnifeAt(
    cx: Float,
    tipY: Float,
    length: Float,
    knife: OrigamiKnife,
    pointingUp: Boolean,
) {
    val dir = if (pointingUp) 1f else -1f
    val primary = Color(knife.primaryColorHex)
    val secondary = Color(knife.secondaryColorHex)
    val glow = Color(knife.glowColorHex)

    when (knife.bladeStyle % 4) {
        // Style 2: Mist Spire — sleek diamond kite silhouette
        2 -> {
            val midY = tipY + dir * length * 0.44f
            val tailY = tipY + dir * length * 0.88f
            val hw = length * 0.22f
            bladePathCache.reset()
            bladePathCache.moveTo(cx, tipY)
            bladePathCache.lineTo(cx - hw, midY)
            bladePathCache.lineTo(cx, tailY)
            bladePathCache.close()

            bladeFacetPathCache.reset()
            bladeFacetPathCache.moveTo(cx, tipY)
            bladeFacetPathCache.lineTo(cx + hw, midY)
            bladeFacetPathCache.lineTo(cx, tailY)
            bladeFacetPathCache.close()

            drawPath(bladePathCache, color = primary)
            drawPath(bladeFacetPathCache, color = secondary)
            drawPath(bladePathCache, color = Color.White.copy(alpha = 0.85f), style = Stroke(2f))
            drawPath(bladeFacetPathCache, color = Color.White.copy(alpha = 0.6f), style = Stroke(2f))
            drawLine(Color.White, Offset(cx, tipY), Offset(cx, tipY + dir * length), strokeWidth = 2.4f)
        }
        // Style 3: Lotus Lance — sharp arrowhead with forked twin-tail wings
        3 -> {
            val hw = length * 0.20f
            val wingY = tipY + dir * length * 0.56f
            val baseY = tipY + dir * length * 0.44f
            val tailY = tipY + dir * length * 0.96f
            bladePathCache.reset()
            bladePathCache.moveTo(cx, tipY)
            bladePathCache.lineTo(cx - hw, wingY)
            bladePathCache.lineTo(cx - hw * 0.28f, baseY)
            bladePathCache.lineTo(cx, tipY + dir * length * 0.68f)
            bladePathCache.close()

            bladeFacetPathCache.reset()
            bladeFacetPathCache.moveTo(cx, tipY)
            bladeFacetPathCache.lineTo(cx + hw, wingY)
            bladeFacetPathCache.lineTo(cx + hw * 0.28f, baseY)
            bladeFacetPathCache.lineTo(cx, tipY + dir * length * 0.68f)
            bladeFacetPathCache.close()

            drawPath(bladePathCache, color = primary)
            drawPath(bladeFacetPathCache, color = secondary)
            drawPath(bladePathCache, color = Color.White.copy(alpha = 0.85f), style = Stroke(2f))
            drawPath(bladeFacetPathCache, color = Color.White.copy(alpha = 0.85f), style = Stroke(2f))
            // Forked lotus tail
            drawLine(glow, Offset(cx, tipY + dir * length * 0.64f), Offset(cx - hw * 0.5f, tailY), strokeWidth = 4f)
            drawLine(glow, Offset(cx, tipY + dir * length * 0.64f), Offset(cx + hw * 0.5f, tailY), strokeWidth = 4f)
        }
        // Styles 0 & 1: Classic Crane Origami / Sakura Fang faceted blade
        else -> {
            val bladeLen = length * 0.66f
            val handleLen = length * 0.30f
            val halfWidth = length * 0.145f

            bladePathCache.reset()
            bladePathCache.moveTo(cx, tipY)
            bladePathCache.lineTo(cx - halfWidth, tipY + dir * bladeLen * 0.28f)
            bladePathCache.lineTo(cx - halfWidth * 0.88f, tipY + dir * bladeLen)
            bladePathCache.lineTo(cx, tipY + dir * bladeLen)
            bladePathCache.close()

            bladeFacetPathCache.reset()
            bladeFacetPathCache.moveTo(cx, tipY)
            bladeFacetPathCache.lineTo(cx + halfWidth, tipY + dir * bladeLen * 0.28f)
            bladeFacetPathCache.lineTo(cx + halfWidth * 0.88f, tipY + dir * bladeLen)
            bladeFacetPathCache.lineTo(cx, tipY + dir * bladeLen)
            bladeFacetPathCache.close()

            drawPath(bladePathCache, color = glow.copy(alpha = 0.26f), style = Stroke(width = 7f))
            drawPath(bladeFacetPathCache, color = glow.copy(alpha = 0.26f), style = Stroke(width = 7f))
            drawPath(bladePathCache, color = primary)
            drawPath(bladeFacetPathCache, color = secondary)
            drawPath(bladePathCache, color = Color.White.copy(alpha = 0.72f), style = Stroke(1.8f))
            drawPath(bladeFacetPathCache, color = glow.copy(alpha = 0.85f), style = Stroke(1.8f))

            if (knife.bladeStyle % 4 == 1) {
                // Zigzag origami rib line
                val z1 = tipY + dir * bladeLen * 0.25f
                val z2 = tipY + dir * bladeLen * 0.48f
                val z3 = tipY + dir * bladeLen * 0.72f
                drawLine(Color.White.copy(alpha = 0.88f), Offset(cx, tipY + dir * 4f), Offset(cx - halfWidth * 0.35f, z1), 2.2f)
                drawLine(Color.White.copy(alpha = 0.88f), Offset(cx - halfWidth * 0.35f, z1), Offset(cx + halfWidth * 0.35f, z2), 2.2f)
                drawLine(Color.White.copy(alpha = 0.88f), Offset(cx + halfWidth * 0.35f, z2), Offset(cx, z3), 2.2f)
            } else {
                drawLine(Color.White.copy(alpha = 0.9f), Offset(cx, tipY + dir * 2f), Offset(cx, tipY + dir * bladeLen), 2f)
            }

            // Crossguard & slotted grip handle
            val guardY = tipY + dir * bladeLen
            val guardW = halfWidth * 1.48f
            drawLine(glow, Offset(cx - guardW, guardY), Offset(cx + guardW, guardY), 5.5f)
            val handleStart = if (pointingUp) guardY else guardY - handleLen
            drawRoundRect(
                color = Color(0xFF0E2A38),
                topLeft = Offset(cx - halfWidth * 0.42f, handleStart),
                size = Size(halfWidth * 0.84f, handleLen),
                cornerRadius = CornerRadius(6f, 6f),
            )
            drawRoundRect(
                color = glow.copy(alpha = 0.9f),
                topLeft = Offset(cx - halfWidth * 0.42f, handleStart),
                size = Size(halfWidth * 0.84f, handleLen),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(2f),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.8f),
                radius = halfWidth * 0.22f,
                center = Offset(cx, handleStart + handleLen * 0.65f),
            )
        }
    }
}

/**
 * Draw horizontal miniature origami blade icon for bottom-left ammo rack.
 */
fun DrawScope.drawHorizontalMiniBlade(color: Color) {
    val w = size.width
    val cy = size.height * 0.5f
    bladePathCache.reset()
    bladePathCache.moveTo(w * 0.96f, cy)
    bladePathCache.lineTo(w * 0.68f, cy - size.height * 0.26f)
    bladePathCache.lineTo(w * 0.22f, cy - size.height * 0.22f)
    bladePathCache.lineTo(w * 0.22f, cy + size.height * 0.22f)
    bladePathCache.lineTo(w * 0.68f, cy + size.height * 0.26f)
    bladePathCache.close()
    drawPath(bladePathCache, color = color)
    drawLine(color, Offset(w * 0.22f, cy - size.height * 0.42f), Offset(w * 0.22f, cy + size.height * 0.42f), 2.5f)
    drawLine(color, Offset(w * 0.02f, cy), Offset(w * 0.22f, cy), 3.2f)
}

private fun DrawScope.drawTargetProp(
    cx: Float,
    cy: Float,
    type: TargetPropType,
    cracked: Boolean,
    flash: Float,
) {
    val r = 20f * type.scale
    val primary = Color(type.primaryColorHex)
    val secondary = Color(type.secondaryColorHex)
    val accent = Color(type.accentColorHex)

    // Soft translucent halo disc behind fruit (matches screenshot strawberry/grape look)
    drawCircle(primary.copy(alpha = 0.28f), r * 1.55f, Offset(cx, cy))

    when (type) {
        TargetPropType.WOOD_CRATE -> {
            drawRoundRect(primary, Offset(cx - r, cy - r), Size(r * 2, r * 2), CornerRadius(6f, 6f))
            drawRoundRect(secondary, Offset(cx - r, cy - r), Size(r * 2, r * 2), CornerRadius(6f, 6f), style = Stroke(3.5f))
            drawLine(accent, Offset(cx - r * 0.75f, cy - r * 0.75f), Offset(cx + r * 0.75f, cy + r * 0.75f), 3f)
            drawLine(accent, Offset(cx + r * 0.75f, cy - r * 0.75f), Offset(cx - r * 0.75f, cy + r * 0.75f), 3f)
        }
        TargetPropType.CRYSTAL_CORE -> {
            drawPolygon(cx, cy, r * 1.15f, sides = 6, fill = primary, stroke = accent, strokeWidth = 3.5f)
            drawPolygon(cx, cy, r * 0.65f, sides = 6, fill = secondary, stroke = Color.White, strokeWidth = 1.8f)
        }
        TargetPropType.GRAPE -> {
            val br = r * 0.34f
            for (row in 0..2) {
                val count = 3 - row
                for (c in 0 until count) {
                    val ox = (c - (count - 1) / 2f) * br * 1.65f
                    val oy = (row - 1) * br * 1.45f
                    drawCircle(primary, br, Offset(cx + ox, cy + oy))
                    drawCircle(Color(0xFFC084FC), br * 0.4f, Offset(cx + ox - br * 0.25f, cy + oy - br * 0.25f))
                }
            }
        }
        TargetPropType.STRAWBERRY -> {
            drawCircle(primary, r * 0.92f, Offset(cx, cy + 2f))
            drawCircle(Color(0xFFFDE047), 2.5f, Offset(cx - 6f, cy + 2f))
            drawCircle(Color(0xFFFDE047), 2.5f, Offset(cx + 6f, cy + 2f))
            drawCircle(Color(0xFFFDE047), 2.5f, Offset(cx, cy + 10f))
            drawOval(accent, Offset(cx - 8f, cy - r * 0.95f), Size(16f, 8f))
        }
        TargetPropType.WATERMELON -> {
            drawCircle(primary, r, Offset(cx, cy))
            drawCircle(secondary, r * 0.74f, Offset(cx, cy))
            drawCircle(accent, 2.5f, Offset(cx - 5f, cy - 3f))
            drawCircle(accent, 2.5f, Offset(cx + 5f, cy + 4f))
        }
        TargetPropType.APPLE -> {
            drawCircle(primary, r, Offset(cx, cy))
            drawCircle(Color.White.copy(alpha = 0.35f), r * 0.26f, Offset(cx - r * 0.32f, cy - r * 0.28f))
            drawOval(accent, Offset(cx + 1f, cy - r - 6f), Size(11f, 6f))
        }
        else -> {
            drawCircle(primary, r, Offset(cx, cy))
            drawCircle(secondary.copy(alpha = 0.5f), r * 0.65f, Offset(cx - r * 0.15f, cy - r * 0.15f))
            drawCircle(accent, r * 0.18f, Offset(cx, cy - r * 0.85f))
        }
    }

    if (cracked) {
        drawLine(Color.White, Offset(cx - r * 0.5f, cy - r * 0.4f), Offset(cx + 3f, cy + 2f), 3f)
        drawLine(Color.White, Offset(cx + 3f, cy + 2f), Offset(cx + r * 0.45f, cy + r * 0.55f), 2.5f)
    }
    if (flash > 0.01f) {
        drawCircle(Color.White.copy(alpha = flash * 0.65f), r, Offset(cx, cy))
    }
}
