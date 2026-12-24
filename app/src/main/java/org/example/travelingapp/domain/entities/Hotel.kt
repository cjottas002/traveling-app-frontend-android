package org.example.travelingapp.domain.entities

data class Hotel(
    val id: Int,
    val name: String,
    val starRating: Int,
    val address: Address,
    val guestReviews: GuestReviews,
    val ratePlan: RatePlan,
    val neighbourhood: String,
    val coordinate: Coordinate,
    val providerType: String,
    val supplierHotelId: Int,
    val isAlternative: Boolean,
    val optimizedThumbUrls: OptimizedThumbUrls
)
