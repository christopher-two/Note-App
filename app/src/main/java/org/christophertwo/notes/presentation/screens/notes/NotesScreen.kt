package org.christophertwo.notes.presentation.screens.notes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDateRangePickerState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Add
import com.composables.icons.materialicons.filled.Calendar_today
import com.composables.icons.materialicons.filled.Close
import com.composables.icons.materialicons.filled.Date_range
import com.composables.icons.materialicons.filled.Search
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch
import org.christophertwo.notes.domain.models.Note
import org.christophertwo.notes.presentation.components.CardNote
import org.christophertwo.notes.presentation.theme.NotesTheme
import org.christophertwo.notes.utils.NavigationRoutes

private enum class DateFilterOption(val label: String) {
    Any("Any date"),
    Today("Today"),
    Last7Days("7 days"),
    Last30Days("30 days"),
    Custom("Custom")
}

@Composable
fun NotesRoot(
    viewModel: NotesViewModel,
    navController: NavHostController
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    NotesScreen(
        state = state,
        navController = navController,
        onAction = viewModel::onAction
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotesScreen(
    state: NotesState,
    navController: NavHostController,
    onAction: (NotesAction) -> Unit,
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
        filterNotes(
            notes = state.notes,
            query = query,
            dateFilter = selectedDateFilter,
            customStart = customStart,
            customEnd = customEnd
        )
    }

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
            navController.navigate(NavigationRoutes.Note.route + "/${note.id}")
        }
    }

    val searchInputField: @Composable () -> Unit = {
        SearchBarDefaults.InputField(
            textFieldState = textFieldState,
            searchBarState = searchBarState,
            onSearch = {},
            placeholder = { Text("Search notes") },
            leadingIcon = {
                Icon(
                    imageVector = MaterialIcons.Filled.Search,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            textFieldState.edit { replace(0, length, "") }
                        }
                    ) {
                        Icon(
                            imageVector = MaterialIcons.Filled.Close,
                            contentDescription = "Clear search"
                        )
                    }
                }
            },
            colors = searchBarColors.inputFieldColors
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.titleAppBar,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.surface,
                    scrolledContainerColor = colorScheme.surfaceContainer
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    navController.navigate(NavigationRoutes.Note.route + "/-1")
                },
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
                    DateFilterRow(
                        selected = selectedDateFilter,
                        customStart = customStart,
                        customEnd = customEnd,
                        onSelect = { selectedDateFilter = it },
                        onCustomClick = { showDateRangePicker = true }
                    )
                    NotesContent(
                        notes = filteredNotes,
                        emptyMessage = emptyMessage,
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
                DateFilterRow(
                    selected = selectedDateFilter,
                    customStart = customStart,
                    customEnd = customEnd,
                    onSelect = { selectedDateFilter = it },
                    onCustomClick = { showDateRangePicker = true }
                )
                NotesContent(
                    notes = filteredNotes,
                    emptyMessage = emptyMessage,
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
        AlertDialog(
            onDismissRequest = { noteToDelete = null },
            title = { Text("Delete note?") },
            text = {
                Text("“${note.title.ifBlank { "Untitled" }}” will be permanently deleted.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onAction(NotesAction.DeleteNote(note.id))
                        noteToDelete = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { noteToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun DateFilterRow(
    selected: DateFilterOption,
    customStart: LocalDate?,
    customEnd: LocalDate?,
    onSelect: (DateFilterOption) -> Unit,
    onCustomClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val quickOptions = remember {
        listOf(
            DateFilterOption.Any,
            DateFilterOption.Today,
            DateFilterOption.Last7Days,
            DateFilterOption.Last30Days
        )
    }
    ButtonGroup(
        overflowIndicator = { menuState -> ButtonGroupDefaults.OverflowIndicator(menuState) },
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
    ) {
        quickOptions.forEach { option ->
            toggleableItem(
                checked = selected == option,
                label = option.label,
                onCheckedChange = { onSelect(option) }
            )
        }
        val customLabel = if (customStart != null) {
            formatDateRange(customStart, customEnd ?: customStart)
        } else {
            "Custom"
        }
        toggleableItem(
            checked = selected == DateFilterOption.Custom,
            label = customLabel,
            onCheckedChange = { onCustomClick() },
            icon = {
                Icon(
                    imageVector = MaterialIcons.Filled.Date_range,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        )
    }
}

@Composable
private fun NotesContent(
    notes: List<Note>,
    emptyMessage: String,
    onNoteClick: (Note) -> Unit,
    onRequestDelete: (Note) -> Unit,
    modifier: Modifier = Modifier
) {
    if (notes.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyMessage,
                color = colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 300.dp),
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 96.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(notes, key = { it.id }) { note ->
                CardNote(
                    title = note.title,
                    content = note.content,
                    date = note.date.toString(),
                    modifier = Modifier.animateItem(),
                    onDeleted = { onRequestDelete(note) },
                    onClick = { onNoteClick(note) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateRangeFilterDialog(
    initialStart: LocalDate?,
    initialEnd: LocalDate?,
    onDismissRequest: () -> Unit,
    onApply: (LocalDate?, LocalDate?) -> Unit
) {
    val state = rememberDateRangePickerState(
        initialSelectedStartDateMillis = initialStart?.toUtcMillis(),
        initialSelectedEndDateMillis = initialEnd?.toUtcMillis()
    )
    val formatter = remember {
        DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault())
    }

    DatePickerDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(
                enabled = state.selectedStartDateMillis != null,
                onClick = {
                    val startMillis = state.selectedStartDateMillis
                    val endMillis = state.selectedEndDateMillis ?: startMillis
                    onApply(
                        startMillis?.toLocalDateUtc(),
                        endMillis?.toLocalDateUtc()
                    )
                }
            ) {
                Text("Apply")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    ) {
        DateRangePicker(
            state = state,
            modifier = Modifier.fillMaxWidth(),
            showModeToggle = false,
            title = {
                Text(
                    text = "Select dates",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 4.dp)
                )
            },
            headline = {
                val startDate = state.selectedStartDateMillis?.toLocalDateUtc()
                val endDate = state.selectedEndDateMillis?.toLocalDateUtc()
                val headlineText = when {
                    startDate == null -> "Start date – End date"
                    endDate == null -> "${startDate.format(formatter)} – End date"
                    startDate == endDate -> startDate.format(formatter)
                    else -> "${startDate.format(formatter)} – ${endDate.format(formatter)}"
                }
                Text(
                    text = headlineText,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 12.dp)
                )
            }
        )
    }
}

private fun filterNotes(
    notes: List<Note>,
    query: String,
    dateFilter: DateFilterOption,
    customStart: LocalDate?,
    customEnd: LocalDate?
): List<Note> {
    val normalizedQuery = query.trim()
    val today = LocalDate.now()
    return notes.filter { note ->
        val matchesQuery = normalizedQuery.isEmpty() ||
            note.title.contains(normalizedQuery, ignoreCase = true) ||
            note.content.contains(normalizedQuery, ignoreCase = true)
        val matchesDate = when (dateFilter) {
            DateFilterOption.Any -> true
            DateFilterOption.Today -> note.date == today
            DateFilterOption.Last7Days ->
                !note.date.isBefore(today.minusDays(6)) && !note.date.isAfter(today)
            DateFilterOption.Last30Days ->
                !note.date.isBefore(today.minusDays(29)) && !note.date.isAfter(today)
            DateFilterOption.Custom -> {
                val afterStart = customStart == null || !note.date.isBefore(customStart)
                val beforeEnd = customEnd == null || !note.date.isAfter(customEnd)
                afterStart && beforeEnd
            }
        }
        matchesQuery && matchesDate
    }
}

private fun formatDateRange(start: LocalDate, end: LocalDate): String {
    val formatter = DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())
    return if (start == end) {
        start.format(formatter)
    } else {
        "${start.format(formatter)} – ${end.format(formatter)}"
    }
}

private fun LocalDate.toUtcMillis(): Long =
    atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.toLocalDateUtc(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

@Preview
@Composable
private fun Preview() {
    NotesTheme {
        NotesScreen(
            state = NotesState(),
            navController = NavHostController(LocalContext.current),
            onAction = {}
        )
    }
}
