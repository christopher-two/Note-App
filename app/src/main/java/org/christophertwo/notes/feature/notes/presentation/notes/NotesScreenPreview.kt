package org.christophertwo.notes.feature.notes.presentation.notes

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.christophertwo.notes.feature.notes.presentation.notes.state.NotesState
import org.christophertwo.notes.presentation.theme.NotesTheme

@Preview
@Composable
private fun NotesScreenPreview() {
    NotesTheme {
        NotesScreen(
            state = NotesState(),
            onIntent = {}
        )
    }
}
