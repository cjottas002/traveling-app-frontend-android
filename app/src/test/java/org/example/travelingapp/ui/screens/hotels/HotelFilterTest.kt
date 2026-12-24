package org.example.travelingapp.ui.screens.hotels

import com.google.gson.Gson
import org.example.travelingapp.data.mapper.toDomain
import org.example.travelingapp.data.remote.dto.HotelDto
import org.example.travelingapp.domain.entities.Hotel
import org.junit.Assert.assertEquals
import org.junit.Test

class HotelFilterTest {

    private val cheap = hotel(rating = 4.2, price = 299.9)
    private val excellent = hotel(rating = 4.5, price = 300.0)
    private val hotels = listOf(cheap, excellent)

    @Test
    fun `All keeps every hotel`() {
        assertEquals(hotels, hotels.filter(HotelFilter.All::matches))
    }

    @Test
    fun `TopRated starts at four and a half`() {
        assertEquals(listOf(excellent), hotels.filter(HotelFilter.TopRated::matches))
    }

    @Test
    fun `UnderThreeHundred leaves out three hundred`() {
        assertEquals(listOf(cheap), hotels.filter(HotelFilter.UnderThreeHundred::matches))
    }

    private fun hotel(rating: Double, price: Double): Hotel {
        val json = """{"guestReviews":{"unformattedRating":$rating},"ratePlan":{"price":{"exactCurrent":$price}}}"""
        return Gson().fromJson(json, HotelDto::class.java).toDomain()
    }
}
