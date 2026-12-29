package org.christophertwo.notes.feature.notes.domain.usecase

import org.christophertwo.notes.feature.notes.domain.repository.NoteImageRepository

class SaveNoteImageUseCase(
    private val noteImageRepository: NoteImageRepository
) {
    suspend operator fun invoke(uri: String): String? = noteImageRepository.saveImage(uri)
}
