package com.xboxcompare.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xboxcompare.app.data.cache.SampleGamesCache
import com.xboxcompare.app.data.repository.GameRepository
import com.xboxcompare.app.data.repository.XboxStoreRepository
import com.xboxcompare.app.ui.state.ComparisonUiState
import com.xboxcompare.app.ui.state.PickerSlot
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ComparisonViewModel(
    private val repository: GameRepository = XboxStoreRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ComparisonUiState(
            // Seed immediately with 2 cached games so app renders rich UI right away
            leftGame = SampleGamesCache.games.getOrNull(0),
            rightGame = SampleGamesCache.games.getOrNull(3),
            searchResults = repository.getPopularSampleGames()
        )
    )
    val uiState: StateFlow<ComparisonUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var leftLoadJob: Job? = null
    private var rightLoadJob: Job? = null

    init {
        // Refresh the initial sample matchup with live Display Catalog data on startup
        val initialLeft = _uiState.value.leftGame?.productId
        val initialRight = _uiState.value.rightGame?.productId
        if (initialLeft != null) loadGameIntoSlot(PickerSlot.LEFT, initialLeft, keepExistingOnLoading = true)
        if (initialRight != null) loadGameIntoSlot(PickerSlot.RIGHT, initialRight, keepExistingOnLoading = true)
    }

    fun openSearchSheet(slot: PickerSlot) {
        _uiState.update {
            it.copy(
                activeSearchSlot = slot,
                searchQuery = "",
                searchResults = repository.getPopularSampleGames(),
                isSearching = false,
                searchUsingCache = true,
                searchErrorMessage = null
            )
        }
    }

    fun closeSearchSheet() {
        searchJob?.cancel()
        _uiState.update {
            it.copy(
                activeSearchSlot = null,
                searchErrorMessage = null,
                isSearching = false
            )
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query, searchErrorMessage = null) }
        searchJob?.cancel()

        if (query.trim().isEmpty()) {
            _uiState.update {
                it.copy(
                    searchResults = repository.getPopularSampleGames(),
                    isSearching = false,
                    searchUsingCache = true,
                    searchErrorMessage = null
                )
            }
            return
        }

        searchJob = viewModelScope.launch {
            delay(350L) // debounce typing
            _uiState.update { it.copy(isSearching = true, searchErrorMessage = null) }
            val outcome = repository.searchGames(query, _uiState.value.activeMarket)
            _uiState.update {
                it.copy(
                    searchResults = outcome.results,
                    isSearching = false,
                    searchUsingCache = outcome.isFromCache,
                    searchErrorMessage = outcome.errorMessage
                )
            }
        }
    }

    fun retrySearch() {
        val currentQuery = _uiState.value.searchQuery
        if (currentQuery.isBlank()) return
        onSearchQueryChanged(currentQuery)
    }

    fun selectSearchResult(productId: String) {
        val slot = _uiState.value.activeSearchSlot ?: return
        closeSearchSheet()
        loadGameIntoSlot(slot, productId, keepExistingOnLoading = false)
    }

    fun quickPickGame(productId: String) {
        val state = _uiState.value
        val targetSlot = when {
            state.leftGame == null -> PickerSlot.LEFT
            state.rightGame == null -> PickerSlot.RIGHT
            else -> PickerSlot.RIGHT
        }
        loadGameIntoSlot(targetSlot, productId, keepExistingOnLoading = false)
    }

    fun swapGames() {
        _uiState.update {
            it.copy(
                leftGame = it.rightGame,
                rightGame = it.leftGame
            )
        }
    }

    fun resetComparison() {
        leftLoadJob?.cancel()
        rightLoadJob?.cancel()
        _uiState.update {
            it.copy(
                leftGame = null,
                rightGame = null,
                isLoadingLeft = false,
                isLoadingRight = false,
                errorMessage = null,
                lastFailedSlot = null,
                lastFailedProductId = null,
                moreDetailsExpanded = false
            )
        }
    }

    fun toggleDifferencesOnly(enabled: Boolean) {
        _uiState.update { it.copy(showDifferencesOnly = enabled) }
    }

    fun toggleMoreDetails() {
        _uiState.update { it.copy(moreDetailsExpanded = !it.moreDetailsExpanded) }
    }

    fun toggleMarket() {
        val nextMarket = if (_uiState.value.activeMarket == "IN") "US" else "IN"
        _uiState.update { it.copy(activeMarket = nextMarket, errorMessage = null) }
        _uiState.value.leftGame?.productId?.let { id ->
            loadGameIntoSlot(PickerSlot.LEFT, id, keepExistingOnLoading = true)
        }
        _uiState.value.rightGame?.productId?.let { id ->
            loadGameIntoSlot(PickerSlot.RIGHT, id, keepExistingOnLoading = true)
        }
    }

    fun retryLastFailed() {
        val state = _uiState.value
        val failedSlot = state.lastFailedSlot
        val failedId = state.lastFailedProductId
        if (failedSlot != null && failedId != null) {
            loadGameIntoSlot(failedSlot, failedId, keepExistingOnLoading = true)
        } else {
            state.leftGame?.productId?.let {
                loadGameIntoSlot(PickerSlot.LEFT, it, keepExistingOnLoading = true)
            }
            state.rightGame?.productId?.let {
                loadGameIntoSlot(PickerSlot.RIGHT, it, keepExistingOnLoading = true)
            }
        }
    }

    fun dismissErrorBanner() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun loadGameIntoSlot(
        slot: PickerSlot,
        productId: String,
        keepExistingOnLoading: Boolean
    ) {
        val jobToCancel = if (slot == PickerSlot.LEFT) leftLoadJob else rightLoadJob
        jobToCancel?.cancel()

        val newJob = viewModelScope.launch {
            _uiState.update { state ->
                if (slot == PickerSlot.LEFT) {
                    state.copy(
                        isLoadingLeft = true,
                        leftGame = if (keepExistingOnLoading) state.leftGame else SampleGamesCache.getById(productId)
                    )
                } else {
                    state.copy(
                        isLoadingRight = true,
                        rightGame = if (keepExistingOnLoading) state.rightGame else SampleGamesCache.getById(productId)
                    )
                }
            }

            try {
                val outcome = repository.getGameDetails(productId, _uiState.value.activeMarket)
                _uiState.update { state ->
                    val updated = if (slot == PickerSlot.LEFT) {
                        state.copy(leftGame = outcome.game, isLoadingLeft = false)
                    } else {
                        state.copy(rightGame = outcome.game, isLoadingRight = false)
                    }
                    if (outcome.errorMessage != null) {
                        updated.copy(
                            errorMessage = outcome.errorMessage,
                            lastFailedSlot = slot,
                            lastFailedProductId = productId
                        )
                    } else {
                        updated.copy(
                            errorMessage = if (updated.lastFailedSlot == slot) null else updated.errorMessage,
                            lastFailedSlot = if (updated.lastFailedSlot == slot) null else updated.lastFailedSlot,
                            lastFailedProductId = if (updated.lastFailedSlot == slot) null else updated.lastFailedProductId
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { state ->
                    val base = if (slot == PickerSlot.LEFT) {
                        state.copy(isLoadingLeft = false)
                    } else {
                        state.copy(isLoadingRight = false)
                    }
                    base.copy(
                        errorMessage = "Could not load store details for $productId. Check your connection and retry.",
                        lastFailedSlot = slot,
                        lastFailedProductId = productId
                    )
                }
            }
        }

        if (slot == PickerSlot.LEFT) leftLoadJob = newJob else rightLoadJob = newJob
    }
}
