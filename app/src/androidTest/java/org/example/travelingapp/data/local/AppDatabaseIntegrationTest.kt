package org.example.travelingapp.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.example.travelingapp.data.local.entities.DestinationEntity
import org.example.travelingapp.data.local.entities.PendingOperationEntity
import org.example.travelingapp.data.local.entities.UserEntity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseIntegrationTest {

    private lateinit var database: AppDatabase

    @Before
    fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun userDao_insertReplacesTheStoredUser() = runBlocking {
        val dao = database.userDao()
        val user = UserEntity(id = "u-1", username = "john", email = "", updateAt = 1L)

        dao.insert(user)
        dao.insert(user.copy(role = "Admin"))

        assertEquals("Admin", dao.getUserByUsername("john")?.role)
        assertNull(dao.getUserByUsername("other"))
    }

    @Test
    fun destinationDao_replaceRemote_keepsLocalAndPendingDestinations() = runBlocking {
        val dao = database.destinationDao()
        dao.insertAll(
            listOf(
                destination("seed", imageUrl = "local:alps"),
                destination("stale"),
                destination("pending", name = "Edited here")
            )
        )

        dao.replaceRemote(listOf(destination("new"), destination("pending", name = "Server")), listOf("pending"))

        val stored = dao.getAll().first().associate { it.id to it.name }
        assertEquals(mapOf("seed" to "Atlas", "new" to "Atlas", "pending" to "Edited here"), stored)
    }

    @Test
    fun pendingOperationDao_keepsTheOrderOfTheQueue() = runBlocking {
        val dao = database.pendingOperationDao()
        dao.insert(operation("second", createdAt = 2L))
        dao.insert(operation("first", createdAt = 1L))
        dao.insert(operation("third", createdAt = 3L))
        assertEquals(3, dao.observeCount().first())

        dao.deleteById(dao.getAll().first().id)

        assertEquals(listOf("second", "third"), dao.getAll().map { it.entityId })
        assertEquals(2, dao.observeCount().first())
    }

    private fun operation(entityId: String, createdAt: Long) =
        PendingOperationEntity(
            operationType = "CREATE", entityType = "Destination", entityId = entityId, payload = "{}", createdAt = createdAt
        )

    private fun destination(id: String, name: String = "Atlas", imageUrl: String = "https://img") =
        DestinationEntity(id, name, "", "Morocco", imageUrl, "mountain", "", 1L, 1L)
}
