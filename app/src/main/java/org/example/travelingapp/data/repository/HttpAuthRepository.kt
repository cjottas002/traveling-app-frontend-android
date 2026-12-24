package org.example.travelingapp.data.repository

import com.google.gson.Gson
import org.example.travelingapp.data.local.PasswordHasher
import org.example.travelingapp.data.local.daos.UserDao
import org.example.travelingapp.data.remote.api.AccountApi
import org.example.travelingapp.data.remote.dto.ErrorResponse
import org.example.travelingapp.data.remote.dto.LoginRequest
import org.example.travelingapp.data.remote.dto.RegisterRequest
import org.example.travelingapp.data.remote.dto.ValidationError
import org.example.travelingapp.domain.entities.LoginCredentials
import org.example.travelingapp.domain.entities.Session
import org.example.travelingapp.domain.exceptions.RejectedOperationException
import org.example.travelingapp.domain.repositories.AuthRepository
import retrofit2.HttpException
import retrofit2.Response
import javax.inject.Inject

class HttpAuthRepository @Inject constructor(
    private val api: AccountApi,
    private val userDao: UserDao,
) : AuthRepository {

    private val gson = Gson()

    override suspend fun login(credentials: LoginCredentials): Session {
        val response = api.login(LoginRequest(credentials.username, credentials.password)).requireBody()
        val token = response.data?.token
        if (!response.success || token == null)
            throw response.errors.toRejection()

        val session = Session(token = token, username = credentials.username, role = response.data?.role)
        cacheCredentials(credentials, session.role)
        return session
    }

    override suspend fun loginOffline(credentials: LoginCredentials): Session? {
        val cached = userDao.getUserByUsername(credentials.username) ?: return null
        val hash = cached.passwordHash ?: return null
        if (!PasswordHasher.verify(credentials.password, hash)) return null

        return Session(token = Session.OFFLINE_TOKEN, username = credentials.username, role = cached.role)
    }

    override suspend fun register(credentials: LoginCredentials) {
        val response = api.register(RegisterRequest(credentials.username, credentials.password)).requireBody()
        if (!response.success || response.data?.isRegistered != true) throw response.errors.toRejection()
    }

    private suspend fun cacheCredentials(credentials: LoginCredentials, role: String?) {
        val existing = userDao.getUserByUsername(credentials.username) ?: return
        userDao.update(
            existing.copy(
                passwordHash = PasswordHasher.hash(credentials.password),
                role = role ?: existing.role,
            )
        )
    }

    private fun <T> Response<T>.requireBody(): T {
        return body() ?: throw rejectionErrors()?.toRejection() ?: HttpException(this)
    }

    /** Null when the error body does not follow the format of the API, as in proxy or framework errors. */
    private fun Response<*>.rejectionErrors(): List<ValidationError>? {
        return runCatching { gson.fromJson(errorBody()?.string(), ErrorResponse::class.java)?.errors }
            .getOrNull()
            ?.takeIf { it.isNotEmpty() }
    }

    private fun List<ValidationError>.toRejection(): RejectedOperationException {
        return RejectedOperationException(mapNotNull { it.message }.joinToString("\n"))
    }
}
