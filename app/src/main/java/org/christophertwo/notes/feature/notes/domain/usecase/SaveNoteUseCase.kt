package org.christophertwo.notes.feature.notes.domain.usecase

import java.time.LocalDate
import org.christophertwo.notes.feature.notes.domain.model.Note
import org.christophertwo.notes.feature.notes.domain.repository.NoteRepository

class SaveNoteUseCase(
    private val noteRepository: NoteRepository
) {
    /**
     * Inserts a new note when [id] is 0 or negative, or updates the existing note otherwise.
     * [content] is a Markdown fallback, [contentJson] is the lossless rich text document.
     * @return the id of the saved note.
     */
    suspend operator fun invoke(
        id: Int,
        title: String,
        content: String,
        contentJson: String?
    ): Int {
        val noteId = if (id > 0) id else 0
        return noteRepository.saveNote(
            Note(
                id = noteId,
                title = title,
                content = content,
                date = LocalDate.now(),
                contentJson = contentJson
            )
        )
    }
}
