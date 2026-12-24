package org.example.travelingapp.ui.screens.hotels

import androidx.annotation.StringRes
import org.example.travelingapp.R
import org.example.travelingapp.domain.entities.Hotel

enum class HotelFilter(@param:StringRes val labelRes: Int) {
    All(R.string.hotels_filter_all),
    Marrakech(R.string.hotels_filter_marrakech),
    Desert(R.string.hotels_filter_desert);

    fun matches(hotel: Hotel): Boolean = when (this) {
        All -> true
        Marrakech -> hotel.searchText().contains("marrakech")
        Desert -> {
            val searchText = hotel.searchText()
            searchText.contains("desert") || searchText.contains("merzouga")
        }
    }
}

private fun Hotel.searchText(): String = listOf(
    name,
    address.streetAddress,
    address.locality,
    address.countryName,
    neighbourhood
).joinToString(" ").lowercase()
