package com.example.game

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.AppLanguage
import com.example.data.GameMode
import com.example.i18n.AppStrings
import java.io.File
import java.io.FileOutputStream

object ShareCardHelper {
    fun shareResultCard(
        context: Context,
        score: Int,
        bestScore: Int,
        level: Int,
        mode: GameMode,
        coinsEarned: Int,
        maxCombo: Int,
        lang: AppLanguage,
    ) {
        val caption = AppStrings.shareCaption(score, level, mode, lang)
        try {
            val bitmap = renderCardBitmap(context, score, bestScore, level, mode, coinsEarned, maxCombo, lang)
            val cacheDir = File(context.cacheDir, "share_cards").apply { mkdirs() }
            val file = File(cacheDir, "ninjasho_score.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            bitmap.recycle()

            val uri = try {
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            } catch (_: Throwable) {
                null
            }

            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                if (uri != null) {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, caption)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } else {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, caption)
                }
            }
            context.startActivity(Intent.createChooser(sendIntent, AppStrings.shareCard(lang)))
        } catch (_: Throwable) {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, caption)
            }
            try {
                context.startActivity(Intent.createChooser(fallback, AppStrings.shareCard(lang)))
            } catch (_: Throwable) {
            }
        }
    }

    private fun renderCardBitmap(
        context: Context,
        score: Int,
        bestScore: Int,
        level: Int,
        mode: GameMode,
        coinsEarned: Int,
        maxCombo: Int,
        lang: AppLanguage,
    ): Bitmap {
        val w = 1080
        val h = 1350
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(0xFF030011.toInt(), 0xFF140936.toInt(), 0xFF09041D.toInt()),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        // Neon border frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(0xFFA855F7.toInt(), 0xFF38BDF8.toInt(), 0xFFFF3358.toInt()),
                null,
                Shader.TileMode.CLAMP,
            )
        }
        c.drawRoundRect(RectF(42f, 42f, w - 42f, h - 42f), 54f, 54f, framePaint)

        // Draw app icon emblem
        val iconBmp = BitmapFactory.decodeResource(context.resources, R.drawable.ninjasho_icon)
        if (iconBmp != null) {
            val iconSize = 260f
            val left = (w - iconSize) / 2f
            c.drawBitmap(iconBmp, null, RectF(left, 110f, left + iconSize, 110f + iconSize), null)
        }

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFF5F3FF.toInt()
            textAlign = Paint.Align.CENTER
            textSize = 86f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        c.drawText("NinjaSho", w / 2f, 460f, titlePaint)

        val modePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF38BDF8.toInt()
            textAlign = Paint.Align.CENTER
            textSize = 40f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        c.drawText(AppStrings.modeTitle(mode, lang), w / 2f, 530f, modePaint)

        // Score pill card
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1D1142.toInt() }
        c.drawRoundRect(RectF(110f, 600f, w - 110f, 890f), 40f, 40f, cardPaint)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFB8AEE0.toInt()
            textAlign = Paint.Align.CENTER
            textSize = 36f
        }
        c.drawText(AppStrings.scoreLabel(lang), w / 2f, 675f, labelPaint)

        val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            textAlign = Paint.Align.CENTER
            textSize = 148f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        c.drawText(AppStrings.num(score, lang), w / 2f, 830f, scorePaint)

        // Stats row
        val statItems = listOf(
            Pair(AppStrings.bestLabel(lang), AppStrings.num(bestScore, lang)),
            Pair(AppStrings.levelLabel(level, lang), "${AppStrings.num(maxCombo, lang)}x"),
            Pair("+${AppStrings.coins(lang)}", AppStrings.num(coinsEarned, lang)),
        )
        val cellW = (w - 220f) / 3f
        statItems.forEachIndexed { idx, (k, v) ->
            val cx = 110f + cellW * idx + cellW / 2f
            c.drawRoundRect(
                RectF(110f + cellW * idx + 12f, 945f, 110f + cellW * (idx + 1) - 12f, 1120f),
                28f, 28f, cardPaint,
            )
            labelPaint.textSize = 28f
            c.drawText(k, cx, 1005f, labelPaint)
            val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (idx == 2) 0xFFFBBF24.toInt() else 0xFFC084FC.toInt()
                textAlign = Paint.Align.CENTER
                textSize = 52f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            c.drawText(v, cx, 1078f, valPaint)
        }

        // Footer credit
        val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF9F92CC.toInt()
            textAlign = Paint.Align.CENTER
            textSize = 34f
        }
        c.drawText(AppStrings.madeBy(lang), w / 2f, 1235f, footPaint)
        return bmp
    }
}
