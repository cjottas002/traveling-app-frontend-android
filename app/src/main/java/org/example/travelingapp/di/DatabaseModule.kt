package org.example.travelingapp.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import org.example.travelingapp.data.local.AppDatabase
import org.example.travelingapp.data.local.DatabaseSeeder
import org.example.travelingapp.data.local.Migration4To5
import org.example.travelingapp.data.local.daos.DestinationDao
import org.example.travelingapp.data.local.daos.PendingOperationDao
import org.example.travelingapp.data.local.daos.TransportDao
import org.example.travelingapp.data.local.daos.UserDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext appContext: Context): AppDatabase {
        val seeder = DatabaseSeeder()
        return Room.databaseBuilder(appContext, AppDatabase::class.java, "traveling.db")
            .addCallback(seeder)
            .addMigrations(Migration4To5(seeder))
            .fallbackToDestructiveMigration(true)
            .build()
    }

    @Provides
    fun provideTransportDao(db: AppDatabase): TransportDao {
        return db.transportDao()
    }

    @Provides
    fun provideUserDao(db: AppDatabase): UserDao {
        return db.userDao()
    }

    @Provides
    fun provideDestinationDao(db: AppDatabase): DestinationDao {
        return db.destinationDao()
    }

    @Provides
    fun providePendingOperationDao(db: AppDatabase): PendingOperationDao {
        return db.pendingOperationDao()
    }
}
