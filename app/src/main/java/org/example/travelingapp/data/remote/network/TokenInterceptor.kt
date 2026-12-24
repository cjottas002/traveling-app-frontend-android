package org.example.travelingapp.data.remote.network

import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import org.example.travelingapp.domain.repositories.SessionRepository
import javax.inject.Inject
import javax.inject.Singleton

/** Adds the token of the session to every request. */
@Singleton
class TokenInterceptor @Inject constructor(
    private val sessionRepository: SessionRepository,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { sessionRepository.fetchToken() } ?: return chain.proceed(chain.request())
        return chain.proceed(chain.request().newBuilder().header("Authorization", "Bearer $token").build())
    }
}
