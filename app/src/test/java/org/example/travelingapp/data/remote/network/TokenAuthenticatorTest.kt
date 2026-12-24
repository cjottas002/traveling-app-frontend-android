package org.example.travelingapp.data.remote.network

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.example.travelingapp.domain.repositories.SessionRepository
import org.example.travelingapp.domain.usecases.RefreshOnlineTokenUseCase
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class TokenAuthenticatorTest {

    private val server = MockWebServer()
    private val sessionRepository = mockk<SessionRepository>()
    private val refreshOnlineToken = mockk<RefreshOnlineTokenUseCase>()
    private val client = OkHttpClient.Builder()
        .authenticator(TokenAuthenticator(sessionRepository, refreshOnlineToken))
        .build()
    private var storedToken = "expired"
    private var acceptedToken = "new"

    @Before
    fun setUp() {
        coEvery { sessionRepository.fetchToken() } answers { storedToken }
        coEvery { refreshOnlineToken() } answers { storedToken = "new" }
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest) =
                MockResponse().setResponseCode(if (request.getHeader("Authorization") == "Bearer $acceptedToken") 200 else 401)
        }
        server.start()
    }

    @After
    fun tearDown() = server.shutdown()

    @Test
    fun `renews the expired token and repeats the request`() {
        assertEquals(200, call("Bearer expired"))
        assertEquals(2, server.requestCount)
    }

    @Test
    fun `uses the token another request has already renewed`() {
        storedToken = "new"

        assertEquals(200, call("Bearer expired"))
        coVerify(exactly = 0) { refreshOnlineToken() }
    }

    @Test
    fun `gives up when the token cannot be renewed`() {
        coEvery { refreshOnlineToken() } throws RuntimeException("offline")

        assertEquals(401, call("Bearer expired"))
        assertEquals(1, server.requestCount)
    }

    @Test
    fun `gives up when the API also rejects the new token`() {
        acceptedToken = "none"

        assertEquals(401, call("Bearer expired"))
        assertEquals(2, server.requestCount)
    }

    @Test
    fun `ignores requests without a token`() {
        assertEquals(401, call(authorization = null))
        coVerify(exactly = 0) { refreshOnlineToken() }
    }

    private fun call(authorization: String?): Int {
        val request = Request.Builder().url(server.url("/"))
            .apply { authorization?.let { header("Authorization", it) } }
            .build()
        return client.newCall(request).execute().use { it.code }
    }
}
