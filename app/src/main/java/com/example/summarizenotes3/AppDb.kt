package com.example.summarizenotes3

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Note::class, ReadLog::class],
    version = 2,
)
abstract class AppDb : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun logDao(): ReadLogDao

    companion object {
        @Volatile private var INSTANCE: AppDb? = null
        fun get(ctx: Context): AppDb =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(ctx, AppDb::class.java, "notes.db")
                    .fallbackToDestructiveMigration() // ⬅️ drop & recreate on version change
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
