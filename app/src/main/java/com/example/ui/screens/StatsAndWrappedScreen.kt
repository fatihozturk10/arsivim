package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExportShareHelper
import com.example.ui.StatsSummary
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.appStrings
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElectricVioletBright
import com.example.ui.theme.LocalArsivimColors
import com.example.ui.theme.StarGold
import com.example.ui.theme.parseHexColor
import java.util.Locale

@Composable
fun StatsDashboardContent(
    stats: StatsSummary,
    onOpenYearRecap: () -> Unit,
    onOpenGalaxy: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val ext = LocalArsivimColors.current
    val s = appStrings()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Year Recap Hero Banner CTA
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF4C28E8), ElectricViolet, Color(0xFF1D153B))
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(20.dp))
                .clickable(onClick = onOpenYearRecap)
                .padding(18.dp)
                .testTag("stats_open_wrapped_card")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.wrappedBannerTag,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFDCD2FF)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${stats.totalHours} ${s.wrappedBannerHoursSuffix}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = s.wrappedBannerSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE0DCFF)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White)
                }
            }
        }

        // Taste Galaxy Hero Card
        val galaxyTag = when (s.language) {
            AppLanguage.TR -> "2B TON × TEMPO HARİTASI"
            AppLanguage.EN -> "2D TONE × PACE STAR MAP"
            AppLanguage.DE -> "2D TON × TEMPO STERNENKARTE"
        }
        val galaxyTitle = when (s.language) {
            AppLanguage.TR -> "Zevk Galaksisi"
            AppLanguage.EN -> "Taste Galaxy"
            AppLanguage.DE -> "Geschmacks-Galaxie"
        }
        val galaxySub = when (s.language) {
            AppLanguage.TR -> "Arkadaşlarınla haritaları üst üste bindir, ortak bölgeleri ve keşfetmediğin adaları gör."
            AppLanguage.EN -> "Overlay maps with friends to reveal shared zones & uncharted islands."
            AppLanguage.DE -> "Überlagere Karten mit Freunden für gemeinsame Zonen & neue Inseln."
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF0A0918), Color(0xFF1A1442), Color(0xFF0B2236))
                    )
                )
                .border(1.dp, Color(0xFF22D3EE).copy(alpha = 0.36f), RoundedCornerShape(20.dp))
                .clickable(onClick = onOpenGalaxy)
                .padding(18.dp)
                .testTag("stats_open_galaxy_card")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = galaxyTag,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF5EEAD4)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = galaxyTitle,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = galaxySub,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFC8CCE8)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF070612))
                        .border(1.dp, Color(0xFF8B6EFF).copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                        val w = size.width
                        val h = size.height
                        drawCircle(Color(0xFF8B6EFF).copy(alpha = 0.30f), radius = w * 0.34f, center = Offset(w * 0.36f, h * 0.42f))
                        drawCircle(Color(0xFF22D3EE).copy(alpha = 0.28f), radius = w * 0.30f, center = Offset(w * 0.68f, h * 0.58f))
                        drawLine(Color(0x88FFFFFF), Offset(w * 0.24f, h * 0.35f), Offset(w * 0.52f, h * 0.50f), strokeWidth = 1.2.dp.toPx())
                        drawLine(Color(0x8822D3EE), Offset(w * 0.52f, h * 0.50f), Offset(w * 0.76f, h * 0.36f), strokeWidth = 1.2.dp.toPx())
                        drawCircle(Color(0xFF8B6EFF), radius = 2.6.dp.toPx(), center = Offset(w * 0.24f, h * 0.35f))
                        drawCircle(StarGold, radius = 3.2.dp.toPx(), center = Offset(w * 0.52f, h * 0.50f))
                        drawCircle(Color(0xFF22D3EE), radius = 2.6.dp.toPx(), center = Offset(w * 0.76f, h * 0.36f))
                    }
                }
            }
        }

        // KPI Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(s.avgRatingLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(20.dp))
                        Text(
                            text = if (stats.averageRating > 0) String.format(Locale.US, "%.1f", stats.averageRating) else "—",
                            style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(s.completedLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${stats.completedCount} ${s.titlesSuffix}",
                        style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Donut Chart: Genre Distribution
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(s.genreDistribution, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(14.dp))
                if (stats.genreSlices.isEmpty()) {
                    Text(
                        text = s.emptyGenreHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    val total = stats.genreSlices.sumOf { it.count }.coerceAtLeast(1)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Box(modifier = Modifier.size(124.dp), contentAlignment = Alignment.Center) {
                            val donutTrack = if (ext.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                var startAngle = -90f
                                val stroke = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Butt)
                                drawArc(
                                    color = donutTrack,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = stroke
                                )
                                stats.genreSlices.forEach { slice ->
                                    val sweep = (slice.count.toFloat() / total.toFloat()) * 360f
                                    drawArc(
                                        color = parseHexColor(slice.colorHex),
                                        startAngle = startAngle,
                                        sweepAngle = (sweep - 3f).coerceAtLeast(4f),
                                        useCenter = false,
                                        style = stroke
                                    )
                                    startAngle += sweep
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${stats.totalHours} ${s.hourShort}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(s.total, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            stats.genreSlices.forEach { slice ->
                                val pct = ((slice.count * 100) / total)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(parseHexColor(slice.colorHex))
                                    )
                                    Text(
                                        text = slice.genre,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "%$pct",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // GitHub-style Monthly Activity Heatmap (12 weeks x 7 days)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.activityHeatmap, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    Text(s.last12Weeks, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(12.dp))

                // Responsive 12x7 grid that scales cleanly on every screen width
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (week in 0 until 12) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (day in 0 until 7) {
                                val level = stats.heatmapLevels.getOrElse(week * 7 + day) { 0 }
                                val cellColor = when (level) {
                                    0 -> ext.elevatedSurface
                                    1 -> ElectricViolet.copy(alpha = 0.28f)
                                    2 -> ElectricViolet.copy(alpha = 0.52f)
                                    3 -> ElectricViolet.copy(alpha = 0.78f)
                                    else -> ext.accentBright
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(cellColor)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Heatmap Intensity Legend
                val lessLabel = when (s.language) {
                    AppLanguage.TR -> "Az"
                    AppLanguage.EN -> "Less"
                    AppLanguage.DE -> "Weniger"
                }
                val moreLabel = when (s.language) {
                    AppLanguage.TR -> "Çok"
                    AppLanguage.EN -> "More"
                    AppLanguage.DE -> "Mehr"
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(lessLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(6.dp))
                    listOf(
                        ext.elevatedSurface,
                        ElectricViolet.copy(alpha = 0.28f),
                        ElectricViolet.copy(alpha = 0.52f),
                        ElectricViolet.copy(alpha = 0.78f),
                        ext.accentBright
                    ).forEach { swatch ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 2.dp)
                                .size(11.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(swatch)
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(moreLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Highest Rated Genres
        if (stats.topRatedGenres.isNotEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ext.borderSubtle, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(s.highestRatedGenres, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    stats.topRatedGenres.forEach { (genre, avg) ->
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(genre, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    text = String.format(Locale.US, "%.1f / 10", avg),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = ext.accentBright
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { (avg / 10.0).toFloat().coerceIn(0f, 1f) },
                                color = ElectricViolet,
                                trackColor = ext.elevatedSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun YearRecapWrappedScreen(
    username: String,
    stats: StatsSummary,
    onClose: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler(onBack = onClose)
    val context = LocalContext.current
    val s = appStrings()
    val pagerState = rememberPagerState(pageCount = { 4 })

    val topGenre = stats.genreSlices.firstOrNull()?.genre ?: "Sci-Fi"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090910))
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val gradient = when (page) {
                0 -> listOf(Color(0xFF2B1B68), Color(0xFF0E0B1A), Color(0xFF090910))
                1 -> listOf(Color(0xFF10343B), Color(0xFF0B1420), Color(0xFF090910))
                2 -> listOf(Color(0xFF421A3D), Color(0xFF170D1D), Color(0xFF090910))
                else -> listOf(Color(0xFF3A240D), Color(0xFF1A120A), Color(0xFF090910))
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(gradient))
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 26.dp, vertical = 72.dp),
                verticalArrangement = Arrangement.Center
            ) {
                when (page) {
                    0 -> {
                        Text(s.wrappedSlide0Tag, style = MaterialTheme.typography.labelLarge, color = ElectricVioletBright)
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "${stats.totalHours}",
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 84.sp, lineHeight = 86.sp),
                            color = Color.White
                        )
                        Text(
                            text = s.hoursUpper,
                            style = MaterialTheme.typography.displaySmall,
                            color = ElectricVioletBright
                        )
                        Spacer(Modifier.height(16.dp))
                        val hoursSummary = when (s.language) {
                            AppLanguage.TR -> "${stats.gameHours} saat oyun, ${stats.movieHours} saat film ve ${stats.seriesHours} saat dizi ile dolu epik bir yıl geçirdin."
                            AppLanguage.EN -> "An epic year packed with ${stats.gameHours}h of games, ${stats.movieHours}h of movies, and ${stats.seriesHours}h of series."
                            AppLanguage.DE -> "Ein episches Jahr mit ${stats.gameHours} Std. Spielen, ${stats.movieHours} Std. Filmen und ${stats.seriesHours} Std. Serien."
                        }
                        Text(
                            text = hoursSummary,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(0xFFD0D0E4)
                        )
                    }
                    1 -> {
                        Text(s.wrappedSlide1Tag, style = MaterialTheme.typography.labelLarge, color = Color(0xFF38BDF8))
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = topGenre,
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 52.sp, lineHeight = 56.sp),
                            color = Color.White
                        )
                        Spacer(Modifier.height(16.dp))
                        val genreSummary = when (s.language) {
                            AppLanguage.TR -> "Bu yıl tamamladığın ${stats.completedCount} yapım arasında en çok bu evrende vakit geçirdin."
                            AppLanguage.EN -> "Across the ${stats.completedCount} titles you completed this year, this was your favorite universe."
                            AppLanguage.DE -> "Unter den ${stats.completedCount} Titeln, die du dieses Jahr beendet hast, war dies dein Lieblingsuniversum."
                        }
                        Text(
                            text = genreSummary,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(0xFFD0D0E4)
                        )
                    }
                    2 -> {
                        Text(s.wrappedSlide2Tag, style = MaterialTheme.typography.labelLarge, color = Color(0xFFF472B6))
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = String.format(Locale.US, "%.1f / 10", if (stats.averageRating > 0) stats.averageRating else 9.1),
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 62.sp),
                            color = Color.White
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (stats.averageRating >= 8.5) s.criticHighTitle else s.criticBalancedTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color(0xFFF9A8D4)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = s.criticDesc,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(0xFFD0D0E4)
                        )
                    }
                    else -> {
                        Text(s.wrappedSlide3Tag, style = MaterialTheme.typography.labelLarge, color = StarGold)
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = stats.topMediaTitle,
                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 42.sp, lineHeight = 46.sp),
                            color = Color.White
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "★ ${String.format(Locale.US, "%.1f", stats.topMediaRating)} • Arşivim 2026",
                            style = MaterialTheme.typography.titleLarge,
                            color = StarGold
                        )
                        Spacer(Modifier.height(28.dp))
                        Button(
                            onClick = {
                                val res = ExportShareHelper.shareYearRecapImage(
                                    context = context,
                                    username = username,
                                    totalHours = stats.totalHours,
                                    totalCompleted = stats.completedCount,
                                    avgRating = if (stats.averageRating > 0) stats.averageRating else 9.1,
                                    topGenre = topGenre,
                                    topTitle = stats.topMediaTitle
                                )
                                if (res.isFailure) onShowMessage(s.recapShareFailed)
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("wrapped_share_button")
                        ) {
                            Icon(Icons.Rounded.IosShare, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(s.shareAsStory, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        }
                    }
                }
            }
        }

        // Story Progress Indicators + Close button
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                repeat(4) { i ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.5.dp)
                            .clip(CircleShape)
                            .background(if (i <= pagerState.currentPage) Color.White else Color.White.copy(alpha = 0.25f))
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("@$username • Arşivim", style = MaterialTheme.typography.labelLarge, color = Color.White)
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                        .testTag("wrapped_close_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = s.close, tint = Color.White)
                }
            }
        }
    }
}
