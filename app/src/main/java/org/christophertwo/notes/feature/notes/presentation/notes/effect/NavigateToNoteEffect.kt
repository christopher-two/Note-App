package org.christophertwo.notes.feature.notes.presentation.notes.effect

data class NavigateToNoteEffect(
    val noteId: Int
) : NotesEffect
