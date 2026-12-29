package org.christophertwo.notes.feature.notes.presentation.notes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Add
import java.time.LocalDate
import kotlinx.coroutines.launch
import org.christophertwo.notes.feature.notes.domain.model.Note
import org.christophertwo.notes.feature.notes.presentation.notes.components.DateRangeFilterDialog
import org.christophertwo.notes.feature.notes.presentation.notes.components.DeleteNoteDialog
import org.christophertwo.notes.feature.notes.presentation.notes.components.NotesListPane
import org.christophertwo.notes.feature.notes.presentation.notes.components.NotesSearchInputField
import org.christophertwo.notes.feature.notes.presentation.notes.components.NotesTopBar
import org.christophertwo.notes.feature.notes.presentation.notes.intent.CreateNoteIntent
import org.christophertwo.notes.feature.notes.presentation.notes.intent.DeleteNoteIntent
import org.christophertwo.notes.feature.notes.presentation.notes.intent.NotesIntent
import org.christophertwo.notes.feature.notes.presentation.notes.intent.OpenNoteIntent
import org.christophertwo.notes.feature.notes.presentation.notes.model.DateFilterOption
import org.christophertwo.notes.feature.notes.presentation.notes.state.NotesState
import org.christophertwo.notes.feature.notes.presentation.notes.util.NoteListFilter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(
    state: NotesState,
    onIntent: (NotesIntent) -> Unit
) {
    var noteToDelete by remember { mutableStateOf<Note?>(null) }
    val searchBarState = rememberSearchBarState()
    val textFieldState = rememberTextFieldState()
    val scope = rememberCoroutineScope()

    var selectedDateFilter by rememberSaveable { mutableStateOf(DateFilterOption.Any) }
    var customStartEpochDay by rememberSaveable { mutableStateOf(-1L) }
    var customEndEpochDay by rememberSaveable { mutableStateOf(-1L) }
    var showDateRangePicker by rememberSaveable { mutableStateOf(false) }

    val customStart = customStartEpochDay.takeIf { it >= 0 }?.let(LocalDate::ofEpochDay)
    val customEnd = customEndEpochDay.takeIf { it >= 0 }?.let(LocalDate::ofEpochDay)
    val query = textFieldState.text.toString()
    val filteredNotes = remember(
        state.notes,
        query,
        selectedDateFilter,
        customStartEpochDay,
        customEndEpochDay
    ) {
        NoteListFilter.filter(
            notes = state.notes,
            query = query,
            dateFilter = selectedDateFilter,
            customStart = customStart,
            customEnd = customEnd
        )
    }

    val colorScheme = MaterialTheme.colorScheme
    val searchBarColors = SearchBarDefaults.colors(
        containerColor = colorScheme.surfaceContainerHighest,
        dividerColor = colorScheme.outlineVariant,
        inputFieldColors = SearchBarDefaults.inputFieldColors(
            focusedTextColor = colorScheme.onSurface,
            unfocusedTextColor = colorScheme.onSurface,
            cursorColor = colorScheme.primary,
            focusedLeadingIconColor = colorScheme.onSurfaceVariant,
            unfocusedLeadingIconColor = colorScheme.onSurfaceVariant,
            focusedTrailingIconColor = colorScheme.onSurfaceVariant,
            unfocusedTrailingIconColor = colorScheme.onSurfaceVariant,
            focusedPlaceholderColor = colorScheme.onSurfaceVariant,
            unfocusedPlaceholderColor = colorScheme.onSurfaceVariant,
            focusedContainerColor = colorScheme.surfaceContainerHighest,
            unfocusedContainerColor = colorScheme.surfaceContainerHighest,
            disabledContainerColor = colorScheme.surfaceContainerHigh
        )
    )
    val expandedSearchBarColors = SearchBarDefaults.colors(
        containerColor = colorScheme.surface,
        dividerColor = Color.Transparent,
        inputFieldColors = searchBarColors.inputFieldColors
    )

    val emptyMessage = if (state.notes.isEmpty()) {
        "No notes\nTap “New note” to start writing"
    } else {
        "No notes match your search or date filter"
    }

    val openNote: (Note) -> Unit = { note ->
        scope.launch {
            searchBarState.animateToCollapsed()
            textFieldState.edit { replace(0, length, "") }
            onIntent(OpenNoteIntent(note.id))
        }
    }

    val searchInputField: @Composable () -> Unit = {
        NotesSearchInputField(
            textFieldState = textFieldState,
            searchBarState = searchBarState,
            colors = searchBarColors.inputFieldColors
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            NotesTopBar(title = state.titleAppBar)
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onIntent(CreateNoteIntent) },
                icon = {
                    Icon(
                        imageVector = MaterialIcons.Filled.Add,
                        modifier = Modifier.size(24.dp),
                        contentDescription = null
                    )
                },
                text = { Text("New note") }
            )
        },
        content = { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 1080.dp)
                        .fillMaxSize()
                ) {
                    SearchBar(
                        state = searchBarState,
                        inputField = searchInputField,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = searchBarColors
                    )
                    NotesListPane(
                        notes = filteredNotes,
                        emptyMessage = emptyMessage,
                        selectedDateFilter = selectedDateFilter,
                        customStart = customStart,
                        customEnd = customEnd,
                        onSelectDateFilter = { selectedDateFilter = it },
                        onCustomDateClick = { showDateRangePicker = true },
                        onNoteClick = openNote,
                        onRequestDelete = { noteToDelete = it },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }
            }
        }
    )

    ExpandedFullScreenSearchBar(
        state = searchBarState,
        inputField = searchInputField,
        collapsedShape = MaterialTheme.shapes.extraLarge,
        colors = expandedSearchBarColors
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 1080.dp)
                    .fillMaxSize()
            ) {
                NotesListPane(
                    notes = filteredNotes,
                    emptyMessage = emptyMessage,
                    selectedDateFilter = selectedDateFilter,
                    customStart = customStart,
                    customEnd = customEnd,
                    onSelectDateFilter = { selectedDateFilter = it },
                    onCustomDateClick = { showDateRangePicker = true },
                    onNoteClick = openNote,
                    onRequestDelete = { noteToDelete = it },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            }
        }
    }

    if (showDateRangePicker) {
        DateRangeFilterDialog(
            initialStart = customStart,
            initialEnd = customEnd,
            onDismissRequest = { showDateRangePicker = false },
            onApply = { start, end ->
                customStartEpochDay = start?.toEpochDay() ?: -1L
                customEndEpochDay = end?.toEpochDay() ?: -1L
                selectedDateFilter = DateFilterOption.Custom
                showDateRangePicker = false
            }
        )
    }

    noteToDelete?.let { note ->
        DeleteNoteDialog(
            title = note.title,
            onConfirm = {
                onIntent(DeleteNoteIntent(note.id))
                noteToDelete = null
            },
            onDismissRequest = { noteToDelete = null }
        )
    }
}
