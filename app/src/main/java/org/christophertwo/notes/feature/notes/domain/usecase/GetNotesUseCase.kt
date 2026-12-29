package org.christophertwo.notes.feature.notes.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.christophertwo.notes.feature.notes.domain.model.Note
import org.christophertwo.notes.feature.notes.domain.repository.NoteRepository

class GetNotesUseCase(
    private val noteRepository: NoteRepository
) {
    operator fun invoke(): Flow<List<Note>> = noteRepository.getNotes()
}
