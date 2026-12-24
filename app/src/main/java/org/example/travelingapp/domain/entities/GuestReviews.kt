package org.example.travelingapp.domain.entities

data class GuestReviews(
    val unformattedRating: Double,
    val rating: String,
    val total: Int,
    val scale: Int,
    val badge: String?,
    val badgeText: String?
)
