package org.example.travelingapp.data.repository

import com.google.gson.Gson
import org.example.travelingapp.data.local.PasswordHasher
import org.example.travelingapp.data.local.daos.UserDao
import org.example.travelingapp.data.local.entities.UserEntity
import org.example.travelingapp.data.remote.api.AccountApi
import org.example.travelingapp.data.remote.dto.ErrorResponse
import org.example.travelingapp.data.remote.dto.LoginDto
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

    /** Kept only in memory: the API has no other way to replace an expired token. */
    @Volatile
    private var lastCredentials: LoginCredentials? = null

    override suspend fun login(credentials: LoginCredentials): Session {
        return authenticate(credentials).also { lastCredentials = credentials }
    }

    override suspend fun renewSession(): Session? = lastCredentials?.let { authenticate(it) }

    override fun forgetLastLogin() {
        lastCredentials = null
    }

    override suspend fun loginOffline(credentials: LoginCredentials): Session? {
        val cached = userDao.getUserByUsername(credentials.username) ?: return null
        val hash = cached.passwordHash ?: return null
        if (!PasswordHasher.verify(credentials.password, hash)) return null

        lastCredentials = credentials
        return Session(token = Session.OFFLINE_TOKEN, username = credentials.username, role = cached.role)
    }

    override suspend fun register(credentials: LoginCredentials) {
        val response = api.register(RegisterRequest(credentials.username, credentials.password)).requireBody()
        if (!response.success || response.data?.isRegistered != true) throw response.errors.toRejection()
    }

    private suspend fun authenticate(credentials: LoginCredentials): Session {
        val response = api.login(LoginRequest(credentials.username, credentials.password)).requireBody()
        val token = response.data?.token
        if (!response.success || token == null)
            throw response.errors.toRejection()

        val session = Session(token = token, username = credentials.username, role = response.data?.role)
        cacheCredentials(credentials, response.data)
        return session
    }

    /** Stores what offline login needs, creating the user the first time they log in on this device. */
    private suspend fun cacheCredentials(credentials: LoginCredentials, login: LoginDto?) {
        val user = userDao.getUserByUsername(credentials.username) ?: UserEntity(
            id = login?.userId ?: credentials.username,
            username = credentials.username,
            email = "",
            updateAt = System.currentTimeMillis(),
        )
        userDao.insert(
            user.copy(
                passwordHash = PasswordHasher.hash(credentials.password),
                role = login?.role ?: user.role,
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
