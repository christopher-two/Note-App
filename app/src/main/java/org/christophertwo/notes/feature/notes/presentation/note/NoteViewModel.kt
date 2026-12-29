package org.christophertwo.notes.feature.notes.presentation.note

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
import org.christophertwo.notes.feature.notes.domain.usecase.GetNoteUseCase
import org.christophertwo.notes.feature.notes.domain.usecase.SaveNoteImageUseCase
import org.christophertwo.notes.feature.notes.domain.usecase.SaveNoteUseCase
import org.christophertwo.notes.feature.notes.presentation.note.effect.InsertMarkdownEffect
import org.christophertwo.notes.feature.notes.presentation.note.effect.NavigateBackEffect
import org.christophertwo.notes.feature.notes.presentation.note.effect.NoteEffect
import org.christophertwo.notes.feature.notes.presentation.note.effect.ShowMessageEffect
import org.christophertwo.notes.feature.notes.presentation.note.intent.ChangeContentIntent
import org.christophertwo.notes.feature.notes.presentation.note.intent.ChangeTitleIntent
import org.christophertwo.notes.feature.notes.presentation.note.intent.InsertImageIntent
import org.christophertwo.notes.feature.notes.presentation.note.intent.NavigateBackIntent
import org.christophertwo.notes.feature.notes.presentation.note.intent.NoteIntent
import org.christophertwo.notes.feature.notes.presentation.note.intent.SaveAndExitIntent
import org.christophertwo.notes.feature.notes.presentation.note.intent.SaveNowIntent
import org.christophertwo.notes.feature.notes.presentation.note.state.NoteState
import org.christophertwo.notes.feature.notes.presentation.note.state.SaveStatus

class NoteViewModel(
    private val getNoteUseCase: GetNoteUseCase,
    private val saveNoteUseCase: SaveNoteUseCase,
    private val saveNoteImageUseCase: SaveNoteImageUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(NoteState())
    val state: StateFlow<NoteState> = _state.asStateFlow()

    private val _effects = Channel<NoteEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private val saveMutex = Mutex()
    private var autoSaveJob: Job? = null
    private var draftVersion = 0L

    init {
        val rawId: Any? = savedStateHandle[NOTE_ID_KEY]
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

    fun onIntent(intent: NoteIntent) {
        when (intent) {
            is ChangeTitleIntent -> {
                if (_state.value.title != intent.title) {
                    _state.update { it.copy(title = intent.title) }
                    scheduleAutoSave()
                }
            }

            is ChangeContentIntent -> {
                val current = _state.value
                if (current.content != intent.content || current.contentJson != intent.contentJson) {
                    _state.update {
                        it.copy(content = intent.content, contentJson = intent.contentJson)
                    }
                    scheduleAutoSave()
                }
            }

            is SaveNowIntent -> {
                autoSaveJob?.cancel()
                autoSaveJob = null
                val current = _state.value
                val changed = current.content != intent.content ||
                    current.contentJson != intent.contentJson
                _state.update {
                    it.copy(content = intent.content, contentJson = intent.contentJson)
                }
                if (changed) draftVersion++
                viewModelScope.launch {
                    saveDraft(notify = true)
                }
            }

            is SaveAndExitIntent -> {
                autoSaveJob?.cancel()
                autoSaveJob = null
                val current = _state.value
                val changed = current.content != intent.content ||
                    current.contentJson != intent.contentJson
                _state.update {
                    it.copy(content = intent.content, contentJson = intent.contentJson)
                }
                if (changed) draftVersion++
                viewModelScope.launch {
                    val saved = saveDraft(notify = false)
                    if (saved) {
                        _effects.send(NavigateBackEffect)
                    } else {
                        _effects.send(ShowMessageEffect(SAVE_FAILED_MESSAGE))
                    }
                }
            }

            NavigateBackIntent -> {
                viewModelScope.launch {
                    _effects.send(NavigateBackEffect)
                }
            }

            is InsertImageIntent -> {
                viewModelScope.launch {
                    val imageUri = saveNoteImageUseCase(intent.uri)
                    if (imageUri != null) {
                        _effects.send(InsertMarkdownEffect("\n![Image]($imageUri)\n"))
                    }
                }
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
            savedStateHandle[NOTE_ID_KEY] = savedId
            _state.update { current ->
                current.copy(
                    id = savedId,
                    isNewNote = false,
                    saveStatus = if (draftVersion == version) SaveStatus.Saved else SaveStatus.Unsaved
                )
            }
            if (notify) _effects.send(ShowMessageEffect(NOTE_SAVED_MESSAGE))
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error saving note", e)
            _state.update { it.copy(saveStatus = SaveStatus.Error) }
            if (notify) _effects.send(ShowMessageEffect(SAVE_FAILED_MESSAGE))
            false
        }
    }

    private companion object {
        const val NOTE_ID_KEY = "id"
        const val AUTO_SAVE_DELAY_MS = 1_200L
        const val TAG = "NoteViewModel"
        const val NOTE_SAVED_MESSAGE = "Note saved"
        const val SAVE_FAILED_MESSAGE = "Couldn't save note"
    }
}
