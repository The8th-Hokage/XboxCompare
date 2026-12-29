package com.xboxcompare.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTOs for Microsoft Display Catalog autosuggest:
 * GET https://displaycatalog.mp.microsoft.com/v7.0/productFamilies/autosuggest
 */
@Serializable
data class AutosuggestResponseDto(
    @SerialName("Results") val results: List<AutosuggestFamilyDto> = emptyList()
)

@Serializable
data class AutosuggestFamilyDto(
    @SerialName("ProductFamilyName") val productFamilyName: String? = null,
    @SerialName("Products") val products: List<AutosuggestProductDto> = emptyList()
)

@Serializable
data class AutosuggestProductDto(
    @SerialName("ProductId") val productId: String? = null,
    @SerialName("Title") val title: String? = null,
    @SerialName("Icon") val icon: String? = null,
    @SerialName("ImageType") val imageType: String? = null,
    @SerialName("Type") val type: String? = null
)

/**
 * DTOs for Microsoft Display Catalog products lookup:
 * GET https://displaycatalog.mp.microsoft.com/v7.0/products?bigIds=...&market=IN&languages=en-us,neutral
 */
@Serializable
data class DisplayCatalogResponseDto(
    @SerialName("Products") val products: List<ProductDto> = emptyList()
)

@Serializable
data class ProductDto(
    @SerialName("ProductId") val productId: String? = null,
    @SerialName("ProductBSchema") val productBSchema: String? = null,
    @SerialName("Properties") val properties: ProductPropertiesDto? = null,
    @SerialName("LocalizedProperties") val localizedProperties: List<LocalizedPropertyDto> = emptyList(),
    @SerialName("MarketProperties") val marketProperties: List<MarketPropertyDto> = emptyList(),
    @SerialName("DisplaySkuAvailabilities") val displaySkuAvailabilities: List<DisplaySkuAvailabilityDto> = emptyList()
)

@Serializable
data class ProductPropertiesDto(
    @SerialName("Attributes") val attributes: List<AttributeDto> = emptyList(),
    @SerialName("Category") val category: String? = null,
    @SerialName("Categories") val categories: List<String>? = null,
    @SerialName("Subcategory") val subcategory: String? = null,
    @SerialName("XboxConsoleGenCompatible") val xboxConsoleGenCompatible: List<String>? = null,
    @SerialName("XboxConsoleGenOptimized") val xboxConsoleGenOptimized: List<String>? = null,
    @SerialName("XboxXPA") val xboxXpa: Boolean? = null
)

@Serializable
data class AttributeDto(
    @SerialName("Name") val name: String? = null,
    @SerialName("Minimum") val minimum: Int? = null,
    @SerialName("Maximum") val maximum: Int? = null,
    @SerialName("ApplicablePlatforms") val applicablePlatforms: List<String>? = null
)

@Serializable
data class LocalizedPropertyDto(
    @SerialName("ProductTitle") val productTitle: String? = null,
    @SerialName("ShortTitle") val shortTitle: String? = null,
    @SerialName("PublisherName") val publisherName: String? = null,
    @SerialName("DeveloperName") val developerName: String? = null,
    @SerialName("Images") val images: List<ImageDto>? = null
)

@Serializable
data class ImageDto(
    @SerialName("ImagePurpose") val imagePurpose: String? = null,
    @SerialName("Uri") val uri: String? = null,
    @SerialName("Width") val width: Int? = null,
    @SerialName("Height") val height: Int? = null
)

@Serializable
data class MarketPropertyDto(
    @SerialName("OriginalReleaseDate") val originalReleaseDate: String? = null,
    @SerialName("UsageData") val usageData: List<UsageDataDto>? = null,
    @SerialName("RelatedProducts") val relatedProducts: List<RelatedProductDto>? = null
)

@Serializable
data class UsageDataDto(
    @SerialName("AggregateTimeSpan") val aggregateTimeSpan: String? = null,
    @SerialName("AverageRating") val averageRating: Double? = null,
    @SerialName("RatingCount") val ratingCount: Long? = null
)

@Serializable
data class RelatedProductDto(
    @SerialName("RelatedProductId") val relatedProductId: String? = null,
    @SerialName("RelationshipType") val relationshipType: String? = null
)

@Serializable
data class DisplaySkuAvailabilityDto(
    @SerialName("Sku") val sku: SkuDto? = null,
    @SerialName("Availabilities") val availabilities: List<AvailabilityDto>? = null
)

@Serializable
data class SkuDto(
    @SerialName("SkuId") val skuId: String? = null,
    @SerialName("Properties") val properties: SkuPropertiesDto? = null
)

@Serializable
data class SkuPropertiesDto(
    @SerialName("Packages") val packages: List<PackageDto>? = null,
    @SerialName("BundledSkus") val bundledSkus: List<BundledSkuDto>? = null,
    @SerialName("CloudGamingEnabled") val cloudGamingEnabled: Boolean? = null
)

@Serializable
data class PackageDto(
    @SerialName("PackageFormat") val packageFormat: String? = null,
    @SerialName("MaxDownloadSizeInBytes") val maxDownloadSizeInBytes: Long? = null,
    @SerialName("MaxInstallSizeInBytes") val maxInstallSizeInBytes: Long? = null,
    @SerialName("PlatformDependencies") val platformDependencies: List<PlatformDependencyDto>? = null
)

@Serializable
data class PlatformDependencyDto(
    @SerialName("PlatformName") val platformName: String? = null
)

@Serializable
data class BundledSkuDto(
    @SerialName("BigId") val bigId: String? = null
)

@Serializable
data class AvailabilityDto(
    @SerialName("Actions") val actions: List<String>? = null,
    @SerialName("Conditions") val conditions: AvailabilityConditionsDto? = null,
    @SerialName("OrderManagementData") val orderManagementData: OrderManagementDataDto? = null,
    @SerialName("RemediationRequired") val remediationRequired: Boolean? = null,
    @SerialName("Remediations") val remediations: List<RemediationDto>? = null
)

@Serializable
data class AvailabilityConditionsDto(
    @SerialName("EndDate") val endDate: String? = null
)

@Serializable
data class OrderManagementDataDto(
    @SerialName("Price") val price: PriceDto? = null
)

@Serializable
data class PriceDto(
    @SerialName("CurrencyCode") val currencyCode: String? = null,
    @SerialName("ListPrice") val listPrice: Double? = null,
    @SerialName("MSRP") val msrp: Double? = null
)

@Serializable
data class RemediationDto(
    @SerialName("BigId") val bigId: String? = null,
    @SerialName("Type") val type: String? = null
)

/**
 * Item returned by Microsoft's public unauthenticated Game Pass SIGL catalog endpoint:
 * GET https://catalog.gamepass.com/sigls/v2?id=29a81209-df6f-41fd-a528-2ae6b91f719c&language=en-us&market=IN
 */
@Serializable
data class GamePassSiglItemDto(
    val id: String? = null
)
