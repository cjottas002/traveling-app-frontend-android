package org.example.travelingapp.data.local

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.example.travelingapp.domain.entities.Session
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SessionDataStoreTest {

    private val sessionDataStore = SessionDataStore(InstrumentationRegistry.getInstrumentation().targetContext)

    @Test
    fun hasOnlineSession_needsATokenIssuedByTheApi() = runBlocking {
        sessionDataStore.saveSession(Session(Session.OFFLINE_TOKEN, "admin", "Admin"))
        assertFalse(sessionDataStore.hasOnlineSession())

        sessionDataStore.saveToken("jwt")
        assertTrue(sessionDataStore.hasOnlineSession())
        assertEquals("admin", sessionDataStore.fetchUsername())
        assertEquals("Admin", sessionDataStore.role.first())
    }

    @Test
    fun saveSession_doesNotInheritTheRoleOfThePreviousUser() = runBlocking {
        sessionDataStore.saveSession(Session("jwt-1", "admin", "Admin"))

        sessionDataStore.saveSession(Session("jwt-2", "customer1", role = null))

        assertEquals("customer1", sessionDataStore.username.first())
        assertNull(sessionDataStore.role.first())
    }

    @Test
    fun clearSession_leavesNothingOfTheUser() = runBlocking {
        sessionDataStore.saveSession(Session("jwt", "admin", "Admin"))

        sessionDataStore.clearSession()

        assertNull(sessionDataStore.fetchToken())
        assertNull(sessionDataStore.fetchUsername())
        assertNull(sessionDataStore.role.first())
    }
}
