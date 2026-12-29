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
    val cloudGamingStatus: CloudGamingStatus,
    val cloudGamingSource: String? = null,
    val capabilities: Set<GraphicsCapability>,
    val rawAttributeTags: List<String>,
    val averageRating: Double?,
    val ratingCount: Long?,
    val isFromCache: Boolean = false,
    val market: String = "IN"
) {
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

    val roundedStars: Int
        get() = (averageRating ?: 0.0).roundToInt().coerceIn(0, 5)
}

data class ComparisonResult(
    val storageWinner: ComparisonWinner,
    val cloudWinner: ComparisonWinner,
    val graphicsWinner: ComparisonWinner,
    val ratingWinner: ComparisonWinner,
    val storageDifferent: Boolean,
    val cloudDifferent: Boolean,
    val graphicsDifferent: Boolean,
    val ratingDifferent: Boolean,
    val releaseDateDifferent: Boolean,
    val publisherDifferent: Boolean
) {
    val hasAnyCoreDifference: Boolean
        get() = storageDifferent || cloudDifferent || graphicsDifferent || ratingDifferent

    companion object {
        fun compare(left: XboxGame, right: XboxGame): ComparisonResult {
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
                storageWinner = storageWinner,
                cloudWinner = cloudWinner,
                graphicsWinner = graphicsWinner,
                ratingWinner = ratingWinner,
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
