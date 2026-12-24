package org.example.travelingapp.ui.screens.hotels

import androidx.annotation.StringRes
import org.example.travelingapp.R
import org.example.travelingapp.domain.entities.Hotel

enum class HotelFilter(@param:StringRes val labelRes: Int) {
    All(R.string.hotels_filter_all),
    TopRated(R.string.hotels_filter_top_rated),
    UnderThreeHundred(R.string.hotels_filter_under_300);

    fun matches(hotel: Hotel): Boolean = when (this) {
        All -> true
        TopRated -> hotel.guestReviews.unformattedRating >= 4.5
        UnderThreeHundred -> hotel.ratePlan.price.exactCurrent < 300
    }
}
