package org.example.travelingapp.data.repository

import org.example.travelingapp.data.local.daos.UserDao
import org.example.travelingapp.data.local.entities.UserEntity
import org.example.travelingapp.data.mapper.toEntities
import org.example.travelingapp.data.remote.api.UserApi
import org.example.travelingapp.data.remote.dto.UserRequest
import org.example.travelingapp.data.remote.dto.toQueryMap
import org.example.travelingapp.domain.repositories.SessionRepository
import org.example.travelingapp.domain.repositories.UserRepository
import javax.inject.Inject

class HttpUserRepository @Inject constructor(
    private val api: UserApi,
    private val userDao: UserDao,
    private val sessionRepository: SessionRepository,
) : UserRepository {

    override suspend fun syncUsers() {
        val token = sessionRepository.fetchToken() ?: return
        val response = api.getAllUsers("Bearer $token", UserRequest().toQueryMap()).body() ?: return
        if (response.success && response.data.isNotEmpty()) {
            userDao.insertAll(response.toEntities().map { it.withCachedCredentials() })
        }
    }

    /** The API does not send the password or the role, which offline login needs. */
    private suspend fun UserEntity.withCachedCredentials(): UserEntity {
        val cached = userDao.getUserByUsername(username) ?: return this
        return copy(passwordHash = cached.passwordHash, role = cached.role)
    }
}
