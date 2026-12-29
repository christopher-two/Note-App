package org.christophertwo.notes.feature.notes.presentation.note

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.mohamedrejeb.richeditor.annotation.ExperimentalRichTextApi
import com.mohamedrejeb.richeditor.model.rememberRichTextState
import org.christophertwo.notes.feature.notes.presentation.note.effect.InsertMarkdownEffect
import org.christophertwo.notes.feature.notes.presentation.note.effect.NavigateBackEffect
import org.christophertwo.notes.feature.notes.presentation.note.effect.ShowMessageEffect

@OptIn(ExperimentalRichTextApi::class)
@Composable
fun NoteRoute(
    viewModel: NoteViewModel,
    navController: NavController
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val richTextState = rememberRichTextState()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                NavigateBackEffect -> navController.popBackStack()
                is ShowMessageEffect -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(effect.message)
                }

                is InsertMarkdownEffect -> {
                    richTextState.insertMarkdownAfterSelection(effect.markdown)
                }
            }
        }
    }

    NoteScreen(
        state = state,
        richTextState = richTextState,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent
    )
}
