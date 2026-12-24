package org.example.travelingapp.domain.repositories

interface UserRepository {
    suspend fun syncUsers()
}
