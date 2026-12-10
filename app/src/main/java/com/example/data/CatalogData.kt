package com.example.data

import com.example.R

object CatalogData {

    val avatarPaletteHex = listOf(
        "#7C5CFF", // Electric Violet
        "#EC4899", // Rose Neon
        "#10B981", // Emerald
        "#F97316", // Sunset Orange
        "#06B6D4", // Cyan
        "#F59E0B"  // Amber Gold
    )

    val allItems: List<MediaItem> = listOf(
        MediaItem(
            id = "elden_ring",
            title = "Elden Ring",
            type = MediaType.GAME,
            year = 2022,
            genres = listOf("Aksiyon RPG", "Fantastik", "Açık Dünya"),
            communityRating = 9.5,
            ratingCountLabel = "148B",
            creatorOrStudio = "FromSoftware",
            synopsisTr = "Ara Topraklar'da Elden Yüzüğü'nün gücünü yeniden birleştirmek için efsanevi yarı tanrılara meydan oku. Özgür keşif, ustalık isteyen dövüşler ve karanlık mitoloji bir arada.",
            defaultRuntimeMinutes = 5400, // 90 saat
            posterKey = "dark_fantasy",
            posterUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1245620/library_600x900.jpg",
            fallbackPosterUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1245620/header.jpg",
            accentHex = "#F59E0B",
            secondaryHex = "#1E192B",
            taglineTr = "Erdtree'nin gölgesinde yüksel.",
            featuredHero = true,
            trendingRank = 1,
            friendRatings = listOf(
                FriendRatingPreview("Ege K.", 1, 10.0, "Malenia'da 6 saat gittim ama başyapıt."),
                FriendRatingPreview("Zeynep A.", 2, 9.5, "Sanat yönetimi rakipsiz."),
                FriendRatingPreview("Mert Y.", 3, 9.0, "Shadow of the Erdtree ile zirve.")
            ),
            similarIds = listOf("baldurs_gate_3", "god_of_war_ragnarok", "hades")
        ),
        MediaItem(
            id = "interstellar",
            title = "Interstellar",
            type = MediaType.MOVIE,
            year = 2014,
            genres = listOf("Bilim Kurgu", "Dram", "Macera"),
            communityRating = 9.4,
            ratingCountLabel = "312B",
            creatorOrStudio = "Christopher Nolan",
            synopsisTr = "İnsanlığın dünyadaki geleceği tükenirken bir grup kaşif, galaksiler arası bir solucan deliğinden geçerek yaşanabilir yeni bir yuva arar.",
            defaultRuntimeMinutes = 169,
            posterKey = "scifi_cosmos",
            accentHex = "#E5A93C",
            secondaryHex = "#0E1629",
            taglineTr = "Zaman ve yerçekiminin ötesinde bir yolculuk.",
            featuredHero = true,
            trendingRank = 2,
            friendRatings = listOf(
                FriendRatingPreview("Zeynep A.", 2, 10.0, "Hans Zimmer + IMAX = kusursuz."),
                FriendRatingPreview("Defne S.", 4, 9.5, "Her izleyişte finalde tüyler diken diken.")
            ),
            similarIds = listOf("dune_part_two", "blade_runner_2049", "oppenheimer")
        ),
        MediaItem(
            id = "the_last_of_us",
            title = "The Last of Us",
            type = MediaType.SERIES,
            year = 2023,
            genres = listOf("Dram", "Hayatta Kalma", "Gerilim"),
            communityRating = 9.1,
            ratingCountLabel = "194B",
            creatorOrStudio = "HBO • Craig Mazin & Neil Druckmann",
            synopsisTr = "Medeniyeti çökertecek bir salgından yirmi yıl sonra, sert mizaçlı Joel genç Ellie'yi karantina bölgesinden çıkararak tehlikeli bir yolculuğa eşlik eder.",
            defaultRuntimeMinutes = 56,
            totalSeasons = 2,
            totalEpisodes = 16,
            posterKey = "post_apoc",
            accentHex = "#34D399",
            secondaryHex = "#13231F",
            taglineTr = "Karanlıkta kaybolduğunda ışığı ara.",
            featuredHero = true,
            trendingRank = 3,
            friendRatings = listOf(
                FriendRatingPreview("Ege K.", 1, 9.0, "3. bölüm televizyon tarihine geçti."),
                FriendRatingPreview("Defne S.", 4, 9.5, "Oyun uyarlamalarında çıta artık bu.")
            ),
            similarIds = listOf("breaking_bad", "severance", "dark")
        ),
        MediaItem(
            id = "cyberpunk_2077",
            title = "Cyberpunk 2077",
            type = MediaType.GAME,
            year = 2020,
            genres = listOf("RPG", "Bilim Kurgu", "Aksiyon"),
            communityRating = 8.9,
            ratingCountLabel = "121B",
            creatorOrStudio = "CD Projekt Red",
            synopsisTr = "Night City'nin neon ışıklı sokaklarında ölümsüzlüğün anahtarını taşıyan bir paralı asker olarak hayatta kal ve kendi efsaneni yaz.",
            defaultRuntimeMinutes = 3900, // 65 saat
            posterKey = "neon_noir",
            posterUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1091500/library_600x900.jpg",
            fallbackPosterUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1091500/header.jpg",
            accentHex = "#7C5CFF",
            secondaryHex = "#0E1D2F",
            taglineTr = "Night City seni ya efsane yapar ya yutar.",
            featuredHero = true,
            trendingRank = 4,
            friendRatings = listOf(
                FriendRatingPreview("Mert Y.", 3, 9.5, "Phantom Liberty sonrası bambaşka bir oyun.")
            ),
            similarIds = listOf("blade_runner_2049", "arcane", "elden_ring")
        ),
        MediaItem(
            id = "breaking_bad",
            title = "Breaking Bad",
            type = MediaType.SERIES,
            year = 2008,
            genres = listOf("Suç", "Dram", "Gerilim"),
            communityRating = 9.7,
            ratingCountLabel = "420B",
            creatorOrStudio = "AMC • Vince Gilligan",
            synopsisTr = "Sıradan bir kimya öğretmeni olan Walter White, ailesinin geleceğini güvence altına almak için tehlikeli bir yeraltı imparatorluğuna adım atar.",
            defaultRuntimeMinutes = 47,
            totalSeasons = 5,
            totalEpisodes = 62,
            posterKey = "desert_gold",
            accentHex = "#22C55E",
            secondaryHex = "#1A2616",
            taglineTr = "Kimya değişimin bilimidir.",
            trendingRank = 5,
            friendRatings = listOf(
                FriendRatingPreview("Ege K.", 1, 10.0, "Ozymandias hâlâ tarihin en iyi bölümü."),
                FriendRatingPreview("Mert Y.", 3, 9.8, "Kusursuz karakter dönüşümü.")
            ),
            similarIds = listOf("the_last_of_us", "severance", "the_bear")
        ),
        MediaItem(
            id = "baldurs_gate_3",
            title = "Baldur's Gate 3",
            type = MediaType.GAME,
            year = 2023,
            genres = listOf("RPG", "Strateji", "Fantastik"),
            communityRating = 9.6,
            ratingCountLabel = "162B",
            creatorOrStudio = "Larian Studios",
            synopsisTr = "Unutulmuş Diyarlar'da zihnindeki gizemli parazitin kaderini belirlerken grubunu kur; attığın her zar ve aldığın her karar hikayeyi kökten değiştirir.",
            defaultRuntimeMinutes = 6600, // 110 saat
            posterKey = "bg3_fantasy",
            posterUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1086940/library_600x900.jpg",
            fallbackPosterUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1086940/header.jpg",
            accentHex = "#D946EF",
            secondaryHex = "#23122D",
            taglineTr = "Kaderini zarlar değil seçimlerin yazar.",
            trendingRank = 6,
            friendRatings = listOf(
                FriendRatingPreview("Zeynep A.", 2, 10.0, "140 saat oynadım, 2. turdayım.")
            ),
            similarIds = listOf("elden_ring", "hades", "rdr2")
        ),
        MediaItem(
            id = "dune_part_two",
            title = "Dune: Çöl Gezegeni 2",
            originalTitle = "Dune: Part Two",
            type = MediaType.MOVIE,
            year = 2024,
            genres = listOf("Bilim Kurgu", "Epik", "Macera"),
            communityRating = 9.2,
            ratingCountLabel = "185B",
            creatorOrStudio = "Denis Villeneuve",
            synopsisTr = "Paul Atreides, Fremen halkıyla birleşerek ailesini yok edenlere karşı intikam ve kehanet dolu bir yolculuğa çıkar.",
            defaultRuntimeMinutes = 166,
            posterKey = "dune_desert",
            accentHex = "#F97316",
            secondaryHex = "#2C180D",
            taglineTr = "Çöl gücünü sadece onu dinleyenlere verir.",
            trendingRank = 7,
            friendRatings = listOf(
                FriendRatingPreview("Defne S.", 4, 9.5, "Sinema salonunda ses tasarımı inanılmazdı.")
            ),
            similarIds = listOf("interstellar", "blade_runner_2049", "oppenheimer")
        ),
        MediaItem(
            id = "rdr2",
            title = "Red Dead Redemption 2",
            type = MediaType.GAME,
            year = 2018,
            genres = listOf("Aksiyon", "Açık Dünya", "Dram"),
            communityRating = 9.6,
            ratingCountLabel = "230B",
            creatorOrStudio = "Rockstar Games",
            synopsisTr = "1899 Amerika'sında kanun kaçaklarının son günlerinde Arthur Morgan, çetesine sadakat ile kendi vicdanı arasında kalır.",
            defaultRuntimeMinutes = 4800, // 80 saat
            posterKey = "western_crimson",
            posterUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1174180/library_600x900.jpg",
            fallbackPosterUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1174180/header.jpg",
            accentHex = "#EF4444",
            secondaryHex = "#2D1214",
            taglineTr = "Vahşi Batı'nın son destanı.",
            trendingRank = 8,
            friendRatings = listOf(
                FriendRatingPreview("Mert Y.", 3, 10.0, "Arthur Morgan oyun dünyasının en iyi karakteri.")
            ),
            similarIds = listOf("elden_ring", "god_of_war_ragnarok", "the_last_of_us")
        ),
        MediaItem(
            id = "arcane",
            title = "Arcane",
            type = MediaType.SERIES,
            year = 2021,
            genres = listOf("Animasyon", "Bilim Kurgu", "Dram"),
            communityRating = 9.3,
            ratingCountLabel = "175B",
            creatorOrStudio = "Fortiche • Riot Games",
            synopsisTr = "Ütopik Piltover ile yeraltındaki Zaun arasındaki gerilim tırmanırken iki kız kardeş büyü, teknoloji ve sadakat sınavından geçer.",
            defaultRuntimeMinutes = 42,
            totalSeasons = 2,
            totalEpisodes = 18,
            posterKey = "arcane_zaun",
            accentHex = "#06B6D4",
            secondaryHex = "#1A1230",
            taglineTr = "Her kare bir tablo.",
            trendingRank = 9,
            friendRatings = listOf(
                FriendRatingPreview("Zeynep A.", 2, 9.5, "Animasyon kalitesi akıl almaz.")
            ),
            similarIds = listOf("cyberpunk_2077", "spider_verse", "attack_on_titan")
        ),
        MediaItem(
            id = "spider_verse",
            title = "Örümcek-Evrenine Geçiş",
            originalTitle = "Spider-Man: Across the Spider-Verse",
            type = MediaType.MOVIE,
            year = 2023,
            genres = listOf("Animasyon", "Aksiyon", "Macera"),
            communityRating = 9.1,
            ratingCountLabel = "164B",
            creatorOrStudio = "Sony Pictures Animation",
            synopsisTr = "Miles Morales, çoklu evreni korumakla görevli Örümcek topluluğuyla karşı karşıya gelir ve kendi kahramanlık hikayesini yeniden tanımlamak zorundadır.",
            defaultRuntimeMinutes = 140,
            posterKey = "spider_pop",
            accentHex = "#EC4899",
            secondaryHex = "#1F1035",
            taglineTr = "Kendi hikayeni kendin yaz.",
            trendingRank = 10,
            friendRatings = listOf(
                FriendRatingPreview("Defne S.", 4, 9.5, "Müzikler ve görsel stil şölen.")
            ),
            similarIds = listOf("arcane", "blade_runner_2049", "interstellar")
        ),
        MediaItem(
            id = "severance",
            title = "Severance",
            type = MediaType.SERIES,
            year = 2022,
            genres = listOf("Bilim Kurgu", "Gizem", "Gerilim"),
            communityRating = 9.0,
            ratingCountLabel = "98B",
            creatorOrStudio = "Apple TV+ • Dan Erickson",
            synopsisTr = "Lumon Industries çalışanlarının iş ve özel hayat anıları cerrahi bir prosedürle birbirinden tamamen ayrılmıştır — ta ki bir çalışan gerçeği sorgulayana kadar.",
            defaultRuntimeMinutes = 52,
            totalSeasons = 2,
            totalEpisodes = 19,
            posterKey = "minimal_cyan",
            accentHex = "#38BDF8",
            secondaryHex = "#0E222E",
            taglineTr = "İş yerindeki sen dışarıdaki seni tanımıyor.",
            trendingRank = 11,
            friendRatings = listOf(
                FriendRatingPreview("Ege K.", 1, 9.5, "Son yılların en zeki senaryosu.")
            ),
            similarIds = listOf("dark", "breaking_bad", "the_last_of_us")
        ),
        MediaItem(
            id = "god_of_war_ragnarok",
            title = "God of War Ragnarök",
            type = MediaType.GAME,
            year = 2022,
            genres = listOf("Aksiyon", "Macera", "Mitoloji"),
            communityRating = 9.3,
            ratingCountLabel = "138B",
            creatorOrStudio = "Santa Monica Studio",
            synopsisTr = "Fimbulwinter dokuz diyarı sararken Kratos ve Atreus, yaklaşan Ragnarök kehanetine karşı yanıtları aramak için İskandinav tanrılarıyla yüzleşir.",
            defaultRuntimeMinutes = 2700, // 45 saat
            posterKey = "nordic_frost",
            posterUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/2322010/library_600x900.jpg",
            fallbackPosterUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/2322010/header.jpg",
            accentHex = "#60A5FA",
            secondaryHex = "#101B2D",
            taglineTr = "Kader seni ancak izin verdiğin kadar bağlar.",
            trendingRank = 12,
            friendRatings = listOf(
                FriendRatingPreview("Mert Y.", 3, 9.2, "Baba-oğul hikayesi çok etkileyici.")
            ),
            similarIds = listOf("elden_ring", "rdr2", "hades")
        ),
        MediaItem(
            id = "oppenheimer",
            title = "Oppenheimer",
            type = MediaType.MOVIE,
            year = 2023,
            genres = listOf("Biyografi", "Dram", "Tarih"),
            communityRating = 8.9,
            ratingCountLabel = "218B",
            creatorOrStudio = "Christopher Nolan",
            synopsisTr = "Teorik fizikçi J. Robert Oppenheimer'ın Manhattan Projesi'ne liderlik edişi ve dünyayı sonsuza dek değiştiren kararın vicdani ağırlığı.",
            defaultRuntimeMinutes = 180,
            posterKey = "amber_ember",
            accentHex = "#FB923C",
            secondaryHex = "#24140B",
            taglineTr = "Dünya sonsuza dek değişti.",
            trendingRank = 13,
            similarIds = listOf("interstellar", "dune_part_two", "parasite")
        ),
        MediaItem(
            id = "attack_on_titan",
            title = "Attack on Titan",
            type = MediaType.SERIES,
            year = 2013,
            genres = listOf("Anime", "Aksiyon", "Dram"),
            communityRating = 9.4,
            ratingCountLabel = "284B",
            creatorOrStudio = "Wit Studio • MAPPA",
            synopsisTr = "Dev duvarların ardında yaşayan insanlık, dışarıdaki gizemli devlere karşı özgürlük ve hakikat uğruna amansız bir savaş verir.",
            defaultRuntimeMinutes = 24,
            totalSeasons = 4,
            totalEpisodes = 89,
            posterKey = "crimson_titan",
            accentHex = "#F43F5E",
            secondaryHex = "#291219",
            taglineTr = "Özgürlüğün bedeli nedir?",
            trendingRank = 14,
            friendRatings = listOf(
                FriendRatingPreview("Ege K.", 1, 9.8, "Plot twist'leri tarihe geçti.")
            ),
            similarIds = listOf("arcane", "dark", "the_last_of_us")
        ),
        MediaItem(
            id = "hades",
            title = "Hades",
            type = MediaType.GAME,
            year = 2020,
            genres = listOf("Roguelike", "Aksiyon", "Indie"),
            communityRating = 9.2,
            ratingCountLabel = "112B",
            creatorOrStudio = "Supergiant Games",
            synopsisTr = "Yeraltı Dünyası Prensi Zagreus olarak Olimpos tanrılarının lütuflarıyla sürekli değişen odalardan kaçmaya çalış.",
            defaultRuntimeMinutes = 2100, // 35 saat
            posterKey = "underworld_ruby",
            posterUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1145360/library_600x900.jpg",
            fallbackPosterUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1145360/header.jpg",
            accentHex = "#EF4444",
            secondaryHex = "#290F18",
            taglineTr = "Kaçış yok — ama denemek harika.",
            trendingRank = 15,
            similarIds = listOf("elden_ring", "baldurs_gate_3", "god_of_war_ragnarok")
        ),
        MediaItem(
            id = "blade_runner_2049",
            title = "Blade Runner 2049",
            type = MediaType.MOVIE,
            year = 2017,
            genres = listOf("Bilim Kurgu", "Neo-Noir", "Gizem"),
            communityRating = 8.9,
            ratingCountLabel = "156B",
            creatorOrStudio = "Denis Villeneuve",
            synopsisTr = "Genç bir Blade Runner, toplumun geri kalanını kaosa sürükleyebilecek gömülü bir sırrı keşfeder ve 30 yıldır kayıp olan Rick Deckard'ın izini sürer.",
            defaultRuntimeMinutes = 164,
            posterKey = "br2049_amber",
            accentHex = "#A855F7",
            secondaryHex = "#1A1228",
            taglineTr = "İnsandan daha insan.",
            trendingRank = 16,
            similarIds = listOf("cyberpunk_2077", "dune_part_two", "interstellar")
        ),
        MediaItem(
            id = "parasite",
            title = "Parazit",
            originalTitle = "Parasite",
            type = MediaType.MOVIE,
            year = 2019,
            genres = listOf("Gerilim", "Dram", "Kara Komedi"),
            communityRating = 9.1,
            ratingCountLabel = "240B",
            creatorOrStudio = "Bong Joon-ho",
            synopsisTr = "Yoksul Kim ailesi, zekice bir planla zengin Park ailesinin malikanesine tek tek sızar; ancak evin altındaki sır her şeyi altüst eder.",
            defaultRuntimeMinutes = 132,
            posterKey = "emerald_noir",
            accentHex = "#10B981",
            secondaryHex = "#111F1B",
            taglineTr = "Plan yapma, asla başarısız olmaz.",
            trendingRank = 17,
            similarIds = listOf("oppenheimer", "severance", "the_bear")
        ),
        MediaItem(
            id = "the_bear",
            title = "The Bear",
            type = MediaType.SERIES,
            year = 2022,
            genres = listOf("Dram", "Komedi"),
            communityRating = 8.9,
            ratingCountLabel = "108B",
            creatorOrStudio = "FX • Christopher Storer",
            synopsisTr = "Fine-dining dünyasından gelen genç şef Carmy, Chicago'daki aile sandviç dükkanını devralıp kaotik ekibiyle yeniden ayağa kaldırmaya çalışır.",
            defaultRuntimeMinutes = 34,
            totalSeasons = 3,
            totalEpisodes = 28,
            posterKey = "cobalt_kitchen",
            accentHex = "#3B82F6",
            secondaryHex = "#121A2B",
            taglineTr = "Her saniye önemli.",
            trendingRank = 18,
            similarIds = listOf("breaking_bad", "severance", "parasite")
        ),
        MediaItem(
            id = "dark",
            title = "Dark",
            type = MediaType.SERIES,
            year = 2017,
            genres = listOf("Bilim Kurgu", "Gizem", "Gerilim"),
            communityRating = 9.2,
            ratingCountLabel = "192B",
            creatorOrStudio = "Netflix • Baran bo Odar",
            synopsisTr = "Winden kasabasında kaybolan bir çocuk, dört ailenin üç kuşağa yayılan zaman döngüsü sırlarını açığa çıkarır.",
            defaultRuntimeMinutes = 53,
            totalSeasons = 3,
            totalEpisodes = 26,
            posterKey = "eclipse_gold",
            accentHex = "#FACC15",
            secondaryHex = "#1C1A12",
            taglineTr = "Başlangıç sondur, son ise başlangıç.",
            trendingRank = 19,
            similarIds = listOf("severance", "interstellar", "attack_on_titan")
        ),
        MediaItem(
            id = "shogun",
            title = "Shōgun",
            originalTitle = "Shogun",
            type = MediaType.SERIES,
            year = 2024,
            genres = listOf("Tarih", "Dram", "Macera"),
            communityRating = 9.1,
            ratingCountLabel = "116B",
            creatorOrStudio = "FX • Rachel Kondo & Justin Marks",
            synopsisTr = "1600 yılı Japonya'sında Lord Toranaga, siyasi entrikalar ve yaklaşan iç savaş ortasında hayatta kalmak için İngiliz denizci John Blackthorne ile ittifak kurar.",
            defaultRuntimeMinutes = 60,
            totalSeasons = 1,
            totalEpisodes = 10,
            posterKey = "crimson_wave",
            accentHex = "#E11D48",
            secondaryHex = "#241016",
            taglineTr = "Güç sessizlikte şekillenir.",
            trendingRank = 20,
            similarIds = listOf("the_last_of_us", "breaking_bad", "oppenheimer")
        )
    ) + CatalogExpansion.allExpandedItems

    data class UpcomingRelease(
        val item: MediaItem,
        val releaseYear: Int,
        val releaseMonth: Int?, // 1..12; null when only year/window is officially confirmed
        val releaseDay: Int?,   // 1..31; null when only year/window is officially confirmed
        val releaseLabelTr: String,
        val releaseLabelEn: String,
        val releaseLabelDe: String,
        val hypeTagTr: String,
        val hypeTagEn: String,
        val hypeTagDe: String
    ) {
        val exactReleaseEpochMillis: Long?
            get() {
                val month = releaseMonth ?: return null
                val day = releaseDay ?: return null
                val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
                cal.set(releaseYear, month - 1, day, 0, 0, 0)
                cal.set(java.util.Calendar.MILLISECOND, 0)
                return cal.timeInMillis
            }

        fun remainingMillis(nowMillis: Long = System.currentTimeMillis()): Long? =
            exactReleaseEpochMillis?.let { (it - nowMillis).coerceAtLeast(0L) }

        fun daysRemaining(nowMillis: Long = System.currentTimeMillis()): Int? =
            remainingMillis(nowMillis)?.let { (it / 86_400_000L).toInt() }

        fun isAlreadyReleased(nowMillis: Long = System.currentTimeMillis()): Boolean {
            val target = exactReleaseEpochMillis ?: return false
            return nowMillis >= target
        }
    }

    val upcomingReleases: List<UpcomingRelease> = listOf(
        UpcomingRelease(
            item = MediaItem(
                id = "upcoming_gta_vi",
                title = "Grand Theft Auto VI",
                originalTitle = "Grand Theft Auto VI",
                type = MediaType.GAME,
                year = 2026,
                genres = listOf("Açık Dünya", "Aksiyon", "Suç"),
                communityRating = 9.8,
                ratingCountLabel = "420B",
                creatorOrStudio = "Rockstar Games",
                synopsisTr = "Leonida eyaletinin neon ışıklı Vice City sokaklarında Lucia ve Jason'ın yüksek tempolu kaçış hikâyesi. Rockstar'ın resmi konsol çıkış tarihi 19 Kasım 2026.",
                defaultRuntimeMinutes = 4800,
                posterKey = "upcoming_gta_vi",
                accentHex = "#FF4D8D",
                secondaryHex = "#2A0F24",
                taglineTr = "Leonida seni bekliyor.",
                trendingRank = 101,
                similarIds = listOf("cyberpunk_2077", "rdr2")
            ),
            releaseYear = 2026,
            releaseMonth = 11,
            releaseDay = 19,
            releaseLabelTr = "19 Kas 2026",
            releaseLabelEn = "Nov 19, 2026",
            releaseLabelDe = "19. Nov. 2026",
            hypeTagTr = "EN ÇOK BEKLENEN",
            hypeTagEn = "MOST ANTICIPATED",
            hypeTagDe = "MEISTERWARTET"
        ),
        UpcomingRelease(
            item = MediaItem(
                id = "upcoming_dune_part_three",
                title = "Dune: Part Three",
                originalTitle = "Dune: Part Three",
                type = MediaType.MOVIE,
                year = 2026,
                genres = listOf("Bilim Kurgu", "Dram", "Epik"),
                communityRating = 9.4,
                ratingCountLabel = "198B",
                creatorOrStudio = "Denis Villeneuve",
                synopsisTr = "Paul Atreides'in imparatorluk tahtındaki sınavı ve Arrakis'in geleceğini belirleyecek son kehanet. Villeneuve'ün Dune üçlemesinin görkemli finali.",
                defaultRuntimeMinutes = 160,
                posterKey = "upcoming_dune_part_three",
                accentHex = "#FB923C",
                secondaryHex = "#2C160C",
                taglineTr = "Çöl son sözünü söylüyor.",
                trendingRank = 102,
                similarIds = listOf("dune_part_two", "interstellar")
            ),
            releaseYear = 2026,
            releaseMonth = 12,
            releaseDay = 18,
            releaseLabelTr = "18 Ara 2026",
            releaseLabelEn = "Dec 18, 2026",
            releaseLabelDe = "18. Dez. 2026",
            hypeTagTr = "IMAX FİNAL",
            hypeTagEn = "IMAX FINALE",
            hypeTagDe = "IMAX-FINALE"
        ),
        UpcomingRelease(
            item = MediaItem(
                id = "upcoming_avengers_doomsday",
                title = "Avengers: Doomsday",
                originalTitle = "Avengers: Doomsday",
                type = MediaType.MOVIE,
                year = 2026,
                genres = listOf("Aksiyon", "Bilim Kurgu", "Macera"),
                communityRating = 9.1,
                ratingCountLabel = "285B",
                creatorOrStudio = "Marvel Studios • Russo Brothers",
                synopsisTr = "Çoklu evren tehdit altındayken Doktor Doom'un yükselişine karşı kahramanlar yeni bir ittifakta bir araya geliyor.",
                defaultRuntimeMinutes = 158,
                posterKey = "upcoming_avengers_doomsday",
                accentHex = "#10B981",
                secondaryHex = "#0D241C",
                taglineTr = "Kıyamet yaklaşıyor.",
                trendingRank = 103,
                similarIds = listOf("spider_verse", "interstellar")
            ),
            releaseYear = 2026,
            releaseMonth = 12,
            releaseDay = 18,
            releaseLabelTr = "18 Ara 2026",
            releaseLabelEn = "Dec 18, 2026",
            releaseLabelDe = "18. Dez. 2026",
            hypeTagTr = "BÜYÜK PRÖMİYER",
            hypeTagEn = "EVENT FILM",
            hypeTagDe = "GROSSE PREMIERE"
        ),
        UpcomingRelease(
            item = MediaItem(
                id = "upcoming_the_odyssey",
                title = "The Odyssey",
                originalTitle = "The Odyssey",
                type = MediaType.MOVIE,
                year = 2026,
                genres = listOf("Epik", "Macera", "Fantastik"),
                communityRating = 9.5,
                ratingCountLabel = "264B",
                creatorOrStudio = "Christopher Nolan",
                synopsisTr = "Christopher Nolan'ın IMAX kameralarla çektiği, Odysseus'un Truva Savaşı sonrası eve dönüşündeki destansı deniz yolculuğu.",
                defaultRuntimeMinutes = 165,
                posterKey = "upcoming_the_odyssey",
                accentHex = "#F59E0B",
                secondaryHex = "#261A0B",
                taglineTr = "Efsane IMAX perdesinde uyanıyor.",
                trendingRank = 104,
                similarIds = listOf("interstellar", "oppenheimer", "dune_part_two")
            ),
            releaseYear = 2026,
            releaseMonth = 7,
            releaseDay = 17,
            releaseLabelTr = "17 Tem 2026",
            releaseLabelEn = "Jul 17, 2026",
            releaseLabelDe = "17. Jul. 2026",
            hypeTagTr = "IMAX PRÖMİYER",
            hypeTagEn = "IMAX PREMIERE",
            hypeTagDe = "IMAX-PREMIERE"
        ),
        UpcomingRelease(
            item = MediaItem(
                id = "upcoming_spider_beyond",
                title = "Spider-Man: Beyond the Spider-Verse",
                originalTitle = "Spider-Man: Beyond the Spider-Verse",
                type = MediaType.MOVIE,
                year = 2027,
                genres = listOf("Animasyon", "Aksiyon", "Bilim Kurgu"),
                communityRating = 9.5,
                ratingCountLabel = "240B",
                creatorOrStudio = "Sony Pictures Animation",
                synopsisTr = "Miles Morales'in çoklu evren destanının büyük finali. Gwen ve yeni Örümcek ekibi kaderin sınırlarını zorluyor.",
                defaultRuntimeMinutes = 142,
                posterKey = "upcoming_spider_beyond",
                accentHex = "#EC4899",
                secondaryHex = "#240F2B",
                taglineTr = "Son ağ örülüyor.",
                trendingRank = 105,
                similarIds = listOf("spider_verse", "arcane")
            ),
            releaseYear = 2027,
            releaseMonth = 6,
            releaseDay = 18,
            releaseLabelTr = "18 Haz 2027",
            releaseLabelEn = "Jun 18, 2027",
            releaseLabelDe = "18. Jun. 2027",
            hypeTagTr = "ÜÇLEME FİNALİ",
            hypeTagEn = "TRILOGY FINALE",
            hypeTagDe = "TRILOGIE-FINALE"
        ),
        UpcomingRelease(
            item = MediaItem(
                id = "upcoming_tlou_s3",
                title = "The Last of Us: 3. Sezon",
                originalTitle = "The Last of Us",
                type = MediaType.SERIES,
                year = 2027,
                genres = listOf("Dram", "Hayatta Kalma", "Gerilim"),
                communityRating = 9.3,
                ratingCountLabel = "210B",
                creatorOrStudio = "HBO • Craig Mazin",
                synopsisTr = "HBO tarafından 2027 yılı için doğrulanan yeni sezonda Seattle'ın yıkıntıları arasında hikâyenin diğer yüzü açılıyor.",
                defaultRuntimeMinutes = 60,
                totalSeasons = 3,
                totalEpisodes = 9,
                posterKey = "upcoming_tlou_s3",
                accentHex = "#2DD4BF",
                secondaryHex = "#0E2422",
                taglineTr = "Her seçimin bir bedeli var.",
                trendingRank = 106,
                similarIds = listOf("the_last_of_us", "shogun")
            ),
            releaseYear = 2027,
            releaseMonth = null,
            releaseDay = null,
            releaseLabelTr = "2027 • HBO",
            releaseLabelEn = "2027 • HBO",
            releaseLabelDe = "2027 • HBO",
            hypeTagTr = "YENİ SEZON",
            hypeTagEn = "NEW SEASON",
            hypeTagDe = "NEUE STAFFEL"
        ),
        UpcomingRelease(
            item = MediaItem(
                id = "upcoming_witcher_4",
                title = "The Witcher IV",
                originalTitle = "The Witcher IV",
                type = MediaType.GAME,
                year = 2028,
                genres = listOf("Aksiyon RPG", "Karanlık Fantezi", "Açık Dünya"),
                communityRating = 9.6,
                ratingCountLabel = "315B",
                creatorOrStudio = "CD Projekt Red",
                synopsisTr = "Ciri'nin başrolünde olduğu yepyeni Witcher üçlemesinin ilk halkası. CD Projekt Red tarafından 2028 hedef penceresiyle geliştiriliyor.",
                defaultRuntimeMinutes = 5100,
                posterKey = "upcoming_witcher_4",
                accentHex = "#34D399",
                secondaryHex = "#0D241C",
                taglineTr = "Kader kılıçla yazılır.",
                trendingRank = 107,
                similarIds = listOf("witcher_3", "elden_ring", "baldurs_gate_3")
            ),
            releaseYear = 2028,
            releaseMonth = null,
            releaseDay = null,
            releaseLabelTr = "2028 • CDPR",
            releaseLabelEn = "2028 • CDPR",
            releaseLabelDe = "2028 • CDPR",
            hypeTagTr = "YENİ DESTAN",
            hypeTagEn = "NEW SAGA",
            hypeTagDe = "NEUE SAGA"
        )
    )

    private val byId = (allItems + upcomingReleases.map { it.item }).associateBy { it.id }

    fun findById(id: String): MediaItem? = byId[id]

    val featuredHeroes: List<MediaItem> = allItems.filter { it.featuredHero }
    val trendingAll: List<MediaItem> = allItems.sortedBy { it.trendingRank }
    val topGames: List<MediaItem> = allItems.filter { it.type == MediaType.GAME }.sortedByDescending { it.communityRating }
    val topWatched: List<MediaItem> = allItems.filter { it.type != MediaType.GAME }.sortedByDescending { it.communityRating }

    val starterFriendSeeds: List<FriendshipDoc> = listOf(
        FriendshipDoc(
            id = "friend_ege",
            friendUsername = "egekaya",
            friendDisplayName = "Ege Kaya",
            friendAvatarIndex = 1L,
            friendBio = "Soulsborne bağımlısı • IMAX tutkunu",
            status = FriendshipStatus.ACCEPTED.name,
            compatibilityScore = 92L,
            sharedMediaIds = listOf("elden_ring", "breaking_bad", "the_last_of_us", "severance", "attack_on_titan"),
            recentActivityText = "Elden Ring'e 10/10 verdi",
            totalHours = 640L
        ),
        FriendshipDoc(
            id = "friend_zeynep",
            friendUsername = "zeynepak",
            friendDisplayName = "Zeynep Aksoy",
            friendAvatarIndex = 2L,
            friendBio = "RPG + Bilim Kurgu + Anime arşivi",
            status = FriendshipStatus.ACCEPTED.name,
            compatibilityScore = 88L,
            sharedMediaIds = listOf("interstellar", "baldurs_gate_3", "arcane", "elden_ring"),
            recentActivityText = "Baldur's Gate 3'te 140 saati geçti",
            totalHours = 518L
        ),
        FriendshipDoc(
            id = "friend_mert",
            friendUsername = "mertyilmaz",
            friendDisplayName = "Mert Yılmaz",
            friendAvatarIndex = 3L,
            friendBio = "Açık dünya avcısı & gece dizi maratoncusu",
            status = FriendshipStatus.ACCEPTED.name,
            compatibilityScore = 81L,
            sharedMediaIds = listOf("cyberpunk_2077", "rdr2", "breaking_bad", "god_of_war_ragnarok"),
            recentActivityText = "Cyberpunk 2077 bitirdi (9.5★)",
            totalHours = 472L
        ),
        FriendshipDoc(
            id = "friend_defne",
            friendUsername = "defnesahin",
            friendDisplayName = "Defne Şahin",
            friendAvatarIndex = 4L,
            friendBio = "Sinematografi & A24 / Nolan koleksiyonu",
            status = FriendshipStatus.PENDING_INCOMING.name,
            compatibilityScore = 86L,
            sharedMediaIds = listOf("interstellar", "dune_part_two", "spider_verse", "the_last_of_us"),
            recentActivityText = "Dune: Çöl Gezegeni 2 izledi",
            totalHours = 325L
        )
    )

    val starterActivitySeeds: List<ActivityDoc> = listOf(
        ActivityDoc(
            id = "act_1",
            actorName = "Ege Kaya",
            actorAvatarIndex = 1L,
            mediaId = "elden_ring",
            mediaTitle = "Elden Ring",
            mediaType = MediaType.GAME.name,
            actionType = ActivityActionType.COMPLETED.name,
            rating = 10.0,
            comment = "Malenia düştü! 112 saatlik efsane yolculuk bitti."
        ),
        ActivityDoc(
            id = "act_2",
            actorName = "Zeynep Aksoy",
            actorAvatarIndex = 2L,
            mediaId = "interstellar",
            mediaTitle = "Interstellar",
            mediaType = MediaType.MOVIE.name,
            actionType = ActivityActionType.RATED.name,
            rating = 10.0,
            comment = "Yeniden izledim, müzikleri hâlâ tüylerimi ürpertiyor."
        ),
        ActivityDoc(
            id = "act_3",
            actorName = "Mert Yılmaz",
            actorAvatarIndex = 3L,
            mediaId = "cyberpunk_2077",
            mediaTitle = "Cyberpunk 2077",
            mediaType = MediaType.GAME.name,
            actionType = ActivityActionType.STARTED.name,
            rating = 9.5,
            comment = "Phantom Liberty DLC'sine başladım, Dogtown atmosferi müthiş."
        ),
        ActivityDoc(
            id = "act_4",
            actorName = "Defne Şahin",
            actorAvatarIndex = 4L,
            mediaId = "the_last_of_us",
            mediaTitle = "The Last of Us",
            mediaType = MediaType.SERIES.name,
            actionType = ActivityActionType.RATED.name,
            rating = 9.5,
            comment = "Sezon finali sonrası hâlâ etkisindeyim."
        )
    ) + CatalogExpansion.extraActivities
}
