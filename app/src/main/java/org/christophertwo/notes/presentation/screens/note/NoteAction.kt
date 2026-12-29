package org.christophertwo.notes.presentation.screens.note

sealed interface NoteAction {
    data class ChangeTitle(val title: String) : NoteAction
    data class ChangeContent(val content: String, val contentJson: String) : NoteAction
    data class SaveNow(val content: String, val contentJson: String) : NoteAction
}
