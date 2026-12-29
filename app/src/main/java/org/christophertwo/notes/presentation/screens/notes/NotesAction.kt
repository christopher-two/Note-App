package org.christophertwo.notes.presentation.screens.notes

sealed interface NotesAction {
    data class DeleteNote(val id: Int) : NotesAction
}
