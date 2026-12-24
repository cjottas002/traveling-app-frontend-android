package org.example.travelingapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class HotelResponse(
    @SerializedName("totalCount") val totalCount: Int,
    @SerializedName("results") val results: List<HotelDto>?,
    @SerializedName("pagination") val pagination: Pagination?,
)

data class Pagination(
    @SerializedName("currentPage") val currentPage: Int,
    @SerializedName("pageGroup") val pageGroup: String,
    @SerializedName("nextPageStartIndex") val nextPageStartIndex: Int,
    @SerializedName("nextPageNumber") val nextPageNumber: Int,
    @SerializedName("nextPageGroup") val nextPageGroup: String,
)

data class HotelDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String?,
    @SerializedName("starRating") val starRating: Int,
    @SerializedName("address") val address: AddressDto?,
    @SerializedName("guestReviews") val guestReviews: GuestReviewsDto?,
    @SerializedName("ratePlan") val ratePlan: RatePlanDto?,
    @SerializedName("neighbourhood") val neighbourhood: String?,
    @SerializedName("coordinate") val coordinate: CoordinateDto?,
    @SerializedName("providerType") val providerType: String?,
    @SerializedName("supplierHotelId") val supplierHotelId: Int,
    @SerializedName("isAlternative") val isAlternative: Boolean,
    @SerializedName("optimizedThumbUrls") val optimizedThumbUrls: OptimizedThumbUrlsDto?,
)

data class AddressDto(
    @SerializedName("streetAddress") val streetAddress: String?,
    @SerializedName("extendedAddress") val extendedAddress: String?,
    @SerializedName("locality") val locality: String?,
    @SerializedName("postalCode") val postalCode: String?,
    @SerializedName("region") val region: String?,
    @SerializedName("countryName") val countryName: String?,
    @SerializedName("countryCode") val countryCode: String?,
    @SerializedName("obfuscate") val obfuscate: Boolean,
)

data class GuestReviewsDto(
    @SerializedName("unformattedRating") val unformattedRating: Double,
    @SerializedName("rating") val rating: String?,
    @SerializedName("total") val total: Int,
    @SerializedName("scale") val scale: Int,
    @SerializedName("badge") val badge: String?,
    @SerializedName("badgeText") val badgeText: String?,
)

data class RatePlanDto(
    @SerializedName("price") val price: PriceDto?,
    @SerializedName("features") val features: FeaturesDto?,
)

data class PriceDto(
    @SerializedName("current") val current: String?,
    @SerializedName("exactCurrent") val exactCurrent: Double,
    @SerializedName("old") val old: String?,
)

data class FeaturesDto(
    @SerializedName("paymentPreference") val paymentPreference: Boolean,
    @SerializedName("noCCRequired") val noCCRequired: Boolean,
)

data class CoordinateDto(
    @SerializedName("lat") val lat: Double,
    @SerializedName("lon") val lon: Double,
)

data class OptimizedThumbUrlsDto(
    @SerializedName("srpDesktop") val srpDesktop: String?,
)
