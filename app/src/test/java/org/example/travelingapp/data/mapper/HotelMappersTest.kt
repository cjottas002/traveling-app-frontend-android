package org.example.travelingapp.data.mapper

import com.google.gson.Gson
import org.example.travelingapp.data.remote.dto.HotelDto
import org.junit.Assert.assertEquals
import org.junit.Test

class HotelMappersTest {

    @Test
    fun `toDomain keeps the values sent by the API`() {
        val json = """
            {"id":7,"name":"Riad","starRating":4,"address":{"streetAddress":"Medina 1","locality":"Marrakech"},
             "guestReviews":{"rating":"4.8","total":12},"ratePlan":{"price":{"current":"124","exactCurrent":124.0}},
             "coordinate":{"lat":31.6,"lon":-8.0},"optimizedThumbUrls":{"srpDesktop":"https://img"}}
        """

        val hotel = Gson().fromJson(json, HotelDto::class.java).toDomain()

        assertEquals("Medina 1", hotel.address.streetAddress)
        assertEquals("4.8", hotel.guestReviews.rating)
        assertEquals("124", hotel.ratePlan.price.current)
        assertEquals(31.6, hotel.coordinate.lat, 0.0)
        assertEquals("https://img", hotel.optimizedThumbUrls.srpDesktop)
    }

    @Test
    fun `toDomain replaces missing blocks with empty values`() {
        val hotel = Gson().fromJson("""{"id":7}""", HotelDto::class.java).toDomain()

        assertEquals("", hotel.name)
        assertEquals("", hotel.address.locality)
        assertEquals("", hotel.guestReviews.rating)
        assertEquals("", hotel.ratePlan.price.current)
        assertEquals("", hotel.optimizedThumbUrls.srpDesktop)
    }
}
