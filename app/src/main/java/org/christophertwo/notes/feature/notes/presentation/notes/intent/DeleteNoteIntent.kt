package org.christophertwo.notes.feature.notes.presentation.notes.intent

data class DeleteNoteIntent(
    val id: Int
) : NotesIntent
