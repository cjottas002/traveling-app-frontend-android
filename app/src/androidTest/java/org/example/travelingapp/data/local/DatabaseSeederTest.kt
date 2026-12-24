package org.example.travelingapp.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.example.travelingapp.R
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseSeederTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    @After
    fun deleteDatabase() {
        context.deleteDatabase(DATABASE_NAME)
    }

    @Test
    fun onCreate_insertsTheInitialData() = withDatabase { database ->
        assertEquals(6, database.transportDao().getAllTransports().first().size)
        assertEquals(
            setOf("Playa de Cancún", "Alpes Suizos"),
            database.destinationDao().getAll().first().map { it.name }.toSet()
        )
        val admin = database.userDao().getUserByUsername("admin")
        assertEquals("Admin", admin?.role)
        assertTrue(PasswordHasher.verify("Admin123!", admin?.passwordHash.orEmpty()))
    }

    @Test
    fun onOpen_repairsTheImagesStoredByAnotherBuild() {
        withDatabase { database ->
            val transports = database.transportDao().getAllTransports().first()
            transports.forEach { database.transportDao().update(it.copy(imageRes = -1)) }
        }

        withDatabase { database ->
            val images = database.transportDao().getAllTransports().first().associate { it.name to it.imageRes }
            assertEquals(6, images.size)
            assertEquals(R.drawable.pestania1_bus, images["Bus Fes -> Chefchaouen"])
            assertEquals(R.drawable.ic_transport_train, images["Train Rabat -> Fes"])
        }
    }

    private fun withDatabase(block: suspend (AppDatabase) -> Unit) {
        val database = Room.databaseBuilder(context, AppDatabase::class.java, DATABASE_NAME)
            .addCallback(DatabaseSeeder())
            .build()
        try {
            runBlocking { block(database) }
        } finally {
            database.close()
        }
    }

    private companion object {
        const val DATABASE_NAME = "seeder-test.db"
    }
}
