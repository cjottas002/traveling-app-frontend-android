package org.example.travelingapp.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.example.travelingapp.data.local.entities.PendingOperationEntity
import org.example.travelingapp.domain.entities.TransportMode
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Migration4To5Test {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    @After
    fun deleteDatabase() {
        context.deleteDatabase(DATABASE_NAME)
    }

    @Test
    fun migrate_reloadsTheTransportsAndKeepsThePendingOperations() {
        withDatabase { database ->
            database.pendingOperationDao().insert(
                PendingOperationEntity(operationType = "DELETE", entityType = "Destination", entityId = "d-1", payload = "{}")
            )
            turnIntoVersion4(database)
        }

        withDatabase { database ->
            val transports = database.transportDao().getAllTransports().first()
            assertEquals(TransportMode.entries.associateWith { 2 }, transports.groupingBy { it.mode }.eachCount())
            assertEquals("d-1", database.pendingOperationDao().getAll().single().entityId)
        }
    }

    private fun turnIntoVersion4(database: AppDatabase) {
        with(database.openHelper.writableDatabase) {
            execSQL("DROP TABLE transports")
            execSQL(
                "CREATE TABLE transports (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "name TEXT NOT NULL, imageRes INTEGER NOT NULL, price TEXT NOT NULL)"
            )
            execSQL("INSERT INTO transports (name, imageRes, price) VALUES ('Bus Fes -> Chefchaouen', 1, '€ 18')")
            version = 4
        }
    }

    private fun withDatabase(block: suspend (AppDatabase) -> Unit) {
        val seeder = DatabaseSeeder()
        val database = Room.databaseBuilder(context, AppDatabase::class.java, DATABASE_NAME)
            .addCallback(seeder)
            .addMigrations(Migration4To5(seeder))
            .build()
        try {
            runBlocking { block(database) }
        } finally {
            database.close()
        }
    }

    private companion object {
        const val DATABASE_NAME = "migration-test.db"
    }
}
