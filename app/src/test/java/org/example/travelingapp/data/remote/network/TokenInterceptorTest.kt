package org.example.travelingapp.data.remote.network

import io.mockk.coEvery
import io.mockk.mockk
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.example.travelingapp.domain.repositories.SessionRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class TokenInterceptorTest {

    private val server = MockWebServer()
    private val sessionRepository = mockk<SessionRepository>()
    private val client = OkHttpClient.Builder().addInterceptor(TokenInterceptor(sessionRepository)).build()

    @Before
    fun setUp() = server.start()

    @After
    fun tearDown() = server.shutdown()

    @Test
    fun `sends the token of the session`() {
        coEvery { sessionRepository.fetchToken() } returns "jwt"

        assertEquals("Bearer jwt", sentAuthorization())
    }

    @Test
    fun `sends nothing without a session`() {
        coEvery { sessionRepository.fetchToken() } returns null

        assertNull(sentAuthorization())
    }

    private fun sentAuthorization(): String? {
        server.enqueue(MockResponse())
        client.newCall(Request.Builder().url(server.url("/")).build()).execute().close()
        return server.takeRequest().getHeader("Authorization")
    }
}
