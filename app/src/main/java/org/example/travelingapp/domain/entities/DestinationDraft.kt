package org.example.travelingapp.domain.entities

/** Editable fields of a destination. */
data class DestinationDraft(
    val name: String = "",
    val description: String = "",
    val country: String = "",
    val imageUrl: String = "",
    val category: String = "",
)
