package org.christophertwo.notes.feature.notes.domain.usecase

import org.christophertwo.notes.feature.notes.domain.model.Note
import org.christophertwo.notes.feature.notes.domain.repository.NoteRepository

class GetNoteUseCase(
    private val noteRepository: NoteRepository
) {
    suspend operator fun invoke(id: Int): Note? = noteRepository.getNoteById(id)
}
