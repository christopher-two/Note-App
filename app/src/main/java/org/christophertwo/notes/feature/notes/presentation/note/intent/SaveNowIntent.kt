package org.christophertwo.notes.feature.notes.presentation.note.intent

data class SaveNowIntent(
    val content: String,
    val contentJson: String
) : NoteIntent
