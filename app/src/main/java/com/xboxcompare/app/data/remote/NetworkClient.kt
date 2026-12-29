package com.xboxcompare.app.data.remote

import com.xboxcompare.app.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

object NetworkClient {

    private const val DISPLAY_CATALOG_BASE_URL = "https://displaycatalog.mp.microsoft.com/"
    private const val GAME_PASS_CATALOG_BASE_URL = "https://catalog.gamepass.com/"

    val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
        explicitNulls = false
    }

    private val okHttpClient: OkHttpClient by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(12, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("Accept", "application/json")
                    .header("User-Agent", "XboxCompareAndroid/1.0")
                    .build()
                chain.proceed(request)
            }
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val contentType = "application/json".toMediaType()

    val xboxStoreApi: XboxStoreApiService by lazy {
        Retrofit.Builder()
            .baseUrl(DISPLAY_CATALOG_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(XboxStoreApiService::class.java)
    }

    val gamePassCloudApi: GamePassCloudApiService by lazy {
        Retrofit.Builder()
            .baseUrl(GAME_PASS_CATALOG_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(GamePassCloudApiService::class.java)
    }
}
