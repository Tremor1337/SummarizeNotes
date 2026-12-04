package com.example.summarizenotes3

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("settings")

class NotesRepository(private val ctx: Context) {
    private val db = AppDb.get(ctx)
    private val ds = ctx.dataStore

    // Notes streams
    val activeNotes: Flow<List<Note>> = db.noteDao().streamActive()
    val deletedNotes: Flow<List<Note>> = db.noteDao().streamDeleted()

    suspend fun upsert(note: Note) = db.noteDao().upsert(note)
    suspend fun purge(note: Note) = db.noteDao().purge(note) // hard delete
    suspend fun getNote(id: Long) = db.noteDao().get(id)
    suspend fun softDelete(id: Long) = db.noteDao().softDelete(id, System.currentTimeMillis())
    suspend fun restore(id: Long) = db.noteDao().restore(id, System.currentTimeMillis())

    // Accessible Summary Mode
    private val KEY_A11Y = booleanPreferencesKey("accessible_mode")
    val accessibleMode: Flow<Boolean> = ds.data.map { it[KEY_A11Y] ?: false }
    suspend fun setAccessibleMode(on: Boolean) { ds.edit { it[KEY_A11Y] = on } }

    // Summary text size (sp)
    private val KEY_TEXT_SP = intPreferencesKey("summary_text_sp")
    val summaryTextSp: Flow<Int> = ds.data.map { it[KEY_TEXT_SP] ?: 14 } // default 14sp
    suspend fun setSummaryTextSp(sp: Int) { ds.edit { it[KEY_TEXT_SP] = sp.coerceIn(12, 24) } }

    // Experiment logs (unchanged)
    val logs = db.logDao().streamAll()
    suspend fun insertLog(log: ReadLog) = db.logDao().insert(log)
}
