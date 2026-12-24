package org.example.travelingapp.data.remote.network

import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import org.example.travelingapp.domain.repositories.SessionRepository
import org.example.travelingapp.domain.usecases.RefreshOnlineTokenUseCase
import javax.inject.Inject
import javax.inject.Singleton

/** When the API rejects the token, usually because it has expired, gets a new one and repeats the request once. */
@Singleton
class TokenAuthenticator @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val refreshOnlineToken: RefreshOnlineTokenUseCase,
) : Authenticator {

    @Synchronized
    override fun authenticate(route: Route?, response: Response): Request? {
        val isRepeated = response.priorResponse != null
        val rejected = response.request.header(AUTHORIZATION)
        if (isRepeated || rejected == null) return null

        return newBearer(rejected)?.let { bearer ->
            response.request.newBuilder().header(AUTHORIZATION, bearer).build()
        }
    }

    private fun newBearer(rejected: String): String? = runBlocking {
        // Another request may have already renewed the token while this one was waiting.
        if (currentBearer() == rejected) runCatching { refreshOnlineToken() }
        currentBearer().takeIf { it != rejected }
    }

    private suspend fun currentBearer(): String? = sessionRepository.fetchToken()?.let { "Bearer $it" }

    private companion object {
        const val AUTHORIZATION = "Authorization"
    }
}
