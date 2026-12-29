package org.christophertwo.notes.feature.notes.presentation.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.christophertwo.notes.feature.notes.domain.usecase.DeleteNoteUseCase
import org.christophertwo.notes.feature.notes.domain.usecase.GetNotesUseCase
import org.christophertwo.notes.feature.notes.presentation.notes.effect.NavigateToNoteEffect
import org.christophertwo.notes.feature.notes.presentation.notes.effect.NotesEffect
import org.christophertwo.notes.feature.notes.presentation.notes.intent.CreateNoteIntent
import org.christophertwo.notes.feature.notes.presentation.notes.intent.DeleteNoteIntent
import org.christophertwo.notes.feature.notes.presentation.notes.intent.NotesIntent
import org.christophertwo.notes.feature.notes.presentation.notes.intent.OpenNoteIntent
import org.christophertwo.notes.feature.notes.presentation.notes.state.NotesState

class NotesViewModel(
    private val getNotesUseCase: GetNotesUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(NotesState())
    val state = _state.asStateFlow()

    private val _effects = Channel<NotesEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            getNotesUseCase().collect { notesList ->
                _state.update { currentState ->
                    currentState.copy(notes = notesList)
                }
            }
        }
    }

    fun onIntent(intent: NotesIntent) {
        when (intent) {
            is DeleteNoteIntent -> {
                viewModelScope.launch {
                    deleteNoteUseCase(intent.id)
                }
            }

            is OpenNoteIntent -> sendEffect(NavigateToNoteEffect(intent.noteId))
            CreateNoteIntent -> sendEffect(NavigateToNoteEffect(NEW_NOTE_ID))
        }
    }

    private fun sendEffect(effect: NotesEffect) {
        viewModelScope.launch {
            _effects.send(effect)
        }
    }

    private companion object {
        const val NEW_NOTE_ID = -1
    }
}
