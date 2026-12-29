package org.christophertwo.notes.feature.notes.presentation.notes.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import java.time.LocalDate
import org.christophertwo.notes.feature.notes.domain.model.Note
import org.christophertwo.notes.feature.notes.presentation.notes.model.DateFilterOption

@Composable
fun NotesListPane(
    notes: List<Note>,
    emptyMessage: String,
    selectedDateFilter: DateFilterOption,
    customStart: LocalDate?,
    customEnd: LocalDate?,
    onSelectDateFilter: (DateFilterOption) -> Unit,
    onCustomDateClick: () -> Unit,
    onNoteClick: (Note) -> Unit,
    onRequestDelete: (Note) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        DateFilterRow(
            selected = selectedDateFilter,
            customStart = customStart,
            customEnd = customEnd,
            onSelect = onSelectDateFilter,
            onCustomClick = onCustomDateClick
        )
        NotesContent(
            notes = notes,
            emptyMessage = emptyMessage,
            onNoteClick = onNoteClick,
            onRequestDelete = onRequestDelete,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )
    }
}
