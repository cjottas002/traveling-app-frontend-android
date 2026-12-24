package org.example.travelingapp.domain.entities

/** Editable fields of a destination. */
data class DestinationDraft(
    val name: String = "",
    val description: String = "",
    val country: String = "",
    val imageUrl: String = "",
    val category: String = "",
) {
    /** The same rules the API applies: a change it rejects would be lost, since it is sent in the background. */
    val isValid: Boolean
        get() = name.isNotBlank() && name.length <= 200 &&
            country.isNotBlank() && country.length <= 100 &&
            category in DestinationCategories.all &&
            description.length <= 2000 &&
            imageUrl.length <= 500
}
