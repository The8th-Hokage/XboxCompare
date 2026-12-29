package com.xboxcompare.app.data.remote

import com.xboxcompare.app.data.model.AutosuggestResponseDto
import com.xboxcompare.app.data.model.DisplayCatalogResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface XboxStoreApiService {

    /**
     * Public unauthenticated Xbox / Microsoft Store autosuggest search endpoint.
     * Note: productFamilyNames=Games is required by Display Catalog FD.
     */
    @GET("v7.0/productFamilies/autosuggest")
    suspend fun searchGames(
        @Query("query") query: String,
        @Query("market") market: String = "IN",
        @Query("languages") languages: String = "en-us",
        @Query("productFamilyNames") productFamilyNames: String = "Games",
        @Query("topProducts") topProducts: Int = 12
    ): AutosuggestResponseDto

    /**
     * Public unauthenticated Display Catalog v7.0 product details endpoint.
     */
    @GET("v7.0/products")
    suspend fun getProducts(
        @Query("bigIds") bigIds: String,
        @Query("market") market: String = "IN",
        @Query("languages") languages: String = "en-us,neutral"
    ): DisplayCatalogResponseDto
}
