package org.example.travelingapp.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.example.travelingapp.data.local.OnboardingDataStore
import org.example.travelingapp.data.local.SessionDataStore
import org.example.travelingapp.data.remote.network.AndroidNetworkChecker
import org.example.travelingapp.data.repository.HttpAuthRepository
import org.example.travelingapp.data.repository.HttpHotelRepository
import org.example.travelingapp.data.repository.HttpUserRepository
import org.example.travelingapp.data.repository.OfflineFirstDestinationRepository
import org.example.travelingapp.data.repository.RoomTransportRepository
import org.example.travelingapp.data.sync.SyncManager
import org.example.travelingapp.domain.repositories.AuthRepository
import org.example.travelingapp.domain.repositories.DestinationRepository
import org.example.travelingapp.domain.repositories.HotelRepository
import org.example.travelingapp.domain.repositories.NetworkChecker
import org.example.travelingapp.domain.repositories.OnboardingRepository
import org.example.travelingapp.domain.repositories.PendingOperationRepository
import org.example.travelingapp.domain.repositories.SessionRepository
import org.example.travelingapp.domain.repositories.TransportRepository
import org.example.travelingapp.domain.repositories.UserRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindAuthRepository(impl: HttpAuthRepository): AuthRepository

    @Binds @Singleton
    abstract fun bindDestinationRepository(impl: OfflineFirstDestinationRepository): DestinationRepository

    @Binds @Singleton
    abstract fun bindHotelRepository(impl: HttpHotelRepository): HotelRepository

    @Binds @Singleton
    abstract fun bindTransportRepository(impl: RoomTransportRepository): TransportRepository

    @Binds @Singleton
    abstract fun bindUserRepository(impl: HttpUserRepository): UserRepository

    @Binds @Singleton
    abstract fun bindSessionRepository(impl: SessionDataStore): SessionRepository

    @Binds @Singleton
    abstract fun bindOnboardingRepository(impl: OnboardingDataStore): OnboardingRepository

    @Binds @Singleton
    abstract fun bindPendingOperationRepository(impl: SyncManager): PendingOperationRepository

    @Binds @Singleton
    abstract fun bindNetworkChecker(impl: AndroidNetworkChecker): NetworkChecker
}
