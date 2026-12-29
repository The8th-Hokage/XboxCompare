package com.xboxcompare.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.xboxcompare.app.data.model.XboxGame
import com.xboxcompare.app.ui.theme.BgDark
import com.xboxcompare.app.ui.theme.OutlineSubtle
import com.xboxcompare.app.ui.theme.SurfaceDark
import com.xboxcompare.app.ui.theme.SurfaceElevated
import com.xboxcompare.app.ui.theme.SurfaceHighest
import com.xboxcompare.app.ui.theme.TextPrimary
import com.xboxcompare.app.ui.theme.TextSecondary
import com.xboxcompare.app.ui.theme.TextTertiary
import com.xboxcompare.app.ui.theme.XboxGreenBright
import com.xboxcompare.app.ui.theme.XboxGreenSoft

@Composable
fun TopPickerHeader(
    leftGame: XboxGame?,
    rightGame: XboxGame?,
    isLoadingLeft: Boolean,
    isLoadingRight: Boolean,
    onPickLeft: () -> Unit,
    onPickRight: () -> Unit,
    onSwap: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceDark.copy(alpha = 0.97f),
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GamePickerCard(
                    slotLabel = "GAME 1",
                    game = leftGame,
                    isLoading = isLoadingLeft,
                    onClick = onPickLeft,
                    modifier = Modifier.weight(1f)
                )
                GamePickerCard(
                    slotLabel = "GAME 2",
                    game = rightGame,
                    isLoading = isLoadingRight,
                    onClick = onPickRight,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompactActionButton(
                    icon = Icons.Rounded.SwapHoriz,
                    label = "Swap",
                    enabled = leftGame != null || rightGame != null,
                    accent = true,
                    onClick = onSwap
                )
                Spacer(modifier = Modifier.width(10.dp))
                CompactActionButton(
                    icon = Icons.Outlined.RestartAlt,
                    label = "Reset",
                    enabled = leftGame != null || rightGame != null,
                    accent = false,
                    onClick = onReset
                )
            }
        }
    }
}

@Composable
private fun GamePickerCard(
    slotLabel: String,
    game: XboxGame?,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(94.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = SurfaceElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (game != null) XboxGreenBright.copy(alpha = 0.35f) else OutlineSubtle
        )
    ) {
        if (game == null && !isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceHighest),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Select $slotLabel",
                        tint = XboxGreenBright,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Select $slotLabel",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1
                )
                Text(
                    text = "Tap to search",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextTertiary),
                    maxLines = 1
                )
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(50.dp)
                            .height(74.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceHighest),
                        contentAlignment = Alignment.Center
                    ) {
                        if (game?.coverArtUrl != null) {
                            AsyncImage(
                                model = game.coverArtUrl,
                                contentDescription = game.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.SportsEsports,
                                contentDescription = null,
                                tint = TextTertiary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        if (isLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(BgDark.copy(alpha = 0.65f)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = XboxGreenBright
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = slotLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = XboxGreenBright,
                                    fontSize = 9.sp
                                )
                            )
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "Change game",
                                tint = TextTertiary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = game?.title ?: "Loading...",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = TextPrimary,
                                fontSize = 12.sp,
                                lineHeight = 15.sp
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = game?.productId ?: "",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextTertiary,
                                fontSize = 9.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Subtle bottom green sheen for filled slots
                if (game != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        XboxGreenBright.copy(alpha = 0.6f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean,
    accent: Boolean,
    onClick: () -> Unit
) {
    val contentColor = when {
        !enabled -> TextTertiary.copy(alpha = 0.5f)
        accent -> XboxGreenBright
        else -> TextSecondary
    }
    val bgColor = when {
        !enabled -> SurfaceElevated.copy(alpha = 0.5f)
        accent -> XboxGreenSoft.copy(alpha = 0.7f)
        else -> SurfaceElevated
    }
    val borderColor = when {
        !enabled -> OutlineSubtle.copy(alpha = 0.4f)
        accent -> XboxGreenBright.copy(alpha = 0.35f)
        else -> OutlineSubtle
    }

    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(99.dp))
            .clickable(enabled = enabled, onClick = onClick),
        color = bgColor,
        shape = RoundedCornerShape(99.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = contentColor,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}
