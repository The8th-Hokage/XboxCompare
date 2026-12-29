package com.xboxcompare.app.ui.state

import com.xboxcompare.app.data.model.ComparisonResult
import com.xboxcompare.app.data.model.GameSearchResult
import com.xboxcompare.app.data.model.XboxGame

enum class PickerSlot {
    LEFT,
    RIGHT
}

data class ComparisonUiState(
    val leftGame: XboxGame? = null,
    val rightGame: XboxGame? = null,
    val isLoadingLeft: Boolean = false,
    val isLoadingRight: Boolean = false,
    val showDifferencesOnly: Boolean = false,
    val moreDetailsExpanded: Boolean = false,
    val activeMarket: String = "IN",
    val errorMessage: String? = null,
    val lastFailedSlot: PickerSlot? = null,
    val lastFailedProductId: String? = null,
    // Search bottom sheet state
    val activeSearchSlot: PickerSlot? = null,
    val searchQuery: String = "",
    val searchResults: List<GameSearchResult> = emptyList(),
    val isSearching: Boolean = false,
    val searchUsingCache: Boolean = false,
    val searchErrorMessage: String? = null
) {
    val canCompare: Boolean
        get() = leftGame != null && rightGame != null

    val comparisonResult: ComparisonResult?
        get() = if (leftGame != null && rightGame != null) {
            ComparisonResult.compare(leftGame, rightGame)
        } else {
            null
        }

    val isUsingAnyCache: Boolean
        get() = (leftGame?.isFromCache == true) || (rightGame?.isFromCache == true)

    val isLoadingAny: Boolean
        get() = isLoadingLeft || isLoadingRight
}
