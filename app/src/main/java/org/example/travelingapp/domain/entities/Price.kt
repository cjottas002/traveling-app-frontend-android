package org.example.travelingapp.domain.entities

data class Price(
    val current: String,
    val exactCurrent: Double,
    val old: String?
)
