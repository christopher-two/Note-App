package org.christophertwo.notes.feature.notes.presentation.note.intent

data class SaveAndExitIntent(
    val content: String,
    val contentJson: String
) : NoteIntent
