package com.example.data.local

import com.example.R
import com.example.model.PremiumMediaCategory
import com.example.model.PremiumMovieEntry

object PremiumCatalogData {

    private val releasedMovies: List<PremiumMovieEntry> = listOf(
        // === FEATURED SOUTH MOVIE (USER PROVIDED ARTWORK) ===
        PremiumMovieEntry(
            id = "south_scene_movie",
            title = "Scene",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH MOVIE",
            genre = "Crime • Mystery • Thriller",
            languages = listOf("Hindi Dubbed", "Malayalam", "Tamil"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD", "480p"),
            posterResId = R.drawable.img_south_scene_movie,
            features = listOf(
                "South Indian Crime & Mystery Thriller",
                "100% Free — No Payment Required",
                "HD / Full HD Direct Redirect"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/LdraUCQelV",
            hasOriginalPosterArtwork = true,
            isTrending = true
        ),

        // === LATEST DECEMBER 23, 2026 ADDITIONS & UPDATED LINKS ===
        PremiumMovieEntry(
            id = "hollywood_sengkolo_black_magic_woman_2026",
            title = "Sengkolo: Black Magic Woman",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "NEW • HINDI DUBBED",
            genre = "Supernatural • Horror Thriller",
            languages = listOf("Hindi Dubbed", "Indonesian"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD", "Transfer.it High Speed"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Supernatural Horror Thriller (Hindi Dubbed)",
                "Direct Transfer.it High-Speed Cloud Link",
                "1080p HD Clean Hindi Audio"
            ),
            directRedirectUrl = "https://transfer.it/t/oADMTGx1ERhI",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "avengers_doomsday_2026",
            title = "Avengers: Doomsday",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "UPDATED • 2026",
            genre = "Superhero • Multiverse Action",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • Transfer.it",
            qualityOptions = listOf("1080p Full HD", "Hindi Dubbed", "Transfer.it High Speed"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "Marvel Studios Multiverse Event Film (2026)",
                "Updated Direct Transfer.it High-Speed Cloud Link",
                "Hindi Dubbed Instant Watch & Download"
            ),
            directRedirectUrl = "https://transfer.it/t/hyzQrbpHVZxZ",
            isNewRelease = true,
            isTrending = true,
            isUpcoming = false,
            upcomingReleaseDate = ""
        ),
        PremiumMovieEntry(
            id = "hollywood_avengers_endgame_encore_2026",
            title = "Avengers: Endgame Encore",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "JIOHOTSTAR • HINDI",
            genre = "Superhero • Epic Action",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • JioHotstar",
            qualityOptions = listOf("1080p Full HD", "720p HD", "Transfer.it High Speed"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "Avengers: Endgame Encore Edition (2026 JioHotstar)",
                "Direct Transfer.it High-Speed Hindi Dubbed Link",
                "HD Quality Ready"
            ),
            directRedirectUrl = "https://transfer.it/t/wHC4POwTjRrJ",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "hollywood_citizen_vigilante_2026",
            title = "Citizen Vigilante",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "JIOHOTSTAR • HINDI",
            genre = "Action • Crime Thriller",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • JioHotstar",
            qualityOptions = listOf("1080p Full HD", "720p HD", "Transfer.it High Speed"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 Action Crime Thriller (JioHotstar Hindi Dubbed)",
                "Direct Transfer.it Fast Cloud Server",
                "Full HD Instant Playback"
            ),
            directRedirectUrl = "https://transfer.it/t/b2JfHLoHgBxJ",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "series_octopus_s01_2026",
            title = "Octopus (Season 1 Complete)",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "ZEE5 • HINDI S01",
            genre = "Crime • Suspense Thriller",
            languages = listOf("Hindi", "Tamil"),
            durationOrSeasons = "Season 1 • Complete",
            qualityOptions = listOf("1080p Full HD", "720p HD", "Transfer.it High Speed"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "ZEE5 2026 Hindi Season 1 Complete Web Series",
                "Direct Transfer.it High-Speed Cloud Bundle",
                "All Episodes Ready in HD"
            ),
            directRedirectUrl = "https://transfer.it/t/F7QsePxVUbCR",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "south_pluto_2026",
            title = "Pluto",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH • NEW",
            genre = "Sci-Fi • Comedy Adventure",
            languages = listOf("Malayalam", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD", "Transfer.it High Speed"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 South Sci-Fi Comedy Adventure",
                "Direct Transfer.it Fast Cloud Server",
                "1080p HD Playback Support"
            ),
            directRedirectUrl = "https://transfer.it/t/bSPSnDgTVT4J",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "bollywood_pastt_tense_2026",
            title = "Pastt Tense",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "NEW • HINDI",
            genre = "Drama • Mystery",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD", "R2 Cloud Direct"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Hindi Drama starring Paresh Rawal & Aditya Rawal",
                "Direct High-Speed R2 Cloud Stream",
                "Instant In-App ExoPlayer Playback"
            ),
            directRedirectUrl = "https://pub-54e2a12be850445595650ffdfc80b76f.r2.dev/399df264c956ee93af3917ef926ece87?token=1798028531",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "bollywood_love_scam_aur_dhoka_2026",
            title = "Love, Scam aur Dhoka: The Sukesh Chandrashekhar Story",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "NETFLIX • HINDI",
            genre = "True Crime • Documentary",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Feature • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD", "R2 Cloud Direct"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 True-Crime Special on Sukesh Chandrashekhar Case",
                "Direct Fast R2 Cloud Stream",
                "Instant In-App HD Playback"
            ),
            directRedirectUrl = "https://pub-fbf5699909a24ebebc0e5e953805e329.r2.dev/cf8fe693b427ea1bea45e84c63f2df2b?token=1798028966",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "south_melcow_pondicherry_2026",
            title = "Melcow Pondicherry",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH • NEW",
            genre = "Adventure • Comedy Thriller",
            languages = listOf("Malayalam", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD", "R2 Cloud Direct"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 South Adventure Comedy Road-Trip Thriller",
                "Direct High-Speed R2 Cloud Stream",
                "Instant In-App HD Playback"
            ),
            directRedirectUrl = "https://pub-4e0da22047154b1b9bc364d7e5efe56d.r2.dev/cb263422edccc3f40376c83c1177bd37?token=1798028528",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "hollywood_hunger_games_sunrise_reaping_2026",
            title = "The Hunger Games: Sunrise on the Reaping (Unofficial)",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "NEW • R2 DIRECT",
            genre = "Sci-Fi • Action Adventure",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD", "R2 Cloud Direct"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "2026 Dystopian Survival Action Release (Unofficial)",
                "Direct High-Speed R2 Cloud Stream",
                "Instant In-App ExoPlayer Playback"
            ),
            directRedirectUrl = "https://pub-781d8081f0054831a28063b22713dd5c.r2.dev/b2a299b88a2bcfb4b8ae63fa7f25d084?token=1798028086",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "hollywood_the_rules_of_the_game_2026",
            title = "The Rules of the Game",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "NEW • R2 DIRECT",
            genre = "Survival • Psychological Horror",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD", "R2 Cloud Direct"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Psychological Survival Thriller",
                "Direct High-Speed R2 Cloud Stream",
                "Instant In-App ExoPlayer Playback"
            ),
            directRedirectUrl = "https://pub-6df500a143704f8ca7eecee7a4524060.r2.dev/3a3bb785817de165dfe17cb4cdceac94?token=1798029518",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "south_killr_2026",
            title = "KillR",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH • HINDI DUBBED",
            genre = "Sci-Fi • Action Thriller",
            languages = listOf("Hindi Dubbed", "Telugu"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD", "Gofile Cloud"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 Telugu Sci-Fi Action Thriller (Hindi Dubbed)",
                "Direct Gofile Cloud Server",
                "HD Quality Ready"
            ),
            directRedirectUrl = "https://gofile.io/d/HTWw9Zoo",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "hollywood_the_chosen_three_kings_2026",
            title = "The Chosen: The Three Kings",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "NETFLIX • HINDI",
            genre = "Historical • Epic Drama",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • Netflix",
            qualityOptions = listOf("1080p Full HD", "720p HD", "Pixeldrain Fast"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "2026 Netflix Hindi Dubbed Epic Release",
                "Direct Pixeldrain High-Speed Server",
                "Clean Audio & HD Print"
            ),
            directRedirectUrl = "https://pixeldrain.dev/u/KWn3tppN",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "south_harudu_2026",
            title = "Harudu",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH • NEW",
            genre = "Action • Crime Drama",
            languages = listOf("Telugu", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD", "Pixeldrain Fast"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 Telugu Cop Action Crime Drama",
                "Direct Pixeldrain High-Speed Server",
                "1080p HD Stream & Download"
            ),
            directRedirectUrl = "https://pixeldrain.dev/u/vSUEPEip",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "series_frisco_king_2026",
            title = "Frisco King",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "SERIES • NEW",
            genre = "Crime • Comedy Drama",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Season 1 • Streaming",
            qualityOptions = listOf("1080p Full HD", "720p HD", "Pixeldrain Fast"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 Crime Comedy-Drama Series starring Samuel L. Jackson",
                "Direct Pixeldrain High-Speed Server",
                "Full HD Instant Stream & Download"
            ),
            directRedirectUrl = "https://pixeldrain.dev/u/bUEgDTmw",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_your_mother_2026",
            title = "Your Mother Your Mother Your Mother",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "HINDI DUBBED • NEW",
            genre = "Action • Crime Thriller",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD", "Pixeldrain Fast"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 Action Thriller starring Mahershala Ali (Hindi Dubbed)",
                "Direct Pixeldrain High-Speed Server",
                "Clean Hindi Audio & HD Print"
            ),
            directRedirectUrl = "https://pixeldrain.dev/u/LFdyvPxp",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "series_tantara_2026",
            title = "Tantara",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "NETFLIX • SERIES",
            genre = "Period • Music Drama",
            languages = listOf("Korean", "Hindi Dubbed"),
            durationOrSeasons = "Season 1 • Streaming",
            qualityOptions = listOf("1080p Full HD", "720p HD", "Pixeldrain Fast"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "2026 Period Showbiz Drama Series",
                "Direct Pixeldrain High-Speed Server",
                "1080p HD Stream & Download"
            ),
            directRedirectUrl = "https://pixeldrain.dev/u/L8xdE2Xt",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_dune_part_three_2026",
            title = "Dune: Part Three",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "NOW AVAILABLE • 2026",
            genre = "Sci-Fi • Epic Adventure",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p HDTS",
            qualityOptions = listOf("1080p HDTS", "Hindi Dubbed", "Direct Server Link"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "Sci-Fi Saga Conclusion by Denis Villeneuve (2026)",
                "Hindi Dubbed Direct 52Filmyzilla 1080p HDTS Server Link",
                "Instant Fast Download & Playback"
            ),
            directRedirectUrl = "https://www.52filmyzilla.com/server/40988/Dune-Part-Three-(2026)-Hindi-Dubbed-Movie-1080p-HDTS.mkv.html",
            isNewRelease = true,
            isTrending = true,
            isUpcoming = false,
            upcomingReleaseDate = ""
        ),
        PremiumMovieEntry(
            id = "series_sacred_jewel_s01",
            title = "Sacred Jewel S01 (EP01)",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "SERIES • EP01",
            genre = "Mystery • Fantasy Adventure",
            languages = listOf("Hindi"),
            durationOrSeasons = "Season 1 • EP01",
            qualityOptions = listOf("1080p Full HD", "720p HD", "Transfer.it High Speed"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "2026 Hindi Web Series Season 1 Episode 1",
                "Direct Transfer.it Fast Cloud Link",
                "HD Quality Ready"
            ),
            directRedirectUrl = "https://transfer.it/t/FDPHWS5FBDKA",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "hollywood_the_night_mother_returns_home_2026",
            title = "The Night Mother Returns Home",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "AMZN • HINDI",
            genre = "Horror • Mystery Thriller",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • AMZN",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Amazon Original Hindi Dubbed Release",
                "Direct High-Speed R2 Cloud Stream & Download",
                "Clean Hindi Audio & HD Print"
            ),
            directRedirectUrl = "https://pub-7eeac0482e864410aecd740e265118b1.r2.dev/b02363871d4d74ef5a6bac5b183f91ff?token=1798029310",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "hollywood_rise_of_the_conqueror_2026",
            title = "Rise of the Conqueror",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "AMZN • HINDI",
            genre = "Action • Historical Epic",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • AMZN",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "2026 Epic Action Adventure (AMZN Hindi Dubbed)",
                "Direct Fast R2 Cloud Server",
                "Full HD Instant Playback"
            ),
            directRedirectUrl = "https://pub-fbf5699909a24ebebc0e5e953805e329.r2.dev/95f3f4a21adda13daefa7d3b5dbb2059?token=1797582423",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "series_ot8_mrityulok_s01",
            title = "OT-8 Mrityulok S01",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "SERIES • S01 COMPLETE",
            genre = "Sci-Fi • Mystery Thriller",
            languages = listOf("Hindi"),
            durationOrSeasons = "Season 1 • Complete",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Hindi Season 1 Complete Series",
                "Direct High-Speed Cloud Download & Watch",
                "All Episodes Bundled in HD"
            ),
            directRedirectUrl = "https://pub-c3bd6ef619654022a9d0342bdf1742be.r2.dev/abecdd59a665c19c14b5ea9e41f3ccef?token=1797588458",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "hollywood_500_miles_2026",
            title = "500 Miles",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "AMZN • HINDI",
            genre = "Adventure • Drama",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • AMZN",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 Amazon Release Hindi Dubbed",
                "Direct Fast R2 Cloud Link",
                "1080p HD Clean Audio"
            ),
            directRedirectUrl = "https://pub-e22f4fe06c3d48a1b1e5403325cb7a94.r2.dev/95b991c0c216b44e67fac3b60f7be2f9?token=1797585860",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_give_me_some_sugah_2026",
            title = "Give Me Some Sugah",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "NETFLIX • HINDI",
            genre = "Comedy • Drama",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • Netflix",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 Netflix Hindi Dubbed Feature",
                "Direct Fast R2 Cloud Stream",
                "Crisp HD Playback"
            ),
            directRedirectUrl = "https://pub-b79f22a47480426184fd13abcbe27c97.r2.dev/b42622d7e83b56d4400353c87700bf2b?token=1797588587",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_deadly_affair_pamela_smart_2026",
            title = "A Deadly Affair: The Pamela Smart Story",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "NETFLIX • HINDI",
            genre = "Crime • True Drama Thriller",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • Netflix",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Netflix True Crime Thriller (Hindi Dubbed)",
                "Direct R2 Cloud Fast Link",
                "1080p HD Ready"
            ),
            directRedirectUrl = "https://pub-c3bd6ef619654022a9d0342bdf1742be.r2.dev/4b5d9792be8734e538c6e925827f02ac?token=1797587383",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "series_beast_games_world_champions_s03",
            title = "Beast Games: World Champions S03",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "AMZN • S03 COMPLETE",
            genre = "Reality • Competition",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Season 3 • Complete",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "Season 3 Complete AMZN Hindi Release",
                "High-Stakes Global Challenge Show",
                "Direct Fast R2 Cloud Download"
            ),
            directRedirectUrl = "https://pub-6df500a143704f8ca7eecee7a4524060.r2.dev/31eb367b586c73929202a4ec5edcd8b2?token=1797588720",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "hollywood_november_1963_2026",
            title = "November 1963",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "HQ HINDI • 2026",
            genre = "History • Mystery Thriller",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • HQ",
            qualityOptions = listOf("1080p HQ", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Historical Conspiracy Thriller (HQ Hindi Dubbed)",
                "Direct R2 Cloud Fast Stream",
                "HD Video & Clean Audio"
            ),
            directRedirectUrl = "https://pub-781d8081f0054831a28063b22713dd5c.r2.dev/33ac2a7aaa83278c9b24ae87cba0b882?token=1797588773",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "series_ozark_s04_2022",
            title = "Ozark S04",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2022",
            releaseBadge = "SERIES • S04 COMPLETE",
            genre = "Crime • Drama Thriller",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Season 4 • Complete",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "Ozark Season 4 Complete (Hindi Dubbed)",
                "Direct High-Speed Google Cloud Download",
                "All Finale Episodes in HD"
            ),
            directRedirectUrl = "https://video-downloads.googleusercontent.com/ADGPM2kWT8_2WyYRMBOA0xm8XDrNdFpIGPfZH4snVQS1f8ImIa1WlJxxZN1R46dpzpryiERJB4lijqpihk6oORK8KhhIEC5D-H2fQwqrfc9Q9JVRUUVTaJnUGK5oJrd3E-aKygG715cGZ4GQVfI3CXNAry2L29HGIVaBADXqLsMiiJdACyIl-yehL-jwQsG6CmlE9JVk9dO_MLn0axSSEvaF2L-4h-Rnyjdt4j2u0stLDngwQ_v0LjCqeihNjVMdVib_SAaVY7FcUq1wemMCt7165RP-mptSaKeYZikcSTqDC1d6UBQqfiwwiMN5d7QdOn9-NFN6AmdZpgzDre7Fs0PoqukCHAx2S2zLlE-zfWTFYR2oRFWn5tyNmY35s7h2heMpgdcrEsnZRKenP_Ip-cvnKVn2Wa_IGqOUPxRBeyLuxl7aWl3bOaB5qOtFAi4pUw4wFETpqPgqifKHsudTONsoGUHHMX_uwBfLjeZz4rtpAyv3HSPhDLB_Nj1ppE_PWSu9WF9OVVS-Hl4vaw7sFJU8f5-PFMPN7vQUkkPVUS_hwgCQEyybKxce_FANYKH05mEzeIAl943JTSOOvMmk0plIetxaJ-DxA5FG93gENh0Boogs1dfdnTQ3WK9Byb2lRIceisbADeoUiz4Vwf1ZrPssev7waT3jPCiY6VDvzm5J5CimeyLkgwzn0bmzaU3n_k_jWIbZDt9NVUsXOpE0Fq5SnaMcoNzDMCNzyWxOoJsbMTaI_dNWAs1wZ-5r-fGghVjO2WdRWVKknQizxLqteVkYNbufzBjjTciIU43haaLNFKMN9nGmGtONWcaVSEfKE228XFTfJUn_YrxtX3rieWThq-UjFDMNt4uYoBUKr4WaYXA7eYmLkLNDrG04vxqoWQXiPI7Gl5N2L4EGqm-MHh5W8KnTzT6R8nYnNx1rlwD0vG3LYa5bPrCGebvfy0Wn8X0sUyc4r-wMG5_MZccTbfWQyWTOPexDV_Sij6vj81Dt_SYesSeMnHybfDBErpqo4L9uFU0PwdCQaLRYIsBSH3lRiIGV5qqlylZoZeBdvU072BmcNTdXn4YnCadEgATCNt6F-WHrRS_YKmCBPGfgrG-m7qKLekJCw6ELff0UGDdgLElQqAwUyd-wzFBbSFFCGCXv1vLWjhpW",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "hollywood_ene_repeat_2026",
            title = "ENE Repeat",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "NETFLIX • HINDI",
            genre = "Sci-Fi • Thriller",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • Netflix",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Netflix Original (Hindi Dubbed)",
                "Direct Fast R2 Cloud Download",
                "1080p Full HD Quality"
            ),
            directRedirectUrl = "https://pub-6df500a143704f8ca7eecee7a4524060.r2.dev/f17dacebac1d915cc5ddd64132fdf0df?token=1797588309",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "series_beinteha_ek_anokhi_dastaan_s02",
            title = "Beinteha Ek Anokhi Dastaan S02",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "SERIES • S02 COMPLETE",
            genre = "Romance • Drama Series",
            languages = listOf("Hindi"),
            durationOrSeasons = "Season 2 • Complete",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 Hindi Season 2 Complete Web Series",
                "Direct R2 Cloud Fast Streaming",
                "All Season 2 Episodes Ready"
            ),
            directRedirectUrl = "https://pub-3df8d7f6f1e442df94b0aa4f784b5e0a.r2.dev/a2a7201f458e466e06da4bb2d3707003?token=1797589316",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "bollywood_ramayana_rise_of_a_legend_2026",
            title = "Ramayana: Rise of a Legend",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "JIOHOTSTAR • HINDI",
            genre = "Mythology • Epic Adventure",
            languages = listOf("Hindi Dubbed", "Multi-Audio"),
            durationOrSeasons = "Full Movie • JioHotstar",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "2026 Epic Mythological Feature (JioHotstar Hindi)",
                "Direct High-Speed R2 Cloud Server",
                "Crisp HD Audio & Visuals"
            ),
            directRedirectUrl = "https://pub-c3bd6ef619654022a9d0342bdf1742be.r2.dev/169aab23360d3e07a46ba6f6c27cf18b?token=1797583873",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "hollywood_fight_against_evil_3_2026",
            title = "Fight Against Evil 3",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Martial Arts • Action",
            languages = listOf("Hindi Dubbed"),
            durationOrSeasons = "Full Movie • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 High-Octane Action Sequel (Hindi Dubbed)",
                "1080p WEB-DL Direct Server Link",
                "Clean Hindi Audio"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/40490/Fight-Against-Evil-3-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_the_odyssey_2026",
            title = "The Odyssey",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "BLURAY • 1080p",
            genre = "Mythology • Epic Adventure",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p BluRay",
            qualityOptions = listOf("1080p BluRay", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "2026 Grand Epic Adventure (Hindi Dubbed)",
                "1080p BluRay Direct Server",
                "Studio Quality Video & Audio"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/40475/The-Odyssey-(2026)-Hindi-Dubbed-Movie-1080p-BluRay.mkv.html",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "hollywood_evil_dead_burn_2026",
            title = "Evil Dead Burn",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Horror • Supernatural Thriller",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Horror Franchise Release (Hindi Dubbed)",
                "1080p WEB-DL Direct Download",
                "Crisp HD Audio & Print"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/38612/Evil-Dead-Burn-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "hollywood_in_the_grey_2026",
            title = "In The Grey",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Action • Heist Thriller",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 Guy Ritchie Action Thriller (Hindi Dubbed)",
                "1080p WEB-DL Direct Server",
                "HD Video Ready"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/38352/In-The-Grey-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_lee_cronins_the_mummy_2026",
            title = "Lee Cronin's The Mummy",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Horror • Mystery Adventure",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Supernatural Horror Reboot (Hindi Dubbed)",
                "1080p WEB-DL Direct Cloud Server",
                "Clean Hindi Dubbed Track"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/37007/Lee-Cronins-The-Mummy-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_project_hail_mary_2026",
            title = "Project Hail Mary",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "HDCAM • 1080p",
            genre = "Sci-Fi • Space Adventure",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p HDCAM",
            qualityOptions = listOf("1080p HDCAM", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "2026 Sci-Fi Space Survival Movie (Hindi Dubbed)",
                "1080p Direct Fast Server Link",
                "Ryan Gosling Sci-Fi Feature"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/36254/Project-Hail-Mary-(2026)-Hindi-Dubbed-Movie-1080p-HDCAM.mkv.html",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "hollywood_pretty_lethal_2026",
            title = "Pretty Lethal",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Action • Thriller",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 Action Thriller (Hindi Dubbed)",
                "1080p WEB-DL Direct Link",
                "HD Playback Ready"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/36189/Pretty-Lethal-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_peaky_blinders_immortal_man_2026",
            title = "Peaky Blinders: The Immortal Man",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Crime • Period Drama",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Peaky Blinders Feature Film (Hindi Dubbed)",
                "1080p WEB-DL Direct Server",
                "Crisp HD Video & Clean Audio"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/36143/Peaky-Blinders-The-Immortal-Man-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "hollywood_one_mile_chapter_two_2026",
            title = "One Mile: Chapter Two",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Action • Thriller",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 Action Survival Sequel (Hindi Dubbed)",
                "1080p WEB-DL Direct Server",
                "HD Quality Available"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/36050/One-Mile-Chapter-Two-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_war_machine_2026",
            title = "War Machine",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Sci-Fi • Military Action",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 Sci-Fi Combat Action (Hindi Dubbed)",
                "1080p WEB-DL Direct Link",
                "Full HD Audio & Visuals"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/35899/War-Machine-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_the_bluff_2026",
            title = "The Bluff",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Action • Period Swashbuckler",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "2026 Pirate Action Drama (Hindi Dubbed)",
                "1080p WEB-DL Direct Server",
                "HD Ready"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/35798/The-Bluff-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_firebreak_2026",
            title = "Firebreak",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Action • Survival Thriller",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 Survival Thriller (Hindi Dubbed)",
                "1080p WEB-DL Direct Link",
                "Clean Hindi Audio"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/35724/Firebreak-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_the_swedish_connection_2026",
            title = "The Swedish Connection",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "History • Crime Drama",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Crime Drama (Hindi Dubbed)",
                "1080p WEB-DL Direct Link",
                "HD Clear Print"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/35706/The-Swedish-Connection-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_28_years_later_bone_temple_2026",
            title = "28 Years Later: The Bone Temple",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Horror • Post-Apocalyptic Thriller",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Survival Horror Sequel (Hindi Dubbed)",
                "1080p WEB-DL Direct Link",
                "HD Playback Ready"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/35649/28-Years-Later-The-Bone-Temple-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "hollywood_one_last_adventure_stranger_things_5_2026",
            title = "One Last Adventure: Stranger Things 5",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Documentary • Sci-Fi Special",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Feature • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "The Making of Stranger Things 5 (Hindi Dubbed)",
                "1080p WEB-DL Direct Link",
                "HD Documentary Special"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/35116/One-Last-Adventure-The-Making-Of-Stranger-Things-5-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_the_rip_2026",
            title = "The Rip",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Crime • Police Thriller",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Crime Investigation Thriller (Hindi Dubbed)",
                "1080p WEB-DL Direct Link",
                "Clean Hindi Audio"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/35181/The-Rip-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_tyler_perrys_joes_college_road_trip_2026",
            title = "Tyler Perry's Joe's College Road Trip",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Comedy • Family Road Trip",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 Madea Universe Comedy (Hindi Dubbed)",
                "1080p WEB-DL Direct Link",
                "HD Quality Ready"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/35636/Tyler-Perrys-Joes-College-Road-Trip-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_mercy_2026",
            title = "Mercy",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Sci-Fi • Crime Thriller",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Sci-Fi Courtroom Thriller (Hindi Dubbed)",
                "1080p WEB-DL Direct Server",
                "HD Print Available"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/35653/Mercy-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_twisted_2026",
            title = "Twisted",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEBRIP • 1080p",
            genre = "Mystery • Psychological Thriller",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p WebRip",
            qualityOptions = listOf("1080p WebRip", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Psychological Suspense Thriller (Hindi Dubbed)",
                "1080p WebRip Direct Link",
                "HD Audio & Print"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/35559/Twisted-(2026)-Hindi-Dubbed-Movie-1080p-WebRip.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_queen_of_chess_2026",
            title = "Queen of Chess",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Biography • Sports Drama",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "2026 Inspiring Chess Drama (Hindi Dubbed)",
                "1080p WEB-DL Direct Link",
                "Clean HD Playback"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/35468/Queen-Of-Chess-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_investigation_of_lucy_letby_2026",
            title = "The Investigation of Lucy Letby",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Crime • Documentary Drama",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 True Crime Investigation (Hindi Dubbed)",
                "1080p WEB-DL Direct Server",
                "HD Quality Ready"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/35406/The-Investigation-Of-Lucy-Letby-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_the_wrecking_crew_2026",
            title = "The Wrecking Crew",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Action • Buddy Comedy",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 Action Comedy Feature (Hindi Dubbed)",
                "1080p WEB-DL Direct Link",
                "HD Video & Clean Audio"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/35314/The-Wrecking-Crew-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_the_big_fake_2026",
            title = "The Big Fake",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Crime • Heist Comedy",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 Heist & Con Comedy (Hindi Dubbed)",
                "1080p WEB-DL Direct Server",
                "Full HD Print"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/35279/The-Big-Fake-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_housemaid_2026",
            title = "Housemaid",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Mystery • Psychological Thriller",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Psychological Suspense Thriller (Hindi Dubbed)",
                "1080p WEB-DL Direct Link",
                "HD Quality Playback"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/35788/Housemaid-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_pavane_2026",
            title = "Pavane",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 720p",
            genre = "Romance • Drama",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 720p WEB-DL",
            qualityOptions = listOf("720p WEB-DL", "HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 Romantic Drama (Hindi Dubbed)",
                "720p WEB-DL Direct Server",
                "Clean Hindi Audio"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/35730/Pavane-(2026)-Hindi-Dubbed-Movie-720p-Web-DL.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_louis_theroux_manosphere_2026",
            title = "Louis Theroux: Inside the Manosphere",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Documentary • Investigative",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Feature • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Investigative Documentary (Hindi Dubbed)",
                "1080p WEB-DL Direct Link",
                "HD Video Ready"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/35970/Louis-Theroux-Inside-The-Manosphere-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_anecdotes_of_ape_mountain_2026",
            title = "Anecdotes of Ape Mountain",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Adventure • Mystery",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "2026 Adventure Feature (Hindi Dubbed)",
                "1080p WEB-DL Direct Server",
                "HD Ready"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/36601/Anecdotes-Of-Ape-Mountain-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_apex_2026",
            title = "Apex",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Action • Survival Thriller",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 Survival Action Thriller (Hindi Dubbed)",
                "1080p WEB-DL Direct Link",
                "Full HD Print"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/36590/Apex-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_180_2026",
            title = "180",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "WEB-DL • 1080p",
            genre = "Thriller • Drama",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p WEB-DL",
            qualityOptions = listOf("1080p WEB-DL", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Thriller Drama (Hindi Dubbed)",
                "1080p WEB-DL Direct Link",
                "HD Video & Clean Audio"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/36548/180-(2026)-Hindi-Dubbed-Movie-1080p-Web-DL.mkv.html",
            isNewRelease = true
        ),
        PremiumMovieEntry(
            id = "hollywood_greenland_2_migration_2026",
            title = "Greenland 2: Migration",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "BLURAY • 1080p",
            genre = "Disaster • Sci-Fi Action",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p BluRay",
            qualityOptions = listOf("1080p BluRay", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 Gerard Butler Disaster Survival Sequel (Hindi Dubbed)",
                "1080p BluRay Direct Server",
                "Crisp HD Playback"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/36563/Greenland-2-Migration-(2026)-Hindi-Dubbed-Movie-1080p-BluRay.mkv.html",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "hollywood_star_wars_mandalorian_grogu_2026",
            title = "Star Wars: The Mandalorian and Grogu",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "HDRIP • 1080p",
            genre = "Sci-Fi • Space Epic",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p HDRip",
            qualityOptions = listOf("1080p HDRip", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "2026 Star Wars Theatrical Event Film (Hindi Dubbed)",
                "1080p HDRip Direct Server",
                "HD Video & Audio"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/37324/Star-Wars-The-Mandalorian-And-Grogu-(2026)-Hindi-Dubbed-Movie-1080p-HDRip.mkv.html",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "hollywood_minions_and_monsters_2026",
            title = "Minions & Monsters",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "HDTC • 1080p",
            genre = "Animation • Family Comedy",
            languages = listOf("Hindi Dubbed", "English"),
            durationOrSeasons = "Full Movie • 1080p HDTC",
            qualityOptions = listOf("1080p HDTC", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 Animated Family Comedy (Hindi Dubbed)",
                "1080p HDTC Direct Link",
                "Fun for Kids & Family"
            ),
            directRedirectUrl = "https://www.filmyzilla108.com/server/37623/Minions-&-Monsters-(2026)-Hindi-Dubbed-Movie-1080p-HDTC.mkv.html",
            isNewRelease = true,
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "hollywood_fall_2_deadpoint_2026",
            title = "Fall 2 - Deadpoint",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "HOLLYWOOD • 2026",
            genre = "Survival • Action Thriller",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 High-Altitude Survival Thriller Sequel",
                "100% Free • Direct Cloud Link",
                "Dual Audio HD Support"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/mltTMzWBIQ",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "hollywood_proxies_2026",
            title = "Proxies",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "SCI-FI • 2026",
            genre = "Sci-Fi • Mystery Thriller",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Sci-Fi & Cyber Thriller",
                "100% Free • Direct Cloud Link",
                "HD Quality Ready"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/kZ1tvwDmyF"
        ),
        PremiumMovieEntry(
            id = "bollywood_om_operation_mole_2026",
            title = "O.M - Operation Mole",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "ACTION • 2026",
            genre = "Spy • Espionage Thriller",
            languages = listOf("Hindi", "English"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 Undercover Spy Action Feature",
                "100% Free • Direct Cloud Link",
                "HD Clear Audio & Print"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/5X0v7SfKOU",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "south_secret_of_kalinga_2026",
            title = "Secret of Kalinga",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH • 2026",
            genre = "Mystery • Historical Action",
            languages = listOf("Hindi Dubbed", "South Audio"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "2026 Historical Mystery Adventure",
                "100% Free • Direct Cloud Link",
                "HD Playback Ready"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/YoyX9kUQNZ"
        ),
        PremiumMovieEntry(
            id = "south_bhogi_2026",
            title = "Bhogi",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH • 2026",
            genre = "Action • Intense Drama",
            languages = listOf("Telugu", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 South Action Drama Release",
                "100% Free • Direct Cloud Link",
                "Full HD Print"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/xCkhYYxoDd"
        ),
        PremiumMovieEntry(
            id = "bollywood_dnk_2026",
            title = "DNK",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "THRILLER • 2026",
            genre = "Action • Suspense Thriller",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Action & Suspense Release",
                "100% Free • Direct Cloud Link",
                "HD Quality Available"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/7y5sjQGefj"
        ),
        PremiumMovieEntry(
            id = "south_itllu_arjuna_2026",
            title = "Itllu Arjuna",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH • HINDI",
            genre = "Romantic • Family Drama",
            languages = listOf("Hindi Dubbed", "Telugu"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD", "Transfer.it High Speed"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 South Romantic Action Entertainer (Hindi)",
                "Direct Transfer.it Fast Cloud Link",
                "HD Video & Audio"
            ),
            directRedirectUrl = "https://transfer.it/t/BSpXLHo3EJhY",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "hollywood_how_to_make_a_killing_2026",
            title = "How to Make a Killing",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "HOLLYWOOD • 2026",
            genre = "Crime • Dark Comedy Thriller",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 Hollywood Dark Comedy Heist Thriller",
                "100% Free • Direct Cloud Link",
                "Crisp HD Playback"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/bpvYJ5SccP",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "bollywood_aaram_2026",
            title = "Aaram",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "BOLLYWOOD • 2026",
            genre = "Drama • Storytelling",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 Hindi Feature Film",
                "100% Free • Direct Cloud Link",
                "HD Print Ready"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/T9blRdU0Id"
        ),
        PremiumMovieEntry(
            id = "bollywood_kheti_2026",
            title = "Kheti",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "HINDI • 2026",
            genre = "Rural • Social Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • 1080p HDTC",
            qualityOptions = listOf("1080p HDTC", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "2026 Hindi Movie (1080p HDTC)",
                "100% Free • Direct Server Link",
                "Clean Hindi Audio"
            ),
            directRedirectUrl = "https://www.filmyzilla97.com/server/40572/Kheti-(2026)-Hindi-Movie-1080p-HDTC.mkv.html",
            isTrending = true
        ),

        // === NEWLY ADDED MOVIES & SERIES ===
        PremiumMovieEntry(
            id = "series_lotr_rings_of_power_s03",
            title = "The Lord of the Rings - The Rings of Power S03",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "SERIES • S03",
            genre = "Fantasy • Epic Adventure",
            languages = listOf("Hindi", "English"),
            durationOrSeasons = "Season 3 • Complete",
            qualityOptions = listOf("1080p HEVC", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "Season 3 Complete Dual Audio (Hindi + English)",
                "100% Free • Direct Episode Link",
                "HEVC HD with ESub"
            ),
            directRedirectUrl = "https://linkmake.in/view/au4iJT1vt5",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "series_blade_runner_2099_s01",
            title = "Blade Runner 2099 S01",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "SCI-FI • S01",
            genre = "Sci-Fi • Cyberpunk Thriller",
            languages = listOf("Hindi", "English"),
            durationOrSeasons = "Season 1 • Complete",
            qualityOptions = listOf("1080p HEVC", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "Season 1 Completed Dual Audio (Hindi + English)",
                "100% Free • Direct Series Redirect",
                "HEVC HD with ESub"
            ),
            directRedirectUrl = "https://linkmake.in/view/c9bqkgdZ5D",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "south_garividi_lakshmi_2026",
            title = "Garividi Lakshmi",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH • 2026",
            genre = "South • Drama",
            languages = listOf("Hindi", "Telugu"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "UnCut South Movie (Hindi DD5.1 + Telugu)",
                "100% Free • Direct Cloud Link",
                "HD 1080p with ESub"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/v2LIWk0td5",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "south_mayookha_2026",
            title = "Mayookha",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH • 2026",
            genre = "South • Drama",
            languages = listOf("Hindi", "Telugu"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "UnCut South Movie (Hindi DD5.1 + Telugu)",
                "100% Free • Direct Cloud Link",
                "HD 1080p with ESub"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/vZpJGtsCph",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "south_jailer_2",
            title = "Jailer 2",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH • 2026",
            genre = "Mass Action • Thriller",
            languages = listOf("Tamil", "Hindi Dubbed", "Telugu"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "High-Octane South Action Sequel (2026)",
                "100% Free • Direct Safe Drive Link",
                "Multi-Audio HD Support"
            ),
            directRedirectUrl = "https://new8.filesdl.top/drive/ZFIjaAnMBQ?d=1",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "bollywood_drishyam_3",
            title = "Drishyam 3 - The Conclusion",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "THRILLER • 2026",
            genre = "Crime • Mystery • Suspense",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "Final Chapter Crime Suspense Thriller (2026)",
                "100% Free • Direct Drive Redirect",
                "Crisp HD Playback & Download"
            ),
            directRedirectUrl = "https://new8.filesdl.top/drive/AhA6kXo4P1",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "series_panchayat_s05",
            title = "Panchayat S05",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "SERIES • S05",
            genre = "Comedy • Village Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "Season 5 • Complete",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "Season 5 Full Hindi Web Series (2026)",
                "100% Free • All Episodes Direct Link",
                "Family Comedy & Drama"
            ),
            directRedirectUrl = "https://linkmake.in/view/ab52Jl1LAU",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "series_kapil_show_s05",
            title = "The Great Indian Kapil Show S05",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "COMEDY • S05",
            genre = "Stand-up • Variety Comedy",
            languages = listOf("Hindi"),
            durationOrSeasons = "Season 5 • Episodes",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "Comedy & Celebrity Talk Show Season 5",
                "100% Free • Direct Episode Access",
                "HD Audio & Video"
            ),
            directRedirectUrl = "https://linkmake.in/view/jEudqmszYk",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "series_chaalchitra_s01",
            title = "Chaalchitra - The Sacred Frame S01",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "HINDI WEB • S01",
            genre = "Mystery • Thriller Series",
            languages = listOf("Hindi"),
            durationOrSeasons = "Season 1 • Completed",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Hindi Completed Web Series",
                "100% Free • Direct Link Redirect",
                "Gripping Mystery Drama"
            ),
            directRedirectUrl = "https://linkmake.in/view/q8DcyMt0vA"
        ),
        PremiumMovieEntry(
            id = "series_bhedh_s01",
            title = "Bhedh - Sach Ki Keemat S01",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "SERIES • S01",
            genre = "Suspense • Crime Thriller",
            languages = listOf("Hindi"),
            durationOrSeasons = "Season 1 • 2026",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "Hindi Investigative Thriller Series (2026)",
                "100% Free • Safe Direct Link",
                "Full Season HD"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/Z78NBd2eKI"
        ),
        PremiumMovieEntry(
            id = "south_adrakhsa_kutumban",
            title = "Adrakhsa Kutumban",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH MOVIE",
            genre = "Family • Action Drama",
            languages = listOf("Telugu", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "South Family & Action Entertainer",
                "100% Free • Direct Cloud Link",
                "HD Quality Ready"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/WRe89humeT"
        ),
        PremiumMovieEntry(
            id = "bollywood_hanuman_ansh",
            title = "Hanuman Ansh",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "EPIC ACTION",
            genre = "Mythology • Devotional Action",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "Epic Mythological Action Feature",
                "100% Free • Direct Drive Link",
                "Crisp HD Audio & Visuals"
            ),
            directRedirectUrl = "https://new8.filesdl.top/drive/7NLmvNpVSH?d=1"
        ),
        PremiumMovieEntry(
            id = "south_mookuthi_amman_2",
            title = "Mookuthi Amman 2",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH SEQUEL",
            genre = "Fantasy • Devotional Comedy",
            languages = listOf("Tamil", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "South Fantasy & Family Comedy Sequel",
                "100% Free • Direct Cloud Link",
                "HD Clear Print"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/YSW99Hb11l",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "south_pradhama_drishtiya",
            title = "Pradhama Drishtiya Kuttakkar",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH THRILLER",
            genre = "Crime • Investigation",
            languages = listOf("Malayalam", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "South Investigative Crime Drama",
                "100% Free • Direct Safe Redirect",
                "HD Quality Ready"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/0sgsRy9D0G"
        ),
        PremiumMovieEntry(
            id = "bollywood_eetha_2026",
            title = "Eetha",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "BOLLYWOOD • 2026",
            genre = "Hindi • Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 Bollywood Hindi Release",
                "100% Free • Direct Cloud Link",
                "HD Video & Clean Audio"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/CzxCfdihtB",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "bollywood_sahan",
            title = "Sahan",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "HINDI DRAMA",
            genre = "Action • Emotional Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "Intense Hindi Drama & Action",
                "100% Free • Direct Safe Link",
                "Full HD Ready"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/ZVJOHkcA26"
        ),
        PremiumMovieEntry(
            id = "bollywood_maatrbhoomi",
            title = "Maatrbhoomi",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "PATRIOTIC",
            genre = "Patriotic • Action Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "Patriotic Hindi Action Drama",
                "100% Free • Direct Cloud Link",
                "HD Quality Available"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/HHvv1AyoxP"
        ),
        PremiumMovieEntry(
            id = "bollywood_gunmaaster_g9",
            title = "Gunmaaster G9",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "ACTION • 2026",
            genre = "Mass Action • Spy Thriller",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "Bollywood Action Thriller (2026)",
                "100% Free • Direct Safe Link",
                "High-Definition Playback"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/vOqul5Ij9r"
        ),
        PremiumMovieEntry(
            id = "bollywood_narmada_story",
            title = "The Narmada Story",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "DRAMA • 2026",
            genre = "Mystery • Social Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Indian Mystery & Drama Story",
                "100% Free • Direct Cloud Link",
                "HD Audio & Print"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/0D9cd6LmcT"
        ),
        PremiumMovieEntry(
            id = "bollywood_orijinal_2026",
            title = "Orijinal",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "NEW • 2026",
            genre = "Thriller • Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 New Release Thriller",
                "100% Free • Direct Cloud Link",
                "HD Print Ready"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/Ih7AkWEx5A"
        ),
        PremiumMovieEntry(
            id = "bollywood_dalimb_2026",
            title = "Dalimb",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "NEW • 2026",
            genre = "Drama • Storytelling",
            languages = listOf("Hindi", "Marathi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 Indian Drama Feature",
                "100% Free • Direct Safe Redirect",
                "Clean HD Quality"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/MSKiH5Iq3f"
        ),
        PremiumMovieEntry(
            id = "bollywood_jeevan_bheema_con",
            title = "Jeevan Ya Bheema Con",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "COMEDY • 2026",
            genre = "Comedy • Heist Con",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 Hindi Comedy Con Entertainer",
                "100% Free • Direct Cloud Link",
                "HD Video Ready"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/7AEs3UegoW"
        ),
        PremiumMovieEntry(
            id = "south_cult_2026",
            title = "Cult",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "THRILLER • 2026",
            genre = "Mystery • Dark Thriller",
            languages = listOf("Hindi", "South Audio"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Edge-of-Seat Dark Thriller",
                "100% Free • Direct Cloud Link",
                "HD Quality Playback"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/hubKXvo1dy"
        ),
        PremiumMovieEntry(
            id = "hollywood_street_fighter_2026",
            title = "Street Fighter",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "HOLLYWOOD • 2026",
            genre = "Martial Arts • Action",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 Hollywood Martial Arts Action",
                "100% Free • Direct Drive Link",
                "Dual Audio HD Support"
            ),
            directRedirectUrl = "https://new8.filesdl.top/drive/AZFt8TdR1w?d=1",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "hollywood_7_dogs_2026",
            title = "7 Dogs",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "HOLLYWOOD • 2026",
            genre = "Crime • Action Thriller",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 Crime Action Feature",
                "100% Free • Direct Safe Redirect",
                "HD Quality Ready"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/qKp37PtTuv"
        ),
        PremiumMovieEntry(
            id = "hollywood_ice_cream_man_2026",
            title = "Ice Cream Man",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "THRILLER • 2026",
            genre = "Horror • Mystery Thriller",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Suspense & Horror Thriller",
                "100% Free • Direct Cloud Link",
                "HD Audio & Visuals"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/L2OlCD6Gsy"
        ),
        PremiumMovieEntry(
            id = "hollywood_sense_sensibility_2026",
            title = "Sense and Sensibility",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "ROMANCE • 2026",
            genre = "Period Romance • Classic Drama",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 Period Romance Adaptation",
                "100% Free • Direct Cloud Link",
                "Full HD Print"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/VfTdw2qWSb"
        ),
        PremiumMovieEntry(
            id = "hollywood_hope_2026",
            title = "Hope",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "DRAMA • 2026",
            genre = "Sci-Fi • Emotional Drama",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "2026 Feature Drama Release",
                "100% Free • Direct Safe Redirect",
                "HD Playback Ready"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/umrqIQa1BO"
        ),
        PremiumMovieEntry(
            id = "hollywood_in_a_holidays",
            title = "In a Holidays",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "HOLIDAY COMEDY",
            genre = "Romance • Comedy",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "Feel-Good Holiday Rom-Com",
                "100% Free • Direct Cloud Link",
                "HD Quality Ready"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/6t3AsUPY0R"
        ),
        PremiumMovieEntry(
            id = "hollywood_summer_holidays",
            title = "Summer Holidays",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "FAMILY COMEDY",
            genre = "Adventure • Family Comedy",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "Family Adventure & Summer Comedy",
                "100% Free • Direct Cloud Link",
                "Crisp HD Stream & Download"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/gEVo0OFHa2"
        ),
        PremiumMovieEntry(
            id = "series_trinity_s01",
            title = "Trinity S01",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "SERIES • S01",
            genre = "Sci-Fi • Action Thriller",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Season 1 • Complete",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "Season 1 Sci-Fi Thriller Web Series",
                "100% Free • Direct Series Link",
                "HD Episodes Ready"
            ),
            directRedirectUrl = "https://linkmake.in/view/aGuvwk2zm1"
        ),
        PremiumMovieEntry(
            id = "series_melbourne_mates_s01",
            title = "Melbourne Mates S01",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "SERIES • S01",
            genre = "Comedy • Friendship Drama",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Season 1 • Complete",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "Season 1 Comedy Web Series",
                "100% Free • Direct Episode Redirect",
                "HD Playback Support"
            ),
            directRedirectUrl = "https://linkmake.in/view/2Mp3zaoak6"
        ),
        PremiumMovieEntry(
            id = "upcoming_ghar_no_666",
            title = "Ghar No. 666",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "NOW AVAILABLE • 2026",
            genre = "Horror • Mystery Thriller",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD", "BollyDrive Cloud"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "Supernatural Haunted House Horror Thriller (2026)",
                "Direct Fast BollyDrive Cloud Server",
                "1080p / 720p Full HD Instant Watch & Download"
            ),
            directRedirectUrl = "https://bollydrive.bond/file/77221814",
            isNewRelease = true,
            isTrending = true,
            isUpcoming = false,
            upcomingReleaseDate = ""
        )
    )

    // === UPCOMING DECEMBER 2026 RELEASES (DOWNLOAD LOCKED UNTIL THEATRE/OTT RELEASE) ===
    val upcomingDecemberReleases: List<PremiumMovieEntry> = listOf(
        PremiumMovieEntry(
            id = "upcoming_angry_birds_3_2026",
            title = "The Angry Birds Movie 3",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "UPCOMING • DEC 23",
            genre = "Animation • Family Comedy",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Dec 23, 2026",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "Release Date: December 23, 2026 (Paramount)",
                "Animated Holiday Adventure with Red, Chuck & Bomb",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Dec 23, 2026"
        ),
        PremiumMovieEntry(
            id = "upcoming_anna_from_mexico_2026",
            title = "Anna from Mexico",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "UPCOMING • DEC 23",
            genre = "Action • Mass Drama",
            languages = listOf("Kannada", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Dec 23, 2026",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.img_south_scene_movie,
            features = listOf(
                "Release Date: December 23, 2026 (Sandalwood)",
                "Starring Daali Dhananjaya & Reeshma Nanaiah",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Dec 23, 2026"
        ),
        PremiumMovieEntry(
            id = "upcoming_king_2026",
            title = "King",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "UPCOMING • DEC 24",
            genre = "Action • Crime Thriller",
            languages = listOf("Hindi"),
            durationOrSeasons = "Releasing Dec 24, 2026",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "Release Date: December 24, 2026 (Christmas Eve)",
                "High-Stakes Bollywood Action Thriller",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Dec 24, 2026"
        ),
        PremiumMovieEntry(
            id = "upcoming_king_100",
            title = "King 100",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "UPCOMING • DEC 24",
            genre = "Mass Action • Drama",
            languages = listOf("Telugu", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Dec 24, 2026",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "Release Date: December 24, 2026 (Cinemas)",
                "Landmark South Indian Mass Action Feature",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Dec 24, 2026"
        ),
        PremiumMovieEntry(
            id = "upcoming_athimanoharam",
            title = "Athimanoharam",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "UPCOMING • DEC 24",
            genre = "Family • Drama",
            languages = listOf("Malayalam", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Dec 24, 2026",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "Release Date: December 24, 2026 (Christmas Release)",
                "Starring Mohanlal & Meera Jasmine",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Dec 24, 2026"
        ),
        PremiumMovieEntry(
            id = "upcoming_genie_2026",
            title = "Genie",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "UPCOMING • DEC 24",
            genre = "Fantasy • Action Drama",
            languages = listOf("Tamil", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Dec 24, 2026",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "Release Date: December 24, 2026 (Kollywood)",
                "Starring Jayam Ravi & Krithi Shetty",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Dec 24, 2026"
        ),
        PremiumMovieEntry(
            id = "upcoming_jumanji_open_world",
            title = "Jumanji: Open World",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "UPCOMING • DEC 25",
            genre = "Action • Fantasy Adventure",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Dec 25, 2026",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "Release Date: December 25, 2026 (Christmas Day)",
                "Hollywood Jungle Adventure Comedy Sequel",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Dec 25, 2026"
        ),
        PremiumMovieEntry(
            id = "upcoming_haiwaan_2026",
            title = "Haiwaan",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "UPCOMING • DEC 25",
            genre = "Suspense • Crime Thriller",
            languages = listOf("Hindi"),
            durationOrSeasons = "Releasing Dec 25, 2026",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "Release Date: December 25, 2026 (Christmas Release)",
                "Starring Akshay Kumar, Saif Ali Khan & Boman Irani",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Dec 25, 2026"
        ),
        PremiumMovieEntry(
            id = "upcoming_dada_2026",
            title = "Dada",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "UPCOMING • DEC 25",
            genre = "Mass Action • Entertainer",
            languages = listOf("Telugu", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Dec 25, 2026",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.img_south_scene_movie,
            features = listOf(
                "Release Date: December 25, 2026 (Tollywood)",
                "Starring Nandamuri Balakrishna • Dir. Gopichand Malineni",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Dec 25, 2026"
        ),
        PremiumMovieEntry(
            id = "upcoming_werwulf_2026",
            title = "Werwulf",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "UPCOMING • DEC 25",
            genre = "Dark Horror • Thriller",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Dec 25, 2026",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "Release Date: December 25, 2026 (Focus Features)",
                "Gothic Werewolf Horror-Thriller",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Dec 25, 2026"
        ),
        PremiumMovieEntry(
            id = "upcoming_mr_irrelevant_2026",
            title = "Mr. Irrelevant",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "UPCOMING • DEC 25",
            genre = "Sports • Drama",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Dec 25, 2026",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "Release Date: December 25, 2026 (Paramount)",
                "Inspiring Underdog Sports Feature",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Dec 25, 2026"
        ),
        PremiumMovieEntry(
            id = "upcoming_adhure_hum_adhure_tum_2026",
            title = "Adhure Hum Adhure Tum",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "UPCOMING • DEC 25",
            genre = "Romantic Comedy • Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "Releasing Dec 25, 2026",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "Release Date: Late December 2026",
                "Starring Imran Khan & Bhumi Pednekar",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Dec 25, 2026"
        )
    )

    // === UPCOMING JANUARY 2027 RELEASES (SANKRANTI / PONGAL, BOLLYWOOD & HOLLYWOOD) ===
    val upcomingJanuaryReleases: List<PremiumMovieEntry> = listOf(
        PremiumMovieEntry(
            id = "upcoming_mysaa_2027",
            title = "Mysaa",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 01",
            genre = "Action • Thriller",
            languages = listOf("Telugu", "Hindi Dubbed", "Tamil", "Kannada"),
            durationOrSeasons = "Releasing Jan 1, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.img_south_scene_movie,
            features = listOf(
                "Release Date: January 1, 2027 (Pan-India New Year)",
                "Starring Rashmika Mandanna & Guru Somasundaram",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 1, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_pendulum_2027",
            title = "Pendulum",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 01",
            genre = "Horror • Thriller",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Jan 1, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "Release Date: January 1, 2027",
                "Starring Joseph Gordon-Levitt & Phoebe Dynevor",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 1, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_you_deserve_each_other_2027",
            title = "You Deserve Each Other",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 06",
            genre = "Romantic Comedy",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Jan 6, 2027",
            qualityOptions = listOf("OTT Soon", "HD Pending"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "Release Date: January 6, 2027 (Amazon MGM)",
                "Starring Penn Badgley, Meghann Fahy & Justin Long",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 6, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_golmaal_5_2027",
            title = "Golmaal 5",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 08",
            genre = "Comedy • Adventure",
            languages = listOf("Hindi"),
            durationOrSeasons = "Releasing Jan 8, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "Release Date: January 8, 2027 (Rohit Shetty)",
                "Starring Ajay Devgn, Akshay Kumar & Arshad Warsi",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 8, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_mahakali_2027",
            title = "Mahakali",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 08",
            genre = "Mythological • Action Drama",
            languages = listOf("Hindi", "Telugu", "Tamil"),
            durationOrSeasons = "Releasing Jan 8, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "Release Date: January 8, 2027",
                "Starring Akshaye Khanna & Rohit Saraf",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 8, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_padayaatra_2027",
            title = "Padayaatra",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 08",
            genre = "Drama • Social",
            languages = listOf("Malayalam", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Jan 8, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.img_south_scene_movie,
            features = listOf(
                "Release Date: January 8, 2027 (Mollywood)",
                "Malayalam Theatrical Drama Release",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 8, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_artificial_2027",
            title = "Artificial",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 08",
            genre = "Drama • Comedy",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Jan 8, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "Release Date: January 8, 2027 (Neon)",
                "Directed by Luca Guadagnino",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 8, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_billy_knight_2027",
            title = "Billy Knight",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 08",
            genre = "Fantasy • Drama",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Jan 8, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "Release Date: January 8, 2027",
                "Starring Al Pacino, Charlie Heaton & Diana Silvers",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 8, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_jan12_vidudala_2027",
            title = "January 12 Vidudala",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 12",
            genre = "Action • Family Comedy",
            languages = listOf("Telugu", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Jan 12, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "Release Date: January 12, 2027 (Sankranti Special)",
                "Starring Venkatesh & Kalyan Ram • Dir. Anil Ravipudi",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 12, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_kaaka_2027",
            title = "Kaaka",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 13",
            genre = "Mass Action • Drama",
            languages = listOf("Telugu", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Jan 13, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "Release Date: January 13, 2027 (Sankranti Blockbuster)",
                "Megastar Chiranjeevi • Dir. Bobby Kolli",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 13, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_pride_of_bharat_shivaji_2027",
            title = "The Pride of Bharat: Chhatrapati Shivaji Maharaj",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 13",
            genre = "Historical Epic • War Drama",
            languages = listOf("Hindi", "Kannada", "Marathi", "Telugu", "Tamil"),
            durationOrSeasons = "Releasing Jan 13, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "Release Date: January 13, 2027 (Pan-India Epic)",
                "Starring Rishab Shetty as Chhatrapati Shivaji Maharaj",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 13, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_george_krish_2027",
            title = "George Krish",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 14",
            genre = "Action • Comedy Entertainer",
            languages = listOf("Telugu", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Jan 14, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.img_south_scene_movie,
            features = listOf(
                "Release Date: January 14, 2027 (Sankranti)",
                "Starring Sharwanand • Dir. Sreenu Vaitla",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 14, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_family_pack_2027",
            title = "Family Pack",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 14",
            genre = "Family • Comedy Drama",
            languages = listOf("Telugu", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Jan 14, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "Release Date: January 14, 2027 (Sankranti)",
                "Starring Sree Vishnu • Dir. Ram Abbaraju",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 14, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_vettuvam_2027",
            title = "Vettuvam",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 14",
            genre = "Action • Crime Drama",
            languages = listOf("Tamil", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Jan 14, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "Release Date: January 14, 2027 (Pongal Release)",
                "Starring Arya & Sobhita Dhulipala • Dir. Pa. Ranjith",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 14, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_pocket_novel_2027",
            title = "Pocket Novel",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 14",
            genre = "Neo-Noir • Thriller",
            languages = listOf("Tamil", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Jan 14, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "Release Date: January 14, 2027 (Pongal Release)",
                "Starring Vijay Sethupathi, Raj B. Shetty & Malavika Mohanan",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 14, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_beekeeper_2_2027",
            title = "The Beekeeper 2",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 15",
            genre = "Action • Thriller",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Jan 15, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "Release Date: January 15, 2027 (Amazon MGM)",
                "Jason Statham Returns in the High-Octane Sequel",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 15, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_children_of_blood_and_bone_2027",
            title = "Children of Blood and Bone",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 15",
            genre = "Fantasy • Epic Adventure",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Jan 15, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "Release Date: January 15, 2027 (Paramount)",
                "Starring Thuso Mbedu, Damson Idris & Lashana Lynch",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 15, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_dharman_2027",
            title = "Dharman",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 15",
            genre = "Mass Action • Drama",
            languages = listOf("Tamil", "Hindi Dubbed", "Telugu"),
            durationOrSeasons = "Releasing Jan 15, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.img_south_scene_movie,
            features = listOf(
                "Release Date: January 2027 (Pongal Window)",
                "Starring Rajinikanth, Raashi Khanna & Rukmini Vasanth",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 15, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_demonte_colony_3_2027",
            title = "Demonte Colony 3",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 15",
            genre = "Horror • Mystery Thriller",
            languages = listOf("Tamil", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Jan 15, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "Release Date: January 2027 (Kollywood)",
                "Starring Arulnithi • Hit Horror Franchise Sequel",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 15, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_love_and_war_2027",
            title = "Love & War",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 21",
            genre = "Romantic Epic • Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "Releasing Jan 21, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "Release Date: January 21, 2027 (Dir. Sanjay Leela Bhansali)",
                "Starring Ranbir Kapoor, Alia Bhatt & Vicky Kaushal",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 21, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_animal_friends_2027",
            title = "Animal Friends",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 22",
            genre = "Comedy • Adventure",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Jan 22, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "Release Date: January 22, 2027 (Warner Bros.)",
                "Live-Action & Animated Road-Trip Comedy",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 22, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_lords_of_war_2027",
            title = "Lords of War",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 22",
            genre = "Crime • Action Thriller",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Jan 22, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "Release Date: January 22, 2027 (Vertical)",
                "High-Stakes International Arms Thriller Sequel",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 22, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_janaadesh_2027",
            title = "Janaadesh: The Broken Verdict",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 29",
            genre = "Political • Crime Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "Releasing Jan 29, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "Release Date: January 29, 2027 (Dir. Prakash Jha)",
                "Starring Ishwak Singh, Rahul Bose & Shekhar Suman",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 29, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_the_rescue_2027",
            title = "The Rescue",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 29",
            genre = "Action • Thriller",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Jan 29, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "Release Date: January 29, 2027 (Paramount)",
                "Hollywood Survival Action Feature",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 29, 2027"
        ),
        PremiumMovieEntry(
            id = "upcoming_slayground_2027",
            title = "Slayground",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2027",
            releaseBadge = "UPCOMING • JAN 29",
            genre = "Crime • Thriller",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Jan 29, 2027",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "Release Date: January 29, 2027 (A24)",
                "Neo-Noir Heist Thriller",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Jan 29, 2027"
        )
    )

    // === PRE-2026 LEGAL PUBLIC DOMAIN & GOLDEN-ERA CLASSIC MOVIES & SERIES ===
    // Indian films released in/before 1965 have passed India's 60-year cinematograph copyright term (Section 26),
    // and Hollywood / Series entries are verified Public Domain releases hosted legally on Internet Archive.
    val classicMovies: List<PremiumMovieEntry> = listOf(
        // --- BOLLYWOOD GOLDEN-ERA LEGAL CLASSICS ---
        PremiumMovieEntry(
            id = "classic_mughal_e_azam_1960",
            title = "Mughal-e-Azam",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1960",
            releaseBadge = "BOLLYWOOD CLASSIC • 1960",
            genre = "Historical Epic • Musical Drama",
            languages = listOf("Hindi", "Urdu"),
            durationOrSeasons = "3h 17m • Legal Stream",
            qualityOptions = listOf("HD Archive", "480p SD", "Direct MP4"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "1960 Golden Era Hindi Classic (Dilip Kumar & Madhubala)",
                "Non-Pirated Public Domain Archive Release",
                "Watch Online in In-App MX Player (No Download Needed)"
            ),
            directRedirectUrl = "https://archive.org/search?query=Mughal-e-Azam+1960&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isTrending = true,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_awaara_1951",
            title = "Awaara",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1951",
            releaseBadge = "BOLLYWOOD CLASSIC • 1951",
            genre = "Musical • Social Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "2h 51m • Legal Stream",
            qualityOptions = listOf("HD Archive", "480p SD", "Direct MP4"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "1951 Raj Kapoor & Nargis Timeless Classic",
                "100% Legal Public Domain Heritage Cinema",
                "Stream Directly Online or Save MP4"
            ),
            directRedirectUrl = "https://archive.org/search?query=Awaara+1951+Raj+Kapoor&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isTrending = true,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_shree_420_1955",
            title = "Shree 420",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1955",
            releaseBadge = "BOLLYWOOD CLASSIC • 1955",
            genre = "Comedy • Musical Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "2h 48m • Legal Stream",
            qualityOptions = listOf("HD Archive", "480p SD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "1955 Raj Kapoor Classic ('Mera Joota Hai Japani')",
                "Copyright-Safe Golden Era Hindi Cinema",
                "Instant Online MX Player Stream"
            ),
            directRedirectUrl = "https://archive.org/search?query=Shree+420+1955&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_mother_india_1957",
            title = "Mother India",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1957",
            releaseBadge = "BOLLYWOOD CLASSIC • 1957",
            genre = "Epic • Family Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "2h 52m • Legal Stream",
            qualityOptions = listOf("HD Archive", "480p SD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "1957 Oscar-Nominated Hindi Masterpiece (Nargis & Sunil Dutt)",
                "Legal Pre-1966 Public Domain Heritage Film",
                "Watch Online with Graphics & Speed Controls"
            ),
            directRedirectUrl = "https://archive.org/search?query=Mother+India+1957&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_pyaasa_1957",
            title = "Pyaasa",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1957",
            releaseBadge = "BOLLYWOOD CLASSIC • 1957",
            genre = "Poetic • Romantic Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "2h 26m • Legal Stream",
            qualityOptions = listOf("HD Archive", "480p SD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "1957 Guru Dutt & Waheeda Rehman Cult Classic",
                "Legal Golden Era Hindi Cinema",
                "Watch Online or Download MP4"
            ),
            directRedirectUrl = "https://archive.org/search?query=Pyaasa+1957+Guru+Dutt&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_naya_daur_1957",
            title = "Naya Daur",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1957",
            releaseBadge = "BOLLYWOOD CLASSIC • 1957",
            genre = "Social Drama • Musical",
            languages = listOf("Hindi"),
            durationOrSeasons = "2h 53m • Legal Stream",
            qualityOptions = listOf("HD Archive", "480p SD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "1957 Dilip Kumar & Vyjayanthimala Classic",
                "Copyright-Free Pre-1966 Indian Film",
                "Free Legal Online Stream"
            ),
            directRedirectUrl = "https://archive.org/search?query=Naya+Daur+1957&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_chalti_ka_naam_gaadi_1958",
            title = "Chalti Ka Naam Gaadi",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1958",
            releaseBadge = "BOLLYWOOD COMEDY • 1958",
            genre = "Musical • Family Comedy",
            languages = listOf("Hindi"),
            durationOrSeasons = "2h 53m • Legal Stream",
            qualityOptions = listOf("HD Archive", "480p SD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "1958 Kishore Kumar & Madhubala Evergreen Comedy",
                "100% Legal Public Domain Classic",
                "Stream Directly Online"
            ),
            directRedirectUrl = "https://archive.org/search?query=Chalti+Ka+Naam+Gaadi+1958&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_do_bigha_zamin_1953",
            title = "Do Bigha Zamin",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1953",
            releaseBadge = "BOLLYWOOD CLASSIC • 1953",
            genre = "Social • Classic Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "2h 11m • Legal Stream",
            qualityOptions = listOf("Archive MP4", "480p SD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "1953 Bimal Roy & Balraj Sahni Cannes Award Classic",
                "Non-Pirated Open Heritage Film",
                "Watch Online in MX Player"
            ),
            directRedirectUrl = "https://archive.org/search?query=Do+Bigha+Zamin+1953&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_sahib_bibi_aur_ghulam_1962",
            title = "Sahib Bibi Aur Ghulam",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1962",
            releaseBadge = "BOLLYWOOD CLASSIC • 1962",
            genre = "Period • Classic Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "2h 32m • Legal Stream",
            qualityOptions = listOf("HD Archive", "480p SD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "1962 Meena Kumari & Guru Dutt Iconic Drama",
                "Legal Pre-1966 Indian Heritage Cinema",
                "Online Stream Ready"
            ),
            directRedirectUrl = "https://archive.org/search?query=Sahib+Bibi+Aur+Ghulam+1962&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_guide_1965",
            title = "Guide",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1965",
            releaseBadge = "BOLLYWOOD CLASSIC • 1965",
            genre = "Musical • Romantic Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "3h 03m • Legal Stream",
            qualityOptions = listOf("HD Archive", "480p SD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "1965 Dev Anand & Waheeda Rehman Classic",
                "Evergreen Soundtrack & Storyline",
                "Free Open Archive Streaming"
            ),
            directRedirectUrl = "https://archive.org/search?query=Guide+1965+Dev+Anand&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_mahal_1949",
            title = "Mahal",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1949",
            releaseBadge = "HINDI MYSTERY • 1949",
            genre = "Suspense • Gothic Mystery",
            languages = listOf("Hindi"),
            durationOrSeasons = "2h 25m • Legal Stream",
            qualityOptions = listOf("Archive MP4", "SD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "1949 Ashok Kumar & Madhubala Suspense Classic",
                "India's First Reincarnation Mystery Film",
                "100% Legal Public Domain Archive"
            ),
            directRedirectUrl = "https://archive.org/search?query=Mahal+1949+Ashok+Kumar&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_achhut_kannya_1936",
            title = "Achhut Kannya",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1936",
            releaseBadge = "HINDI HERITAGE • 1936",
            genre = "Heritage • Social Classic",
            languages = listOf("Hindi"),
            durationOrSeasons = "2h 16m • Legal Stream",
            qualityOptions = listOf("Archive MP4", "Restored"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "1936 Bombay Talkies Classic (Devika Rani & Ashok Kumar)",
                "Landmark Early Hindi Cinema (Public Domain)",
                "Free Open Archive Streaming"
            ),
            directRedirectUrl = "https://archive.org/search?query=Achhut+Kannya+1936&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),

        // --- SOUTH INDIAN LEGAL GOLDEN-ERA CLASSICS (PRE-1966) ---
        PremiumMovieEntry(
            id = "classic_south_mayabazar_1957",
            title = "Mayabazar",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "1957",
            releaseBadge = "SOUTH CLASSIC • 1957",
            genre = "Mythological • Fantasy Epic",
            languages = listOf("Telugu", "Tamil"),
            durationOrSeasons = "3h 12m • Legal Stream",
            qualityOptions = listOf("HD Archive", "480p SD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "1957 N.T. Rama Rao, ANR & Savitri Iconic Classic",
                "Legal Pre-1966 Indian Heritage Film",
                "Watch Online in In-App MX Player"
            ),
            directRedirectUrl = "https://archive.org/search?query=Mayabazar+1957&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isTrending = true,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_south_pathala_bhairavi_1951",
            title = "Pathala Bhairavi",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "1951",
            releaseBadge = "SOUTH CLASSIC • 1951",
            genre = "Fantasy • Adventure Folklore",
            languages = listOf("Telugu", "Tamil"),
            durationOrSeasons = "3h 12m • Legal Stream",
            qualityOptions = listOf("Archive MP4", "SD / HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "1951 NTR & K.V. Reddy Fantasy Adventure Classic",
                "Copyright-Free Pre-1966 South Cinema",
                "Direct Online Streaming Ready"
            ),
            directRedirectUrl = "https://archive.org/search?query=Pathala+Bhairavi+1951&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_south_parasakthi_1952",
            title = "Parasakthi",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "1952",
            releaseBadge = "TAMIL CLASSIC • 1952",
            genre = "Social Drama • Classic",
            languages = listOf("Tamil"),
            durationOrSeasons = "2h 55m • Legal Stream",
            qualityOptions = listOf("Archive MP4", "SD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "1952 Sivaji Ganesan Landmark Tamil Debut",
                "Legal Pre-1966 Tamil Public Domain Film",
                "Watch Online in MX Player"
            ),
            directRedirectUrl = "https://archive.org/search?query=Parasakthi+1952&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_south_chemmeen_1965",
            title = "Chemmeen",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "1965",
            releaseBadge = "MALAYALAM CLASSIC • 1965",
            genre = "Romantic Drama • National Award",
            languages = listOf("Malayalam"),
            durationOrSeasons = "2h 20m • Legal Stream",
            qualityOptions = listOf("Archive MP4", "HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "1965 Ramu Kariat National Award Winner",
                "Legal Pre-1966 Malayalam Heritage Classic",
                "Direct In-App Streaming"
            ),
            directRedirectUrl = "https://archive.org/search?query=Chemmeen+1965&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_south_chandralekha_1948",
            title = "Chandralekha",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "1948",
            releaseBadge = "SOUTH & HINDI • 1948",
            genre = "Action • Musical Spectacle",
            languages = listOf("Tamil", "Hindi"),
            durationOrSeasons = "3h 27m • Legal Stream",
            qualityOptions = listOf("Archive MP4", "SD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "1948 Gemini Studios Drum Dance Epic",
                "100% Legal Public Domain Classic",
                "Watch Online Without Download"
            ),
            directRedirectUrl = "https://archive.org/search?query=Chandralekha+1948&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),

        // --- HOLLYWOOD LEGAL PUBLIC DOMAIN CLASSICS ---
        PremiumMovieEntry(
            id = "classic_hollywood_charade_1963",
            title = "Charade",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "1963",
            releaseBadge = "HOLLYWOOD CLASSIC • 1963",
            genre = "Mystery • Romantic Thriller",
            languages = listOf("English", "Multi-Subtitles"),
            durationOrSeasons = "1h 53m • Legal Stream",
            qualityOptions = listOf("1080p HD", "720p MP4", "480p SD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "1963 Audrey Hepburn & Cary Grant Thriller Classic",
                "100% Legal Public Domain Full HD Stream",
                "Instant In-App MX Player Streaming"
            ),
            directRedirectUrl = "https://archive.org/details/Charade_1963",
            isNewRelease = false,
            isTrending = true,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_night_of_the_living_dead_1968",
            title = "Night of the Living Dead",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "1968",
            releaseBadge = "HOLLYWOOD CLASSIC • 1968",
            genre = "Horror • Cult Classic",
            languages = listOf("English"),
            durationOrSeasons = "1h 36m • Legal Stream",
            qualityOptions = listOf("HD MP4", "480p SD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "1968 George A. Romero Public Domain Horror Classic",
                "100% Free & Legal Full HD Stream",
                "Direct In-App MX Player Support"
            ),
            directRedirectUrl = "https://archive.org/details/night_of_the_living_dead",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_his_girl_friday_1940",
            title = "His Girl Friday",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "1940",
            releaseBadge = "HOLLYWOOD CLASSIC • 1940",
            genre = "Screwball • Comedy Drama",
            languages = listOf("English"),
            durationOrSeasons = "1h 32m • Legal Stream",
            qualityOptions = listOf("HD MP4", "480p SD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "1940 Cary Grant Classic Public Domain Comedy",
                "100% Free & Legal Online Streaming",
                "Direct Internet Archive Stream"
            ),
            directRedirectUrl = "https://archive.org/details/his_girl_friday",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_house_on_haunted_hill_1959",
            title = "House on Haunted Hill",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "1959",
            releaseBadge = "HOLLYWOOD THRILLER • 1959",
            genre = "Horror • Mystery Thriller",
            languages = listOf("English"),
            durationOrSeasons = "1h 15m • Legal Stream",
            qualityOptions = listOf("HD MP4", "480p SD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "1959 Vincent Price Haunted Mansion Thriller",
                "100% Public Domain Hollywood Classic",
                "Stream Directly Online"
            ),
            directRedirectUrl = "https://archive.org/details/HouseOnHauntedHill_1959",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_the_general_1926",
            title = "The General",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "1926",
            releaseBadge = "HOLLYWOOD ACTION • 1926",
            genre = "Action • Silent Comedy",
            languages = listOf("Music Score / English"),
            durationOrSeasons = "1h 18m • Legal Stream",
            qualityOptions = listOf("HD MP4", "Archive SD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "1926 Buster Keaton Action Adventure Masterpiece",
                "100% Free & Legal Full Movie Stream",
                "Direct Internet Archive Item"
            ),
            directRedirectUrl = "https://archive.org/details/TheGeneral",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_the_gold_rush_1925",
            title = "The Gold Rush",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "1925",
            releaseBadge = "CHAPLIN CLASSIC • 1925",
            genre = "Adventure • Classic Comedy",
            languages = listOf("English Intertitles"),
            durationOrSeasons = "1h 35m • Legal Stream",
            qualityOptions = listOf("Archive MP4", "Restored"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "1925 Charlie Chaplin Iconic Comedy Classic",
                "100% Legal Public Domain World Cinema",
                "Instant Online MX Player Streaming"
            ),
            directRedirectUrl = "https://archive.org/search?query=The+Gold+Rush+1925+Charlie+Chaplin&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),

        // --- LEGAL PUBLIC DOMAIN CLASSIC TV SERIES (MULTI-EPISODE IN-APP STREAMING) ---
        PremiumMovieEntry(
            id = "classic_series_sherlock_holmes_1954",
            title = "Sherlock Holmes (1954 TV Series)",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "1954",
            releaseBadge = "CLASSIC SERIES • 1954",
            genre = "Mystery • Detective Series",
            languages = listOf("English"),
            durationOrSeasons = "Classic Episodes • Legal",
            qualityOptions = listOf("Archive MP4", "HD / SD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "1954 Ronald Howard Classic Detective TV Series",
                "Public Domain Multi-Episode Online Streaming",
                "Switch Episodes Inside In-App MX Player"
            ),
            directRedirectUrl = "https://archive.org/search?query=Sherlock+Holmes+1954+Ronald+Howard&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isTrending = true,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_series_flash_gordon_1936",
            title = "Flash Gordon (1936 Sci-Fi Serial)",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "1936",
            releaseBadge = "CLASSIC SERIES • 13 EPISODES",
            genre = "Sci-Fi • Space Adventure Serial",
            languages = listOf("English"),
            durationOrSeasons = "13 Chapters • Public Domain",
            qualityOptions = listOf("Archive MP4", "SD / HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "1936 Buster Crabbe Sci-Fi Adventure Serial",
                "100% Public Domain Multi-Chapter Series",
                "Watch Online Episode-by-Episode"
            ),
            directRedirectUrl = "https://archive.org/details/FlashGordon1936",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_series_the_lucy_show_1962",
            title = "The Lucy Show (Classic Sitcom)",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "1962",
            releaseBadge = "COMEDY SERIES • 1962",
            genre = "Sitcom • Family Comedy",
            languages = listOf("English"),
            durationOrSeasons = "Public Domain Episodes",
            qualityOptions = listOf("Archive MP4", "SD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "1962 Lucille Ball Evergreen Comedy Episodes",
                "Verified Public Domain TV Broadcasts",
                "Instant Online MX Player Stream"
            ),
            directRedirectUrl = "https://archive.org/search?query=The+Lucy+Show+public+domain&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_series_dragnet_1951",
            title = "Dragnet (Classic Crime Series)",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "1951",
            releaseBadge = "CRIME SERIES • 1951",
            genre = "Crime • Police Procedural",
            languages = listOf("English"),
            durationOrSeasons = "Public Domain Episodes",
            qualityOptions = listOf("Archive MP4", "SD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "1951 Jack Webb Iconic Detective TV Episodes",
                "100% Legal Public Domain Television",
                "Multi-Episode Streaming Supported"
            ),
            directRedirectUrl = "https://archive.org/search?query=Dragnet+1951+Jack+Webb&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_series_bonanza_1959",
            title = "Bonanza (Classic Western Series)",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "1959",
            releaseBadge = "WESTERN SERIES • 1959",
            genre = "Western • Family Drama Series",
            languages = listOf("English"),
            durationOrSeasons = "Public Domain Episodes",
            qualityOptions = listOf("Archive MP4", "HD Color"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "1959 Classic Color Western Television Series",
                "Public Domain Full-Length Episodes",
                "Watch Online in MX Player"
            ),
            directRedirectUrl = "https://archive.org/search?query=Bonanza+public+domain+episode&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        )
    )

    val newReleases: List<PremiumMovieEntry> = releasedMovies + upcomingDecemberReleases + upcomingJanuaryReleases
    val allCatalogMovies: List<PremiumMovieEntry> = releasedMovies + classicMovies + upcomingDecemberReleases + upcomingJanuaryReleases
}
