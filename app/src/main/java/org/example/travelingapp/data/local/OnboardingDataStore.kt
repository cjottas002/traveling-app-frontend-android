package org.example.travelingapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.example.travelingapp.domain.repositories.OnboardingRepository
import javax.inject.Inject
import javax.inject.Singleton

private val Context.boardingDataStore: DataStore<Preferences> by preferencesDataStore("storeBoarding")

@Singleton
class OnboardingDataStore @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : OnboardingRepository {

    override val isCompleted: Flow<Boolean> =
        context.boardingDataStore.data.map { prefs -> prefs[KEY_COMPLETED] == true }

    override suspend fun complete() {
        context.boardingDataStore.edit { prefs -> prefs[KEY_COMPLETED] = true }
    }

    private companion object {
        val KEY_COMPLETED = booleanPreferencesKey("store_board")
    }
}
