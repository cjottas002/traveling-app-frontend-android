package org.example.travelingapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.example.travelingapp.domain.entities.Session
import org.example.travelingapp.domain.repositories.SessionRepository
import javax.inject.Inject
import javax.inject.Singleton

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore("auth_prefs")

@Singleton
class SessionDataStore @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : SessionRepository {

    override val username: Flow<String?> = context.authDataStore.data.map { it[KEY_USERNAME] }

    override val role: Flow<String?> = context.authDataStore.data.map { it[KEY_USER_ROLE] }

    override suspend fun fetchToken(): String? = context.authDataStore.data.first()[KEY_AUTH_TOKEN]

    override suspend fun fetchUsername(): String? = username.first()

    override suspend fun hasOnlineSession(): Boolean {
        val token = fetchToken()
        return token != null && token != Session.OFFLINE_TOKEN
    }

    override suspend fun saveToken(token: String) {
        context.authDataStore.edit { it[KEY_AUTH_TOKEN] = token }
    }

    override suspend fun saveSession(session: Session) {
        context.authDataStore.edit { prefs ->
            prefs[KEY_AUTH_TOKEN] = session.token
            prefs[KEY_USERNAME] = session.username
            if (session.role == null) prefs.remove(KEY_USER_ROLE) else prefs[KEY_USER_ROLE] = session.role
        }
    }

    override suspend fun clearSession() {
        context.authDataStore.edit { prefs ->
            prefs.remove(KEY_AUTH_TOKEN)
            prefs.remove(KEY_USER_ROLE)
            prefs.remove(KEY_USERNAME)
        }
    }

    private companion object {
        val KEY_AUTH_TOKEN = stringPreferencesKey("KEY_AUTH_TOKEN")
        val KEY_USER_ROLE = stringPreferencesKey("KEY_USER_ROLE")
        val KEY_USERNAME = stringPreferencesKey("KEY_USERNAME")
    }
}
