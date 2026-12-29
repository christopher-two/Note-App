package org.christophertwo.notes.feature.notes.presentation.note.intent

data class ChangeContentIntent(
    val content: String,
    val contentJson: String
) : NoteIntent
