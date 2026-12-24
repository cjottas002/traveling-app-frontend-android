package org.example.travelingapp.domain.entities

data class Address(
    val streetAddress: String,
    val extendedAddress: String?,
    val locality: String,
    val postalCode: String,
    val region: String,
    val countryName: String,
    val countryCode: String,
    val obfuscate: Boolean
)
