package com.example.data

import com.example.ui.i18n.AppLanguage
import java.net.URLEncoder

enum class MediaLinkKind {
    BUY,
    STREAM,
    WHERE_TO_WATCH,
    TRAILER,
    INFO
}

enum class MediaPlatform {
    STEAM,
    EPIC_GAMES,
    PLAYSTATION,
    XBOX,
    NETFLIX,
    APPLE_TV,
    MAX,
    DISNEY_PLUS,
    PRIME_VIDEO,
    CRUNCHYROLL,
    GOOGLE_TV,
    JUSTWATCH,
    IMDB,
    YOUTUBE,
    ROCKSTAR,
    OFFICIAL
}

data class MediaExternalLink(
    val id: String,
    val platform: MediaPlatform,
    val platformName: String,
    val actionLabel: String,
    val domainLabel: String,
    val url: String,
    val brandHex: String,
    val kind: MediaLinkKind,
    val isDirectPage: Boolean = false
)

/**
 * Resolves real, official watch, play, and purchase links for any Game, Movie, or TV Series
 * across Steam, PlayStation Store, Xbox, Epic Games, Netflix, Apple TV+, Max, Disney+,
 * Prime Video, Crunchyroll, JustWatch, IMDb, and YouTube.
 */
object MediaLinksResolver {

    private val STEAM_APP_ID_IN_URL = Regex("steam/apps/(\\d+)/|store\\.steampowered\\.com/app/(\\d+)")
    private val STEAM_APP_ID_IN_ID = Regex("^steam_game_(\\d+)$")

    private data class CuratedDirectLink(
        val platform: MediaPlatform,
        val platformName: String,
        val url: String,
        val brandHex: String,
        val kind: MediaLinkKind
    )

    private val CURATED_STREAMING_LINKS: Map<String, List<CuratedDirectLink>> = mapOf(
        // Series — direct official streaming destinations
        "breaking_bad" to listOf(
            CuratedDirectLink(MediaPlatform.NETFLIX, "Netflix", "https://www.netflix.com/title/70143836", "#E50914", MediaLinkKind.STREAM)
        ),
        "better_call_saul" to listOf(
            CuratedDirectLink(MediaPlatform.NETFLIX, "Netflix", "https://www.netflix.com/title/80021955", "#E50914", MediaLinkKind.STREAM)
        ),
        "arcane" to listOf(
            CuratedDirectLink(MediaPlatform.NETFLIX, "Netflix", "https://www.netflix.com/title/81435684", "#E50914", MediaLinkKind.STREAM)
        ),
        "dark" to listOf(
            CuratedDirectLink(MediaPlatform.NETFLIX, "Netflix", "https://www.netflix.com/title/80100172", "#E50914", MediaLinkKind.STREAM)
        ),
        "black_mirror" to listOf(
            CuratedDirectLink(MediaPlatform.NETFLIX, "Netflix", "https://www.netflix.com/title/70264888", "#E50914", MediaLinkKind.STREAM)
        ),
        "severance" to listOf(
            CuratedDirectLink(MediaPlatform.APPLE_TV, "Apple TV+", "https://tv.apple.com/show/severance/umc.cmc.1srk2goyh2q2zdxcx605w8vtx", "#A1A1AA", MediaLinkKind.STREAM)
        ),
        "silo" to listOf(
            CuratedDirectLink(MediaPlatform.APPLE_TV, "Apple TV+", "https://tv.apple.com/show/silo/umc.cmc.3yksgc857px0k0rqe5zd4j4fu", "#A1A1AA", MediaLinkKind.STREAM)
        ),
        "ted_lasso" to listOf(
            CuratedDirectLink(MediaPlatform.APPLE_TV, "Apple TV+", "https://tv.apple.com/show/ted-lasso/umc.cmc.vtoh0mn0xn7t3c643xqonfzy", "#A1A1AA", MediaLinkKind.STREAM)
        ),
        "the_last_of_us" to listOf(
            CuratedDirectLink(MediaPlatform.MAX, "Max (HBO)", "https://www.max.com/shows/last-of-us/93ba22b1-833e-47ba-ae94-8ee7b9eefa9a", "#7C3AED", MediaLinkKind.STREAM)
        ),
        "upcoming_tlou_s3" to listOf(
            CuratedDirectLink(MediaPlatform.MAX, "Max (HBO)", "https://www.max.com/shows/last-of-us/93ba22b1-833e-47ba-ae94-8ee7b9eefa9a", "#7C3AED", MediaLinkKind.STREAM)
        ),
        "chernobyl" to listOf(
            CuratedDirectLink(MediaPlatform.MAX, "Max (HBO)", "https://www.max.com/", "#7C3AED", MediaLinkKind.STREAM)
        ),
        "succession" to listOf(
            CuratedDirectLink(MediaPlatform.MAX, "Max (HBO)", "https://www.max.com/", "#7C3AED", MediaLinkKind.STREAM)
        ),
        "true_detective" to listOf(
            CuratedDirectLink(MediaPlatform.MAX, "Max (HBO)", "https://www.max.com/", "#7C3AED", MediaLinkKind.STREAM)
        ),
        "house_of_the_dragon" to listOf(
            CuratedDirectLink(MediaPlatform.MAX, "Max (HBO)", "https://www.max.com/", "#7C3AED", MediaLinkKind.STREAM)
        ),
        "the_sopranos" to listOf(
            CuratedDirectLink(MediaPlatform.MAX, "Max (HBO)", "https://www.max.com/", "#7C3AED", MediaLinkKind.STREAM)
        ),
        "fallout_series" to listOf(
            CuratedDirectLink(MediaPlatform.PRIME_VIDEO, "Prime Video", "https://www.primevideo.com/detail/Fallout/0HAQAA7JM43QWX0H6GUD7GYKT7", "#00A8E1", MediaLinkKind.STREAM)
        ),
        "shogun" to listOf(
            CuratedDirectLink(MediaPlatform.DISNEY_PLUS, "Disney+", "https://www.disneyplus.com/", "#0EA5E9", MediaLinkKind.STREAM)
        ),
        "the_bear" to listOf(
            CuratedDirectLink(MediaPlatform.DISNEY_PLUS, "Disney+", "https://www.disneyplus.com/", "#0EA5E9", MediaLinkKind.STREAM)
        ),
        "andor" to listOf(
            CuratedDirectLink(MediaPlatform.DISNEY_PLUS, "Disney+", "https://www.disneyplus.com/", "#0EA5E9", MediaLinkKind.STREAM)
        ),
        "attack_on_titan" to listOf(
            CuratedDirectLink(MediaPlatform.CRUNCHYROLL, "Crunchyroll", "https://www.crunchyroll.com/series/GR751KNZY/attack-on-titan", "#F47521", MediaLinkKind.STREAM)
        ),
        "vinland_saga" to listOf(
            CuratedDirectLink(MediaPlatform.CRUNCHYROLL, "Crunchyroll", "https://www.crunchyroll.com/series/GEXH3WKK0/vinland-saga", "#F47521", MediaLinkKind.STREAM),
            CuratedDirectLink(MediaPlatform.NETFLIX, "Netflix", "https://www.netflix.com/title/81249833", "#E50914", MediaLinkKind.STREAM)
        ),
        // Movies with well-known global streaming exclusives
        "spirited_away" to listOf(
            CuratedDirectLink(MediaPlatform.NETFLIX, "Netflix", "https://www.netflix.com/title/60023642", "#E50914", MediaLinkKind.STREAM)
        ),
        // Upcoming flagship games without Steam pages yet
        "upcoming_gta_vi" to listOf(
            CuratedDirectLink(MediaPlatform.ROCKSTAR, "Rockstar Games", "https://www.rockstargames.com/VI", "#F59E0B", MediaLinkKind.INFO)
        ),
        "upcoming_witcher_4" to listOf(
            CuratedDirectLink(MediaPlatform.OFFICIAL, "The Witcher IV", "https://www.thewitcher.com/en/witcher4", "#34D399", MediaLinkKind.INFO)
        )
    )

    private val VERIFIED_IMDB_IDS: Map<String, String> = mapOf(
        // Movies
        "interstellar" to "tt0816692",
        "dune_part_two" to "tt15239678",
        "spider_verse" to "tt9362722",
        "oppenheimer" to "tt15398776",
        "blade_runner_2049" to "tt1856101",
        "parasite" to "tt6751668",
        "arrival" to "tt2543164",
        "eeaao" to "tt6710474",
        "se7en" to "tt0114369",
        "prisoners" to "tt1392214",
        "shutter_island" to "tt1130884",
        "whiplash" to "tt2582802",
        "spirited_away" to "tt0245429",
        "the_wild_robot" to "tt29623480",
        "grand_budapest" to "tt2278388",
        "knives_out" to "tt8946378",
        "past_lives" to "tt13238346",
        "the_holdovers" to "tt14849194",
        // Series
        "the_last_of_us" to "tt3581920",
        "breaking_bad" to "tt0903747",
        "arcane" to "tt11126994",
        "severance" to "tt11280740",
        "attack_on_titan" to "tt2560140",
        "the_bear" to "tt14452776",
        "dark" to "tt5753856",
        "shogun" to "tt2788316",
        "better_call_saul" to "tt3032476",
        "succession" to "tt7660850",
        "true_detective" to "tt2356777",
        "chernobyl" to "tt7366338",
        "fallout_series" to "tt12637874",
        "silo" to "tt14688458",
        "andor" to "tt9253284",
        "house_of_the_dragon" to "tt11198330",
        "ted_lasso" to "tt10986410",
        "vinland_saga" to "tt10233448",
        "the_sopranos" to "tt0141842",
        "black_mirror" to "tt2085059"
    )

    private val PLAYSTATION_FIRST_PARTY_IDS = setOf(
        "god_of_war_ragnarok",
        "ghost_of_tsushima",
        "horizon_forbidden_west"
    )

    private val CONSOLE_AVAILABLE_GAMES = setOf(
        "elden_ring", "cyberpunk_2077", "baldurs_gate_3", "rdr2", "hades",
        "sekiro", "witcher_3", "black_myth_wukong", "disco_elysium", "hollow_knight",
        "stardew_valley", "balatro", "lies_of_p", "silent_hill_2", "resident_evil_4",
        "persona_5_royal", "upcoming_gta_vi", "upcoming_witcher_4"
    )

    fun extractSteamAppId(item: MediaItem): Long? {
        STEAM_APP_ID_IN_ID.find(item.id)?.groupValues?.getOrNull(1)?.toLongOrNull()?.let { return it }
        listOfNotNull(item.externalUrl, item.posterUrl, item.fallbackPosterUrl).forEach { candidate ->
            val match = STEAM_APP_ID_IN_URL.find(candidate)
            val id = match?.groupValues?.getOrNull(1)?.takeIf { it.isNotBlank() }
                ?: match?.groupValues?.getOrNull(2)?.takeIf { it.isNotBlank() }
            id?.toLongOrNull()?.let { return it }
        }
        return null
    }

    fun resolveLinks(item: MediaItem, lang: AppLanguage): List<MediaExternalLink> {
        val query = item.originalTitle.ifBlank { item.title }.trim()
        val encoded = URLEncoder.encode(query, "UTF-8")
        val links = mutableListOf<MediaExternalLink>()

        when (item.type) {
            MediaType.GAME -> buildGameLinks(item, encoded, lang, links)
            MediaType.MOVIE -> buildMovieLinks(item, encoded, lang, links)
            MediaType.SERIES -> buildSeriesLinks(item, encoded, lang, links)
        }

        val trailerSuffix = when (item.type) {
            MediaType.GAME -> "official+trailer+gameplay"
            MediaType.MOVIE -> "official+trailer"
            MediaType.SERIES -> "official+trailer"
        }
        links += MediaExternalLink(
            id = "${item.id}_youtube",
            platform = MediaPlatform.YOUTUBE,
            platformName = "YouTube",
            actionLabel = when (lang) {
                AppLanguage.TR -> "Fragmanı İzle"
                AppLanguage.EN -> "Watch Trailer"
                AppLanguage.DE -> "Trailer ansehen"
            },
            domainLabel = "youtube.com",
            url = "https://www.youtube.com/results?search_query=$encoded+$trailerSuffix",
            brandHex = "#FF0000",
            kind = MediaLinkKind.TRAILER,
            isDirectPage = false
        )

        return links.distinctBy { it.url }
    }

    private fun buildGameLinks(
        item: MediaItem,
        encoded: String,
        lang: AppLanguage,
        out: MutableList<MediaExternalLink>
    ) {
        val steamAppId = extractSteamAppId(item)
        if (steamAppId != null) {
            out += MediaExternalLink(
                id = "${item.id}_steam",
                platform = MediaPlatform.STEAM,
                platformName = "Steam",
                actionLabel = when (lang) {
                    AppLanguage.TR -> "Steam'de Satın Al / Oyna"
                    AppLanguage.EN -> "Buy & Play on Steam"
                    AppLanguage.DE -> "Auf Steam kaufen"
                },
                domainLabel = "store.steampowered.com",
                url = "https://store.steampowered.com/app/$steamAppId/",
                brandHex = "#1B98E0",
                kind = MediaLinkKind.BUY,
                isDirectPage = true
            )
        } else if (!item.id.startsWith("upcoming_gta_vi")) {
            out += MediaExternalLink(
                id = "${item.id}_steam_search",
                platform = MediaPlatform.STEAM,
                platformName = "Steam",
                actionLabel = when (lang) {
                    AppLanguage.TR -> "Steam'de Ara"
                    AppLanguage.EN -> "Search on Steam"
                    AppLanguage.DE -> "Auf Steam suchen"
                },
                domainLabel = "store.steampowered.com",
                url = "https://store.steampowered.com/search/?term=$encoded",
                brandHex = "#1B98E0",
                kind = MediaLinkKind.BUY,
                isDirectPage = false
            )
        }

        CURATED_STREAMING_LINKS[item.id]?.forEachIndexed { idx, curated ->
            out += MediaExternalLink(
                id = "${item.id}_curated_$idx",
                platform = curated.platform,
                platformName = curated.platformName,
                actionLabel = when (lang) {
                    AppLanguage.TR -> "Resmî Sayfa"
                    AppLanguage.EN -> "Official Page"
                    AppLanguage.DE -> "Offizielle Seite"
                },
                domainLabel = extractDomain(curated.url),
                url = curated.url,
                brandHex = curated.brandHex,
                kind = curated.kind,
                isDirectPage = true
            )
        }

        if (item.id in PLAYSTATION_FIRST_PARTY_IDS || item.id in CONSOLE_AVAILABLE_GAMES) {
            val psRegion = when (lang) {
                AppLanguage.TR -> "tr-tr"
                AppLanguage.EN -> "en-us"
                AppLanguage.DE -> "de-de"
            }
            out += MediaExternalLink(
                id = "${item.id}_ps",
                platform = MediaPlatform.PLAYSTATION,
                platformName = "PlayStation Store",
                actionLabel = when (lang) {
                    AppLanguage.TR -> "PS Store'da Gör"
                    AppLanguage.EN -> "View on PS Store"
                    AppLanguage.DE -> "Im PS Store ansehen"
                },
                domainLabel = "store.playstation.com",
                url = "https://store.playstation.com/$psRegion/search/$encoded",
                brandHex = "#0070D1",
                kind = MediaLinkKind.BUY,
                isDirectPage = false
            )
        }

        if (item.id !in PLAYSTATION_FIRST_PARTY_IDS &&
            (item.id in CONSOLE_AVAILABLE_GAMES || item.id == "manor_lords")
        ) {
            val xboxRegion = when (lang) {
                AppLanguage.TR -> "tr-TR"
                AppLanguage.EN -> "en-US"
                AppLanguage.DE -> "de-DE"
            }
            out += MediaExternalLink(
                id = "${item.id}_xbox",
                platform = MediaPlatform.XBOX,
                platformName = "Xbox Store",
                actionLabel = when (lang) {
                    AppLanguage.TR -> "Xbox'ta Satın Al"
                    AppLanguage.EN -> "Buy on Xbox"
                    AppLanguage.DE -> "Auf Xbox kaufen"
                },
                domainLabel = "xbox.com",
                url = "https://www.xbox.com/$xboxRegion/Search/Results?q=$encoded",
                brandHex = "#107C10",
                kind = MediaLinkKind.BUY,
                isDirectPage = false
            )
        }

        if (!item.id.startsWith("upcoming_gta_vi")) {
            out += MediaExternalLink(
                id = "${item.id}_epic",
                platform = MediaPlatform.EPIC_GAMES,
                platformName = "Epic Games",
                actionLabel = when (lang) {
                    AppLanguage.TR -> "Epic Store'da Ara"
                    AppLanguage.EN -> "Browse Epic Store"
                    AppLanguage.DE -> "Im Epic Store suchen"
                },
                domainLabel = "store.epicgames.com",
                url = "https://store.epicgames.com/browse?q=$encoded",
                brandHex = "#CBD5E1",
                kind = MediaLinkKind.BUY,
                isDirectPage = false
            )
        }
    }

    private fun buildMovieLinks(
        item: MediaItem,
        encoded: String,
        lang: AppLanguage,
        out: MutableList<MediaExternalLink>
    ) {
        val liveExternal = item.externalUrl?.takeIf { it.startsWith("https://") }
        if (liveExternal != null && (liveExternal.contains("apple.com") || liveExternal.contains("itunes.com"))) {
            out += MediaExternalLink(
                id = "${item.id}_apple_tv_direct",
                platform = MediaPlatform.APPLE_TV,
                platformName = "Apple TV",
                actionLabel = when (lang) {
                    AppLanguage.TR -> "Apple TV'de İzle / Satın Al"
                    AppLanguage.EN -> "Watch / Buy on Apple TV"
                    AppLanguage.DE -> "Auf Apple TV ansehen"
                },
                domainLabel = "tv.apple.com",
                url = liveExternal,
                brandHex = "#A1A1AA",
                kind = MediaLinkKind.STREAM,
                isDirectPage = true
            )
        }

        CURATED_STREAMING_LINKS[item.id]?.forEachIndexed { idx, curated ->
            out += MediaExternalLink(
                id = "${item.id}_stream_$idx",
                platform = curated.platform,
                platformName = curated.platformName,
                actionLabel = when (lang) {
                    AppLanguage.TR -> "${curated.platformName}'te İzle"
                    AppLanguage.EN -> "Watch on ${curated.platformName}"
                    AppLanguage.DE -> "Auf ${curated.platformName} ansehen"
                },
                domainLabel = extractDomain(curated.url),
                url = curated.url,
                brandHex = curated.brandHex,
                kind = curated.kind,
                isDirectPage = true
            )
        }

        out += buildJustWatchLink(item.id, encoded, lang)

        out += MediaExternalLink(
            id = "${item.id}_google_tv",
            platform = MediaPlatform.GOOGLE_TV,
            platformName = "Google TV",
            actionLabel = when (lang) {
                AppLanguage.TR -> "Kirala / Satın Al"
                AppLanguage.EN -> "Rent or Buy"
                AppLanguage.DE -> "Leihen / Kaufen"
            },
            domainLabel = "play.google.com",
            url = "https://play.google.com/store/search?q=$encoded&c=movies",
            brandHex = "#34A853",
            kind = MediaLinkKind.BUY,
            isDirectPage = false
        )

        val imdbId = VERIFIED_IMDB_IDS[item.id]
        if (imdbId != null) {
            out += MediaExternalLink(
                id = "${item.id}_imdb",
                platform = MediaPlatform.IMDB,
                platformName = "IMDb",
                actionLabel = when (lang) {
                    AppLanguage.TR -> "IMDb Sayfası"
                    AppLanguage.EN -> "Open on IMDb"
                    AppLanguage.DE -> "Auf IMDb öffnen"
                },
                domainLabel = "imdb.com",
                url = "https://www.imdb.com/title/$imdbId/",
                brandHex = "#F5C518",
                kind = MediaLinkKind.INFO,
                isDirectPage = true
            )
        } else if (liveExternal != null && liveExternal.contains("themoviedb.org")) {
            out += MediaExternalLink(
                id = "${item.id}_tmdb",
                platform = MediaPlatform.OFFICIAL,
                platformName = "TMDB",
                actionLabel = when (lang) {
                    AppLanguage.TR -> "TMDB Sayfası"
                    AppLanguage.EN -> "Open on TMDB"
                    AppLanguage.DE -> "Auf TMDB öffnen"
                },
                domainLabel = "themoviedb.org",
                url = liveExternal,
                brandHex = "#01B4E4",
                kind = MediaLinkKind.INFO,
                isDirectPage = true
            )
        }
    }

    private fun buildSeriesLinks(
        item: MediaItem,
        encoded: String,
        lang: AppLanguage,
        out: MutableList<MediaExternalLink>
    ) {
        val curatedList = CURATED_STREAMING_LINKS[item.id].orEmpty()
        curatedList.forEachIndexed { idx, curated ->
            out += MediaExternalLink(
                id = "${item.id}_stream_$idx",
                platform = curated.platform,
                platformName = curated.platformName,
                actionLabel = when (lang) {
                    AppLanguage.TR -> "${curated.platformName} ile İzle"
                    AppLanguage.EN -> "Stream on ${curated.platformName}"
                    AppLanguage.DE -> "Auf ${curated.platformName} streamen"
                },
                domainLabel = extractDomain(curated.url),
                url = curated.url,
                brandHex = curated.brandHex,
                kind = curated.kind,
                isDirectPage = true
            )
        }

        val liveExternal = item.externalUrl?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
            ?.replace("http://", "https://")
        if (liveExternal != null && curatedList.none { it.url == liveExternal }) {
            val detected = detectPlatformFromUrl(liveExternal)
            out += MediaExternalLink(
                id = "${item.id}_official_live",
                platform = detected.platform,
                platformName = detected.name,
                actionLabel = when (detected.kind) {
                    MediaLinkKind.STREAM -> when (lang) {
                        AppLanguage.TR -> "${detected.name}'te İzle"
                        AppLanguage.EN -> "Watch on ${detected.name}"
                        AppLanguage.DE -> "Auf ${detected.name} ansehen"
                    }
                    else -> when (lang) {
                        AppLanguage.TR -> "Resmî Sayfa"
                        AppLanguage.EN -> "Official Site"
                        AppLanguage.DE -> "Offizielle Seite"
                    }
                },
                domainLabel = extractDomain(liveExternal),
                url = liveExternal,
                brandHex = detected.brandHex,
                kind = detected.kind,
                isDirectPage = true
            )
        }

        out += buildJustWatchLink(item.id, encoded, lang)

        val imdbId = VERIFIED_IMDB_IDS[item.id]
        if (imdbId != null) {
            out += MediaExternalLink(
                id = "${item.id}_imdb",
                platform = MediaPlatform.IMDB,
                platformName = "IMDb",
                actionLabel = when (lang) {
                    AppLanguage.TR -> "IMDb Sayfası"
                    AppLanguage.EN -> "Open on IMDb"
                    AppLanguage.DE -> "Auf IMDb öffnen"
                },
                domainLabel = "imdb.com",
                url = "https://www.imdb.com/title/$imdbId/",
                brandHex = "#F5C518",
                kind = MediaLinkKind.INFO,
                isDirectPage = true
            )
        }
    }

    private fun buildJustWatchLink(itemId: String, encodedQuery: String, lang: AppLanguage): MediaExternalLink {
        val url = when (lang) {
            AppLanguage.TR -> "https://www.justwatch.com/tr/arama?q=$encodedQuery"
            AppLanguage.EN -> "https://www.justwatch.com/us/search?q=$encodedQuery"
            AppLanguage.DE -> "https://www.justwatch.com/de/Suche?q=$encodedQuery"
        }
        return MediaExternalLink(
            id = "${itemId}_justwatch",
            platform = MediaPlatform.JUSTWATCH,
            platformName = "JustWatch",
            actionLabel = when (lang) {
                AppLanguage.TR -> "Nerede İzlenir?"
                AppLanguage.EN -> "Where to Stream"
                AppLanguage.DE -> "Wo streamen?"
            },
            domainLabel = "justwatch.com",
            url = url,
            brandHex = "#FACC15",
            kind = MediaLinkKind.WHERE_TO_WATCH,
            isDirectPage = false
        )
    }

    private data class DetectedPlatform(
        val platform: MediaPlatform,
        val name: String,
        val brandHex: String,
        val kind: MediaLinkKind
    )

    private fun detectPlatformFromUrl(url: String): DetectedPlatform {
        val lower = url.lowercase()
        return when {
            "netflix.com" in lower -> DetectedPlatform(MediaPlatform.NETFLIX, "Netflix", "#E50914", MediaLinkKind.STREAM)
            "tv.apple.com" in lower || "apple.com" in lower -> DetectedPlatform(MediaPlatform.APPLE_TV, "Apple TV+", "#A1A1AA", MediaLinkKind.STREAM)
            "primevideo.com" in lower || "amazon.com" in lower -> DetectedPlatform(MediaPlatform.PRIME_VIDEO, "Prime Video", "#00A8E1", MediaLinkKind.STREAM)
            "disneyplus.com" in lower -> DetectedPlatform(MediaPlatform.DISNEY_PLUS, "Disney+", "#0EA5E9", MediaLinkKind.STREAM)
            "max.com" in lower || "hbo.com" in lower -> DetectedPlatform(MediaPlatform.MAX, "Max (HBO)", "#7C3AED", MediaLinkKind.STREAM)
            "crunchyroll.com" in lower -> DetectedPlatform(MediaPlatform.CRUNCHYROLL, "Crunchyroll", "#F47521", MediaLinkKind.STREAM)
            "hulu.com" in lower -> DetectedPlatform(MediaPlatform.OFFICIAL, "Hulu", "#1CE783", MediaLinkKind.STREAM)
            "paramountplus.com" in lower -> DetectedPlatform(MediaPlatform.OFFICIAL, "Paramount+", "#0064FF", MediaLinkKind.STREAM)
            "tvmaze.com" in lower -> DetectedPlatform(MediaPlatform.OFFICIAL, "TVMaze", "#3C948B", MediaLinkKind.INFO)
            else -> DetectedPlatform(MediaPlatform.OFFICIAL, "Resmî Platform", "#7C5CFF", MediaLinkKind.INFO)
        }
    }

    private fun extractDomain(url: String): String =
        url.removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
}
