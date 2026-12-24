package org.example.travelingapp.ui.screens.hotels

import com.google.gson.Gson
import org.example.travelingapp.data.mapper.toDomain
import org.example.travelingapp.data.remote.dto.HotelDto
import org.example.travelingapp.domain.entities.Hotel
import org.junit.Assert.assertEquals
import org.junit.Test

class HotelFilterTest {

    private val marrakech = hotel("""{"name":"Riad","address":{"locality":"MARRAKECH"}}""")
    private val merzouga = hotel("""{"name":"Sahara View","neighbourhood":"Merzouga"}""")
    private val desert = hotel("""{"name":"Desert Camp"}""")
    private val barcelona = hotel("""{"name":"Claris","address":{"locality":"Barcelona"}}""")
    private val hotels = listOf(marrakech, merzouga, desert, barcelona)

    @Test
    fun `All keeps every hotel`() {
        assertEquals(hotels, hotels.filter(HotelFilter.All::matches))
    }

    @Test
    fun `Marrakech ignores case`() {
        assertEquals(listOf(marrakech), hotels.filter(HotelFilter.Marrakech::matches))
    }

    @Test
    fun `Desert includes Merzouga`() {
        assertEquals(listOf(merzouga, desert), hotels.filter(HotelFilter.Desert::matches))
    }

    private fun hotel(json: String): Hotel = Gson().fromJson(json, HotelDto::class.java).toDomain()
}
