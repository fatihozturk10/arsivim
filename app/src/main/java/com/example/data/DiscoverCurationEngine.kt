package com.example.data

import com.example.ui.i18n.AppLanguage
import com.example.ui.screens.DiscoverFilter

data class CuratedShelf(
    val id: String,
    val title: String,
    val subtitle: String,
    val items: List<MediaItem>,
    val isLiveBadge: Boolean = false
)

data class DiscoverCurationResult(
    val heroItems: List<MediaItem>,
    val editorsPick: List<MediaItem>,
    val liveTrendingShelf: CuratedShelf,
    val thematicShelves: List<CuratedShelf>,
    val forYouShelf: CuratedShelf,
    val liveSyncedCount: Int
)

/**
 * Builds realistic, non-repeating Discover shelves by combining live API feeds
 * (Steam Featured Categories, Apple iTunes Top Movies RSS, TVMaze Web Schedule)
 * with our 58+ item curated catalog and tracking shown IDs across shelves.
 */
object DiscoverCurationEngine {

    private val editorsMasterpieceOrder = listOf(
        "disco_elysium", "whiplash", "chernobyl", "ghost_of_tsushima",
        "arrival", "better_call_saul", "hollow_knight", "spirited_away",
        "succession", "past_lives", "persona_5_royal", "shogun"
    )

    private val sciFiFantasyTags = setOf(
        "bilim kurgu", "sci-fi", "fantastik", "karanlık fantezi", "souls-like",
        "mitoloji", "distopya", "siberpunk", "epik", "açık dünya", "macera"
    )

    private val crimeThrillerDramaTags = setOf(
        "suç", "gerilim", "noir", "neo-noir", "psikolojik", "korku",
        "gizem", "dedektif", "tarih", "biyografi", "politik", "hayatta kalma"
    )

    private val indieAnimeCozyTags = setOf(
        "indie", "roguelike", "metroidvania", "cozy", "animasyon", "anime",
        "komedi", "kara komedi", "sanat", "simülasyon", "romantik", "müzik"
    )

    fun buildShelves(
        catalog: List<MediaItem>,
        liveFeed: LiveDiscoverFeed,
        libraryMap: Map<String, UserMediaEntry>,
        filter: DiscoverFilter,
        lang: AppLanguage
    ): DiscoverCurationResult {
        val filteredCatalog = when (filter) {
            DiscoverFilter.ALL -> catalog
            DiscoverFilter.GAME -> catalog.filter { it.type == MediaType.GAME }
            DiscoverFilter.MOVIE -> catalog.filter { it.type == MediaType.MOVIE }
            DiscoverFilter.SERIES -> catalog.filter { it.type == MediaType.SERIES }
        }

        val shownIds = LinkedHashSet<String>()

        // 1. Hero Spotlight (4-5 iconic picks)
        val heroItems = filteredCatalog
            .filter { it.featuredHero }
            .ifEmpty { filteredCatalog.sortedByDescending { it.communityRating }.take(5) }
            .take(5)
        heroItems.forEach { shownIds.add(it.id) }

        // 2. Editor's Pick Cinema Marquee (strictly distinct from Hero!)
        val byId = filteredCatalog.associateBy { it.id }
        val preferredEditors = editorsMasterpieceOrder
            .mapNotNull { byId[it] }
            .filter { it.id !in shownIds }
        val editorsFallback = filteredCatalog
            .filter { it.id !in shownIds && it.id !in preferredEditors.map { p -> p.id } }
            .sortedWith(compareByDescending<MediaItem> { it.communityRating }.thenBy { it.trendingRank })
        val editorsPick = (preferredEditors + editorsFallback).take(10)
        editorsPick.forEach { shownIds.add(it.id) }

        // 3. Live & Trending Now (real live Steam / iTunes / TVMaze first, deduplicated!)
        val livePool = when (filter) {
            DiscoverFilter.ALL -> liveFeed.liveTrendingAll
            DiscoverFilter.GAME -> (liveFeed.steamTopGames + liveFeed.steamNewReleases).distinctBy { it.id }
            DiscoverFilter.MOVIE -> liveFeed.liveTopMovies
            DiscoverFilter.SERIES -> liveFeed.liveAiringSeries
        }
        val liveFresh = livePool.filter { it.id !in shownIds }
        val trendingFallback = filteredCatalog
            .filter { it.id !in shownIds && liveFresh.none { lf -> lf.id == it.id } }
            .sortedBy { it.trendingRank }
        val liveTrendingItems = (liveFresh + trendingFallback).take(12)
        liveTrendingItems.forEach { shownIds.add(it.id) }

        val liveTitle = when {
            liveFresh.isNotEmpty() -> when (lang) {
                AppLanguage.TR -> "Şu An Canlı & Trend"
                AppLanguage.EN -> "Live & Trending Now"
                AppLanguage.DE -> "Live & Im Trend"
            }
            else -> when (lang) {
                AppLanguage.TR -> "Şu An Trend"
                AppLanguage.EN -> "Trending Now"
                AppLanguage.DE -> "Gerade im Trend"
            }
        }
        val liveSub = when {
            liveFresh.isNotEmpty() -> when (filter) {
                DiscoverFilter.GAME -> when (lang) {
                    AppLanguage.TR -> "Steam Store çok satanlar ve yeni çıkanlar • Canlı akış"
                    AppLanguage.EN -> "Steam Store top sellers & new releases • Live feed"
                    AppLanguage.DE -> "Steam Topseller & Neuheiten • Live-Feed"
                }
                DiscoverFilter.MOVIE -> when (lang) {
                    AppLanguage.TR -> "Güncel sinema listelerinden canlı seçki"
                    AppLanguage.EN -> "Live chart picks from current top movies"
                    AppLanguage.DE -> "Live-Charts aktueller Top-Filme"
                }
                DiscoverFilter.SERIES -> when (lang) {
                    AppLanguage.TR -> "Şu an yayında olan güncel diziler • TVMaze canlı"
                    AppLanguage.EN -> "Currently airing series • TVMaze live schedule"
                    AppLanguage.DE -> "Aktuell laufende Serien • TVMaze Live"
                }
                DiscoverFilter.ALL -> when (lang) {
                    AppLanguage.TR -> "Steam, Sinema ve TVMaze'den gerçek zamanlı güncel vitrin"
                    AppLanguage.EN -> "Real-time picks from Steam, Cinema & TVMaze"
                    AppLanguage.DE -> "Echtzeit-Trends von Steam, Kino & TVMaze"
                }
            }
            else -> when (lang) {
                AppLanguage.TR -> "Toplulukta bu hafta en çok konuşulanlar"
                AppLanguage.EN -> "Most talked about across the community this week"
                AppLanguage.DE -> "Diese Woche in der Community am meisten diskutiert"
            }
        }
        val liveTrendingShelf = CuratedShelf(
            id = "live_trending",
            title = liveTitle,
            subtitle = liveSub,
            items = liveTrendingItems,
            isLiveBadge = liveFresh.isNotEmpty()
        )

        // Helper to build a genuinely distinct thematic shelf
        fun pickThematic(
            tagSet: Set<String>,
            preferredPool: List<MediaItem> = filteredCatalog,
            limit: Int = 10
        ): List<MediaItem> {
            val freshMatches = preferredPool
                .filter { item ->
                    item.id !in shownIds &&
                        item.genres.any { g -> g.lowercase() in tagSet }
                }
                .sortedByDescending { it.communityRating }

            val picked = if (freshMatches.size >= 5) {
                freshMatches.take(limit)
            } else {
                // Allow borrowing same-genre items only if filtered tab has fewer total items
                val secondaryMatches = preferredPool
                    .filter { item ->
                        item.id !in freshMatches.map { it.id } &&
                            item.genres.any { g -> g.lowercase() in tagSet }
                    }
                    .sortedByDescending { it.communityRating }
                (freshMatches + secondaryMatches).take(limit)
            }
            picked.forEach { shownIds.add(it.id) }
            return picked
        }

        val thematicShelves = mutableListOf<CuratedShelf>()

        // 4A. Sci-Fi & Dark Fantasy Worlds
        val sciFiFantasyItems = pickThematic(sciFiFantasyTags, limit = 10)
        if (sciFiFantasyItems.size >= 3) {
            thematicShelves += CuratedShelf(
                id = "shelf_scifi_fantasy",
                title = when (filter) {
                    DiscoverFilter.GAME -> when (lang) {
                        AppLanguage.TR -> "Souls-like, RPG & Açık Dünya"
                        AppLanguage.EN -> "Souls-like, RPG & Open Worlds"
                        AppLanguage.DE -> "Souls-like, RPG & Open World"
                    }
                    DiscoverFilter.MOVIE -> when (lang) {
                        AppLanguage.TR -> "Bilim Kurgu & Epik Sinema"
                        AppLanguage.EN -> "Sci-Fi & Epic Cinema"
                        AppLanguage.DE -> "Sci-Fi & Episches Kino"
                    }
                    DiscoverFilter.SERIES -> when (lang) {
                        AppLanguage.TR -> "Bilim Kurgu, Distopya & Gizem"
                        AppLanguage.EN -> "Sci-Fi, Dystopia & Mystery"
                        AppLanguage.DE -> "Sci-Fi, Dystopie & Mystery"
                    }
                    DiscoverFilter.ALL -> when (lang) {
                        AppLanguage.TR -> "Karanlık Fantezi & Bilim Kurgu"
                        AppLanguage.EN -> "Dark Fantasy & Sci-Fi Realms"
                        AppLanguage.DE -> "Dark Fantasy & Sci-Fi-Welten"
                    }
                },
                subtitle = when (lang) {
                    AppLanguage.TR -> "Derin evrenler, epik yolculuklar ve yüksek atmosfer"
                    AppLanguage.EN -> "Deep worlds, epic journeys & rich atmosphere"
                    AppLanguage.DE -> "Tiefe Welten, epische Reisen & dichte Atmosphäre"
                },
                items = sciFiFantasyItems
            )
        }

        // 4B. Crime, Thriller, Horror & Prestige Drama
        val crimeDramaItems = pickThematic(crimeThrillerDramaTags, limit = 10)
        if (crimeDramaItems.size >= 3) {
            thematicShelves += CuratedShelf(
                id = "shelf_crime_drama",
                title = when (filter) {
                    DiscoverFilter.GAME -> when (lang) {
                        AppLanguage.TR -> "Korku, Hayatta Kalma & Dedektiflik"
                        AppLanguage.EN -> "Horror, Survival & Noir"
                        AppLanguage.DE -> "Horror, Survival & Noir"
                    }
                    else -> when (lang) {
                        AppLanguage.TR -> "Suç, Gerilim & Prestij Draması"
                        AppLanguage.EN -> "Crime, Thriller & Prestige Drama"
                        AppLanguage.DE -> "Krimi, Thriller & Prestige-Drama"
                    }
                },
                subtitle = when (lang) {
                    AppLanguage.TR -> "Yüksek gerilim, dedektiflik ve unutulmaz senaryolar"
                    AppLanguage.EN -> "Razor-sharp tension, noir mysteries & acclaimed writing"
                    AppLanguage.DE -> "Hohe Spannung, Noir-Rätsel & gefeierte Drehbücher"
                },
                items = crimeDramaItems
            )
        }

        // 4C. Indie Gems, Animation, Anime & Cozy
        val indieCozyItems = pickThematic(indieAnimeCozyTags, limit = 10)
        if (indieCozyItems.size >= 3) {
            thematicShelves += CuratedShelf(
                id = "shelf_indie_cozy",
                title = when (filter) {
                    DiscoverFilter.GAME -> when (lang) {
                        AppLanguage.TR -> "Indie Mücevherler & Roguelike"
                        AppLanguage.EN -> "Indie Gems & Roguelikes"
                        AppLanguage.DE -> "Indie-Perlen & Roguelikes"
                    }
                    DiscoverFilter.MOVIE -> when (lang) {
                        AppLanguage.TR -> "Animasyon, Mizah & Sanat Sineması"
                        AppLanguage.EN -> "Animation, Wit & Art Cinema"
                        AppLanguage.DE -> "Animation, Humor & Arthouse"
                    }
                    DiscoverFilter.SERIES -> when (lang) {
                        AppLanguage.TR -> "Anime, Komedi & İyi Hissettirenler"
                        AppLanguage.EN -> "Anime, Comedy & Feel-Good"
                        AppLanguage.DE -> "Anime, Comedy & Feel-Good"
                    }
                    DiscoverFilter.ALL -> when (lang) {
                        AppLanguage.TR -> "Indie, Animasyon & Rahatlatıcı Seçki"
                        AppLanguage.EN -> "Indie Gems, Animation & Cozy"
                        AppLanguage.DE -> "Indie, Animation & Cozy-Auswahl"
                    }
                },
                subtitle = when (lang) {
                    AppLanguage.TR -> "Bağımsız başyapıtlar, animasyon şöleni ve keyifli molalar"
                    AppLanguage.EN -> "Handcrafted indies, animated marvels & warm escapes"
                    AppLanguage.DE -> "Indie-Meisterwerke, Animation & entspannte Perlen"
                },
                items = indieCozyItems
            )
        }

        // 4D. Dedicated Steam Live / Fresh Cinema & TV Spotlights (when live items remain!)
        val extraLive = when (filter) {
            DiscoverFilter.ALL -> (liveFeed.steamNewReleases + liveFeed.liveTopMovies.drop(4) + liveFeed.liveAiringSeries.drop(4))
                .filter { it.id !in shownIds }
                .distinctBy { it.id }
                .take(10)
            DiscoverFilter.GAME -> liveFeed.steamNewReleases
                .filter { it.id !in shownIds }
                .take(10)
            DiscoverFilter.MOVIE -> liveFeed.liveTopMovies
                .filter { it.id !in shownIds }
                .take(10)
            DiscoverFilter.SERIES -> liveFeed.liveAiringSeries
                .filter { it.id !in shownIds }
                .take(10)
        }
        if (extraLive.size >= 3) {
            extraLive.forEach { shownIds.add(it.id) }
            thematicShelves += CuratedShelf(
                id = "shelf_live_fresh",
                title = when (filter) {
                    DiscoverFilter.GAME -> when (lang) {
                        AppLanguage.TR -> "Steam'de Yeni & İndirimde"
                        AppLanguage.EN -> "New & Discounted on Steam"
                        AppLanguage.DE -> "Neu & im Angebot bei Steam"
                    }
                    DiscoverFilter.MOVIE -> when (lang) {
                        AppLanguage.TR -> "Gişe & Dijitalde Öne Çıkanlar"
                        AppLanguage.EN -> "Current Digital Movie Charts"
                        AppLanguage.DE -> "Aktuelle Film-Charts"
                    }
                    DiscoverFilter.SERIES -> when (lang) {
                        AppLanguage.TR -> "Bu Hafta Yayındaki Diziler"
                        AppLanguage.EN -> "On Air This Week"
                        AppLanguage.DE -> "Diese Woche im Programm"
                    }
                    DiscoverFilter.ALL -> when (lang) {
                        AppLanguage.TR -> "Yeni Çıkanlar & İndirim Radarı"
                        AppLanguage.EN -> "Fresh Releases & Deals Radar"
                        AppLanguage.DE -> "Neuheiten & Angebote-Radar"
                    }
                },
                subtitle = when (lang) {
                    AppLanguage.TR -> "Canlı mağaza ve yayın akışlarından otomatik tazelendi"
                    AppLanguage.EN -> "Freshly pulled from live store & broadcast feeds"
                    AppLanguage.DE -> "Automatisch aus Live-Stores & Sendelisten aktualisiert"
                },
                items = extraLive,
                isLiveBadge = true
            )
        }

        // 5. Personalized "For You" (genre affinity from user's archive, prioritizing unseen items)
        val trackedIds = libraryMap.keys
        val preferredGenres = libraryMap.values
            .filter { it.rating >= 7.5 || it.rating == 0.0 }
            .flatMap { entry -> catalog.firstOrNull { it.id == entry.mediaId }?.genres.orEmpty() }
            .groupingBy { it.lowercase() }
            .eachCount()

        val unseenCandidates = filteredCatalog
            .filter { it.id !in trackedIds && it.id !in heroItems.map { h -> h.id } }
            .sortedWith(
                compareByDescending<MediaItem> { item ->
                    val genreBoost = item.genres.sumOf { preferredGenres[it.lowercase()] ?: 0 } * 1.4
                    val noveltyBoost = if (item.id !in shownIds) 3.0 else 0.0
                    genreBoost + noveltyBoost + item.communityRating
                }
            )
            .ifEmpty { filteredCatalog.sortedByDescending { it.communityRating } }
            .take(10)

        val forYouShelf = CuratedShelf(
            id = "shelf_for_you",
            title = when (lang) {
                AppLanguage.TR -> "Senin İçin Seçtiklerimiz"
                AppLanguage.EN -> "Picked For You"
                AppLanguage.DE -> "Für dich ausgewählt"
            },
            subtitle = if (preferredGenres.isNotEmpty()) {
                when (lang) {
                    AppLanguage.TR -> "Arşivindeki yüksek puanlı türlere göre kişisel öneriler"
                    AppLanguage.EN -> "Tailored to your highest-rated genres"
                    AppLanguage.DE -> "Abgestimmt auf deine am besten bewerteten Genres"
                }
            } else {
                when (lang) {
                    AppLanguage.TR -> "Arşivine eklemek isteyebileceğin yeni keşifler"
                    AppLanguage.EN -> "Fresh discoveries ready for your archive"
                    AppLanguage.DE -> "Neue Entdeckungen für dein Archiv"
                }
            },
            items = unseenCandidates
        )

        return DiscoverCurationResult(
            heroItems = heroItems,
            editorsPick = editorsPick,
            liveTrendingShelf = liveTrendingShelf,
            thematicShelves = thematicShelves,
            forYouShelf = forYouShelf,
            liveSyncedCount = liveFeed.allLiveItems.size
        )
    }
}
