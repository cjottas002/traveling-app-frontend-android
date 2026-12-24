package org.example.travelingapp.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.example.travelingapp.domain.entities.TransportMode

@Entity(tableName = "transports")
data class TransportEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val mode: TransportMode,
    val price: String
)
