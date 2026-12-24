package org.example.travelingapp.data.repository

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.example.travelingapp.data.local.daos.UserDao
import org.example.travelingapp.data.local.entities.UserEntity
import org.example.travelingapp.data.remote.api.UserApi
import org.example.travelingapp.data.remote.dto.UserDto
import org.example.travelingapp.data.remote.dto.UserListResponse
import org.example.travelingapp.domain.repositories.SessionRepository
import org.junit.Test
import retrofit2.Response

class HttpUserRepositoryTest {

    private val api = mockk<UserApi>()
    private val userDao = mockk<UserDao>(relaxed = true)
    private val sessionRepository = mockk<SessionRepository>()
    private val repository = HttpUserRepository(api, userDao, sessionRepository)

    @Test
    fun `syncUsers stores the first page of users`() = runTest {
        val query = mapOf("pageIndex" to "1", "pageSize" to "10", "orderBy" to "", "orderByAsc" to "true")
        val response = UserListResponse().apply { data = listOf(UserDto("u-1", "John", "john@mail.com", 5L)) }
        coEvery { sessionRepository.fetchToken() } returns "jwt"
        coEvery { userDao.getUserByUsername("John") } returns null
        coEvery { api.getAllUsers("Bearer jwt", query) } returns Response.success(response)

        repository.syncUsers()

        coVerify { userDao.insertAll(listOf(UserEntity("u-1", "John", "john@mail.com", 5L))) }
    }

    @Test
    fun `syncUsers keeps the cached password and role`() = runTest {
        val cached = UserEntity("u-1", "John", "old@mail.com", 1L, passwordHash = "hash", role = "Admin")
        val response = UserListResponse().apply { data = listOf(UserDto("u-1", "John", "new@mail.com", 5L)) }
        coEvery { sessionRepository.fetchToken() } returns "jwt"
        coEvery { userDao.getUserByUsername("John") } returns cached
        coEvery { api.getAllUsers(any(), any()) } returns Response.success(response)

        repository.syncUsers()

        coVerify { userDao.insertAll(listOf(cached.copy(email = "new@mail.com", updateAt = 5L))) }
    }

    @Test
    fun `syncUsers stores nothing when the API returns no users`() = runTest {
        coEvery { sessionRepository.fetchToken() } returns "jwt"
        coEvery { api.getAllUsers(any(), any()) } returns Response.success(UserListResponse())

        repository.syncUsers()

        coVerify(exactly = 0) { userDao.insertAll(any()) }
    }

    @Test
    fun `syncUsers does not call the API without a token`() = runTest {
        coEvery { sessionRepository.fetchToken() } returns null

        repository.syncUsers()

        coVerify(exactly = 0) { api.getAllUsers(any(), any()) }
    }
}
