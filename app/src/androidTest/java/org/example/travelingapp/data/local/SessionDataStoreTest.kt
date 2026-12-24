package org.example.travelingapp.data.local

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.example.travelingapp.domain.entities.Session
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SessionDataStoreTest {

    private val sessionDataStore = SessionDataStore(InstrumentationRegistry.getInstrumentation().targetContext)

    @After
    fun tearDown() = runBlocking { sessionDataStore.clearSession() }

    @Test
    fun saveSession_doesNotInheritTheRoleOfThePreviousUser() = runBlocking {
        sessionDataStore.saveSession(Session("jwt-1", "admin", "Admin"))

        sessionDataStore.saveSession(Session("jwt-2", "customer1", role = null))

        assertEquals("customer1", sessionDataStore.username.first())
        assertNull(sessionDataStore.role.first())
    }
}
