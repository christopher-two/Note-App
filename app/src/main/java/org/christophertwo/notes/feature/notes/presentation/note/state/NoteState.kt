package org.christophertwo.notes.feature.notes.presentation.note.state

import androidx.compose.runtime.Immutable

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
