package com.example.summarizenotes3

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey val id: Long = System.currentTimeMillis(),
    val title: String,
    val content: String,
    val pinned: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
    // null => active; non-null => in recycle bin (soft-deleted time)
    val deletedAt: Long? = null
)
