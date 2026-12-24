package org.example.travelingapp.data.local.daos

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import org.example.travelingapp.data.local.entities.TransportEntity

@Dao
interface TransportDao {
    @Query("SELECT * FROM transports")
    fun getAllTransports(): Flow<List<TransportEntity>>
}
