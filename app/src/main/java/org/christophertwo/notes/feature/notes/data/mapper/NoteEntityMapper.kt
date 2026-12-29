package org.christophertwo.notes.feature.notes.data.mapper

import org.christophertwo.notes.feature.notes.data.local.room.entity.NoteEntity
import org.christophertwo.notes.feature.notes.domain.model.Note

object NoteEntityMapper {
    fun toDomain(entity: NoteEntity): Note {
        return Note(
            id = entity.id,
            title = entity.title,
            content = entity.content,
            date = entity.timestamp,
            contentJson = entity.contentJson
        )
    }

    fun toEntity(note: Note): NoteEntity {
        return NoteEntity(
            id = note.id,
            title = note.title,
            content = note.content,
            timestamp = note.date,
            contentJson = note.contentJson
        )
    }
}
