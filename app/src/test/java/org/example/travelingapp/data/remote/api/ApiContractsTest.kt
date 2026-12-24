package org.example.travelingapp.data.remote.api

import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.example.travelingapp.data.remote.dto.CreateDestinationRequest
import org.example.travelingapp.data.remote.dto.LoginRequest
import org.example.travelingapp.data.remote.dto.RegisterRequest
import org.example.travelingapp.data.remote.dto.UpdateDestinationRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ApiContractsTest {

    private lateinit var server: MockWebServer
    private lateinit var accountApi: AccountApi
    private lateinit var userApi: UserApi
    private lateinit var hotelApi: HotelApi
    private lateinit var destinationApi: DestinationApi

    @Before
    fun setup() {
        server = MockWebServer()
        server.start()
        val retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        accountApi = retrofit.create(AccountApi::class.java)
        userApi = retrofit.create(UserApi::class.java)
        hotelApi = retrofit.create(HotelApi::class.java)
        destinationApi = retrofit.create(DestinationApi::class.java)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun accountLogin_contract_methodPathBodyAndResponse() = runBlocking {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {"data":{"userId":"u-1","token":"token-1"},"count":1,"errors":[],"success":true}
                """.trimIndent()
            )
        )

        val response = accountApi.login(LoginRequest(username = "john", password = "123"))
        val request = server.takeRequest()
        val body = request.body.readUtf8()

        assertEquals("POST", request.method)
        assertEquals("/api/account/login", request.path)
        assertTrue(body.contains("\"username\":\"john\""))
        assertTrue(body.contains("\"password\":\"123\""))
        assertNotNull(response.body()?.data)
        assertEquals("u-1", response.body()?.data?.userId)
        assertEquals("token-1", response.body()?.data?.token)
    }

    @Test
    fun accountRegister_contract_methodPathBodyAndResponse() = runBlocking {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {"data":{"isRegistered":true},"count":1,"errors":[],"success":true}
                """.trimIndent()
            )
        )

        val response = accountApi.register(RegisterRequest(username = "mary", password = "abc"))
        val request = server.takeRequest()
        val body = request.body.readUtf8()

        assertEquals("POST", request.method)
        assertEquals("/api/account/register", request.path)
        assertTrue(body.contains("\"username\":\"mary\""))
        assertTrue(body.contains("\"password\":\"abc\""))
        assertEquals(true, response.body()?.data?.isRegistered)
    }

    @Test
    fun userApi_contract_headerAndQueryMap() = runBlocking {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {"data":[{"id":"u-1","username":"John","email":"john@mail.com","updatedAt":10}],"count":1,"errors":[],"success":true}
                """.trimIndent()
            )
        )

        val response = userApi.getAllUsers(
            token = "Bearer token-1",
            query = mapOf("pageIndex" to "2", "pageSize" to "25", "orderBy" to "name", "orderByAsc" to "true")
        )
        val request = server.takeRequest()
        val url = request.requestUrl!!

        assertEquals("GET", request.method)
        assertEquals("/api/user/list", url.encodedPath)
        assertEquals("2", url.queryParameter("pageIndex"))
        assertEquals("25", url.queryParameter("pageSize"))
        assertEquals("name", url.queryParameter("orderBy"))
        assertEquals("true", url.queryParameter("orderByAsc"))
        assertEquals("Bearer token-1", request.getHeader("Authorization"))
        assertEquals(1, response.body()?.data?.size)
        assertEquals("u-1", response.body()?.data?.first()?.id)
    }

    @Test
    fun hotelApi_contract_methodPathAndParsing() = runBlocking {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {
                  "totalCount": 1,
                  "results": [
                    {
                      "id": 1,
                      "name": "Hotel 1",
                      "starRating": 4,
                      "address": {
                        "streetAddress": "Street 1",
                        "extendedAddress": null,
                        "locality": "Madrid",
                        "postalCode": "28001",
                        "region": "Madrid",
                        "countryName": "Spain",
                        "countryCode": "ES",
                        "obfuscate": false
                      },
                      "guestReviews": {
                        "unformattedRating": 8.9,
                        "rating": "8.9",
                        "total": 100,
                        "scale": 10,
                        "badge": null,
                        "badgeText": null
                      },
                      "ratePlan": {
                        "price": {
                          "current": "120",
                          "exactCurrent": 120.0,
                          "old": null
                        },
                        "features": {
                          "paymentPreference": true,
                          "noCCRequired": false
                        }
                      },
                      "neighbourhood": "Center",
                      "coordinate": {"lat": 40.4, "lon": -3.7},
                      "providerType": "provider",
                      "supplierHotelId": 10,
                      "isAlternative": false,
                      "optimizedThumbUrls": {"srpDesktop": "https://example.com/1.jpg"}
                    }
                  ],
                  "pagination": {
                    "currentPage": 1,
                    "pageGroup": "A",
                    "nextPageStartIndex": 20,
                    "nextPageNumber": 2,
                    "nextPageGroup": "B"
                  }
                }
                """.trimIndent()
            )
        )

        val response = hotelApi.getHotels()
        val request = server.takeRequest()

        assertEquals("GET", request.method)
        assertEquals("/listHotels", request.path)
        assertEquals(1, response.body()?.results?.size)
        assertEquals("Hotel 1", response.body()?.results?.first()?.name)
    }

    @Test
    fun destinationList_contract_headerQueryAndParsing() = runBlocking {
        enqueue("""{"data":[{"id":"d-1","name":"Atlas","createdAt":1,"updatedAt":2}],"count":12,"errors":[],"success":true}""")

        val response = destinationApi.getDestinations(TOKEN, mapOf("pageIndex" to "2", "orderBy" to "Id"))

        assertRequest("GET", "/api/Destination/List?pageIndex=2&orderBy=Id")
        assertEquals("Atlas", response.body()?.data?.single()?.name)
        assertEquals(12, response.body()?.count)
    }

    @Test
    fun destinationGetById_contract_pathAndParsing() = runBlocking {
        enqueue("""{"data":{"id":"d-1","name":"Atlas","createdAt":1,"updatedAt":2},"count":1,"errors":[],"success":true}""")

        val response = destinationApi.getDestinationById(TOKEN, "d-1")

        assertRequest("GET", "/api/Destination/GetById/d-1")
        assertEquals("Atlas", response.body()?.data?.name)
    }

    @Test
    fun destinationCreate_contract_sendsTheIdOfTheClient() = runBlocking {
        enqueue("{}")

        destinationApi.createDestination(TOKEN, CreateDestinationRequest("d-1", "Atlas", "", "Morocco", "", "mountain"))

        assertRequest(
            "POST", "/api/Destination/Create",
            """{"id":"d-1","name":"Atlas","description":"","country":"Morocco","imageUrl":"","category":"mountain"}"""
        )
    }

    @Test
    fun destinationUpdate_contract_methodPathAndBody() = runBlocking {
        enqueue("{}")

        destinationApi.updateDestination(TOKEN, UpdateDestinationRequest("d-1", "Atlas", "", "Morocco", "", "mountain"))

        assertRequest(
            "PUT", "/api/Destination/Update",
            """{"id":"d-1","name":"Atlas","description":"","country":"Morocco","imageUrl":"","category":"mountain"}"""
        )
    }

    @Test
    fun destinationDelete_contract_methodAndPath() = runBlocking {
        enqueue("{}")

        destinationApi.deleteDestination(TOKEN, "d-1")

        assertRequest("DELETE", "/api/Destination/Delete/d-1")
    }

    private fun enqueue(body: String) = server.enqueue(MockResponse().setResponseCode(200).setBody(body))

    private fun assertRequest(method: String, path: String, body: String = "") {
        val request = server.takeRequest()
        assertEquals(method, request.method)
        assertEquals(path, request.path)
        assertEquals(TOKEN, request.getHeader("Authorization"))
        assertEquals(body, request.body.readUtf8())
    }

    private companion object {
        const val TOKEN = "Bearer token-1"
    }
}
