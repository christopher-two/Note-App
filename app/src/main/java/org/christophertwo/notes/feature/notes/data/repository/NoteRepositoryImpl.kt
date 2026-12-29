package org.christophertwo.notes.feature.notes.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.christophertwo.notes.feature.notes.data.local.room.NoteDao
import org.christophertwo.notes.feature.notes.data.mapper.NoteEntityMapper
import org.christophertwo.notes.feature.notes.domain.model.Note
import org.christophertwo.notes.feature.notes.domain.repository.NoteRepository

class NoteRepositoryImpl(
    private val noteDao: NoteDao
) : NoteRepository {
    override fun getNotes(): Flow<List<Note>> {
        return noteDao.getNotes().map { entities ->
            entities.map(NoteEntityMapper::toDomain)
        }
    }

    override suspend fun getNoteById(id: Int): Note? {
        return noteDao.getNoteById(id)?.let(NoteEntityMapper::toDomain)
    }

    override suspend fun saveNote(note: Note): Int {
        return noteDao.insertNote(NoteEntityMapper.toEntity(note)).toInt()
    }

    override suspend fun deleteNote(id: Int) {
        noteDao.deleteNoteById(id)
    }
}
