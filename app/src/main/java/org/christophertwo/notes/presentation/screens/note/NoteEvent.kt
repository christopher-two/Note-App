package org.christophertwo.notes.presentation.screens.note

sealed interface NoteEvent {
    data object NoteSaved : NoteEvent
    data object SaveFailed : NoteEvent
}
