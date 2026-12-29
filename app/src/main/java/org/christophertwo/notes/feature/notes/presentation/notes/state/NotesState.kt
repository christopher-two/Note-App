package org.christophertwo.notes.feature.notes.presentation.notes.state

import androidx.compose.runtime.Immutable
import org.christophertwo.notes.feature.notes.domain.model.Note

@Immutable
data class NotesState(
    val titleAppBar: String = "Notes",
    val notes: List<Note> = emptyList()
)
