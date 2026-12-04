package com.example.summarizenotes3

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NotesViewModel(app: Application): AndroidViewModel(app) {
    private val repo = NotesRepository(app)

    val notesActive = repo.activeNotes.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val notesDeleted = repo.deletedNotes.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val accessible = repo.accessibleMode.stateIn(viewModelScope, SharingStarted.Lazily, false)
    val summaryTextSp = repo.summaryTextSp.stateIn(viewModelScope, SharingStarted.Lazily, 14)

    val logs = repo.logs.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun saveNote(id: Long?, title: String, content: String, pinned: Boolean) {
        if (title.isBlank() || content.isBlank()) return
        val note = if (id == null) {
            Note(title = title, content = content, pinned = pinned)
        } else {
            Note(
                id = id, title = title, content = content, pinned = pinned,
                updatedAt = System.currentTimeMillis()
            )
        }
        viewModelScope.launch(Dispatchers.IO) { repo.upsert(note) }
    }

    fun softDelete(id: Long) = viewModelScope.launch(Dispatchers.IO) { repo.softDelete(id) }
    fun restore(id: Long) = viewModelScope.launch(Dispatchers.IO) { repo.restore(id) }
    fun purge(note: Note) = viewModelScope.launch(Dispatchers.IO) { repo.purge(note) }

    fun delete(note: Note) = purge(note) // legacy

    fun getNote(id: Long, onLoaded: (Note?) -> Unit) =
        viewModelScope.launch(Dispatchers.IO) {
            val note = repo.getNote(id)
            withContext(Dispatchers.Main) { onLoaded(note) }
        }

    fun setAccessible(on: Boolean) = viewModelScope.launch { repo.setAccessibleMode(on) }
    fun setSummaryTextSp(sp: Int) = viewModelScope.launch { repo.setSummaryTextSp(sp) }

    fun logRead(noteId: Long, a11y: Boolean, durMs: Long) =
        viewModelScope.launch(Dispatchers.IO) {
            repo.insertLog(ReadLog(noteId = noteId, modeAccessible = a11y, durationMillis = durMs))
        }
}
