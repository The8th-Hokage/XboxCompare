package com.xboxcompare.app.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xboxcompare.app.data.cache.SampleGamesCache
import com.xboxcompare.app.ui.components.ComparisonGrid
import com.xboxcompare.app.ui.components.DifferencesToggleRow
import com.xboxcompare.app.ui.components.EmptyComparisonState
import com.xboxcompare.app.ui.components.NetworkErrorBanner
import com.xboxcompare.app.ui.components.SearchBottomSheet
import com.xboxcompare.app.ui.components.TopPickerHeader
import com.xboxcompare.app.ui.state.PickerSlot
import com.xboxcompare.app.ui.theme.BgDark
import com.xboxcompare.app.ui.theme.OutlineSubtle
import com.xboxcompare.app.ui.theme.SurfaceDark
import com.xboxcompare.app.ui.theme.SurfaceElevated
import com.xboxcompare.app.ui.theme.TextPrimary
import com.xboxcompare.app.ui.theme.TextSecondary
import com.xboxcompare.app.ui.theme.TextTertiary
import com.xboxcompare.app.ui.theme.WarningAmber
import com.xboxcompare.app.ui.theme.WarningBg
import com.xboxcompare.app.ui.theme.XboxGreenBright
import com.xboxcompare.app.ui.theme.XboxGreenSoft
import com.xboxcompare.app.ui.viewmodel.ComparisonViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ComparisonScreen(
    viewModel: ComparisonViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = BgDark
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // Compact brand bar
            item(key = "brand_bar") {
                BrandTopBar(
                    market = state.activeMarket,
                    isUsingCache = state.isUsingAnyCache,
                    isLoading = state.isLoadingAny,
                    onToggleMarket = viewModel::toggleMarket
                )
            }

            // Sticky top picker header with 2 searchable game cards + Swap & Reset buttons
            stickyHeader(key = "sticky_picker") {
                Column {
                    TopPickerHeader(
                        leftGame = state.leftGame,
                        rightGame = state.rightGame,
                        isLoadingLeft = state.isLoadingLeft,
                        isLoadingRight = state.isLoadingRight,
                        onPickLeft = { viewModel.openSearchSheet(PickerSlot.LEFT) },
                        onPickRight = { viewModel.openSearchSheet(PickerSlot.RIGHT) },
                        onSwap = viewModel::swapGames,
                        onReset = viewModel::resetComparison
                    )
                    HorizontalDivider(color = OutlineSubtle.copy(alpha = 0.7f))
                }
            }

            // Network error retry banner (shown only when a live call fails)
            if (state.errorMessage != null) {
                item(key = "error_banner") {
                    NetworkErrorBanner(
                        message = state.errorMessage!!,
                        onRetry = viewModel::retryLastFailed,
                        onDismiss = viewModel::dismissErrorBanner,
                        modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp)
                    )
                }
            }

            // Body: either comparison grid or empty state
            val left = state.leftGame
            val right = state.rightGame
            val comparison = state.comparisonResult

            if (left != null && right != null && comparison != null) {
                val hiddenRows = listOf(
                    !comparison.priceDifferent,
                    !comparison.gamePassDifferent,
                    !comparison.storageDifferent,
                    !comparison.cloudDifferent,
                    !comparison.graphicsDifferent,
                    !comparison.ratingDifferent
                ).count { it }

                item(key = "differences_toggle") {
                    DifferencesToggleRow(
                        checked = state.showDifferencesOnly,
                        hiddenCount = hiddenRows,
                        onCheckedChange = viewModel::toggleDifferencesOnly,
                        modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 14.dp)
                    )
                }

                item(key = "comparison_grid") {
                    ComparisonGrid(
                        leftGame = left,
                        rightGame = right,
                        result = comparison,
                        showDifferencesOnly = state.showDifferencesOnly,
                        moreDetailsExpanded = state.moreDetailsExpanded,
                        onToggleMoreDetails = viewModel::toggleMoreDetails,
                        modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp)
                    )
                }

                item(key = "disclaimer") {
                    Text(
                        text = "Public Xbox Store data via Microsoft Display Catalog v7.0 (${state.activeMarket}/en-us) and Game Pass Cloud Gaming catalog. Missing fields show N/A and may vary by edition or region.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextTertiary,
                            lineHeight = 15.sp
                        ),
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                    )
                }
            } else {
                item(key = "empty_state") {
                    EmptyComparisonState(
                        sampleGames = SampleGamesCache.search(""),
                        hasOneGame = left != null || right != null,
                        onQuickPick = viewModel::quickPickGame,
                        onOpenPicker = {
                            val nextSlot = if (left == null) PickerSlot.LEFT else PickerSlot.RIGHT
                            viewModel.openSearchSheet(nextSlot)
                        },
                        modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 20.dp)
                    )
                }
            }
        }
    }

    // Live Xbox Store Search ModalBottomSheet
    val searchSlot = state.activeSearchSlot
    if (searchSlot != null) {
        SearchBottomSheet(
            slot = searchSlot,
            market = state.activeMarket,
            query = state.searchQuery,
            results = state.searchResults,
            isSearching = state.isSearching,
            isUsingCache = state.searchUsingCache,
            errorMessage = state.searchErrorMessage,
            onQueryChange = viewModel::onSearchQueryChanged,
            onRetry = viewModel::retrySearch,
            onSelect = viewModel::selectSearchResult,
            onDismiss = viewModel::closeSearchSheet
        )
    }
}

@Composable
private fun BrandTopBar(
    market: String,
    isUsingCache: Boolean,
    isLoading: Boolean,
    onToggleMarket: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceDark)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(XboxGreenSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SportsEsports,
                    contentDescription = null,
                    tint = XboxGreenBright,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    text = "XboxCompare",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        fontSize = 17.sp
                    )
                )
                Text(
                    text = "Side-by-side Store specs",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextSecondary,
                        fontSize = 10.5.sp
                    )
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 2.dp,
                    color = XboxGreenBright
                )
            } else if (isUsingCache) {
                Surface(
                    color = WarningBg,
                    shape = RoundedCornerShape(99.dp)
                ) {
                    Text(
                        text = "Cached",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = WarningAmber,
                            fontSize = 9.5.sp
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            } else {
                Surface(
                    color = XboxGreenSoft,
                    shape = RoundedCornerShape(99.dp)
                ) {
                    Text(
                        text = "LIVE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = XboxGreenBright,
                            fontSize = 9.5.sp
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(99.dp))
                    .clickable(onClick = onToggleMarket),
                color = SurfaceElevated,
                shape = RoundedCornerShape(99.dp),
                border = BorderStroke(1.dp, OutlineSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Public,
                        contentDescription = "Switch store market",
                        tint = TextSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = market,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextPrimary,
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }
    }
}
