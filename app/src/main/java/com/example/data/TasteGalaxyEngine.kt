package com.example.data

import com.example.ui.i18n.AppLanguage
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sqrt

/**
 * 2D Taste-Coordinate Space for "Zevk Galaksisi" (Taste Galaxy):
 * - toneX in [0f..1f]: 0.0 = Dark / Gritty / Philosophical  <->  1.0 = Bright / Epic / Wonder
 * - paceY in [0f..1f]: 0.0 = Slow / Atmospheric / Deep      <->  1.0 = High-Octane / Fast / Action
 */
enum class GalaxyQuadrant {
    DARK_FAST,     // toneX < 0.5, paceY >= 0.5
    BRIGHT_FAST,   // toneX >= 0.5, paceY >= 0.5
    DARK_DEEP,     // toneX < 0.5, paceY < 0.5
    BRIGHT_DEEP;   // toneX >= 0.5, paceY < 0.5

    fun shortTitle(lang: AppLanguage): String = when (this) {
        DARK_FAST -> when (lang) {
            AppLanguage.TR -> "Karanlık Adrenalin"
            AppLanguage.EN -> "Dark Adrenaline"
            AppLanguage.DE -> "Dunkles Adrenalin"
        }
        BRIGHT_FAST -> when (lang) {
            AppLanguage.TR -> "Epik Tempo"
            AppLanguage.EN -> "Epic Velocity"
            AppLanguage.DE -> "Epische Dynamik"
        }
        DARK_DEEP -> when (lang) {
            AppLanguage.TR -> "Karanlık Derinlik"
            AppLanguage.EN -> "Noir Depths"
            AppLanguage.DE -> "Düstere Tiefe"
        }
        BRIGHT_DEEP -> when (lang) {
            AppLanguage.TR -> "Kozmik Atmosfer"
            AppLanguage.EN -> "Cosmic Wonder"
            AppLanguage.DE -> "Kosmische Weite"
        }
    }

    fun islandName(lang: AppLanguage): String = when (this) {
        DARK_FAST -> when (lang) {
            AppLanguage.TR -> "Karanlık Aksiyon Bulutsusu"
            AppLanguage.EN -> "Dark Action Nebula"
            AppLanguage.DE -> "Dunkler Action-Nebel"
        }
        BRIGHT_FAST -> when (lang) {
            AppLanguage.TR -> "Epik Macera Kuşağı"
            AppLanguage.EN -> "Epic Adventure Belt"
            AppLanguage.DE -> "Epischer Abenteuergürtel"
        }
        DARK_DEEP -> when (lang) {
            AppLanguage.TR -> "Felsefi Gerilim Takımadası"
            AppLanguage.EN -> "Noir & Mystery Archipelago"
            AppLanguage.DE -> "Noir- & Rätsel-Archipel"
        }
        BRIGHT_DEEP -> when (lang) {
            AppLanguage.TR -> "Sinematik Keşif Adası"
            AppLanguage.EN -> "Atmospheric Wonder Island"
            AppLanguage.DE -> "Atmosphärische Wunderinsel"
        }
    }

    fun archetypeTitle(lang: AppLanguage): String = when (this) {
        DARK_FAST -> when (lang) {
            AppLanguage.TR -> "Karanlık Tempo Avcısı"
            AppLanguage.EN -> "Dark Velocity Hunter"
            AppLanguage.DE -> "Dunkler Tempo-Jäger"
        }
        BRIGHT_FAST -> when (lang) {
            AppLanguage.TR -> "Epik Macera Kaşifi"
            AppLanguage.EN -> "Epic Adventure Explorer"
            AppLanguage.DE -> "Epischer Abenteuer-Entdecker"
        }
        DARK_DEEP -> when (lang) {
            AppLanguage.TR -> "Derin Atmosfer Filozofu"
            AppLanguage.EN -> "Noir Atmosphere Connoisseur"
            AppLanguage.DE -> "Noir-Atmosphäre-Kenner"
        }
        BRIGHT_DEEP -> when (lang) {
            AppLanguage.TR -> "Kozmik Evren Gezgini"
            AppLanguage.EN -> "Cosmic World Voyager"
            AppLanguage.DE -> "Kosmischer Weltenwanderer"
        }
    }

    companion object {
        fun fromCoords(toneX: Float, paceY: Float): GalaxyQuadrant = when {
            toneX < 0.5f && paceY >= 0.5f -> DARK_FAST
            toneX >= 0.5f && paceY >= 0.5f -> BRIGHT_FAST
            toneX < 0.5f && paceY < 0.5f -> DARK_DEEP
            else -> BRIGHT_DEEP
        }
    }
}

enum class StarOwnership {
    MINE_ONLY,
    SHARED,
    FRIEND_ONLY
}

enum class GalaxyLayerFilter {
    ALL,
    OVERLAP,
    UNCHARTED
}

data class GalaxyStar(
    val item: MediaItem,
    val toneX: Float,
    val paceY: Float,
    val ownership: StarOwnership,
    val myRating: Double = 0.0,
    val friendRating: Double = 0.0,
    val minutesSpent: Long = 0L,
    val weight: Float = 1f,
    val quadrant: GalaxyQuadrant = GalaxyQuadrant.fromCoords(toneX, paceY)
)

data class ConstellationLink(
    val fromId: String,
    val toId: String,
    val fromX: Float,
    val fromY: Float,
    val toX: Float,
    val toY: Float,
    val ownership: StarOwnership
)

data class UnchartedIsland(
    val id: String,
    val quadrant: GalaxyQuadrant,
    val centerX: Float,
    val centerY: Float,
    val radius: Float,
    val stars: List<GalaxyStar>
)

data class GalaxyAnalysis(
    val stars: List<GalaxyStar>,
    val myStars: List<GalaxyStar>,
    val friendStars: List<GalaxyStar>,
    val sharedStars: List<GalaxyStar>,
    val unchartedStars: List<GalaxyStar>,
    val links: List<ConstellationLink>,
    val unchartedIslands: List<UnchartedIsland>,
    val myCentroidX: Float,
    val myCentroidY: Float,
    val friendCentroidX: Float?,
    val friendCentroidY: Float?,
    val dominantQuadrant: GalaxyQuadrant,
    val overlapPercent: Int,
    val isPreviewMode: Boolean,
    val selectedFriend: FriendshipDoc?
)

object TasteGalaxyEngine {

    /**
     * Hand-crafted Taste-Coordinate anchors (toneX, paceY) for built-in catalog items
     * so each title sits naturally in its Tone x Pace territory with crisp spatial spread.
     */
    private val curatedCoordinates: Map<String, Pair<Float, Float>> = mapOf(
        // DARK_FAST (left-top: dark/intense + high pace/action)
        "elden_ring" to (0.21f to 0.74f),
        "cyberpunk_2077" to (0.33f to 0.85f),
        "attack_on_titan" to (0.18f to 0.88f),
        "arcane" to (0.40f to 0.72f),
        "breaking_bad" to (0.24f to 0.56f),
        "parasite" to (0.36f to 0.58f),

        // BRIGHT_FAST (right-top: epic/bright/wonder + high pace/energy)
        "spider_verse" to (0.86f to 0.86f),
        "hades" to (0.64f to 0.89f),
        "god_of_war_ragnarok" to (0.60f to 0.74f),
        "dune_part_two" to (0.76f to 0.64f),
        "the_bear" to (0.56f to 0.79f),

        // DARK_DEEP (left-bottom: dark/serious/philosophical + slow/atmospheric)
        "dark" to (0.15f to 0.25f),
        "blade_runner_2049" to (0.24f to 0.17f),
        "severance" to (0.33f to 0.26f),
        "the_last_of_us" to (0.19f to 0.41f),
        "oppenheimer" to (0.38f to 0.37f),

        // BRIGHT_DEEP (right-bottom: grand/wonder/journey + contemplative/atmospheric)
        "interstellar" to (0.84f to 0.24f),
        "baldurs_gate_3" to (0.68f to 0.39f),
        "rdr2" to (0.58f to 0.30f),
        "shogun" to (0.53f to 0.19f)
    )

    /**
     * Distinct thematic island seeds per starter friend so every friend creates
     * authentic shared overlap AND recognizable "uncharted islands" away from the user.
     */
    private val curatedFriendArchives: Map<String, List<String>> = mapOf(
        "friend_ege" to listOf(
            "elden_ring", "breaking_bad", "the_last_of_us", "severance",
            "attack_on_titan", "dark", "blade_runner_2049", "parasite", "oppenheimer"
        ),
        "friend_zeynep" to listOf(
            "interstellar", "baldurs_gate_3", "arcane", "elden_ring",
            "spider_verse", "hades", "dune_part_two", "shogun"
        ),
        "friend_mert" to listOf(
            "cyberpunk_2077", "rdr2", "breaking_bad", "god_of_war_ragnarok",
            "hades", "the_bear", "spider_verse", "dune_part_two"
        ),
        "friend_defne" to listOf(
            "interstellar", "dune_part_two", "spider_verse", "the_last_of_us",
            "blade_runner_2049", "oppenheimer", "parasite", "shogun", "dark"
        )
    )

    /**
     * Deterministically maps ANY MediaItem (built-in or remote RAWG/iTunes/TVMaze)
     * onto (toneX, paceY) within [0.10..0.90].
     */
    fun coordinatesFor(item: MediaItem): Pair<Float, Float> {
        curatedCoordinates[item.id]?.let { return it }

        var tone = 0.50f
        var pace = 0.50f

        val lowerGenres = item.genres.map { it.lowercase() }
        lowerGenres.forEach { g ->
            when {
                "korku" in g || "horror" in g || "noir" in g -> {
                    tone -= 0.24f; pace -= 0.04f
                }
                "gerilim" in g || "thriller" in g || "suç" in g || "crime" in g -> {
                    tone -= 0.18f; pace += 0.06f
                }
                "gizem" in g || "mystery" in g -> {
                    tone -= 0.16f; pace -= 0.16f
                }
                "dram" in g || "drama" in g || "biyografi" in g || "tarih" in g || "history" in g -> {
                    tone -= 0.08f; pace -= 0.14f
                }
                "komedi" in g || "comedy" in g || "animasyon" in g || "animation" in g -> {
                    tone += 0.22f; pace += 0.10f
                }
                "macera" in g || "adventure" in g || "epik" in g || "epic" in g || "fantastik" in g || "fantasy" in g -> {
                    tone += 0.16f; pace += 0.06f
                }
                "bilim kurgu" in g || "sci-fi" in g || "science" in g -> {
                    tone += 0.08f; pace -= 0.08f
                }
                "aksiyon" in g || "action" in g || "roguelike" in g || "shooter" in g || "anime" in g -> {
                    pace += 0.24f
                }
                "rpg" in g || "açık dünya" in g || "open world" in g || "strateji" in g || "strategy" in g -> {
                    pace -= 0.06f; tone += 0.04f
                }
                "hayatta kalma" in g || "survival" in g -> {
                    tone -= 0.18f; pace -= 0.04f
                }
                "indie" in g -> {
                    tone += 0.10f; pace += 0.04f
                }
            }
        }

        // Subtle type nudge so games lean slightly higher pace and series slightly deeper
        when (item.type) {
            MediaType.GAME -> pace += 0.05f
            MediaType.MOVIE -> tone += 0.02f
            MediaType.SERIES -> pace -= 0.04f
        }

        // Deterministic micro-jitter from ID hash so remote items never collide on exact pixels
        val h = item.id.hashCode()
        val jitterX = (((h and 0xFF) / 255f) - 0.5f) * 0.14f
        val jitterY = ((((h ushr 8) and 0xFF) / 255f) - 0.5f) * 0.14f

        return (tone + jitterX).coerceIn(0.11f, 0.89f) to (pace + jitterY).coerceIn(0.11f, 0.89f)
    }

    fun buildGalaxyAnalysis(
        library: List<UserMediaEntry>,
        catalog: List<MediaItem>,
        selectedFriend: FriendshipDoc?,
        typeFilter: MediaType? = null
    ): GalaxyAnalysis {
        val catalogById = catalog.associateBy { it.id }

        // Build user's MediaItem list from library (preserving remote/custom titles too)
        val isPreview = library.isEmpty()
        val myEntryById: Map<String, UserMediaEntry> = library.associateBy { it.mediaId }

        val rawMyItems: List<MediaItem> = if (isPreview) {
            // Friendly showcase fallback if brand-new user has 0 items yet
            catalog.take(6)
        } else {
            library.map { entry ->
                catalogById[entry.mediaId] ?: MediaItem(
                    id = entry.mediaId,
                    title = entry.mediaTitle,
                    type = entry.parsedType,
                    year = entry.year.toInt().takeIf { it > 1900 } ?: 2024,
                    genres = entry.genres.ifEmpty { listOf(entry.parsedType.labelTr) },
                    communityRating = entry.rating.takeIf { it > 0.0 } ?: 8.2,
                    ratingCountLabel = "",
                    creatorOrStudio = "",
                    synopsisTr = entry.review,
                    defaultRuntimeMinutes = entry.minutesSpent.toInt().coerceAtLeast(60),
                    posterKey = entry.posterKey
                )
            }
        }.let { list ->
            if (typeFilter == null) list else list.filter { it.type == typeFilter }
        }

        val myIds = rawMyItems.map { it.id }.toSet()

        // Build friend's star archive when comparing
        val rawFriendItems: List<MediaItem> = if (selectedFriend != null) {
            resolveFriendItems(selectedFriend, myIds, catalog, catalogById)
                .let { list -> if (typeFilter == null) list else list.filter { it.type == typeFilter } }
        } else {
            emptyList()
        }
        val friendIds = rawFriendItems.map { it.id }.toSet()

        // Merge all unique items into GalaxyStar nodes
        val mergedItems = LinkedHashMap<String, MediaItem>()
        rawMyItems.forEach { mergedItems[it.id] = it }
        rawFriendItems.forEach { mergedItems.putIfAbsent(it.id, it) }

        val stars = mergedItems.values.map { item ->
            val (tx, py) = coordinatesFor(item)
            val inMine = item.id in myIds
            val inFriend = item.id in friendIds
            val ownership = when {
                inMine && inFriend -> StarOwnership.SHARED
                inMine -> StarOwnership.MINE_ONLY
                else -> StarOwnership.FRIEND_ONLY
            }
            val entry = myEntryById[item.id]
            val myRating = entry?.rating?.takeIf { it > 0.0 } ?: if (inMine) item.communityRating else 0.0
            val friendRating = if (inFriend) deterministicFriendRating(selectedFriend?.id ?: "", item) else 0.0
            val mins = entry?.minutesSpent ?: item.defaultRuntimeMinutes.toLong()
            val effectiveRating = maxOf(myRating, friendRating, item.communityRating)
            val weight = ((effectiveRating.toFloat() - 6.5f) / 3.5f).coerceIn(0.45f, 1.35f) +
                if (ownership == StarOwnership.SHARED) 0.2f else 0f

            GalaxyStar(
                item = item,
                toneX = tx,
                paceY = py,
                ownership = ownership,
                myRating = myRating,
                friendRating = friendRating,
                minutesSpent = mins,
                weight = weight
            )
        }

        val myStars = stars.filter { it.ownership != StarOwnership.FRIEND_ONLY }
        val friendStars = stars.filter { it.ownership != StarOwnership.MINE_ONLY }
        val sharedStars = stars.filter { it.ownership == StarOwnership.SHARED }
        val unchartedStars = stars.filter { it.ownership == StarOwnership.FRIEND_ONLY }

        val myCentroidX = if (myStars.isNotEmpty()) myStars.map { it.toneX }.average().toFloat() else 0.5f
        val myCentroidY = if (myStars.isNotEmpty()) myStars.map { it.paceY }.average().toFloat() else 0.5f

        val friendCentroidX = if (friendStars.isNotEmpty()) friendStars.map { it.toneX }.average().toFloat() else null
        val friendCentroidY = if (friendStars.isNotEmpty()) friendStars.map { it.paceY }.average().toFloat() else null

        // Dominant quadrant of user's archive
        val dominantQuadrant = myStars
            .groupingBy { it.quadrant }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key ?: GalaxyQuadrant.fromCoords(myCentroidX, myCentroidY)

        // Build constellation edges (nearest neighbors inside each territory)
        val links = buildConstellationLinks(myStars, friendStars, sharedStars)

        // Detect Friend's Uncharted Islands ("senin göremediğin ama onun yaşadığı adalar")
        val unchartedIslands = detectUnchartedIslands(myStars, unchartedStars)

        // Calculate meaningful spatial + title overlap percentage
        val overlapPercent = if (selectedFriend == null) {
            100
        } else {
            val unionCount = stars.size.coerceAtLeast(1)
            val titleRatio = sharedStars.size.toFloat() / unionCount.toFloat()
            val spatialAffinity = if (friendCentroidX != null && friendCentroidY != null) {
                val dist = hypot(myCentroidX - friendCentroidX, myCentroidY - friendCentroidY)
                (1f - (dist / 0.85f)).coerceIn(0.15f, 1f)
            } else 0.5f
            val blended = ((titleRatio * 0.45f + spatialAffinity * 0.55f) * 100f).toInt()
            // Blend gently with the friend's stored compatibility score so Numbers feel cohesive
            ((blended * 0.45f) + (selectedFriend.compatibilityScore.toFloat() * 0.55f))
                .toInt()
                .coerceIn(28, 99)
        }

        return GalaxyAnalysis(
            stars = stars,
            myStars = myStars,
            friendStars = friendStars,
            sharedStars = sharedStars,
            unchartedStars = unchartedStars,
            links = links,
            unchartedIslands = unchartedIslands,
            myCentroidX = myCentroidX,
            myCentroidY = myCentroidY,
            friendCentroidX = friendCentroidX,
            friendCentroidY = friendCentroidY,
            dominantQuadrant = dominantQuadrant,
            overlapPercent = overlapPercent,
            isPreviewMode = isPreview,
            selectedFriend = selectedFriend
        )
    }

    private fun resolveFriendItems(
        friend: FriendshipDoc,
        myIds: Set<String>,
        catalog: List<MediaItem>,
        catalogById: Map<String, MediaItem>
    ): List<MediaItem> {
        val resultIds = LinkedHashSet<String>()

        // 1. Always include the friend's known sharedMediaIds
        friend.sharedMediaIds.forEach { id ->
            if (catalogById.containsKey(id)) resultIds.add(id)
        }

        // 2. Include curated thematic archive if starter friend
        curatedFriendArchives[friend.id]?.forEach { id ->
            if (catalogById.containsKey(id)) resultIds.add(id)
        }

        // 3. Ensure every friend (including newly added custom friends!) has 4-5 distinct
        //    non-overlapping "uncharted island" items clustered in 1-2 quadrants!
        val existingUncharted = resultIds.count { it !in myIds }
        if (existingUncharted < 4) {
            val seedHash = abs((friend.id + friend.friendUsername).hashCode())
            val targetQuad = GalaxyQuadrant.entries[seedHash % GalaxyQuadrant.entries.size]
            val secondQuad = GalaxyQuadrant.entries[(seedHash + 1) % GalaxyQuadrant.entries.size]

            val candidates = catalog
                .filter { it.id !in myIds && it.id !in resultIds }
                .sortedBy { item ->
                    val (tx, py) = coordinatesFor(item)
                    val q = GalaxyQuadrant.fromCoords(tx, py)
                    when (q) {
                        targetQuad -> 0
                        secondQuad -> 1
                        else -> 2
                    }
                }
            candidates.take(5 - existingUncharted).forEach { resultIds.add(it.id) }
        }

        // 4. Also ensure at least 2 shared items if user has catalog items in library
        val existingShared = resultIds.count { it in myIds }
        if (existingShared < 2 && myIds.isNotEmpty()) {
            val sharedCandidates = catalog.filter { it.id in myIds && it.id !in resultIds }
            sharedCandidates.take(2 - existingShared).forEach { resultIds.add(it.id) }
        }

        return resultIds.mapNotNull { catalogById[it] }
    }

    private fun buildConstellationLinks(
        myStars: List<GalaxyStar>,
        friendStars: List<GalaxyStar>,
        sharedStars: List<GalaxyStar>
    ): List<ConstellationLink> {
        val links = mutableListOf<ConstellationLink>()
        val seenPairs = HashSet<String>()

        fun addEdges(group: List<GalaxyStar>, owner: StarOwnership, maxDist: Float) {
            for (i in group.indices) {
                val a = group[i]
                // Connect to up to 2 nearest neighbors within maxDist
                val neighbors = group
                    .filterIndexed { idx, _ -> idx != i }
                    .map { b -> b to hypot(a.toneX - b.toneX, a.paceY - b.paceY) }
                    .filter { it.second <= maxDist }
                    .sortedBy { it.second }
                    .take(2)
                for ((b, _) in neighbors) {
                    val key = if (a.item.id < b.item.id) "${a.item.id}|${b.item.id}|$owner" else "${b.item.id}|${a.item.id}|$owner"
                    if (seenPairs.add(key)) {
                        links.add(
                            ConstellationLink(
                                fromId = a.item.id,
                                toId = b.item.id,
                                fromX = a.toneX,
                                fromY = a.paceY,
                                toX = b.toneX,
                                toY = b.paceY,
                                ownership = owner
                            )
                        )
                    }
                }
            }
        }

        addEdges(myStars, StarOwnership.MINE_ONLY, maxDist = 0.34f)
        if (friendStars.isNotEmpty()) {
            addEdges(friendStars, StarOwnership.FRIEND_ONLY, maxDist = 0.36f)
        }
        if (sharedStars.size >= 2) {
            addEdges(sharedStars, StarOwnership.SHARED, maxDist = 0.58f)
        }

        return links
    }

    private fun detectUnchartedIslands(
        myStars: List<GalaxyStar>,
        unchartedStars: List<GalaxyStar>
    ): List<UnchartedIsland> {
        if (unchartedStars.isEmpty()) return emptyList()

        // Group friend-only stars by quadrant and score how "uncharted" each cluster is
        return unchartedStars
            .groupBy { it.quadrant }
            .map { (quadrant, cluster) ->
                val cx = cluster.map { it.toneX }.average().toFloat()
                val cy = cluster.map { it.paceY }.average().toFloat()
                val maxSpread = cluster.maxOfOrNull { hypot(it.toneX - cx, it.paceY - cy) } ?: 0.08f
                val radius = (maxSpread + 0.09f).coerceIn(0.11f, 0.24f)

                // Compute average distance from user's stars to prioritize the most genuinely unseen islands
                val minDistToMe = if (myStars.isEmpty()) 1f else {
                    myStars.minOf { hypot(it.toneX - cx, it.paceY - cy) }
                }
                val score = cluster.size * 0.45f + minDistToMe * 1.2f

                UnchartedIsland(
                    id = "island_${quadrant.name.lowercase()}",
                    quadrant = quadrant,
                    centerX = cx,
                    centerY = cy,
                    radius = radius,
                    stars = cluster.sortedByDescending { it.friendRating }
                ) to score
            }
            .sortedByDescending { it.second }
            .map { it.first }
    }

    private fun deterministicFriendRating(friendId: String, item: MediaItem): Double {
        val h = abs((friendId + item.id).hashCode())
        val offset = ((h % 13) - 4) * 0.1
        return (item.communityRating + offset).coerceIn(7.5, 10.0).let {
            (it * 10.0).toInt() / 10.0
        }
    }

    /**
     * Human-friendly localized Tone & Pace tags for a star's coordinates.
     */
    fun toneTag(toneX: Float, lang: AppLanguage): String = when {
        toneX < 0.36f -> when (lang) {
            AppLanguage.TR -> "Karanlık & Yoğun"
            AppLanguage.EN -> "Dark & Intense"
            AppLanguage.DE -> "Düster & Intensiv"
        }
        toneX > 0.64f -> when (lang) {
            AppLanguage.TR -> "Epik & Aydınlık"
            AppLanguage.EN -> "Epic & Radiant"
            AppLanguage.DE -> "Episch & Hell"
        }
        else -> when (lang) {
            AppLanguage.TR -> "Dengeli Ton"
            AppLanguage.EN -> "Balanced Tone"
            AppLanguage.DE -> "Ausgewogener Ton"
        }
    }

    fun paceTag(paceY: Float, lang: AppLanguage): String = when {
        paceY > 0.64f -> when (lang) {
            AppLanguage.TR -> "Yüksek Tempo"
            AppLanguage.EN -> "High-Octane Pace"
            AppLanguage.DE -> "Hohes Tempo"
        }
        paceY < 0.36f -> when (lang) {
            AppLanguage.TR -> "Atmosferik & Derin"
            AppLanguage.EN -> "Atmospheric & Deep"
            AppLanguage.DE -> "Atmosphärisch & Tief"
        }
        else -> when (lang) {
            AppLanguage.TR -> "Akıcı Tempo"
            AppLanguage.EN -> "Steady Pace"
            AppLanguage.DE -> "Fließendes Tempo"
        }
    }

    /**
     * Distance helper used for label collision avoidance & hit-testing.
     */
    fun dist(x1: Float, y1: Float, x2: Float, y2: Float): Float {
        val dx = x1 - x2
        val dy = y1 - y2
        return sqrt(dx * dx + dy * dy)
    }
}
