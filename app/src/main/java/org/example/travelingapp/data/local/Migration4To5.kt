package org.example.travelingapp.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Transports store their mode instead of an Android drawable id. Only their table changes, so pending operations survive. */
class Migration4To5(private val seeder: DatabaseSeeder) : Migration(4, 5) {

    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("DROP TABLE transports")
        db.execSQL(
            "CREATE TABLE transports (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "name TEXT NOT NULL, mode TEXT NOT NULL, price TEXT NOT NULL)"
        )
        seeder.seedTransports(db)
    }
}
