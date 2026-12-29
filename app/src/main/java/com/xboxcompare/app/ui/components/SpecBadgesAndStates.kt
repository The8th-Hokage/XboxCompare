package com.xboxcompare.app.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.automirrored.rounded.StarHalf
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xboxcompare.app.data.model.GameSearchResult
import com.xboxcompare.app.data.model.GraphicsCapability
import com.xboxcompare.app.ui.theme.BadgeSlate
import com.xboxcompare.app.ui.theme.CloudBlue
import com.xboxcompare.app.ui.theme.ErrorBg
import com.xboxcompare.app.ui.theme.ErrorBorder
import com.xboxcompare.app.ui.theme.ErrorRed
import com.xboxcompare.app.ui.theme.OutlineSubtle
import com.xboxcompare.app.ui.theme.RayTracingPurple
import com.xboxcompare.app.ui.theme.StarAmber
import com.xboxcompare.app.ui.theme.SurfaceElevated
import com.xboxcompare.app.ui.theme.TextPrimary
import com.xboxcompare.app.ui.theme.TextSecondary
import com.xboxcompare.app.ui.theme.TextTertiary
import com.xboxcompare.app.ui.theme.XboxGreenBright
import com.xboxcompare.app.ui.theme.XboxGreenSoft
import kotlin.math.floor

@Composable
fun WinnerPill(
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = XboxGreenSoft,
        shape = RoundedCornerShape(99.dp),
        border = BorderStroke(1.dp, XboxGreenBright.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = XboxGreenBright,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = XboxGreenBright,
                    fontSize = 9.5.sp
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
fun StarRatingRow(
    rating: Double,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        val fullStars = floor(rating).toInt().coerceIn(0, 5)
        val hasHalf = (rating - fullStars) >= 0.35 && (rating - fullStars) < 0.85
        val roundedUp = (rating - fullStars) >= 0.85
        val totalFull = (fullStars + if (roundedUp) 1 else 0).coerceAtMost(5)

        for (index in 1..5) {
            val icon = when {
                index <= totalFull -> Icons.Rounded.Star
                hasHalf && index == totalFull + 1 -> Icons.AutoMirrored.Rounded.StarHalf
                else -> Icons.Rounded.StarBorder
            }
            val tint = if (index <= totalFull || (hasHalf && index == totalFull + 1)) {
                StarAmber
            } else {
                TextTertiary
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CapabilityBadgeFlow(
    capabilities: Set<GraphicsCapability>,
    modifier: Modifier = Modifier
) {
    if (capabilities.isEmpty()) {
        Text(
            text = "Not Listed",
            style = MaterialTheme.typography.bodyMedium.copy(color = TextTertiary)
        )
        return
    }

    val ordered = capabilities.sortedBy {
        when (it) {
            GraphicsCapability.OPTIMIZED_SERIES_XS -> 0
            GraphicsCapability.FOUR_K -> 1
            GraphicsCapability.FPS_120 -> 2
            GraphicsCapability.FPS_60 -> 3
            GraphicsCapability.RAY_TRACING -> 4
            GraphicsCapability.HDR10 -> 5
            GraphicsCapability.VRR -> 6
            GraphicsCapability.DOLBY_ATMOS -> 7
        }
    }

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        ordered.forEach { capability ->
            val (bgColor, textColor, borderColor) = when (capability) {
                GraphicsCapability.OPTIMIZED_SERIES_XS -> Triple(
                    XboxGreenSoft,
                    XboxGreenBright,
                    XboxGreenBright.copy(alpha = 0.45f)
                )
                GraphicsCapability.RAY_TRACING -> Triple(
                    RayTracingPurple.copy(alpha = 0.14f),
                    RayTracingPurple,
                    RayTracingPurple.copy(alpha = 0.4f)
                )
                GraphicsCapability.FPS_120 -> Triple(
                    CloudBlue.copy(alpha = 0.14f),
                    CloudBlue,
                    CloudBlue.copy(alpha = 0.4f)
                )
                else -> Triple(
                    BadgeSlate,
                    TextPrimary,
                    OutlineSubtle
                )
            }
            Surface(
                color = bgColor,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, borderColor)
            ) {
                Text(
                    text = capability.shortLabel,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = textColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun NetworkErrorBanner(
    message: String,
    onRetry: () -> Unit,
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ErrorBg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, ErrorBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = if (onDismiss != null) 4.dp else 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.CloudOff,
                contentDescription = null,
                tint = ErrorRed,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextPrimary,
                    fontSize = 12.sp
                ),
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = onRetry,
                colors = ButtonDefaults.textButtonColors(contentColor = XboxGreenBright)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Retry",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = XboxGreenBright,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            if (onDismiss != null) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Dismiss error",
                        tint = TextTertiary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EmptyComparisonState(
    sampleGames: List<GameSearchResult>,
    hasOneGame: Boolean,
    onQuickPick: (String) -> Unit,
    onOpenPicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceElevated.copy(alpha = 0.65f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, OutlineSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(XboxGreenSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (hasOneGame) Icons.AutoMirrored.Outlined.CompareArrows else Icons.Rounded.SportsEsports,
                    contentDescription = null,
                    tint = XboxGreenBright,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (hasOneGame) "Pick 1 more game to compare" else "Select 2 games to compare",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Tap a game slot above to search the Xbox Store, or quick-pick a popular title below.",
                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                sampleGames.forEach { sample ->
                    Surface(
                        color = BadgeSlate,
                        shape = RoundedCornerShape(99.dp),
                        border = BorderStroke(1.dp, OutlineSubtle),
                        modifier = Modifier.clickable { onQuickPick(sample.productId) }
                    ) {
                        Text(
                            text = sample.title.removeSuffix(" Standard Edition"),
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = TextPrimary
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onOpenPicker) {
                Text(
                    text = "Search live Xbox Store",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = XboxGreenBright,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                )
            }
        }
    }
}
