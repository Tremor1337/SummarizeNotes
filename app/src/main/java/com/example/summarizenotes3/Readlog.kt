package com.example.summarizenotes3

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "read_logs")
data class ReadLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val noteId: Long,
    val modeAccessible: Boolean,
    val durationMillis: Long,
    val timestamp: Long = System.currentTimeMillis()
)
