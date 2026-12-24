package org.example.travelingapp.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.example.travelingapp.BuildConfig
import org.example.travelingapp.data.remote.api.AccountApi
import org.example.travelingapp.data.remote.api.DestinationApi
import org.example.travelingapp.data.remote.api.HotelApi
import org.example.travelingapp.data.remote.network.TokenAuthenticator
import org.example.travelingapp.data.remote.network.TokenInterceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    @Named("BackendRetrofit")
    fun provideBackendRetrofit(): Retrofit {
        return backendRetrofit(backendClient().build())
    }

    /** Sends the token of the session and renews it when it expires. The account API does not use it, since renewing a token calls that API. */
    @Provides
    @Singleton
    @Named("AuthenticatedRetrofit")
    fun provideAuthenticatedRetrofit(tokenInterceptor: TokenInterceptor, tokenAuthenticator: TokenAuthenticator): Retrofit {
        val client = backendClient()
            .addInterceptor(tokenInterceptor)
            .authenticator(tokenAuthenticator)
            .build()
        return backendRetrofit(client)
    }

    @Provides
    @Singleton
    @Named("MockRetrofit")
    fun provideMockRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.MOCK_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideHotelApi(@Named("MockRetrofit") retrofit: Retrofit): HotelApi {
        return retrofit.create(HotelApi::class.java)
    }

    @Provides
    @Singleton
    fun provideAccountApi(@Named("BackendRetrofit") retrofit: Retrofit): AccountApi {
        return retrofit.create(AccountApi::class.java)
    }

    @Provides
    @Singleton
    fun provideDestinationApi(@Named("AuthenticatedRetrofit") retrofit: Retrofit): DestinationApi {
        return retrofit.create(DestinationApi::class.java)
    }

    private fun backendClient(): OkHttpClient.Builder {
        return OkHttpClient.Builder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .writeTimeout(5, TimeUnit.SECONDS)
    }

    private fun backendRetrofit(client: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BACKEND_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
