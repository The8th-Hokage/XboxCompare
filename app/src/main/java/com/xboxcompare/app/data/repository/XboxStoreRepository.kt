package com.xboxcompare.app.data.repository

import com.xboxcompare.app.data.cache.SampleGamesCache
import com.xboxcompare.app.data.mapper.DisplayCatalogMapper
import com.xboxcompare.app.data.model.GameSearchResult
import com.xboxcompare.app.data.model.XboxGame
import com.xboxcompare.app.data.remote.GamePassCloudApiService
import com.xboxcompare.app.data.remote.NetworkClient
import com.xboxcompare.app.data.remote.XboxStoreApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class SearchOutcome(
    val results: List<GameSearchResult>,
    val isFromCache: Boolean,
    val errorMessage: String? = null
)

data class GameFetchOutcome(
    val game: XboxGame,
    val isFromCache: Boolean,
    val errorMessage: String? = null
)

interface GameRepository {
    suspend fun searchGames(query: String, market: String = DEFAULT_MARKET): SearchOutcome
    suspend fun getGameDetails(productId: String, market: String = DEFAULT_MARKET): GameFetchOutcome
    fun getPopularSampleGames(): List<GameSearchResult>

    companion object {
        const val DEFAULT_MARKET = "IN"
        const val DEFAULT_LANGUAGES = "en-us"
    }
}

class XboxStoreRepository(
    private val storeApi: XboxStoreApiService = NetworkClient.xboxStoreApi,
    private val cloudApi: GamePassCloudApiService = NetworkClient.gamePassCloudApi,
    private val defaultMarket: String = GameRepository.DEFAULT_MARKET
) : GameRepository {

    private val cloudMutex = Mutex()
    private val cachedCloudIdsByMarket = mutableMapOf<String, Set<String>>()
    private val inMemoryGameCache = mutableMapOf<String, XboxGame>()

    override fun getPopularSampleGames(): List<GameSearchResult> = SampleGamesCache.search("")

    override suspend fun searchGames(query: String, market: String): SearchOutcome =
        withContext(Dispatchers.IO) {
            val trimmed = query.trim()
            if (trimmed.isEmpty()) {
                return@withContext SearchOutcome(
                    results = SampleGamesCache.search(""),
                    isFromCache = true
                )
            }

            try {
                val response = storeApi.searchGames(
                    query = trimmed,
                    market = market,
                    languages = GameRepository.DEFAULT_LANGUAGES
                )
                val mapped = DisplayCatalogMapper.mapSearchResults(response)
                if (mapped.isNotEmpty()) {
                    SearchOutcome(results = mapped, isFromCache = false)
                } else {
                    val localFallback = SampleGamesCache.search(trimmed)
                    SearchOutcome(results = localFallback, isFromCache = localFallback.isNotEmpty())
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                val fallback = SampleGamesCache.search(trimmed)
                SearchOutcome(
                    results = fallback,
                    isFromCache = true,
                    errorMessage = friendlyNetworkError(e)
                )
            }
        }

    override suspend fun getGameDetails(productId: String, market: String): GameFetchOutcome =
        withContext(Dispatchers.IO) {
            val normalizedId = productId.trim().uppercase()
            val cacheKey = "$market:$normalizedId"

            try {
                val cloudIds = getCloudGamingIdsSafe(market)
                val primaryResponse = storeApi.getProducts(
                    bigIds = normalizedId,
                    market = market,
                    languages = "${GameRepository.DEFAULT_LANGUAGES},neutral"
                )
                val primaryProduct = primaryResponse.products.firstOrNull()
                    ?: throw IllegalStateException("Product $normalizedId not found in $market store catalog")

                // Resolve linked base/parent products so editions & bundles inherit real install sizes
                val hasDirectPackages = primaryProduct.displaySkuAvailabilities.any { sa ->
                    sa.sku?.properties?.packages.orEmpty().any {
                        (it.maxDownloadSizeInBytes ?: 0L) > 0L || (it.maxInstallSizeInBytes ?: 0L) > 0L
                    }
                }
                val relatedIds = DisplayCatalogMapper.extractRelatedProductIds(primaryProduct).take(4)
                val relatedProducts = if (!hasDirectPackages && relatedIds.isNotEmpty()) {
                    runCatching {
                        storeApi.getProducts(
                            bigIds = relatedIds.joinToString(","),
                            market = market,
                            languages = "${GameRepository.DEFAULT_LANGUAGES},neutral"
                        ).products
                    }.getOrDefault(emptyList())
                } else {
                    emptyList()
                }

                val mapped = DisplayCatalogMapper.mapProduct(
                    product = primaryProduct,
                    relatedProducts = relatedProducts,
                    cloudCatalogIds = cloudIds,
                    market = market
                ) ?: throw IllegalStateException("Unable to parse catalog data for $normalizedId")

                inMemoryGameCache[cacheKey] = mapped
                GameFetchOutcome(game = mapped, isFromCache = false)
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                val cached = inMemoryGameCache[cacheKey] ?: SampleGamesCache.getById(normalizedId)
                if (cached != null) {
                    GameFetchOutcome(
                        game = cached.copy(isFromCache = true),
                        isFromCache = true,
                        errorMessage = friendlyNetworkError(e)
                    )
                } else {
                    throw e
                }
            }
        }

    private suspend fun getCloudGamingIdsSafe(market: String): Set<String>? {
        val key = market.uppercase()
        cloudMutex.withLock {
            cachedCloudIdsByMarket[key]?.let { return it }
        }

        val fetched = runCatching {
            cloudApi.getCloudCatalogIds(market = key)
                .mapNotNull { it.id?.trim()?.uppercase() }
                .filter { it.isNotEmpty() }
                .toSet()
        }.getOrNull() ?: runCatching {
            // Fallback to US cloud catalog if regional SIGL endpoint rejects market
            if (key != "US") {
                cloudApi.getCloudCatalogIds(market = "US")
                    .mapNotNull { it.id?.trim()?.uppercase() }
                    .filter { it.isNotEmpty() }
                    .toSet()
            } else {
                null
            }
        }.getOrNull()

        if (!fetched.isNullOrEmpty()) {
            cloudMutex.withLock {
                cachedCloudIdsByMarket[key] = fetched
            }
            return fetched
        }
        return null
    }

    private fun friendlyNetworkError(error: Throwable): String {
        val msg = error.localizedMessage.orEmpty()
        return when {
            msg.contains("Unable to resolve host", ignoreCase = true) ||
                msg.contains("Failed to connect", ignoreCase = true) ->
                "Offline or cannot reach Xbox Store. Showing cached data."
            msg.contains("timeout", ignoreCase = true) ->
                "Xbox Store timed out. Showing cached data."
            msg.contains("429") ->
                "Rate-limited by Microsoft Store. Showing cached data."
            else -> "Could not refresh live store data. Showing cached data."
        }
    }
}
