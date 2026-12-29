package org.christophertwo.notes.domain.usecase

import org.christophertwo.notes.api.NoteRepository
import org.christophertwo.notes.data.entity.NoteEntity
import java.time.LocalDate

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
        return noteRepository.insertNote(
            NoteEntity(
                id = noteId,
                title = title,
                content = content,
                timestamp = LocalDate.now(),
                contentJson = contentJson
            )
        )
    }
}
