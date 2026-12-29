package com.xboxcompare.app.data.remote

import com.xboxcompare.app.data.model.GamePassSiglItemDto
import retrofit2.http.GET
import retrofit2.http.Query

interface GamePassCloudApiService {

    /**
     * Public unauthenticated Microsoft Game Pass Cloud Gaming catalog (SIGL list).
     * Default id corresponds to the Cloud Gaming playable catalog.
     */
    @GET("sigls/v2")
    suspend fun getCloudCatalogIds(
        @Query("id") siglId: String = CLOUD_GAMING_SIGL_ID,
        @Query("language") language: String = "en-us",
        @Query("market") market: String = "IN"
    ): List<GamePassSiglItemDto>

    companion object {
        const val CLOUD_GAMING_SIGL_ID = "29a81209-df6f-41fd-a528-2ae6b91f719c"
    }
}
