package org.christophertwo.notes.feature.notes.domain.repository

import kotlinx.coroutines.flow.Flow
import org.christophertwo.notes.feature.notes.domain.model.Note

interface NoteRepository {
    fun getNotes(): Flow<List<Note>>
    suspend fun getNoteById(id: Int): Note?
    suspend fun saveNote(note: Note): Int
    suspend fun deleteNote(id: Int)
}
