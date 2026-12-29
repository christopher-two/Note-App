package org.christophertwo.notes.feature.notes.domain.usecase

import org.christophertwo.notes.feature.notes.domain.repository.NoteRepository

class DeleteNoteUseCase(
    private val noteRepository: NoteRepository
) {
    suspend operator fun invoke(id: Int) {
        noteRepository.deleteNote(id)
    }
}
