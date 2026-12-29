package com.xboxcompare.app.data.cache

import com.xboxcompare.app.data.model.CloudGamingStatus
import com.xboxcompare.app.data.model.GamePassTier
import com.xboxcompare.app.data.model.GamePriceInfo
import com.xboxcompare.app.data.model.GameSearchResult
import com.xboxcompare.app.data.model.GraphicsCapability
import com.xboxcompare.app.data.model.XboxGame

/**
 * Built-in offline fallback cache populated with real public Xbox Store metadata
 * (India / en-us Display Catalog v7.0 snapshot) so the app launches cleanly and works
 * even when offline or rate-limited.
 */
object SampleGamesCache {

    val games: List<XboxGame> = listOf(
        XboxGame(
            productId = "9NKX70BBCDRN",
            title = "Forza Horizon 5 Standard Edition",
            coverArtUrl = "https://store-images.s-microsoft.com/image/apps.49800.13718773309227929.bebdcc0e-1ed5-4778-8732-f4ef65a2f445.9ac09d39-064d-466c-81ca-2f1b6f0b95c5",
            releaseDate = "2021-11-08",
            publisher = "Xbox Game Studios",
            genres = listOf("Racing & flying"),
            approximateSizeBytes = 162_640_646_144L,
            sizePlatform = "Xbox Console",
            priceInfo = GamePriceInfo(
                currencyCode = "INR",
                listPrice = 1599.60,
                msrp = 3999.0,
                saleEndDate = "2027-01-07"
            ),
            gamePassTiers = setOf(GamePassTier.CONSOLE, GamePassTier.PC, GamePassTier.PREMIUM),
            cloudGamingStatus = CloudGamingStatus.AVAILABLE,
            cloudGamingSource = "Game Pass Cloud Catalog (Cached)",
            capabilities = setOf(
                GraphicsCapability.OPTIMIZED_SERIES_XS,
                GraphicsCapability.FOUR_K,
                GraphicsCapability.HDR10
            ),
            rawAttributeTags = listOf(
                "4K Ultra HD",
                "HDR10 / HDR",
                "Optimized for Xbox Series X|S",
                "Smart Delivery / Cross-Gen",
                "Online Co-op",
                "Online Multiplayer",
                "Xbox Play Anywhere"
            ),
            averageRating = 3.5,
            ratingCount = 31_651L,
            isFromCache = true
        ),
        XboxGame(
            productId = "9NP1P1WFS0LB",
            title = "Halo Infinite",
            coverArtUrl = "https://store-images.s-microsoft.com/image/apps.21536.13727851868390641.c9cc5f66-aff8-406c-af6b-440838730be0.68796bde-cbf5-4eaa-a299-011417041da6",
            releaseDate = "2021-12-08",
            publisher = "Xbox Game Studios",
            genres = listOf("Shooter"),
            approximateSizeBytes = 151_647_887_360L,
            sizePlatform = "Xbox Console",
            priceInfo = GamePriceInfo(
                currencyCode = "INR",
                listPrice = 1649.67,
                msrp = 4999.0,
                saleEndDate = "2027-01-07"
            ),
            gamePassTiers = setOf(GamePassTier.CONSOLE, GamePassTier.PC, GamePassTier.PREMIUM),
            cloudGamingStatus = CloudGamingStatus.AVAILABLE,
            cloudGamingSource = "Game Pass Cloud Catalog (Cached)",
            capabilities = setOf(
                GraphicsCapability.FOUR_K,
                GraphicsCapability.HDR10,
                GraphicsCapability.FPS_60,
                GraphicsCapability.FPS_120,
                GraphicsCapability.VRR,
                GraphicsCapability.DOLBY_ATMOS
            ),
            rawAttributeTags = listOf(
                "4K Ultra HD",
                "HDR10 / HDR",
                "60 fps+",
                "120 fps",
                "Variable Refresh Rate",
                "Dolby Atmos",
                "Cross-Platform Multiplayer",
                "Keyboard & Mouse",
                "Xbox Play Anywhere"
            ),
            averageRating = 3.6,
            ratingCount = 22_337L,
            isFromCache = true
        ),
        XboxGame(
            productId = "9NCJSXWZTP88",
            title = "Starfield",
            coverArtUrl = "https://store-images.s-microsoft.com/image/apps.35187.13567343664224659.1eb6fdf9-8a0b-4344-a135-ab17dfa3c609.c83b6d6a-56c3-4c3f-8b31-456cfb21c3b7",
            releaseDate = "2023-09-06",
            publisher = "Bethesda Softworks",
            genres = listOf("Role playing"),
            approximateSizeBytes = 149_123_375_104L,
            sizePlatform = "Xbox Console",
            priceInfo = GamePriceInfo(
                currencyCode = "INR",
                listPrice = 1739.50,
                msrp = 3479.0,
                saleEndDate = "2027-01-07"
            ),
            gamePassTiers = setOf(GamePassTier.CONSOLE, GamePassTier.PC, GamePassTier.PREMIUM),
            cloudGamingStatus = CloudGamingStatus.AVAILABLE,
            cloudGamingSource = "Game Pass Cloud Catalog (Cached)",
            capabilities = setOf(
                GraphicsCapability.OPTIMIZED_SERIES_XS,
                GraphicsCapability.FOUR_K,
                GraphicsCapability.HDR10
            ),
            rawAttributeTags = listOf(
                "4K Ultra HD",
                "HDR10 / HDR",
                "Optimized for Xbox Series X|S",
                "Single Player",
                "Xbox Achievements",
                "Xbox Cloud Saves",
                "Xbox Play Anywhere"
            ),
            averageRating = 3.3,
            ratingCount = 84_360L,
            isFromCache = true
        ),
        XboxGame(
            productId = "BX3M8L83BBRW",
            title = "Cyberpunk 2077",
            coverArtUrl = "https://store-images.s-microsoft.com/image/apps.47379.63407868131364914.bcaa868c-407e-42c2-baeb-48a3c9f29b54.89bb995b-b066-4a53-9fe4-0260ce07e894",
            releaseDate = "2026-10-21",
            publisher = "CD PROJEKT RED",
            genres = listOf("Role playing"),
            approximateSizeBytes = 85_730_664_448L,
            sizePlatform = "Xbox Console",
            priceInfo = GamePriceInfo(
                currencyCode = "INR",
                listPrice = 1047.0,
                msrp = 3490.0,
                saleEndDate = "2027-01-07"
            ),
            gamePassTiers = emptySet(),
            cloudGamingStatus = CloudGamingStatus.NOT_LISTED,
            cloudGamingSource = "Not in Cloud Catalog (Cached)",
            capabilities = setOf(
                GraphicsCapability.OPTIMIZED_SERIES_XS,
                GraphicsCapability.FOUR_K,
                GraphicsCapability.HDR10,
                GraphicsCapability.RAY_TRACING,
                GraphicsCapability.FPS_60,
                GraphicsCapability.DOLBY_ATMOS
            ),
            rawAttributeTags = listOf(
                "4K Ultra HD",
                "HDR10 / HDR",
                "Ray Tracing",
                "60 fps+",
                "Dolby Atmos",
                "Optimized for Xbox Series X|S",
                "Smart Delivery / Cross-Gen",
                "Single Player",
                "Xbox Play Anywhere"
            ),
            averageRating = 4.2,
            ratingCount = 59_455L,
            isFromCache = true
        ),
        XboxGame(
            productId = "9P3J32CTXLRZ",
            title = "ELDEN RING",
            coverArtUrl = "https://store-images.s-microsoft.com/image/apps.25322.14537704372270848.6ecb6038-5426-409a-8660-158d1eb64fb0.d230176a-d7a2-4696-ad23-ff53a6e004df",
            releaseDate = "2022-02-25",
            publisher = "Bandai Namco Entertainment America Inc.",
            genres = listOf("Action & adventure", "Role playing"),
            approximateSizeBytes = 78_378_328_064L,
            sizePlatform = "Xbox Console",
            priceInfo = GamePriceInfo(
                currencyCode = "INR",
                listPrice = 2274.35,
                msrp = 3499.0,
                saleEndDate = "2027-01-07"
            ),
            gamePassTiers = emptySet(),
            cloudGamingStatus = CloudGamingStatus.NOT_LISTED,
            cloudGamingSource = "Not in Cloud Catalog (Cached)",
            capabilities = setOf(
                GraphicsCapability.OPTIMIZED_SERIES_XS,
                GraphicsCapability.FOUR_K,
                GraphicsCapability.HDR10
            ),
            rawAttributeTags = listOf(
                "4K Ultra HD",
                "HDR10 / HDR",
                "Optimized for Xbox Series X|S",
                "Smart Delivery / Cross-Gen",
                "Online Co-op",
                "Online Multiplayer",
                "Cross-Gen Multiplayer"
            ),
            averageRating = 4.5,
            ratingCount = 55_716L,
            isFromCache = true
        ),
        XboxGame(
            productId = "C2KDNLT2H7DM",
            title = "Gears 5",
            coverArtUrl = "https://store-images.s-microsoft.com/image/apps.10933.65494054591008504.4eae27ba-1cfe-4af2-950a-4af81f8cd22a.b5b2909d-8884-48d0-b25a-68d6518c9b73",
            releaseDate = "2019-09-09",
            publisher = "Xbox Game Studios",
            genres = listOf("Shooter"),
            approximateSizeBytes = 136_229_900_288L,
            sizePlatform = "Xbox Console",
            priceInfo = GamePriceInfo(
                currencyCode = "INR",
                listPrice = 674.75,
                msrp = 2699.0,
                saleEndDate = "2027-01-07"
            ),
            gamePassTiers = setOf(GamePassTier.ULTIMATE, GamePassTier.CONSOLE, GamePassTier.PC),
            cloudGamingStatus = CloudGamingStatus.NOT_LISTED,
            cloudGamingSource = "Not in Cloud Catalog (Cached)",
            capabilities = setOf(
                GraphicsCapability.OPTIMIZED_SERIES_XS,
                GraphicsCapability.FOUR_K,
                GraphicsCapability.HDR10,
                GraphicsCapability.FPS_60,
                GraphicsCapability.FPS_120,
                GraphicsCapability.VRR,
                GraphicsCapability.DOLBY_ATMOS
            ),
            rawAttributeTags = listOf(
                "4K Ultra HD",
                "HDR10 / HDR",
                "60 fps+",
                "120 fps",
                "Variable Refresh Rate",
                "Dolby Atmos",
                "Spatial Sound",
                "Optimized for Xbox Series X|S",
                "Local Co-op",
                "Split Screen",
                "Xbox Play Anywhere"
            ),
            averageRating = 4.6,
            ratingCount = 369_835L,
            isFromCache = true
        )
    )

    private val byId: Map<String, XboxGame> = games.associateBy { it.productId.uppercase() }

    fun getById(productId: String): XboxGame? = byId[productId.trim().uppercase()]

    fun search(query: String): List<GameSearchResult> {
        val trimmed = query.trim()
        val matches = if (trimmed.isEmpty()) {
            games
        } else {
            games.filter {
                it.title.contains(trimmed, ignoreCase = true) ||
                    it.publisher?.contains(trimmed, ignoreCase = true) == true ||
                    it.genres.any { g -> g.contains(trimmed, ignoreCase = true) }
            }
        }
        return matches.map {
            GameSearchResult(
                productId = it.productId,
                title = it.title,
                coverArtUrl = it.coverArtUrl,
                productType = "Game"
            )
        }
    }
}
