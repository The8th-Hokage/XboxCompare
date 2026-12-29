package com.xboxcompare.app.data.mapper

import com.xboxcompare.app.data.model.AutosuggestResponseDto
import com.xboxcompare.app.data.model.CloudGamingStatus
import com.xboxcompare.app.data.model.GamePassTier
import com.xboxcompare.app.data.model.GamePriceInfo
import com.xboxcompare.app.data.model.GameSearchResult
import com.xboxcompare.app.data.model.GraphicsCapability
import com.xboxcompare.app.data.model.ImageDto
import com.xboxcompare.app.data.model.ProductDto
import com.xboxcompare.app.data.model.XboxGame

object DisplayCatalogMapper {

    fun normalizeImageUrl(raw: String?): String? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        return when {
            trimmed.startsWith("//") -> "https:$trimmed"
            trimmed.startsWith("http://") -> trimmed.replaceFirst("http://", "https://")
            trimmed.startsWith("https://") -> trimmed
            else -> null
        }
    }

    fun mapSearchResults(response: AutosuggestResponseDto): List<GameSearchResult> {
        val allProducts = response.results
            .filter { it.productFamilyName.equals("Games", ignoreCase = true) || it.productFamilyName == null }
            .flatMap { it.products }
            .filter { !it.productId.isNullOrBlank() && !it.title.isNullOrBlank() }

        val gamesOnly = allProducts.filter {
            it.type.equals("Game", ignoreCase = true) ||
                it.type.equals("Bundle", ignoreCase = true) ||
                it.type == null
        }

        val source = if (gamesOnly.isNotEmpty()) gamesOnly else allProducts
        return source
            .distinctBy { it.productId!!.uppercase() }
            .map { dto ->
                GameSearchResult(
                    productId = dto.productId!!.trim().uppercase(),
                    title = dto.title!!.trim(),
                    coverArtUrl = normalizeImageUrl(dto.icon),
                    productType = dto.type?.takeIf { it.isNotBlank() } ?: "Game"
                )
            }
    }

    fun extractRelatedProductIds(product: ProductDto): List<String> {
        val fromRelations = product.marketProperties
            .flatMap { it.relatedProducts.orEmpty() }
            .filter {
                val type = it.relationshipType.orEmpty()
                type.equals("Parent", ignoreCase = true) ||
                    type.equals("Extends", ignoreCase = true) ||
                    type.equals("Bundle", ignoreCase = true) ||
                    type.equals("SellableBy", ignoreCase = true)
            }
            .mapNotNull { it.relatedProductId?.trim()?.uppercase() }

        val fromBundles = product.displaySkuAvailabilities
            .flatMap { it.sku?.properties?.bundledSkus.orEmpty() }
            .mapNotNull { it.bigId?.trim()?.uppercase() }

        return (fromRelations + fromBundles)
            .filter { it.isNotBlank() && !it.equals(product.productId, ignoreCase = true) }
            .distinct()
    }

    fun mapProduct(
        product: ProductDto,
        relatedProducts: List<ProductDto> = emptyList(),
        cloudCatalogIds: Set<String>?,
        gamePassConsoleIds: Set<String>? = null,
        eaPlayIds: Set<String>? = null,
        market: String
    ): XboxGame? {
        val productId = product.productId?.trim()?.uppercase() ?: return null
        val localized = product.localizedProperties.firstOrNull()
        val marketProp = product.marketProperties.firstOrNull()
        val title = localized?.productTitle?.takeIf { it.isNotBlank() }
            ?: localized?.shortTitle?.takeIf { it.isNotBlank() }
            ?: return null

        val coverArtUrl = pickBestImageUrl(localized?.images.orEmpty())
            ?: relatedProducts.firstNotNullOfOrNull { rel ->
                pickBestImageUrl(rel.localizedProperties.firstOrNull()?.images.orEmpty())
            }

        val releaseDate = formatReleaseDate(marketProp?.originalReleaseDate)
            ?: relatedProducts.firstNotNullOfOrNull { rel ->
                formatReleaseDate(rel.marketProperties.firstOrNull()?.originalReleaseDate)
            }

        val publisher = localized?.publisherName?.takeIf { it.isNotBlank() }
            ?: localized?.developerName?.takeIf { it.isNotBlank() }
            ?: relatedProducts.firstNotNullOfOrNull { rel ->
                rel.localizedProperties.firstOrNull()?.publisherName?.takeIf { it.isNotBlank() }
            }

        val genres = buildList {
            product.properties?.categories?.filterNotNull()?.forEach { add(it.trim()) }
            if (isEmpty()) {
                product.properties?.category?.takeIf { it.isNotBlank() }?.let { add(it.trim()) }
            }
            if (isEmpty()) {
                relatedProducts.firstNotNullOfOrNull { rel ->
                    rel.properties?.categories?.filterNotNull()?.takeIf { it.isNotEmpty() }
                        ?: rel.properties?.category?.takeIf { it.isNotBlank() }?.let(::listOf)
                }?.forEach { add(it.trim()) }
            }
        }.filter { it.isNotBlank() }.distinct()

        // Prefer primary product package sizes; if edition/bundle has none, inspect linked base products
        val directSize = extractPackageSize(listOf(product))
        val effectiveSize = directSize ?: extractPackageSize(relatedProducts)

        // Merge attributes from product + related base products (only filling extra flags from parent/bundled items)
        val rawAttributes = buildList {
            product.properties?.attributes.orEmpty()
                .mapNotNull { it.name?.trim() }
                .forEach { add(it) }
            if (size < 4 || directSize == null) {
                relatedProducts.forEach { rel ->
                    rel.properties?.attributes.orEmpty()
                        .mapNotNull { it.name?.trim() }
                        .forEach { add(it) }
                }
            }
        }.filter { it.isNotBlank() }.distinct()

        val optimizedGens = product.properties?.xboxConsoleGenOptimized.orEmpty() +
            relatedProducts.flatMap { it.properties?.xboxConsoleGenOptimized.orEmpty() }

        val capabilities = parseCapabilities(rawAttributes, optimizedGens)

        // Strictly use real AllTime usage rating on the selected product; do not fabricate numbers
        val (rating, ratingCount) = extractAllTimeRating(marketProp?.usageData.orEmpty())

        val allIdsToCheck = buildSet {
            add(productId)
            addAll(extractRelatedProductIds(product))
            relatedProducts.mapNotNullTo(this) { it.productId?.trim()?.uppercase() }
        }

        val priceInfo = extractRetailPrice(product)
            ?: relatedProducts.firstNotNullOfOrNull { extractRetailPrice(it) }

        val gamePassTiers = resolveGamePassTiers(
            product = product,
            idsToCheck = allIdsToCheck,
            gamePassConsoleIds = gamePassConsoleIds,
            eaPlayIds = eaPlayIds
        )

        val (cloudStatus, cloudSource) = resolveCloudGaming(
            product = product,
            relatedProducts = relatedProducts,
            rawAttributes = rawAttributes,
            idsToCheck = allIdsToCheck,
            cloudCatalogIds = cloudCatalogIds
        )

        return XboxGame(
            productId = productId,
            title = title,
            coverArtUrl = coverArtUrl,
            releaseDate = releaseDate,
            publisher = publisher,
            genres = genres,
            approximateSizeBytes = effectiveSize?.first,
            sizePlatform = effectiveSize?.second,
            priceInfo = priceInfo,
            gamePassTiers = gamePassTiers,
            cloudGamingStatus = cloudStatus,
            cloudGamingSource = cloudSource,
            capabilities = capabilities,
            rawAttributeTags = rawAttributes.map(::humanizeAttributeTag).distinct(),
            averageRating = rating,
            ratingCount = ratingCount,
            isFromCache = false,
            market = market
        )
    }

    private fun pickBestImageUrl(images: List<ImageDto>): String? {
        val priorityOrder = listOf(
            "Poster",
            "BoxArt",
            "BrandedKeyArt",
            "FeaturePromotionalSquareArt",
            "TitledHeroArt",
            "SuperHeroArt"
        )
        for (purpose in priorityOrder) {
            val match = images.firstOrNull {
                it.imagePurpose.equals(purpose, ignoreCase = true) && !it.uri.isNullOrBlank()
            }
            if (match != null) {
                return normalizeImageUrl(match.uri)
            }
        }
        return images.firstNotNullOfOrNull { normalizeImageUrl(it.uri) }
    }

    private fun extractPackageSize(products: List<ProductDto>): Pair<Long, String>? {
        var maxXboxBytes = 0L
        var maxFallbackBytes = 0L
        var fallbackPlatform = "PC/Store"

        for (product in products) {
            for (skuAvail in product.displaySkuAvailabilities) {
                for (pkg in skuAvail.sku?.properties?.packages.orEmpty()) {
                    val bytes = pkg.maxDownloadSizeInBytes?.takeIf { it > 0L }
                        ?: pkg.maxInstallSizeInBytes?.takeIf { it > 0L }
                        ?: continue

                    val platforms = pkg.platformDependencies.orEmpty()
                        .mapNotNull { it.platformName?.trim() }

                    val isXbox = platforms.any { it.contains("Xbox", ignoreCase = true) }
                    if (isXbox) {
                        if (bytes > maxXboxBytes) maxXboxBytes = bytes
                    } else if (bytes > maxFallbackBytes) {
                        maxFallbackBytes = bytes
                        fallbackPlatform = if (platforms.any { it.contains("Desktop", ignoreCase = true) }) {
                            "Windows PC"
                        } else {
                            platforms.firstOrNull() ?: "Store"
                        }
                    }
                }
            }
        }

        return when {
            maxXboxBytes > 0L -> maxXboxBytes to "Xbox Console"
            maxFallbackBytes > 0L -> maxFallbackBytes to fallbackPlatform
            else -> null
        }
    }

    private fun extractAllTimeRating(usageData: List<com.xboxcompare.app.data.model.UsageDataDto>): Pair<Double?, Long?> {
        val allTime = usageData.firstOrNull {
            it.aggregateTimeSpan.equals("AllTime", ignoreCase = true)
        } ?: return null to null

        val avg = allTime.averageRating
        val count = allTime.ratingCount
        return if (avg != null && avg > 0.0 && count != null && count > 0L) {
            avg to count
        } else {
            null to null
        }
    }

    private fun parseCapabilities(
        rawAttributes: List<String>,
        optimizedGens: List<String>
    ): Set<GraphicsCapability> = buildSet {
        val normalized = rawAttributes.map { it.lowercase() }

        if (normalized.any { it == "capability4k" || it.contains("4k") }) {
            add(GraphicsCapability.FOUR_K)
        }
        if (normalized.any { it == "capabilityhdr" || it.contains("hdr10") || it.contains("hdr") }) {
            add(GraphicsCapability.HDR10)
        }
        if (normalized.any { it == "raytracing" || it.contains("ray tracing") || it.contains("raytracing") }) {
            add(GraphicsCapability.RAY_TRACING)
        }
        if (normalized.any { it == "60fps" || it.contains("60 fps") || it.contains("60fps") }) {
            add(GraphicsCapability.FPS_60)
        }
        if (normalized.any { it == "120fps" || it.contains("120 fps") || it.contains("120fps") }) {
            add(GraphicsCapability.FPS_120)
        }
        if (normalized.any { it == "consolegen9optimized" || it.contains("series x|s") } ||
            optimizedGens.any { it.equals("ConsoleGen9", ignoreCase = true) }
        ) {
            add(GraphicsCapability.OPTIMIZED_SERIES_XS)
        }
        if (normalized.any { it == "capabilityvrr" || it.contains("variable refresh") || it == "vrr" }) {
            add(GraphicsCapability.VRR)
        }
        if (normalized.any { it == "dolbyatmos" || it.contains("dolby atmos") }) {
            add(GraphicsCapability.DOLBY_ATMOS)
        }
    }

    private fun resolveCloudGaming(
        product: ProductDto,
        relatedProducts: List<ProductDto>,
        rawAttributes: List<String>,
        idsToCheck: Set<String>,
        cloudCatalogIds: Set<String>?
    ): Pair<CloudGamingStatus, String?> {
        // 1. Check explicit catalog SKU/attribute flags if exposed directly
        val allProducts = listOf(product) + relatedProducts
        val hasExplicitSkuFlag = allProducts.any { prod ->
            prod.displaySkuAvailabilities.any { sa ->
                sa.sku?.properties?.cloudGamingEnabled == true ||
                    sa.availabilities.orEmpty().any { av ->
                        av.actions.orEmpty().any { act ->
                            act.contains("cloud", ignoreCase = true) ||
                                act.contains("stream", ignoreCase = true)
                        }
                    }
            }
        }
        val hasExplicitAttr = rawAttributes.any { attr ->
            val lower = attr.lowercase()
            lower == "cloudgaming" || lower == "xcloud" || lower == "xboxcloudgaming" ||
                lower == "capabilitycloudgaming"
        }
        if (hasExplicitSkuFlag || hasExplicitAttr) {
            return CloudGamingStatus.AVAILABLE to "Store Catalog Flag"
        }

        // 2. Check Microsoft's public Game Pass Cloud Gaming SIGL list
        if (cloudCatalogIds != null) {
            return if (idsToCheck.any { it in cloudCatalogIds }) {
                CloudGamingStatus.AVAILABLE to "Game Pass Cloud Catalog"
            } else {
                CloudGamingStatus.NOT_LISTED to "Not in Cloud Catalog"
            }
        }

        // 3. Strictly return UNKNOWN ("N/A") if cloud catalog lookup failed
        return CloudGamingStatus.UNKNOWN to null
    }

    private fun extractRetailPrice(product: ProductDto): GamePriceInfo? {
        val candidates = product.displaySkuAvailabilities
            .flatMap { it.availabilities.orEmpty() }
            .filter { av ->
                // Ignore subscription upsell availabilities (RemediationRequired == true with ₹0/$0 price)
                av.remediationRequired != true &&
                    av.actions.orEmpty().any { it.equals("Purchase", ignoreCase = true) }
            }

        val browseCandidates = candidates.filter { av ->
            av.actions.orEmpty().any { it.equals("Browse", ignoreCase = true) }
        }
        val pool = if (browseCandidates.isNotEmpty()) browseCandidates else candidates

        val best = pool.mapNotNull { av ->
            val price = av.orderManagementData?.price ?: return@mapNotNull null
            val currency = price.currencyCode?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val listPrice = price.listPrice ?: return@mapNotNull null
            val msrp = price.msrp ?: listPrice
            if (listPrice < 0.0 || msrp < 0.0) return@mapNotNull null
            val endDate = formatReleaseDate(av.conditions?.endDate)
            GamePriceInfo(
                currencyCode = currency.uppercase(),
                listPrice = listPrice,
                msrp = msrp,
                saleEndDate = if (msrp > listPrice + 0.01) endDate else null
            )
        }.minWithOrNull(
            // Prefer positive retail prices over stray 0.0 entries only if game isn't genuinely free;
            // actually take the lowest real retail purchase price (free-to-play games only have 0.0).
            compareBy<GamePriceInfo> { it.listPrice }
        )

        return best
    }

    private fun resolveGamePassTiers(
        product: ProductDto,
        idsToCheck: Set<String>,
        gamePassConsoleIds: Set<String>?,
        eaPlayIds: Set<String>?
    ): Set<GamePassTier> = buildSet {
        // 1. Authoritative Display Catalog subscription remediation IDs
        val remediationIds = product.displaySkuAvailabilities
            .flatMap { it.availabilities.orEmpty() }
            .filter { it.remediationRequired == true }
            .flatMap { it.remediations.orEmpty() }
            .mapNotNull { it.bigId?.trim()?.uppercase() }
            .toSet()

        if ("CFQ7TTC0KHS0" in remediationIds) add(GamePassTier.ULTIMATE)
        if ("CFQ7TTC0K6L8" in remediationIds) add(GamePassTier.CONSOLE)
        if ("CFQ7TTC0KGQ8" in remediationIds) add(GamePassTier.PC)
        if ("CFQ7TTC0P85B" in remediationIds) add(GamePassTier.PREMIUM)
        if ("CFQ7TTC0K5DJ" in remediationIds) add(GamePassTier.ESSENTIAL)
        if ("CFQ7TTC0K5DH" in remediationIds) add(GamePassTier.EA_PLAY)

        // 2. Cross-check public Game Pass SIGL catalogs for Console & EA Play inclusion
        if (gamePassConsoleIds != null && idsToCheck.any { it in gamePassConsoleIds }) {
            if (GamePassTier.CONSOLE !in this && GamePassTier.ULTIMATE !in this && GamePassTier.PREMIUM !in this) {
                add(GamePassTier.CONSOLE)
            }
        }
        if (eaPlayIds != null && idsToCheck.any { it in eaPlayIds }) {
            add(GamePassTier.EA_PLAY)
        }
    }

    private fun formatReleaseDate(isoDate: String?): String? {
        val raw = isoDate?.trim().orEmpty()
        if (raw.length < 10) return null
        val datePart = raw.substring(0, 10)
        // Filter out sentinel/placeholder dates like 9999-12-31
        if (datePart.startsWith("9999") || datePart.startsWith("0001") || datePart.startsWith("2799")) {
            return null
        }
        return datePart
    }

    internal fun humanizeAttributeTag(raw: String): String {
        return when (raw) {
            "Capability4k" -> "4K Ultra HD"
            "CapabilityHDR" -> "HDR10 / HDR"
            "CapabilityVRR" -> "Variable Refresh Rate"
            "CapabilityXboxEnhanced" -> "Xbox One X Enhanced"
            "ConsoleGen9Optimized" -> "Optimized for Xbox Series X|S"
            "ConsoleCrossGen" -> "Smart Delivery / Cross-Gen"
            "ConsoleKeyboardMouse" -> "Keyboard & Mouse"
            "RayTracing" -> "Ray Tracing"
            "60fps" -> "60 fps+"
            "120fps" -> "120 fps"
            "DolbyAtmos" -> "Dolby Atmos"
            "SpatialSound" -> "Spatial Sound"
            "SinglePlayer" -> "Single Player"
            "SharedSplitScreen" -> "Split Screen"
            "XblLocalCoop" -> "Local Co-op"
            "XblOnlineCoop" -> "Online Co-op"
            "XblLocalMultiPlayer" -> "Local Multiplayer"
            "XblOnlineMultiPlayer" -> "Online Multiplayer"
            "XblCrossPlatformMultiPlayer" -> "Cross-Platform Multiplayer"
            "XblCrossPlatformCoop" -> "Cross-Platform Co-op"
            "XboxLiveCrossGenMP" -> "Cross-Gen Multiplayer"
            "XblAchievements" -> "Xbox Achievements"
            "XblPresence" -> "Xbox Presence"
            "XblClubs" -> "Xbox Clubs"
            "XblCloudSaves" -> "Xbox Cloud Saves"
            "BroadcastSupport" -> "Broadcast Support"
            "XPA" -> "Xbox Play Anywhere"
            "XboxLive" -> "Xbox Live"
            "PcGamePad" -> "PC Gamepad"
            else -> raw
                .replace(Regex("([a-z])([A-Z])"), "$1 $2")
                .replace(Regex("([A-Za-z])([0-9])"), "$1 $2")
                .trim()
        }
    }
}
