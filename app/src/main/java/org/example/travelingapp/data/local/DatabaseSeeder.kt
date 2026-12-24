package org.example.travelingapp.data.local

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import org.example.travelingapp.R

/** Fills the database with the initial data when it is created. */
class DatabaseSeeder : RoomDatabase.Callback() {

    private val transports = listOf(
        "Flight Madrid -> Marrakech" to R.drawable.pestania1_airplain to "€ 184",
        "Flight Barcelona -> Casablanca" to R.drawable.pestania1_airplain to "€ 96",
        "Train Rabat -> Fes" to R.drawable.ic_transport_train to "€ 24",
        "Train Tangier -> Casablanca" to R.drawable.ic_transport_train to "€ 31",
        "Bus Marrakech -> Essaouira" to R.drawable.pestania1_bus to "€ 12",
        "Bus Fes -> Chefchaouen" to R.drawable.pestania1_bus to "€ 18"
    )

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        seedTransports(db)
        seedUsers(db)
        seedDestinations(db)
    }

    /** Drawable ids change between builds, so the stored ones must match the installed build. */
    override fun onOpen(db: SupportSQLiteDatabase) {
        super.onOpen(db)
        transports.forEach { (nameAndRes, _) ->
            val (name, imageRes) = nameAndRes
            db.execSQL("UPDATE transports SET imageRes = ? WHERE name = ?", arrayOf<Any>(imageRes, name))
        }
    }

    private fun seedTransports(db: SupportSQLiteDatabase) {
        transports.forEach { (nameAndRes, price) ->
            val (name, imageRes) = nameAndRes
            db.insert("transports", SQLiteDatabase.CONFLICT_REPLACE, ContentValues().apply {
                put("name", name)
                put("imageRes", imageRes)
                put("price", price)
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
