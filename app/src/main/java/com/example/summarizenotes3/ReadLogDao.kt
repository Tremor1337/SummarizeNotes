package com.example.summarizenotes3

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadLogDao {
    @Insert suspend fun insert(log: ReadLog)
    @Query("SELECT * FROM read_logs ORDER BY timestamp DESC")
    fun streamAll(): Flow<List<ReadLog>>
}
