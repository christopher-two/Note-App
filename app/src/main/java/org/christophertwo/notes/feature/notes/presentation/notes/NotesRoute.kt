package org.christophertwo.notes.feature.notes.presentation.notes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import org.christophertwo.notes.feature.notes.presentation.notes.effect.NavigateToNoteEffect
import org.christophertwo.notes.presentation.navigation.NavigationRoutes

@Composable
fun NotesRoute(
    viewModel: NotesViewModel,
    navController: NavHostController
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is NavigateToNoteEffect ->
                    navController.navigate(NavigationRoutes.noteRoute(effect.noteId))
            }
        }
    }

    NotesScreen(
        state = state,
        onIntent = viewModel::onIntent
    )
}
