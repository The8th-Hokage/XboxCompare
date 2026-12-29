package com.xboxcompare.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Hd
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.rounded.CardMembership
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xboxcompare.app.data.model.CloudGamingStatus
import com.xboxcompare.app.data.model.ComparisonResult
import com.xboxcompare.app.data.model.ComparisonWinner
import com.xboxcompare.app.data.model.GamePassTier
import com.xboxcompare.app.data.model.XboxGame
import com.xboxcompare.app.ui.theme.BadgeSlate
import com.xboxcompare.app.ui.theme.BgDark
import com.xboxcompare.app.ui.theme.CloudBlue
import com.xboxcompare.app.ui.theme.OutlineSubtle
import com.xboxcompare.app.ui.theme.StarAmber
import com.xboxcompare.app.ui.theme.SurfaceDark
import com.xboxcompare.app.ui.theme.SurfaceElevated
import com.xboxcompare.app.ui.theme.SurfaceHighest
import com.xboxcompare.app.ui.theme.TextPrimary
import com.xboxcompare.app.ui.theme.TextSecondary
import com.xboxcompare.app.ui.theme.TextTertiary
import com.xboxcompare.app.ui.theme.XboxGreenBorder
import com.xboxcompare.app.ui.theme.XboxGreenBright
import com.xboxcompare.app.ui.theme.XboxGreenSoft

@Composable
fun DifferencesToggleRow(
    checked: Boolean,
    hiddenCount: Int,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, OutlineSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Show differences only",
                    style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary)
                )
                Text(
                    text = if (checked && hiddenCount > 0) {
                        "Hiding $hiddenCount identical ${if (hiddenCount == 1) "row" else "rows"}"
                    } else {
                        "Filter out specs that match on both games"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = BgDark,
                    checkedTrackColor = XboxGreenBright,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = SurfaceHighest,
                    uncheckedBorderColor = OutlineSubtle
                )
            )
        }
    }
}

@Composable
fun ComparisonGrid(
    leftGame: XboxGame,
    rightGame: XboxGame,
    result: ComparisonResult,
    showDifferencesOnly: Boolean,
    moreDetailsExpanded: Boolean,
    onToggleMoreDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleCoreRows = buildList {
        if (!showDifferencesOnly || result.priceDifferent) add("price")
        if (!showDifferencesOnly || result.gamePassDifferent) add("gamepass")
        if (!showDifferencesOnly || result.storageDifferent) add("storage")
        if (!showDifferencesOnly || result.cloudDifferent) add("cloud")
        if (!showDifferencesOnly || result.graphicsDifferent) add("graphics")
        if (!showDifferencesOnly || result.ratingDifferent) add("rating")
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (visibleCoreRows.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceElevated,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, OutlineSubtle)
            ) {
                Text(
                    text = "All headline specs match between these two games. Turn off \"Show differences only\" to view every row.",
                    modifier = Modifier.padding(18.dp),
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                )
            }
        }

        // 0. Live Store Price & Discounts
        if ("price" in visibleCoreRows) {
            ComparisonSectionCard(
                icon = Icons.Outlined.LocalOffer,
                title = "Store Price & Deals",
                subtitle = "Current ${leftGame.market} digital price (lower highlighted)",
                winner = result.priceWinner,
                leftContent = { isWinner ->
                    PriceCell(game = leftGame, isWinner = isWinner)
                },
                rightContent = { isWinner ->
                    PriceCell(game = rightGame, isWinner = isWinner)
                }
            )
        }

        // 0b. Game Pass Inclusion
        if ("gamepass" in visibleCoreRows) {
            ComparisonSectionCard(
                icon = Icons.Rounded.CardMembership,
                title = "Game Pass Inclusion",
                subtitle = "Subscription tiers reported by Microsoft Store",
                winner = result.gamePassWinner,
                leftContent = { isWinner ->
                    GamePassCell(game = leftGame, isWinner = isWinner)
                },
                rightContent = { isWinner ->
                    GamePassCell(game = rightGame, isWinner = isWinner)
                }
            )
        }

        // 1. Storage Required (smaller size highlighted)
        if ("storage" in visibleCoreRows) {
            ComparisonSectionCard(
                icon = Icons.Outlined.Storage,
                title = "Storage Required",
                subtitle = "Smaller install highlighted",
                winner = result.storageWinner,
                leftContent = { isWinner ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (isWinner) WinnerPill("Smaller")
                        Text(
                            text = leftGame.formattedSize,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 21.sp,
                                color = when {
                                    leftGame.approximateSizeBytes == null -> TextTertiary
                                    isWinner -> XboxGreenBright
                                    else -> TextPrimary
                                }
                            )
                        )
                        Text(
                            text = leftGame.sizePlatform ?: "Approximate download",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextTertiary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                rightContent = { isWinner ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (isWinner) WinnerPill("Smaller")
                        Text(
                            text = rightGame.formattedSize,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 21.sp,
                                color = when {
                                    rightGame.approximateSizeBytes == null -> TextTertiary
                                    isWinner -> XboxGreenBright
                                    else -> TextPrimary
                                }
                            )
                        )
                        Text(
                            text = rightGame.sizePlatform ?: "Approximate download",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextTertiary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            )
        }

        // 2. Cloud Gaming Support
        if ("cloud" in visibleCoreRows) {
            ComparisonSectionCard(
                icon = Icons.Outlined.Cloud,
                title = "Cloud Gaming Support",
                subtitle = "Xbox Cloud Gaming / Game Pass catalog",
                winner = result.cloudWinner,
                leftContent = { isWinner ->
                    CloudGamingCell(game = leftGame, isWinner = isWinner)
                },
                rightContent = { isWinner ->
                    CloudGamingCell(game = rightGame, isWinner = isWinner)
                }
            )
        }

        // 3. Max Graphics & FPS Capabilities
        if ("graphics" in visibleCoreRows) {
            ComparisonSectionCard(
                icon = Icons.Outlined.Hd,
                title = "Max Graphics & FPS",
                subtitle = "Capabilities reported in Store catalog",
                winner = result.graphicsWinner,
                leftContent = { isWinner ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (isWinner) WinnerPill("More features")
                        Text(
                            text = leftGame.maxFpsLabel,
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = if (leftGame.maxFpsValue != null) CloudBlue else TextTertiary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        CapabilityBadgeFlow(capabilities = leftGame.capabilities)
                    }
                },
                rightContent = { isWinner ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (isWinner) WinnerPill("More features")
                        Text(
                            text = rightGame.maxFpsLabel,
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = if (rightGame.maxFpsValue != null) CloudBlue else TextTertiary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        CapabilityBadgeFlow(capabilities = rightGame.capabilities)
                    }
                }
            )
        }

        // 4. Store User Rating
        if ("rating" in visibleCoreRows) {
            ComparisonSectionCard(
                icon = Icons.Rounded.Star,
                title = "Store User Rating",
                subtitle = "All-time Xbox Store ratings",
                winner = result.ratingWinner,
                leftContent = { isWinner ->
                    RatingCell(game = leftGame, isWinner = isWinner)
                },
                rightContent = { isWinner ->
                    RatingCell(game = rightGame, isWinner = isWinner)
                }
            )
        }

        // Expandable "More Details" section
        MoreDetailsAccordion(
            leftGame = leftGame,
            rightGame = rightGame,
            result = result,
            expanded = moreDetailsExpanded,
            showDifferencesOnly = showDifferencesOnly,
            onToggle = onToggleMoreDetails
        )
    }
}

@Composable
private fun ComparisonSectionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    winner: ComparisonWinner,
    leftContent: @Composable (isWinner: Boolean) -> Unit,
    rightContent: @Composable (isWinner: Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceDark,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, OutlineSubtle)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(SurfaceHighest, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = XboxGreenBright,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(color = TextTertiary)
                    )
                }
                if (winner == ComparisonWinner.TIE) {
                    Surface(
                        color = BadgeSlate,
                        shape = RoundedCornerShape(99.dp)
                    ) {
                        Text(
                            text = "TIE",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ComparisonValueCell(
                    isWinner = winner == ComparisonWinner.LEFT,
                    modifier = Modifier.weight(1f),
                    content = { leftContent(winner == ComparisonWinner.LEFT) }
                )
                ComparisonValueCell(
                    isWinner = winner == ComparisonWinner.RIGHT,
                    modifier = Modifier.weight(1f),
                    content = { rightContent(winner == ComparisonWinner.RIGHT) }
                )
            }
        }
    }
}

@Composable
private fun ComparisonValueCell(
    isWinner: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        color = if (isWinner) XboxGreenSoft.copy(alpha = 0.55f) else SurfaceElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isWinner) XboxGreenBorder else OutlineSubtle.copy(alpha = 0.7f)
        )
    ) {
        Box(modifier = Modifier.padding(12.dp)) {
            content()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PriceCell(
    game: XboxGame,
    isWinner: Boolean
) {
    val price = game.priceInfo
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        if (isWinner) {
            WinnerPill(if (price?.isFree == true) "Free" else "Lower Price")
        }
        if (price != null) {
            Text(
                text = price.formattedListPrice,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 21.sp,
                    color = when {
                        price.isFree || isWinner -> XboxGreenBright
                        else -> TextPrimary
                    }
                )
            )
            if (price.isOnSale && price.formattedMsrp != null) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = price.formattedMsrp!!,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextTertiary,
                            textDecoration = TextDecoration.LineThrough,
                            fontSize = 11.5.sp
                        )
                    )
                    Surface(
                        color = XboxGreenSoft,
                        shape = RoundedCornerShape(5.dp),
                        border = BorderStroke(1.dp, XboxGreenBright.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "-${price.discountPercent}%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = XboxGreenBright,
                                fontSize = 9.5.sp
                            ),
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
                price.saleEndDate?.let { endDate ->
                    Text(
                        text = "Sale ends $endDate",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextTertiary,
                            fontSize = 10.sp
                        )
                    )
                }
            } else {
                Text(
                    text = if (price.isFree) "Free to play / download" else "Regular Store price",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextTertiary)
                )
            }
        } else {
            Text(
                text = "N/A",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 21.sp,
                    color = TextTertiary
                )
            )
            Text(
                text = "No retail price listed",
                style = MaterialTheme.typography.bodySmall.copy(color = TextTertiary)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GamePassCell(
    game: XboxGame,
    isWinner: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (isWinner) WinnerPill("Included")
        if (game.isInGamePass) {
            Text(
                text = "Included",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = XboxGreenBright,
                    fontWeight = FontWeight.Bold
                )
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                game.gamePassTiers.sortedBy { it.ordinal }.forEach { tier ->
                    val isEaPlay = tier == GamePassTier.EA_PLAY
                    Surface(
                        color = if (isEaPlay) CloudBlue.copy(alpha = 0.14f) else BadgeSlate,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isEaPlay) CloudBlue.copy(alpha = 0.45f) else OutlineSubtle
                        )
                    ) {
                        Text(
                            text = tier.shortLabel,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isEaPlay) CloudBlue else TextPrimary,
                                fontSize = 9.5.sp
                            )
                        )
                    }
                }
            }
        } else {
            Text(
                text = "Not Included",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "Purchase separately",
                style = MaterialTheme.typography.bodySmall.copy(color = TextTertiary)
            )
        }
    }
}

@Composable
private fun CloudGamingCell(
    game: XboxGame,
    isWinner: Boolean
) {
    val (statusIcon, tint) = when (game.cloudGamingStatus) {
        CloudGamingStatus.AVAILABLE -> Icons.Outlined.Cloud to XboxGreenBright
        CloudGamingStatus.NOT_LISTED -> Icons.Outlined.CloudOff to TextTertiary
        CloudGamingStatus.UNKNOWN -> Icons.AutoMirrored.Outlined.HelpOutline to TextTertiary
    }
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        if (isWinner) WinnerPill("Cloud Ready")
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = statusIcon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = game.cloudGamingStatus.displayLabel,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = when (game.cloudGamingStatus) {
                        CloudGamingStatus.AVAILABLE -> XboxGreenBright
                        else -> TextSecondary
                    },
                    fontWeight = FontWeight.Bold
                )
            )
        }
        Text(
            text = game.cloudGamingSource ?: "Not exposed in catalog",
            style = MaterialTheme.typography.bodySmall.copy(color = TextTertiary),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RatingCell(
    game: XboxGame,
    isWinner: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        if (isWinner) WinnerPill("Higher Rated")
        if (game.hasValidRating && game.averageRating != null) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = game.formattedRating,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 22.sp,
                        color = if (isWinner) XboxGreenBright else TextPrimary
                    )
                )
                Text(
                    text = "/ 5",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextTertiary,
                        fontSize = 12.sp
                    ),
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }
            StarRatingRow(rating = game.averageRating)
            game.formattedRatingCount?.let { countText ->
                Text(
                    text = countText,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
            }
        } else {
            Text(
                text = "N/A",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 21.sp,
                    color = TextTertiary
                )
            )
            Text(
                text = "No public store ratings",
                style = MaterialTheme.typography.bodySmall.copy(color = TextTertiary)
            )
        }
    }
}

@Composable
private fun MoreDetailsAccordion(
    leftGame: XboxGame,
    rightGame: XboxGame,
    result: ComparisonResult,
    expanded: Boolean,
    showDifferencesOnly: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceDark,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, OutlineSubtle)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "More Details",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                    Text(
                        text = "Release date, publisher, genres & full capability tags",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (expanded) "Collapse details" else "Expand details",
                    tint = XboxGreenBright
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(color = OutlineSubtle)

                    if (!showDifferencesOnly || result.releaseDateDifferent) {
                        DetailRow(
                            icon = Icons.Outlined.CalendarToday,
                            label = "Release Date",
                            leftValue = leftGame.displayReleaseDate,
                            rightValue = rightGame.displayReleaseDate
                        )
                    }
                    if (!showDifferencesOnly || result.publisherDifferent) {
                        DetailRow(
                            icon = Icons.Outlined.Business,
                            label = "Publisher",
                            leftValue = leftGame.displayPublisher,
                            rightValue = rightGame.displayPublisher
                        )
                    }
                    if (!showDifferencesOnly || leftGame.displayGenres != rightGame.displayGenres) {
                        DetailRow(
                            icon = Icons.Outlined.Category,
                            label = "Genres",
                            leftValue = leftGame.displayGenres,
                            rightValue = rightGame.displayGenres
                        )
                    }
                    DetailRow(
                        icon = Icons.Outlined.Hd,
                        label = "Store Product ID",
                        leftValue = leftGame.productId,
                        rightValue = rightGame.productId
                    )

                    HorizontalDivider(color = OutlineSubtle)

                    Text(
                        text = "Full Capability Tags",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = XboxGreenBright,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TagColumn(
                            gameTitle = leftGame.title,
                            tags = leftGame.rawAttributeTags,
                            modifier = Modifier.weight(1f)
                        )
                        TagColumn(
                            gameTitle = rightGame.title,
                            tags = rightGame.rawAttributeTags,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(
    icon: ImageVector,
    label: String,
    leftValue: String,
    rightValue: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TextTertiary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = leftValue,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = if (leftValue == "N/A") TextTertiary else TextPrimary,
                    fontWeight = FontWeight.Medium
                ),
                modifier = Modifier.weight(1f)
            )
            Text(
                text = rightValue,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = if (rightValue == "N/A") TextTertiary else TextPrimary,
                    fontWeight = FontWeight.Medium
                ),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagColumn(
    gameTitle: String,
    tags: List<String>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = gameTitle,
            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (tags.isEmpty()) {
            Text(
                text = "N/A",
                style = MaterialTheme.typography.bodySmall.copy(color = TextTertiary)
            )
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tags.forEach { tag ->
                    Surface(
                        color = SurfaceElevated,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, OutlineSubtle)
                    ) {
                        Text(
                            text = tag,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextPrimary,
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }
        }
    }
}
