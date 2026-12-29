package com.xboxcompare.app

import com.xboxcompare.app.data.mapper.DisplayCatalogMapper
import com.xboxcompare.app.data.model.AttributeDto
import com.xboxcompare.app.data.model.AutosuggestFamilyDto
import com.xboxcompare.app.data.model.AutosuggestProductDto
import com.xboxcompare.app.data.model.AutosuggestResponseDto
import com.xboxcompare.app.data.model.CloudGamingStatus
import com.xboxcompare.app.data.model.ComparisonResult
import com.xboxcompare.app.data.model.ComparisonWinner
import com.xboxcompare.app.data.model.DisplaySkuAvailabilityDto
import com.xboxcompare.app.data.model.GraphicsCapability
import com.xboxcompare.app.data.model.ImageDto
import com.xboxcompare.app.data.model.LocalizedPropertyDto
import com.xboxcompare.app.data.model.MarketPropertyDto
import com.xboxcompare.app.data.model.PackageDto
import com.xboxcompare.app.data.model.PlatformDependencyDto
import com.xboxcompare.app.data.model.ProductDto
import com.xboxcompare.app.data.model.ProductPropertiesDto
import com.xboxcompare.app.data.model.RelatedProductDto
import com.xboxcompare.app.data.model.SkuDto
import com.xboxcompare.app.data.model.SkuPropertiesDto
import com.xboxcompare.app.data.model.UsageDataDto
import com.xboxcompare.app.data.model.XboxGame
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DisplayCatalogMapperTest {

    @Test
    fun `normalizeImageUrl prepends https to protocol-relative Microsoft URLs`() {
        val raw = "//store-images.s-microsoft.com/image/apps.123"
        assertEquals(
            "https://store-images.s-microsoft.com/image/apps.123",
            DisplayCatalogMapper.normalizeImageUrl(raw)
        )
        assertNull(DisplayCatalogMapper.normalizeImageUrl("  "))
        assertNull(DisplayCatalogMapper.normalizeImageUrl(null))
    }

    @Test
    fun `mapSearchResults filters consumables when games exist and deduplicates IDs`() {
        val response = AutosuggestResponseDto(
            results = listOf(
                AutosuggestFamilyDto(
                    productFamilyName = "Games",
                    products = listOf(
                        AutosuggestProductDto("9abc123", "Halo Infinite", "//img/1", type = "Game"),
                        AutosuggestProductDto("9ABC123", "Halo Infinite Duplicate", "//img/2", type = "Game"),
                        AutosuggestProductDto("9dlc999", "Halo Coins Pack", "//img/3", type = "Consumable")
                    )
                )
            )
        )
        val results = DisplayCatalogMapper.mapSearchResults(response)
        assertEquals(1, results.size)
        assertEquals("9ABC123", results.first().productId)
        assertEquals("https://img/1", results.first().coverArtUrl)
    }

    @Test
    fun `mapProduct inherits install size from linked base product and resolves cloud gaming`() {
        val edition = ProductDto(
            productId = "9NKX70BBCDRN",
            properties = ProductPropertiesDto(
                category = "Racing & flying",
                attributes = listOf(
                    AttributeDto(name = "Capability4k"),
                    AttributeDto(name = "CapabilityHDR"),
                    AttributeDto(name = "ConsoleGen9Optimized")
                )
            ),
            localizedProperties = listOf(
                LocalizedPropertyDto(
                    productTitle = "Forza Horizon 5 Standard Edition",
                    publisherName = "Xbox Game Studios",
                    images = listOf(ImageDto(imagePurpose = "Poster", uri = "//img/poster"))
                )
            ),
            marketProperties = listOf(
                MarketPropertyDto(
                    originalReleaseDate = "2021-11-08T00:00:00Z",
                    usageData = listOf(
                        UsageDataDto(aggregateTimeSpan = "AllTime", averageRating = 3.5, ratingCount = 31651)
                    ),
                    relatedProducts = listOf(
                        RelatedProductDto(relatedProductId = "9NNX1VVR3KNQ", relationshipType = "Parent")
                    )
                )
            )
        )
        val baseGame = ProductDto(
            productId = "9NNX1VVR3KNQ",
            displaySkuAvailabilities = listOf(
                DisplaySkuAvailabilityDto(
                    sku = SkuDto(
                        properties = SkuPropertiesDto(
                            packages = listOf(
                                PackageDto(
                                    packageFormat = "XVC",
                                    maxDownloadSizeInBytes = 162_640_646_144L,
                                    platformDependencies = listOf(PlatformDependencyDto("Windows.Xbox"))
                                )
                            )
                        )
                    )
                )
            )
        )

        val mapped = DisplayCatalogMapper.mapProduct(
            product = edition,
            relatedProducts = listOf(baseGame),
            cloudCatalogIds = setOf("9NKX70BBCDRN"),
            market = "IN"
        )

        assertNotNull(mapped)
        mapped!!
        assertEquals(162_640_646_144L, mapped.approximateSizeBytes)
        assertEquals("Xbox Console", mapped.sizePlatform)
        assertEquals(CloudGamingStatus.AVAILABLE, mapped.cloudGamingStatus)
        assertEquals("2021-11-08", mapped.releaseDate)
        assertEquals(3.5, mapped.averageRating!!, 0.001)
        assertEquals(31651L, mapped.ratingCount)
        assertTrue(GraphicsCapability.FOUR_K in mapped.capabilities)
        assertTrue(GraphicsCapability.OPTIMIZED_SERIES_XS in mapped.capabilities)
    }

    @Test
    fun `mapProduct strictly keeps missing rating and unknown cloud status as NA`() {
        val sparse = ProductDto(
            productId = "9SPARSE",
            localizedProperties = listOf(LocalizedPropertyDto(productTitle = "Sparse Title")),
            marketProperties = listOf(
                MarketPropertyDto(
                    originalReleaseDate = "9999-12-31T00:00:00Z",
                    usageData = listOf(
                        UsageDataDto(aggregateTimeSpan = "AllTime", averageRating = 0.0, ratingCount = 0)
                    )
                )
            )
        )

        val mapped = DisplayCatalogMapper.mapProduct(
            product = sparse,
            cloudCatalogIds = null,
            market = "US"
        )!!

        assertEquals("N/A", mapped.formattedSize)
        assertEquals("N/A", mapped.formattedRating)
        assertNull(mapped.formattedRatingCount)
        assertFalse(mapped.hasValidRating)
        assertEquals("N/A", mapped.displayReleaseDate)
        assertEquals(CloudGamingStatus.UNKNOWN, mapped.cloudGamingStatus)
        assertEquals("N/A", mapped.cloudGamingStatus.displayLabel)
    }

    @Test
    fun `comparison picks smaller storage, cloud available, richer graphics, and higher rating`() {
        val left = XboxGame(
            productId = "LEFT",
            title = "Left Game",
            coverArtUrl = null,
            releaseDate = "2023-01-01",
            publisher = "Studio A",
            genres = listOf("Action"),
            approximateSizeBytes = 60L * 1024 * 1024 * 1024,
            cloudGamingStatus = CloudGamingStatus.NOT_LISTED,
            capabilities = setOf(GraphicsCapability.FOUR_K, GraphicsCapability.HDR10),
            rawAttributeTags = emptyList(),
            averageRating = 4.5,
            ratingCount = 1000
        )
        val right = XboxGame(
            productId = "RIGHT",
            title = "Right Game",
            coverArtUrl = null,
            releaseDate = "2023-01-01",
            publisher = "Studio B",
            genres = listOf("Action"),
            approximateSizeBytes = 120L * 1024 * 1024 * 1024,
            cloudGamingStatus = CloudGamingStatus.AVAILABLE,
            capabilities = setOf(
                GraphicsCapability.FOUR_K,
                GraphicsCapability.HDR10,
                GraphicsCapability.RAY_TRACING,
                GraphicsCapability.FPS_120
            ),
            rawAttributeTags = emptyList(),
            averageRating = 3.9,
            ratingCount = 5000
        )

        val result = ComparisonResult.compare(left, right)
        assertEquals(ComparisonWinner.LEFT, result.storageWinner)
        assertEquals(ComparisonWinner.RIGHT, result.cloudWinner)
        assertEquals(ComparisonWinner.RIGHT, result.graphicsWinner)
        assertEquals(ComparisonWinner.LEFT, result.ratingWinner)
        assertFalse(result.releaseDateDifferent)
        assertTrue(result.publisherDifferent)
    }

    @Test
    fun `mapProduct ignores zero-price remediation upsells and parses real INR sale price and Game Pass tiers`() {
        val product = ProductDto(
            productId = "9NKX70BBCDRN",
            localizedProperties = listOf(LocalizedPropertyDto(productTitle = "Forza Horizon 5 Standard Edition")),
            displaySkuAvailabilities = listOf(
                DisplaySkuAvailabilityDto(
                    availabilities = listOf(
                        com.xboxcompare.app.data.model.AvailabilityDto(
                            actions = listOf("Details", "Purchase", "Browse"),
                            remediationRequired = null,
                            conditions = com.xboxcompare.app.data.model.AvailabilityConditionsDto(
                                endDate = "2027-01-07T09:59:59Z"
                            ),
                            orderManagementData = com.xboxcompare.app.data.model.OrderManagementDataDto(
                                price = com.xboxcompare.app.data.model.PriceDto(
                                    currencyCode = "INR",
                                    msrp = 3999.0,
                                    listPrice = 1599.60
                                )
                            )
                        ),
                        com.xboxcompare.app.data.model.AvailabilityDto(
                            actions = listOf("Details", "Purchase"),
                            remediationRequired = true,
                            orderManagementData = com.xboxcompare.app.data.model.OrderManagementDataDto(
                                price = com.xboxcompare.app.data.model.PriceDto(
                                    currencyCode = "INR",
                                    msrp = 0.0,
                                    listPrice = 0.0
                                )
                            ),
                            remediations = listOf(
                                com.xboxcompare.app.data.model.RemediationDto(bigId = "CFQ7TTC0K6L8"),
                                com.xboxcompare.app.data.model.RemediationDto(bigId = "CFQ7TTC0KGQ8"),
                                com.xboxcompare.app.data.model.RemediationDto(bigId = "CFQ7TTC0P85B")
                            )
                        )
                    )
                )
            )
        )

        val mapped = DisplayCatalogMapper.mapProduct(
            product = product,
            cloudCatalogIds = setOf("9NKX70BBCDRN"),
            market = "IN"
        )!!

        assertNotNull(mapped.priceInfo)
        assertEquals("₹1,599.60", mapped.priceInfo!!.formattedListPrice)
        assertEquals("₹3,999", mapped.priceInfo!!.formattedMsrp)
        assertEquals(60, mapped.priceInfo!!.discountPercent)
        assertEquals("2027-01-07", mapped.priceInfo!!.saleEndDate)
        assertTrue(mapped.isInGamePass)
        assertTrue(com.xboxcompare.app.data.model.GamePassTier.CONSOLE in mapped.gamePassTiers)
        assertTrue(com.xboxcompare.app.data.model.GamePassTier.PC in mapped.gamePassTiers)
        assertTrue(com.xboxcompare.app.data.model.GamePassTier.PREMIUM in mapped.gamePassTiers)
    }

    @Test
    fun `comparison picks lower price and Game Pass included game, handles mismatched currencies`() {
        val left = XboxGame(
            productId = "L",
            title = "Left",
            coverArtUrl = null,
            releaseDate = null,
            publisher = null,
            genres = emptyList(),
            approximateSizeBytes = null,
            priceInfo = com.xboxcompare.app.data.model.GamePriceInfo("INR", 1047.0, 3490.0),
            gamePassTiers = emptySet(),
            cloudGamingStatus = CloudGamingStatus.NOT_LISTED,
            capabilities = emptySet(),
            rawAttributeTags = emptyList(),
            averageRating = null,
            ratingCount = null
        )
        val right = left.copy(
            productId = "R",
            title = "Right",
            priceInfo = com.xboxcompare.app.data.model.GamePriceInfo("INR", 1599.60, 3999.0),
            gamePassTiers = setOf(com.xboxcompare.app.data.model.GamePassTier.CONSOLE)
        )

        val result = ComparisonResult.compare(left, right)
        assertEquals(ComparisonWinner.LEFT, result.priceWinner)
        assertEquals(ComparisonWinner.RIGHT, result.gamePassWinner)
        assertTrue(result.priceDifferent)
        assertTrue(result.gamePassDifferent)

        val usdMismatch = ComparisonResult.compare(
            left,
            right.copy(priceInfo = com.xboxcompare.app.data.model.GamePriceInfo("USD", 17.99, 59.99))
        )
        assertEquals(ComparisonWinner.NONE, usdMismatch.priceWinner)
    }
}
