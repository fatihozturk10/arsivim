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

    fun shareTasteGalaxyImage(
        context: Context,
        username: String,
        friendDisplayName: String?,
        friendUsername: String?,
        analysis: GalaxyAnalysis,
        aspect: ExportAspect,
        language: AppLanguage
    ): Result<Unit> = runCatching {
        val bitmap = renderTasteGalaxyBitmap(
            username = username,
            friendDisplayName = friendDisplayName,
            friendUsername = friendUsername,
            analysis = analysis,
            aspect = aspect,
            language = language
        )
        val suffix = if (friendUsername != null) "${username}_x_${friendUsername}" else username
        val shareCaption = if (friendUsername != null) {
            "@$username × @$friendUsername • Zevk Galaksisi (%${analysis.overlapPercent})"
        } else {
            "@$username • Zevk Galaksisi • Arşivim"
        }
        shareBitmap(
            context = context,
            bitmap = bitmap,
            fileName = "arsivim_galaxy_${suffix}_${aspect.name.lowercase()}.png",
            shareTitle = shareCaption
        )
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

    private fun renderTasteGalaxyBitmap(
        username: String,
        friendDisplayName: String?,
        friendUsername: String?,
        analysis: GalaxyAnalysis,
        aspect: ExportAspect,
        language: AppLanguage
    ): Bitmap {
        val w = aspect.widthPx
        val h = aspect.heightPx
        val isStory = aspect == ExportAspect.STORY_9_16
        val strings = stringsFor(language)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        // 1. Deep Obsidian Cosmic Background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(
                    AndroidColor.parseColor("#05050C"),
                    AndroidColor.parseColor("#110D29"),
                    AndroidColor.parseColor("#070611")
                ),
                floatArrayOf(0f, 0.45f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        // Ambient starfield speckles
        val specklePaint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until 90) {
            val sx = (((i * 73 + 29) % 101) / 101f) * w
            val sy = (((i * 47 + 61) % 97) / 97f) * h
            val r = 1.2f + (i % 4) * 0.7f
            specklePaint.color = AndroidColor.argb(55 + (i * 19) % 95, 235, 235, 255)
            canvas.drawCircle(sx, sy, r, specklePaint)
        }

        val pad = 64f
        val isOverlay = friendUsername != null

        // 2. Top Header
        val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#A78BFA")
            textSize = if (isStory) 30f else 24f
            letterSpacing = 0.14f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = if (isStory) 62f else 48f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#B6B6D8")
            textSize = if (isStory) 30f else 24f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        val topTag = when (language) {
            AppLanguage.TR -> "ARŞİVİM • ZEVK GALAKSİSİ"
            AppLanguage.EN -> "ARŞİVİM • TASTE GALAXY"
            AppLanguage.DE -> "ARŞİVİM • GESCHMACKS-GALAXIE"
        }
        val headerTop = if (isStory) 110f else 74f
        canvas.drawText(topTag, pad, headerTop, tagPaint)

        val mainTitle = if (isOverlay) {
            "@$username × @$friendUsername"
        } else {
            analysis.dominantQuadrant.archetypeTitle(language)
        }
        canvas.drawText(mainTitle.take(28), pad, headerTop + (if (isStory) 76f else 58f), titlePaint)

        val subLine = if (isOverlay) {
            when (language) {
                AppLanguage.TR -> "%${analysis.overlapPercent} Ortak Uyum  •  ${analysis.sharedStars.size} Ortak Yıldız  •  ${analysis.unchartedStars.size} Keşfedilmemiş Ada"
                AppLanguage.EN -> "${analysis.overlapPercent}% Match  •  ${analysis.sharedStars.size} Shared Stars  •  ${analysis.unchartedStars.size} Uncharted Stars"
                AppLanguage.DE -> "${analysis.overlapPercent}% Match  •  ${analysis.sharedStars.size} Gemeinsam  •  ${analysis.unchartedStars.size} Unentdeckt"
            }
        } else {
            when (language) {
                AppLanguage.TR -> "@$username  •  ${analysis.myStars.size} Yıldız  •  Ton × Tempo Haritası"
                AppLanguage.EN -> "@$username  •  ${analysis.myStars.size} Stars  •  Tone × Pace Map"
                AppLanguage.DE -> "@$username  •  ${analysis.myStars.size} Sterne  •  Ton × Tempo-Karte"
            }
        }
        canvas.drawText(subLine, pad, headerTop + (if (isStory) 124f else 94f), subPaint)

        // 3. Framed Astronomical Map Box
        val mapTop = if (isStory) 290f else 208f
        val mapHeight = if (isStory) 1060f else 620f
        val mapRect = RectF(pad, mapTop, w - pad, mapTop + mapHeight)

        val mapBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                mapRect.centerX(), mapRect.centerY(), mapRect.width() * 0.65f,
                intArrayOf(
                    AndroidColor.parseColor("#161233"),
                    AndroidColor.parseColor("#0A0918"),
                    AndroidColor.parseColor("#06060E")
                ),
                floatArrayOf(0f, 0.58f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(mapRect, 40f, 40f, mapBgPaint)

        val mapBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.argb(46, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
        }
        canvas.drawRoundRect(mapRect, 40f, 40f, mapBorderPaint)

        val saveCount = canvas.save()
        val clipPath = android.graphics.Path().apply {
            addRoundRect(mapRect, 40f, 40f, android.graphics.Path.Direction.CW)
        }
        canvas.clipPath(clipPath)

        val innerPad = if (isStory) 88f else 66f
        val innerW = mapRect.width() - innerPad * 2f
        val innerH = mapRect.height() - innerPad * 2f
        fun toMapX(tx: Float) = mapRect.left + innerPad + tx * innerW
        fun toMapY(py: Float) = mapRect.top + innerPad + (1f - py) * innerH

        // Concentric radar rings + axes
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.argb(26, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        val maxR = minOf(innerW, innerH) * 0.52f
        listOf(0.32f, 0.64f, 0.96f).forEach { ratio ->
            canvas.drawCircle(mapRect.centerX(), mapRect.centerY(), maxR * ratio, ringPaint)
        }
        val axisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.argb(42, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 2f
            pathEffect = DashPathEffect(floatArrayOf(12f, 12f), 0f)
        }
        canvas.drawLine(mapRect.left + 26f, mapRect.centerY(), mapRect.right - 26f, mapRect.centerY(), axisPaint)
        canvas.drawLine(mapRect.centerX(), mapRect.top + 26f, mapRect.centerX(), mapRect.bottom - 26f, axisPaint)

        // Nebula clouds
        val nebRadius = minOf(innerW, innerH) * 0.24f
        val nebPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        analysis.myStars.forEach { star ->
            val cx = toMapX(star.toneX)
            val cy = toMapY(star.paceY)
            val r = nebRadius * (0.8f + star.weight * 0.22f)
            nebPaint.shader = RadialGradient(
                cx, cy, r,
                intArrayOf(AndroidColor.argb(72, 139, 110, 255), AndroidColor.TRANSPARENT),
                null, Shader.TileMode.CLAMP
            )
            canvas.drawCircle(cx, cy, r, nebPaint)
        }
        if (isOverlay) {
            analysis.friendStars.forEach { star ->
                val cx = toMapX(star.toneX)
                val cy = toMapY(star.paceY)
                val r = nebRadius * (0.82f + star.weight * 0.22f)
                nebPaint.shader = RadialGradient(
                    cx, cy, r,
                    intArrayOf(AndroidColor.argb(66, 34, 211, 238), AndroidColor.TRANSPARENT),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cx, cy, r, nebPaint)
            }
            analysis.sharedStars.forEach { star ->
                val cx = toMapX(star.toneX)
                val cy = toMapY(star.paceY)
                val r = nebRadius * 0.72f
                nebPaint.shader = RadialGradient(
                    cx, cy, r,
                    intArrayOf(AndroidColor.argb(88, 255, 200, 87), AndroidColor.TRANSPARENT),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cx, cy, r, nebPaint)
            }

            // Uncharted Island Dashed Orbital Rings
            val islandStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.argb(170, 34, 211, 238)
                style = Paint.Style.STROKE
                strokeWidth = 3f
                pathEffect = DashPathEffect(floatArrayOf(16f, 10f), 0f)
            }
            analysis.unchartedIslands.forEach { island ->
                val cx = toMapX(island.centerX)
                val cy = toMapY(island.centerY)
                val ir = island.radius * minOf(innerW, innerH)
                canvas.drawCircle(cx, cy, ir, islandStroke)
            }
        }

        // Constellation lines
        val linkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
        analysis.links.forEach { link ->
            linkPaint.color = when (link.ownership) {
                StarOwnership.SHARED -> AndroidColor.argb(150, 255, 200, 87)
                StarOwnership.FRIEND_ONLY -> AndroidColor.argb(105, 34, 211, 238)
                StarOwnership.MINE_ONLY -> AndroidColor.argb(105, 148, 120, 255)
            }
            linkPaint.strokeWidth = if (link.ownership == StarOwnership.SHARED) 3.2f else 2.2f
            canvas.drawLine(toMapX(link.fromX), toMapY(link.fromY), toMapX(link.toX), toMapY(link.toY), linkPaint)
        }

        // Stars + collision-checked labels
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val starLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = if (isStory) 24f else 19f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val placedLabels = mutableListOf<Pair<Float, Float>>()

        analysis.stars.sortedByDescending {
            (if (it.ownership == StarOwnership.SHARED) 10f else 0f) + it.weight
        }.forEach { star ->
            val sx = toMapX(star.toneX)
            val sy = toMapY(star.paceY)
            val baseR = (if (isStory) 9f else 7.5f) + star.weight * 5f
            val coreHex = when (star.ownership) {
                StarOwnership.SHARED -> "#FFC857"
                StarOwnership.FRIEND_ONLY -> "#22D3EE"
                StarOwnership.MINE_ONLY -> "#8B6EFF"
            }
            val col = AndroidColor.parseColor(coreHex)
            // Glow
            starPaint.shader = RadialGradient(
                sx, sy, baseR * 2.6f,
                intArrayOf(AndroidColor.argb(155, AndroidColor.red(col), AndroidColor.green(col), AndroidColor.blue(col)), AndroidColor.TRANSPARENT),
                null, Shader.TileMode.CLAMP
            )
            canvas.drawCircle(sx, sy, baseR * 2.6f, starPaint)
            starPaint.shader = null
            starPaint.color = col
            canvas.drawCircle(sx, sy, baseR, starPaint)
            starPaint.color = AndroidColor.WHITE
            canvas.drawCircle(sx, sy, baseR * 0.45f, starPaint)

            val ly = sy + baseR + (if (isStory) 28f else 22f)
            val minSep = if (isStory) 115f else 95f
            val collides = placedLabels.any { (px, py) -> hypot(px - sx, (py - ly) * 2.0f) < minSep }
            if (!collides) {
                placedLabels.add(sx to ly)
                starLabelPaint.color = when (star.ownership) {
                    StarOwnership.SHARED -> AndroidColor.parseColor("#FFE49E")
                    StarOwnership.FRIEND_ONLY -> AndroidColor.parseColor("#99F0FF")
                    StarOwnership.MINE_ONLY -> AndroidColor.parseColor("#E2DAFF")
                }
                val title = star.item.localizedTitle(strings).let { if (it.length > 16) it.take(15) + "…" else it }
                canvas.drawText(title, sx, ly, starLabelPaint)
            }
        }

        // Axis edge labels inside map
        val axisLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.argb(128, 255, 255, 255)
            textSize = if (isStory) 22f else 18f
            letterSpacing = 0.12f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val topLbl = when (language) { AppLanguage.TR -> "YÜKSEK TEMPO"; AppLanguage.EN -> "HIGH TEMPO"; AppLanguage.DE -> "HOHES TEMPO" }
        val botLbl = when (language) { AppLanguage.TR -> "ATMOSFERİK & DERİN"; AppLanguage.EN -> "ATMOSPHERIC"; AppLanguage.DE -> "ATMOSPHÄRISCH" }
        val leftLbl = when (language) { AppLanguage.TR -> "KARANLIK"; AppLanguage.EN -> "DARK"; AppLanguage.DE -> "DÜSTER" }
        val rightLbl = when (language) { AppLanguage.TR -> "AYDINLIK & EPİK"; AppLanguage.EN -> "EPIC & BRIGHT"; AppLanguage.DE -> "EPISCH & HELL" }
        canvas.drawText(topLbl, mapRect.centerX(), mapRect.top + 38f, axisLabelPaint)
        canvas.drawText(botLbl, mapRect.centerX(), mapRect.bottom - 20f, axisLabelPaint)
        axisLabelPaint.textAlign = Paint.Align.LEFT
        canvas.drawText(leftLbl, mapRect.left + 22f, mapRect.centerY() - 12f, axisLabelPaint)
        axisLabelPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(rightLbl, mapRect.right - 22f, mapRect.centerY() - 12f, axisLabelPaint)

        canvas.restoreToCount(saveCount)

        // 4. Bottom Insight Card (Story has room for rich spotlight card; Square gets sleek summary bar)
        val cardTop = mapRect.bottom + (if (isStory) 38f else 26f)
        val cardHeight = if (isStory) 320f else 118f
        val cardRect = RectF(pad, cardTop, w - pad, cardTop + cardHeight)
        val cardBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.parseColor("#16152A") }
        val cardBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.argb(72, 139, 110, 255)
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRoundRect(cardRect, 28f, 28f, cardBg)
        canvas.drawRoundRect(cardRect, 28f, 28f, cardBorder)

        val insightTagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isOverlay) AndroidColor.parseColor("#22D3EE") else AndroidColor.parseColor("#FFC857")
            textSize = if (isStory) 26f else 20f
            letterSpacing = 0.08f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val insightHeadline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = if (isStory) 40f else 28f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val insightBody = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#C2C2DF")
            textSize = if (isStory) 28f else 21f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        val topIsland = analysis.unchartedIslands.firstOrNull()
        val firstFriendName = friendDisplayName?.substringBefore(" ") ?: friendUsername ?: ""
        if (isOverlay && topIsland != null) {
            val tag = when (language) {
                AppLanguage.TR -> "SENİN GÖREMEDİĞİN ADA • $firstFriendName"
                AppLanguage.EN -> "UNCHARTED ISLAND • $firstFriendName"
                AppLanguage.DE -> "UNENTDECKTE INSEL • $firstFriendName"
            }
            val islandTitle = topIsland.quadrant.islandName(language)
            val picks = topIsland.stars.take(3).joinToString(" • ") { it.item.localizedTitle(strings) }
            canvas.drawText(tag, cardRect.left + 34f, cardRect.top + (if (isStory) 62f else 42f), insightTagPaint)
            canvas.drawText(islandTitle, cardRect.left + 34f, cardRect.top + (if (isStory) 122f else 82f), insightHeadline)
            if (isStory) {
                canvas.drawText(picks.take(54), cardRect.left + 34f, cardRect.top + 182f, insightBody)
                // Legend dots inside Story card
                val legY = cardRect.bottom - 52f
                drawExportLegendDot(canvas, cardRect.left + 44f, legY, "#8B6EFF", "@$username", insightBody)
                drawExportLegendDot(canvas, cardRect.left + 320f, legY, "#FFC857", when (language) { AppLanguage.TR -> "Ortak"; AppLanguage.EN -> "Shared"; AppLanguage.DE -> "Geteilt" }, insightBody)
                drawExportLegendDot(canvas, cardRect.left + 560f, legY, "#22D3EE", "@$friendUsername", insightBody)
            }
        } else {
            val tag = when (language) {
                AppLanguage.TR -> "BASKIN BÖLGE • ZEVK İMZAN"
                AppLanguage.EN -> "DOMINANT TERRITORY • TASTE SIGNATURE"
                AppLanguage.DE -> "DOMINANTE ZONE • GESCHMACKSSIGNATUR"
            }
            val zoneName = analysis.dominantQuadrant.islandName(language)
            val coordDesc = "${TasteGalaxyEngine.toneTag(analysis.myCentroidX, language)}  •  ${TasteGalaxyEngine.paceTag(analysis.myCentroidY, language)}"
            canvas.drawText(tag, cardRect.left + 34f, cardRect.top + (if (isStory) 62f else 42f), insightTagPaint)
            canvas.drawText(zoneName, cardRect.left + 34f, cardRect.top + (if (isStory) 122f else 82f), insightHeadline)
            if (isStory) {
                canvas.drawText(coordDesc, cardRect.left + 34f, cardRect.top + 182f, insightBody)
                val standout = analysis.myStars.maxByOrNull { it.weight }?.item?.localizedTitle(strings)
                if (!standout.isNullOrBlank()) {
                    val starLine = when (language) {
                        AppLanguage.TR -> "En Parlak Yıldız: ★ $standout"
                        AppLanguage.EN -> "Brightest Star: ★ $standout"
                        AppLanguage.DE -> "Hellster Stern: ★ $standout"
                    }
                    canvas.drawText(starLine, cardRect.left + 34f, cardRect.top + 244f, insightBody)
                }
            }
        }

        // 5. Branded Signature Footer
        val footerY = h - (if (isStory) 76f else 42f)
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#A4A4C4")
            textSize = if (isStory) 30f else 24f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("@$username  •  arsivim.app", pad, footerY, brandPaint)

        val pillW = if (isStory) 220f else 184f
        val pillH = if (isStory) 54f else 44f
        val pillRect = RectF(w - pad - pillW, footerY - pillH + 12f, w - pad, footerY + 12f)
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.parseColor("#7C5CFF") }
        canvas.drawRoundRect(pillRect, 28f, 28f, pillPaint)
        val pillText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = if (isStory) 26f else 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("ARŞİVİM", pillRect.centerX(), footerY - (if (isStory) 6f else 4f), pillText)

        return bmp
    }

    private fun drawExportLegendDot(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        colorHex: String,
        label: String,
        textPaint: Paint
    ) {
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.parseColor(colorHex) }
        canvas.drawCircle(cx, cy - 9f, 10f, dotPaint)
        canvas.drawText(label.take(14), cx + 22f, cy, textPaint)
    }
}
