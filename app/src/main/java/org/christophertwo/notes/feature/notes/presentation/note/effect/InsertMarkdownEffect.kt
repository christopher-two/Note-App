package org.christophertwo.notes.feature.notes.presentation.note.effect

data class InsertMarkdownEffect(
    val markdown: String
) : NoteEffect
