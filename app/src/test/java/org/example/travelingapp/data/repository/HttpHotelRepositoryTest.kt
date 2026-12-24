package org.example.travelingapp.data.repository

import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.example.travelingapp.data.remote.dto.AddressDto
import org.example.travelingapp.data.remote.dto.CoordinateDto
import org.example.travelingapp.data.remote.dto.FeaturesDto
import org.example.travelingapp.data.remote.dto.GuestReviewsDto
import org.example.travelingapp.data.remote.dto.HotelDto
import org.example.travelingapp.data.remote.dto.HotelResponse
import org.example.travelingapp.data.remote.dto.OptimizedThumbUrlsDto
import org.example.travelingapp.data.remote.dto.PriceDto
import org.example.travelingapp.data.remote.dto.RatePlanDto
import org.example.travelingapp.data.remote.api.HotelApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class HttpHotelRepositoryTest {

    @Test
    fun listHotels_returnsList_whenServiceIsSuccessful() = runBlocking {
        val repository = HttpHotelRepository(
            FakeHotelApi { Response.success(sampleHotelResponse()) }
        )

        val result = runCatching { repository.listHotels() }

        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrThrow().size)
        assertEquals("Hotel 1", result.getOrThrow().first().name)
    }

    @Test
    fun listHotels_returnsFailure_whenServiceReturnsHttpError() = runBlocking {
        val repository = HttpHotelRepository(
            FakeHotelApi {
                Response.error(
                    500,
                    "server-error".toResponseBody("text/plain".toMediaType())
                )
            }
        )

        val result = runCatching { repository.listHotels() }

        assertTrue(result.isFailure)
        assertEquals("Error fetching hotels: 500", result.exceptionOrNull()?.message)
    }

    @Test
    fun listHotels_returnsEmptyList_whenThereAreNoResults() = runBlocking {
        val repository = HttpHotelRepository(
            FakeHotelApi { Response.success(HotelResponse(totalCount = 0, results = null, pagination = null)) }
        )

        assertTrue(repository.listHotels().isEmpty())
    }

    @Test
    fun listHotels_returnsFailure_whenBodyIsEmpty() = runBlocking {
        val repository = HttpHotelRepository(FakeHotelApi { Response.success(null) })

        val result = runCatching { repository.listHotels() }

        assertEquals("Empty response", result.exceptionOrNull()?.message)
    }

    @Test
    fun listHotels_wrapsException_whenServiceThrows() = runBlocking {
        val repository = HttpHotelRepository(
            FakeHotelApi { throw RuntimeException("timeout") }
        )

        val result = runCatching { repository.listHotels() }

        assertTrue(result.isFailure)
        assertEquals("Network error. Please try again.", result.exceptionOrNull()?.message)
        assertNotNull(result.exceptionOrNull()?.cause)
        assertEquals("timeout", result.exceptionOrNull()?.cause?.message)
    }

    private fun sampleHotelResponse(): HotelResponse {
        return HotelResponse(
            totalCount = 1,
            results = listOf(sampleHotel(1)),
            pagination = null
        )
    }

    private fun sampleHotel(id: Int): HotelDto {
        return HotelDto(
            id = id,
            name = "Hotel $id",
            starRating = 4,
            address = AddressDto(
                streetAddress = "Street 1",
                extendedAddress = null,
                locality = "Madrid",
                postalCode = "28001",
                region = "Madrid",
                countryName = "Spain",
                countryCode = "ES",
                obfuscate = false
            ),
            guestReviews = GuestReviewsDto(
                unformattedRating = 8.9,
                rating = "8.9",
                total = 100,
                scale = 10,
                badge = null,
                badgeText = null
            ),
            ratePlan = RatePlanDto(
                price = PriceDto(
                    current = "120",
                    exactCurrent = 120.0,
                    old = null
                ),
                features = FeaturesDto(
                    paymentPreference = true,
                    noCCRequired = false
                )
            ),
            neighbourhood = "Center",
            coordinate = CoordinateDto(lat = 40.4, lon = -3.7),
            providerType = "provider",
            supplierHotelId = id,
            isAlternative = false,
            optimizedThumbUrls = OptimizedThumbUrlsDto(
                srpDesktop = "https://example.com/$id.jpg"
            )
        )
    }

    private class FakeHotelApi(
        private val responseProvider: suspend () -> Response<HotelResponse>
    ) : HotelApi {
        override suspend fun getHotels(): Response<HotelResponse> = responseProvider()
    }
}
