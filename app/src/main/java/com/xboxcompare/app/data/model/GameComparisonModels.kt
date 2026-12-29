package com.xboxcompare.app.data.model

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

data class GameSearchResult(
    val productId: String,
    val title: String,
    val coverArtUrl: String?,
    val productType: String = "Game"
)

enum class CloudGamingStatus(val displayLabel: String) {
    AVAILABLE("Available"),
    NOT_LISTED("Not Listed"),
    UNKNOWN("N/A")
}

enum class GamePassTier(val shortLabel: String) {
    ULTIMATE("Ultimate"),
    CONSOLE("Console"),
    PC("PC"),
    PREMIUM("Premium"),
    ESSENTIAL("Essential"),
    EA_PLAY("EA Play")
}

data class GamePriceInfo(
    val currencyCode: String,
    val listPrice: Double,
    val msrp: Double,
    val saleEndDate: String? = null
) {
    val isFree: Boolean
        get() = listPrice <= 0.0 && msrp <= 0.0

    val isOnSale: Boolean
        get() = msrp > 0.0 && listPrice >= 0.0 && listPrice < msrp - 0.01

    val discountPercent: Int
        get() = if (isOnSale) {
            (((msrp - listPrice) / msrp) * 100.0).roundToInt().coerceIn(1, 99)
        } else {
            0
        }

    val formattedListPrice: String
        get() = if (isFree) "Free" else formatCurrency(listPrice, currencyCode)

    val formattedMsrp: String?
        get() = if (isOnSale) formatCurrency(msrp, currencyCode) else null

    private fun formatCurrency(amount: Double, code: String): String {
        val symbol = when (code.uppercase(Locale.US)) {
            "INR" -> "₹"
            "USD" -> "$"
            "GBP" -> "£"
            "EUR" -> "€"
            else -> "$code "
        }
        val locale = if (code.equals("INR", ignoreCase = true)) {
            Locale("en", "IN")
        } else {
            Locale.US
        }
        val isWhole = kotlin.math.abs(amount - amount.roundToInt()) < 0.005
        val formatter = NumberFormat.getNumberInstance(locale).apply {
            minimumFractionDigits = if (isWhole) 0 else 2
            maximumFractionDigits = if (isWhole) 0 else 2
        }
        return "$symbol${formatter.format(amount)}"
    }
}

enum class GraphicsCapability(
    val shortLabel: String,
    val fullLabel: String,
    val comparisonWeight: Int
) {
    OPTIMIZED_SERIES_XS("Series X|S", "Optimized for Xbox Series X|S", 3),
    FOUR_K("4K", "4K Ultra HD", 2),
    HDR10("HDR10", "HDR10 / HDR", 2),
    FPS_120("120 FPS", "120 fps", 4),
    FPS_60("60 FPS", "60 fps+", 2),
    RAY_TRACING("Ray Tracing", "Ray Tracing", 3),
    VRR("VRR", "Variable Refresh Rate", 1),
    DOLBY_ATMOS("Dolby Atmos", "Dolby Atmos", 1)
}

enum class ComparisonWinner {
    LEFT,
    RIGHT,
    TIE,
    NONE
}

data class XboxGame(
    val productId: String,
    val title: String,
    val coverArtUrl: String?,
    val releaseDate: String?,
    val publisher: String?,
    val genres: List<String>,
    val approximateSizeBytes: Long?,
    val sizePlatform: String? = null,
    val priceInfo: GamePriceInfo? = null,
    val gamePassTiers: Set<GamePassTier> = emptySet(),
    val cloudGamingStatus: CloudGamingStatus,
    val cloudGamingSource: String? = null,
    val capabilities: Set<GraphicsCapability>,
    val rawAttributeTags: List<String>,
    val averageRating: Double?,
    val ratingCount: Long?,
    val isFromCache: Boolean = false,
    val market: String = "IN"
) {
    val isInGamePass: Boolean
        get() = gamePassTiers.isNotEmpty()

    val formattedPrice: String
        get() = priceInfo?.formattedListPrice ?: "N/A"

    val formattedSize: String
        get() {
            val bytes = approximateSizeBytes ?: return "N/A"
            if (bytes <= 0L) return "N/A"
            val gb = bytes / (1024.0 * 1024.0 * 1024.0)
            return if (gb >= 1.0) {
                String.format(Locale.US, "%.1f GB", gb)
            } else {
                val mb = bytes / (1024.0 * 1024.0)
                String.format(Locale.US, "%.0f MB", mb)
            }
        }

    val formattedRating: String
        get() = averageRating?.takeIf { it > 0.0 && (ratingCount ?: 0L) > 0L }?.let {
            String.format(Locale.US, "%.1f", it)
        } ?: "N/A"

    val formattedRatingCount: String?
        get() {
            val count = ratingCount?.takeIf { it > 0L } ?: return null
            if (averageRating == null || averageRating <= 0.0) return null
            return when {
                count >= 1_000_000 -> String.format(Locale.US, "%.1fM ratings", count / 1_000_000.0)
                count >= 1_000 -> String.format(Locale.US, "%.1fK ratings", count / 1_000.0)
                else -> "${NumberFormat.getIntegerInstance(Locale.US).format(count)} ratings"
            }
        }

    val hasValidRating: Boolean
        get() = averageRating != null && averageRating > 0.0 && ratingCount != null && ratingCount > 0L

    val maxFpsValue: Int?
        get() = when {
            GraphicsCapability.FPS_120 in capabilities -> 120
            GraphicsCapability.FPS_60 in capabilities -> 60
            else -> null
        }

    val maxFpsLabel: String
        get() = maxFpsValue?.let { "$it FPS" } ?: "Not Listed"

    val displayReleaseDate: String
        get() = releaseDate?.takeIf { it.isNotBlank() } ?: "N/A"

    val displayPublisher: String
        get() = publisher?.takeIf { it.isNotBlank() } ?: "N/A"

    val displayGenres: String
        get() = genres.filter { it.isNotBlank() }.distinct().takeIf { it.isNotEmpty() }
            ?.joinToString(" • ") ?: "N/A"

    val graphicsScore: Int
        get() = capabilities.sumOf { it.comparisonWeight }

    val capabilitySummaryKey: String
        get() = capabilities.sortedBy { it.ordinal }.joinToString(",") { it.name }

    val gamePassSummaryKey: String
        get() = gamePassTiers.sortedBy { it.ordinal }.joinToString(",") { it.name }

    val roundedStars: Int
        get() = (averageRating ?: 0.0).roundToInt().coerceIn(0, 5)
}

data class ComparisonResult(
    val priceWinner: ComparisonWinner,
    val gamePassWinner: ComparisonWinner,
    val storageWinner: ComparisonWinner,
    val cloudWinner: ComparisonWinner,
    val graphicsWinner: ComparisonWinner,
    val ratingWinner: ComparisonWinner,
    val priceDifferent: Boolean,
    val gamePassDifferent: Boolean,
    val storageDifferent: Boolean,
    val cloudDifferent: Boolean,
    val graphicsDifferent: Boolean,
    val ratingDifferent: Boolean,
    val releaseDateDifferent: Boolean,
    val publisherDifferent: Boolean
) {
    val hasAnyCoreDifference: Boolean
        get() = priceDifferent || gamePassDifferent || storageDifferent ||
            cloudDifferent || graphicsDifferent || ratingDifferent

    companion object {
        fun compare(left: XboxGame, right: XboxGame): ComparisonResult {
            val priceWinner = when {
                left.priceInfo == null || right.priceInfo == null -> ComparisonWinner.NONE
                !left.priceInfo.currencyCode.equals(right.priceInfo.currencyCode, ignoreCase = true) -> ComparisonWinner.NONE
                left.priceInfo.listPrice < right.priceInfo.listPrice - 0.01 -> ComparisonWinner.LEFT
                right.priceInfo.listPrice < left.priceInfo.listPrice - 0.01 -> ComparisonWinner.RIGHT
                else -> ComparisonWinner.TIE
            }

            val gamePassWinner = when {
                left.isInGamePass && !right.isInGamePass -> ComparisonWinner.LEFT
                right.isInGamePass && !left.isInGamePass -> ComparisonWinner.RIGHT
                left.isInGamePass && right.isInGamePass -> when {
                    left.gamePassTiers.size > right.gamePassTiers.size -> ComparisonWinner.LEFT
                    right.gamePassTiers.size > left.gamePassTiers.size -> ComparisonWinner.RIGHT
                    else -> ComparisonWinner.TIE
                }
                else -> ComparisonWinner.TIE
            }

            val storageWinner = when {
                left.approximateSizeBytes == null || right.approximateSizeBytes == null -> ComparisonWinner.NONE
                left.approximateSizeBytes < right.approximateSizeBytes -> ComparisonWinner.LEFT
                right.approximateSizeBytes < left.approximateSizeBytes -> ComparisonWinner.RIGHT
                else -> ComparisonWinner.TIE
            }

            val cloudWinner = when {
                left.cloudGamingStatus == CloudGamingStatus.UNKNOWN ||
                    right.cloudGamingStatus == CloudGamingStatus.UNKNOWN -> ComparisonWinner.NONE
                left.cloudGamingStatus == CloudGamingStatus.AVAILABLE &&
                    right.cloudGamingStatus != CloudGamingStatus.AVAILABLE -> ComparisonWinner.LEFT
                right.cloudGamingStatus == CloudGamingStatus.AVAILABLE &&
                    left.cloudGamingStatus != CloudGamingStatus.AVAILABLE -> ComparisonWinner.RIGHT
                else -> ComparisonWinner.TIE
            }

            val graphicsWinner = when {
                left.capabilities.isEmpty() && right.capabilities.isEmpty() -> ComparisonWinner.NONE
                left.graphicsScore > right.graphicsScore -> ComparisonWinner.LEFT
                right.graphicsScore > left.graphicsScore -> ComparisonWinner.RIGHT
                else -> ComparisonWinner.TIE
            }

            val ratingWinner = when {
                !left.hasValidRating || !right.hasValidRating -> ComparisonWinner.NONE
                left.averageRating!! > right.averageRating!! -> ComparisonWinner.LEFT
                right.averageRating!! > left.averageRating!! -> ComparisonWinner.RIGHT
                (left.ratingCount ?: 0L) > (right.ratingCount ?: 0L) -> ComparisonWinner.LEFT
                (right.ratingCount ?: 0L) > (left.ratingCount ?: 0L) -> ComparisonWinner.RIGHT
                else -> ComparisonWinner.TIE
            }

            return ComparisonResult(
                priceWinner = priceWinner,
                gamePassWinner = gamePassWinner,
                storageWinner = storageWinner,
                cloudWinner = cloudWinner,
                graphicsWinner = graphicsWinner,
                ratingWinner = ratingWinner,
                priceDifferent = left.formattedPrice != right.formattedPrice ||
                    left.priceInfo?.discountPercent != right.priceInfo?.discountPercent,
                gamePassDifferent = left.gamePassSummaryKey != right.gamePassSummaryKey,
                storageDifferent = left.formattedSize != right.formattedSize,
                cloudDifferent = left.cloudGamingStatus != right.cloudGamingStatus,
                graphicsDifferent = left.capabilitySummaryKey != right.capabilitySummaryKey,
                ratingDifferent = left.formattedRating != right.formattedRating ||
                    left.formattedRatingCount != right.formattedRatingCount,
                releaseDateDifferent = left.displayReleaseDate != right.displayReleaseDate,
                publisherDifferent = !left.displayPublisher.equals(right.displayPublisher, ignoreCase = true)
            )
        }
    }
}
