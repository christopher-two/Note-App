package org.christophertwo.notes.presentation.screens.note

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.christophertwo.notes.domain.usecase.GetNoteUseCase
import org.christophertwo.notes.domain.usecase.SaveNoteUseCase

class NoteViewModel(
    private val getNoteUseCase: GetNoteUseCase,
    private val saveNoteUseCase: SaveNoteUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(NoteState())
    val state: StateFlow<NoteState> = _state.asStateFlow()

    private val _events = Channel<NoteEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val saveMutex = Mutex()
    private var autoSaveJob: Job? = null
    private var draftVersion = 0L

    init {
        val rawId: Any? = savedStateHandle["id"]
        val noteId = when (rawId) {
            is Int -> rawId
            is String -> rawId.toIntOrNull() ?: -1
            else -> -1
        }
        if (noteId > 0) {
            _state.value = NoteState(isNewNote = false, isLoading = true)
            viewModelScope.launch {
                val note = runCatching { getNoteUseCase(noteId) }.getOrNull()
                _state.value = if (note != null) {
                    NoteState(
                        id = note.id,
                        title = note.title,
                        content = note.content,
                        contentJson = note.contentJson,
                        isNewNote = false,
                        isLoading = false,
                        saveStatus = SaveStatus.Saved
                    )
                } else {
                    NoteState(isNewNote = true, isLoading = false, saveStatus = SaveStatus.Idle)
                }
            }
        } else {
            _state.value = NoteState(isNewNote = true, isLoading = false, saveStatus = SaveStatus.Idle)
        }
    }

    fun onAction(action: NoteAction) {
        when (action) {
            is NoteAction.ChangeTitle -> {
                if (_state.value.title != action.title) {
                    _state.update { it.copy(title = action.title) }
                    scheduleAutoSave()
                }
            }

            is NoteAction.ChangeContent -> {
                val current = _state.value
                if (current.content != action.content || current.contentJson != action.contentJson) {
                    _state.update {
                        it.copy(content = action.content, contentJson = action.contentJson)
                    }
                    scheduleAutoSave()
                }
            }

            is NoteAction.SaveNow -> {
                autoSaveJob?.cancel()
                autoSaveJob = null
                val current = _state.value
                val changed = current.content != action.content || current.contentJson != action.contentJson
                _state.update {
                    it.copy(content = action.content, contentJson = action.contentJson)
                }
                if (changed) draftVersion++
                viewModelScope.launch {
                    saveDraft(notify = true)
                }
            }
        }
    }

    fun saveAndExit(content: String, contentJson: String, onSaved: () -> Unit) {
        autoSaveJob?.cancel()
        autoSaveJob = null
        val current = _state.value
        val changed = current.content != content || current.contentJson != contentJson
        _state.update {
            it.copy(content = content, contentJson = contentJson)
        }
        if (changed) draftVersion++
        viewModelScope.launch {
            val saved = saveDraft(notify = false)
            if (saved) {
                onSaved()
            } else {
                _events.send(NoteEvent.SaveFailed)
            }
        }
    }

    private fun scheduleAutoSave() {
        draftVersion++
        _state.update { it.copy(saveStatus = SaveStatus.Unsaved) }
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(AUTO_SAVE_DELAY_MS)
            saveDraft(notify = false)
        }
    }

    private suspend fun saveDraft(notify: Boolean): Boolean = saveMutex.withLock {
        val snapshot = _state.value
        if (snapshot.isLoading) return@withLock true

        val isBlankNewNote = snapshot.isNewNote &&
            snapshot.title.isBlank() &&
            snapshot.content.isBlank() &&
            snapshot.contentJson.isNullOrBlank()
        if (isBlankNewNote) {
            _state.update { it.copy(saveStatus = SaveStatus.Idle) }
            return@withLock true
        }

        val version = draftVersion
        _state.update { it.copy(saveStatus = SaveStatus.Saving) }
        return@withLock try {
            val savedId = saveNoteUseCase(
                id = if (snapshot.isNewNote) 0 else snapshot.id,
                title = snapshot.title.trim().ifBlank { "Untitled" },
                content = snapshot.content,
                contentJson = snapshot.contentJson
            )
            savedStateHandle["id"] = savedId
            _state.update { current ->
                current.copy(
                    id = savedId,
                    isNewNote = false,
                    saveStatus = if (draftVersion == version) SaveStatus.Saved else SaveStatus.Unsaved
                )
            }
            if (notify) _events.send(NoteEvent.NoteSaved)
            true
        } catch (e: Exception) {
            Log.e("NoteViewModel", "Error saving note", e)
            _state.update { it.copy(saveStatus = SaveStatus.Error) }
            if (notify) _events.send(NoteEvent.SaveFailed)
            false
        }
    }

    companion object {
        private const val AUTO_SAVE_DELAY_MS = 1_200L
    }
}
