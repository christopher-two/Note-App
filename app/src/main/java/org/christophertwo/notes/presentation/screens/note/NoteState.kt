package org.christophertwo.notes.presentation.screens.note

import androidx.compose.runtime.Immutable

enum class SaveStatus {
    Idle,
    Unsaved,
    Saving,
    Saved,
    Error
}

@Immutable
data class NoteState(
    val id: Int = -1,
    val title: String = "",
    val content: String = "",
    val contentJson: String? = null,
    val isNewNote: Boolean = true,
    val isLoading: Boolean = false,
    val saveStatus: SaveStatus = SaveStatus.Idle
)
