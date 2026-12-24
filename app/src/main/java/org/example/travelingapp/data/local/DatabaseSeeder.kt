package org.example.travelingapp.data.local

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import org.example.travelingapp.domain.entities.Transport
import org.example.travelingapp.domain.entities.TransportMode

/** Fills the database with the initial data when it is created. */
class DatabaseSeeder : RoomDatabase.Callback() {

    private val transports = listOf(
        Transport("Flight Madrid -> Marrakech", TransportMode.Flight, "€ 184"),
        Transport("Flight Barcelona -> Casablanca", TransportMode.Flight, "€ 96"),
        Transport("Train Rabat -> Fes", TransportMode.Train, "€ 24"),
        Transport("Train Tangier -> Casablanca", TransportMode.Train, "€ 31"),
        Transport("Bus Marrakech -> Essaouira", TransportMode.Bus, "€ 12"),
        Transport("Bus Fes -> Chefchaouen", TransportMode.Bus, "€ 18")
    )

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        seedTransports(db)
        seedUsers(db)
        seedDestinations(db)
    }

    fun seedTransports(db: SupportSQLiteDatabase) {
        transports.forEach { transport ->
            db.insert("transports", SQLiteDatabase.CONFLICT_REPLACE, ContentValues().apply {
                put("name", transport.name)
                put("mode", transport.mode.name)
                put("price", transport.price)
            })
        }
    }

    private fun seedUsers(db: SupportSQLiteDatabase) {
        db.insert("users", SQLiteDatabase.CONFLICT_REPLACE, ContentValues().apply {
            put("id", "1234567A")
            put("username", "admin")
            put("email", "admin@test.com")
            put("updateAt", System.currentTimeMillis())
            put("passwordHash", PasswordHasher.hash("Admin123!"))
            put("role", "Admin")
        })
        db.insert("users", SQLiteDatabase.CONFLICT_REPLACE, ContentValues().apply {
            put("id", "1234567B")
            put("username", "customer1")
            put("email", "customer1@test.com")
            put("updateAt", System.currentTimeMillis())
            put("passwordHash", PasswordHasher.hash("Customer1!"))
            put("role", "Customer")
        })
    }

    private fun seedDestinations(db: SupportSQLiteDatabase) {
        db.insert("destinations", SQLiteDatabase.CONFLICT_REPLACE, ContentValues().apply {
            put("id", "a1b2c3d4-0001-0001-0001-000000000001")
            put("name", "Playa de Cancún")
            put("description", "Hermosas playas de arena blanca y aguas turquesa en la Riviera Maya")
            put("country", "México")
            put("imageUrl", "local:destination_cancun")
            put("category", "beach")
            put("createdBy", "1234567A")
            put("createdAt", System.currentTimeMillis())
            put("updatedAt", System.currentTimeMillis())
        })
        db.insert("destinations", SQLiteDatabase.CONFLICT_REPLACE, ContentValues().apply {
            put("id", "a1b2c3d4-0001-0001-0001-000000000002")
            put("name", "Alpes Suizos")
            put("description", "Montañas nevadas espectaculares con vistas panorámicas")
            put("country", "Suiza")
            put("imageUrl", "local:destination_alps")
            put("category", "mountain")
            put("createdBy", "1234567A")
            put("createdAt", System.currentTimeMillis())
            put("updatedAt", System.currentTimeMillis())
        })
    }
}
