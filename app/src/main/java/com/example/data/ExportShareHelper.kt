package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.Color as AndroidColor
import androidx.core.content.FileProvider
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.localizedTitle
import com.example.ui.i18n.stringsFor
import java.io.File
import java.io.FileOutputStream
import kotlin.math.hypot

enum class ExportAspect(val labelTr: String, val widthPx: Int, val heightPx: Int) {
    STORY_9_16("9:16 Hikaye", 1080, 1920),
    SQUARE_1_1("1:1 Kare", 1080, 1080)
}

object ExportShareHelper {

    fun shareTierListImage(
        context: Context,
        title: String,
        username: String,
        rows: List<TierRow>,
        catalogLookup: (String) -> MediaItem?,
        aspect: ExportAspect
    ): Result<Unit> = runCatching {
        val bitmap = renderTierListBitmap(context, title, username, rows, catalogLookup, aspect)
        shareBitmap(context, bitmap, "arsivim_tier_${aspect.name.lowercase()}.png", "$title • Arşivim Tier List")
    }

    fun shareYearRecapImage(
        context: Context,
        username: String,
        totalHours: Int,
        totalCompleted: Int,
        avgRating: Double,
        topGenre: String,
        topTitle: String
    ): Result<Unit> = runCatching {
        val bitmap = renderYearRecapBitmap(username, totalHours, totalCompleted, avgRating, topGenre, topTitle)
        shareBitmap(context, bitmap, "arsivim_yil_ozeti.png", "2026 Arşivim Yıl Özeti")
    }

    fun shareFriendCompatibilityCard(
        context: Context,
        myDisplayName: String,
        myUsername: String,
        friendDisplayName: String,
        friendUsername: String,
        scorePercent: Int,
        archetypeTitle: String,
        topGenres: List<String>,
        sharedCount: Int
    ): Result<Unit> = runCatching {
        val bitmap = renderFriendMatchBitmap(
            myDisplayName = myDisplayName,
            myUsername = myUsername,
            friendDisplayName = friendDisplayName,
            friendUsername = friendUsername,
            scorePercent = scorePercent,
            archetypeTitle = archetypeTitle,
            topGenres = topGenres,
            sharedCount = sharedCount
        )
        shareBitmap(
            context = context,
            bitmap = bitmap,
            fileName = "arsivim_uyum_${myUsername}_${friendUsername}.png",
            shareTitle = "@$myUsername × @$friendUsername • %$scorePercent $archetypeTitle"
        )
    }

    private fun renderFriendMatchBitmap(
        myDisplayName: String,
        myUsername: String,
        friendDisplayName: String,
        friendUsername: String,
        scorePercent: Int,
        archetypeTitle: String,
        topGenres: List<String>,
        sharedCount: Int
    ): Bitmap {
        val width = 1080
        val height = 1350
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(
                    AndroidColor.parseColor("#0B0B14"),
                    AndroidColor.parseColor("#1D1344"),
                    AndroidColor.parseColor("#090910")
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Glowing Aura Ring
        val cx = width / 2f
        val cy = 540f
        val radius = 215f
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 28f
            color = AndroidColor.argb(38, 255, 255, 255)
        }
        val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 28f
            strokeCap = Paint.Cap.ROUND
            shader = LinearGradient(
                cx - radius, cy - radius, cx + radius, cy + radius,
                AndroidColor.parseColor("#7C5CFF"),
                AndroidColor.parseColor("#D9B36C"),
                Shader.TileMode.CLAMP
            )
        }
        val oval = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
        canvas.drawArc(oval, -90f, 360f, false, trackPaint)
        canvas.drawArc(oval, -90f, (scorePercent.coerceIn(0, 100) / 100f) * 360f, false, arcPaint)

        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#D9B36C")
            textSize = 34f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("ARŞİVİM • ZEVK UYUMU", cx, 130f, badgePaint)

        val namesPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 52f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("$myDisplayName  ×  $friendDisplayName", cx, 225f, namesPaint)

        val handlesPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#B6B6D4")
            textSize = 32f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("@$myUsername  •  @$friendUsername", cx, 278f, handlesPaint)

        val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 132f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("%$scorePercent", cx, cy + 44f, scorePaint)

        val archPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#D9B36C")
            textSize = 48f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(archetypeTitle.uppercase(), cx, 855f, archPaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#D5D5EC")
            textSize = 34f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("$sharedCount Ortak Yapım", cx, 925f, subPaint)

        if (topGenres.isNotEmpty()) {
            val genresLine = topGenres.take(4).joinToString("  •  ")
            canvas.drawText(genresLine, cx, 1020f, handlesPaint)
        }

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#8888AA")
            textSize = 28f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("arsivim.app", cx, height - 80f, footerPaint)
        return bmp
    }

    fun shareInviteLink(context: Context, username: String) {
        val text = "Arşivim'de oyun, film ve dizi profilime göz at ve uyum yüzdemizi gör! Kullanıcı adım: @$username • https://arsivim.app/u/$username"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Arşivim Davet Linkini Paylaş"))
    }

    private fun shareBitmap(context: Context, bitmap: Bitmap, fileName: String, shareTitle: String) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, fileName)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, shareTitle)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, shareTitle))
    }

    private fun renderTierListBitmap(
        context: Context,
        title: String,
        username: String,
        rows: List<TierRow>,
        catalogLookup: (String) -> MediaItem?,
        aspect: ExportAspect
    ): Bitmap {
        val w = aspect.widthPx
        val h = aspect.heightPx
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        // Cinematic dark obsidian + subtle electric violet ambient glow
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(
                    AndroidColor.parseColor("#0B0B10"),
                    AndroidColor.parseColor("#141126"),
                    AndroidColor.parseColor("#0B0B10")
                ),
                floatArrayOf(0f, 0.45f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        val pad = 56f
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#F5F5FA")
            textSize = if (aspect == ExportAspect.STORY_9_16) 66f else 54f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#A28BFF")
            textSize = 30f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        val headerY = if (aspect == ExportAspect.STORY_9_16) 160f else 104f
        canvas.drawText("ARŞİVİM TIER LIST", pad, headerY - 58f, subPaint)
        canvas.drawText(title.take(28), pad, headerY + 8f, titlePaint)

        val contentTop = headerY + 64f
        val footerHeight = 120f
        val availableHeight = h - contentTop - footerHeight - 24f
        val rowCount = rows.size.coerceAtLeast(1)
        val rowGap = 18f
        val rowHeight = ((availableHeight - (rowGap * (rowCount - 1))) / rowCount).coerceIn(115f, 260f)

        val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#161622")
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#2A2A3E")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }

        rows.forEachIndexed { idx, row ->
            val top = contentTop + idx * (rowHeight + rowGap)
            val rowRect = RectF(pad, top, w - pad, top + rowHeight)
            canvas.drawRoundRect(rowRect, 24f, 24f, cardBgPaint)
            canvas.drawRoundRect(rowRect, 24f, 24f, borderPaint)

            // Tier Badge Left Pill
            val badgeWidth = 112f
            val badgeRect = RectF(pad, top, pad + badgeWidth, top + rowHeight)
            val tierColorInt = runCatching { AndroidColor.parseColor(row.colorHex) }
                .getOrDefault(AndroidColor.parseColor("#7C5CFF"))
            val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = tierColorInt }
            canvas.drawRoundRect(badgeRect, 24f, 24f, badgePaint)

            val tierTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.parseColor("#0B0B10")
                textSize = 52f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val fm = tierTextPaint.fontMetrics
            val textCenterY = top + rowHeight / 2f - (fm.ascent + fm.descent) / 2f
            canvas.drawText(row.label.take(3), pad + badgeWidth / 2f, textCenterY, tierTextPaint)

            // Draw up to 6 poster thumbnails per row
            val thumbH = rowHeight - 28f
            val thumbW = (thumbH * 2f / 3f).coerceAtMost(132f)
            var cursorX = pad + badgeWidth + 22f
            row.itemIds.take(6).forEach { mediaId ->
                if (cursorX + thumbW > w - pad - 12f) return@forEach
                val item = catalogLookup(mediaId)
                val dest = RectF(cursorX, top + 14f, cursorX + thumbW, top + 14f + thumbH)
                drawExportPosterTile(context, canvas, item, dest)
                cursorX += thumbW + 14f
            }
        }

        // Branded signature footer
        val footerY = h - 54f
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#A0A0B8")
            textSize = 28f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("@$username  •  arsivim.app", pad, footerY, brandPaint)

        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.parseColor("#7C5CFF") }
        val pillRect = RectF(w - pad - 210f, footerY - 40f, w - pad, footerY + 14f)
        canvas.drawRoundRect(pillRect, 28f, 28f, pillPaint)
        val pillText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 26f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("ARŞİVİM", pillRect.centerX(), footerY - 5f, pillText)

        return bmp
    }

    private fun drawExportPosterTile(
        context: Context,
        canvas: Canvas,
        item: MediaItem?,
        dest: RectF
    ) {
        val accent = runCatching { AndroidColor.parseColor(item?.accentHex ?: "#7C5CFF") }
            .getOrDefault(AndroidColor.parseColor("#7C5CFF"))
        val secondary = runCatching { AndroidColor.parseColor(item?.secondaryHex ?: "#1B1B28") }
            .getOrDefault(AndroidColor.parseColor("#1B1B28"))

        val saveCount = canvas.save()
        val clipPath = android.graphics.Path().apply {
            addRoundRect(dest, 16f, 16f, android.graphics.Path.Direction.CW)
        }
        canvas.clipPath(clipPath)

        val drawableRes = item?.posterDrawableRes
        if (drawableRes != null) {
            val decoded = BitmapFactory.decodeResource(context.resources, drawableRes)
            if (decoded != null) {
                canvas.drawBitmap(decoded, null, dest, Paint(Paint.FILTER_BITMAP_FLAG))
            }
        } else {
            val grad = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    dest.left, dest.top, dest.right, dest.bottom,
                    accent, secondary, Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(dest, grad)
        }

        // Bottom vignette + short title
        val vignette = Paint().apply {
            shader = LinearGradient(
                0f, dest.centerY(), 0f, dest.bottom,
                AndroidColor.TRANSPARENT, AndroidColor.parseColor("#DD0B0B10"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(dest, vignette)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val shortTitle = (item?.title ?: "").take(11)
        canvas.drawText(shortTitle, dest.left + 8f, dest.bottom - 12f, labelPaint)
        canvas.restoreToCount(saveCount)
    }

    private fun renderYearRecapBitmap(
        username: String,
        totalHours: Int,
        totalCompleted: Int,
        avgRating: Double,
        topGenre: String,
        topTitle: String
    ): Bitmap {
        val w = 1080
        val h = 1920
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(
                    AndroidColor.parseColor("#0B0B10"),
                    AndroidColor.parseColor("#2A1B5E"),
                    AndroidColor.parseColor("#0B0B10")
                ),
                floatArrayOf(0f, 0.4f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        val pad = 80f
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#A28BFF")
            textSize = 36f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val heroPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 160f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#C8C8DC")
            textSize = 44f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        canvas.drawText("ARŞİVİM • 2026 YIL ÖZETİ", pad, 190f, accentPaint)
        canvas.drawText("${totalHours} SA", pad, 420f, heroPaint)
        canvas.drawText("oyun, film ve dizi evreninde geçirildi.", pad, 500f, labelPaint)

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.parseColor("#22FFFFFF") }
        val cards = listOf(
            "TAMAMLANAN İÇERİK" to "$totalCompleted yapım",
            "ORTALAMA PUANIN" to String.format("%.1f / 10", avgRating),
            "FAVORİ TÜRÜN" to topGenre,
            "YILIN BAŞYAPITI" to topTitle
        )
        cards.forEachIndexed { i, (k, v) ->
            val top = 640f + i * 240f
            val rect = RectF(pad, top, w - pad, top + 195f)
            canvas.drawRoundRect(rect, 32f, 32f, cardPaint)
            canvas.drawText(k, pad + 42f, top + 68f, accentPaint.apply { textSize = 28f })
            val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.WHITE
                textSize = 54f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            canvas.drawText(v.take(24), pad + 42f, top + 144f, valPaint)
        }

        val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#A0A0B8")
            textSize = 34f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("@$username • Arşivim", pad, h - 100f, footPaint)
        return bmp
    }
}
