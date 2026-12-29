package org.christophertwo.notes.feature.notes.presentation.note.components.dictation

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.mohamedrejeb.richeditor.model.RichTextState
import kotlinx.coroutines.launch
import org.christophertwo.notes.feature.notes.domain.model.speech.SpeechFatalErrorEvent
import org.christophertwo.notes.feature.notes.domain.model.speech.SpeechFinalResultEvent
import org.christophertwo.notes.feature.notes.domain.model.speech.SpeechPartialResultEvent
import org.christophertwo.notes.feature.notes.domain.model.speech.SpeechPhraseCancelledEvent
import org.christophertwo.notes.feature.notes.domain.model.speech.SpeechPhraseStartedEvent
import org.christophertwo.notes.feature.notes.domain.model.speech.SpeechRecognitionStateChangedEvent
import org.christophertwo.notes.feature.notes.domain.usecase.speech.ObserveSpeechRecognitionEventsUseCase
import org.christophertwo.notes.feature.notes.domain.usecase.speech.ReleaseSpeechRecognitionUseCase
import org.christophertwo.notes.feature.notes.domain.usecase.speech.StartSpeechRecognitionUseCase
import org.christophertwo.notes.feature.notes.domain.usecase.speech.StopSpeechRecognitionUseCase
import org.christophertwo.notes.feature.notes.presentation.note.dictation.DictationTextWriter
import org.christophertwo.notes.feature.notes.presentation.note.dictation.VoiceDictationHandle
import org.koin.compose.koinInject

@Composable
internal fun rememberVoiceDictation(
    richTextState: RichTextState,
    snackbarHostState: SnackbarHostState
): VoiceDictationHandle {
    val applicationContext = LocalContext.current.applicationContext
    val startRecognition: StartSpeechRecognitionUseCase = koinInject()
    val stopRecognition: StopSpeechRecognitionUseCase = koinInject()
    val releaseRecognition: ReleaseSpeechRecognitionUseCase = koinInject()
    val observeEvents: ObserveSpeechRecognitionEventsUseCase = koinInject()

    var isDictating by remember { mutableStateOf(false) }
    var partialText by remember { mutableStateOf("") }
    var startAfterPermission by remember { mutableStateOf(false) }
    val writer = remember(richTextState) { DictationTextWriter(richTextState) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        observeEvents().collect { event ->
            when (event) {
                is SpeechRecognitionStateChangedEvent -> {
                    isDictating = event.isActive
                    if (event.isActive) {
                        writer.beginSession()
                    } else {
                        partialText = ""
                        writer.endSession()
                    }
                }

                SpeechPhraseStartedEvent -> {
                    partialText = ""
                }

                is SpeechPartialResultEvent -> {
                    partialText = event.text
                }

                is SpeechFinalResultEvent -> {
                    writer.commitPhrase(event.text)
                    partialText = ""
                }

                SpeechPhraseCancelledEvent -> {
                    partialText = ""
                }

                is SpeechFatalErrorEvent -> {
                    partialText = ""
                    writer.endSession()
                    isDictating = false
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(event.message)
                    }
                }
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && startAfterPermission) {
            startAfterPermission = false
            startRecognition()
        } else {
            startAfterPermission = false
            if (!granted) {
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        "Microphone permission is required for voice dictation"
                    )
                }
            }
        }
    }

    val startDictation: () -> Unit = {
        if (!isDictating) {
            val hasPermission = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                startRecognition()
            } else {
                startAfterPermission = true
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    val stopDictation: (Boolean) -> Unit = { commitPartial ->
        if (isDictating) {
            if (commitPartial && partialText.isNotBlank()) {
                writer.commitPhrase(partialText)
            }
            partialText = ""
            writer.endSession()
            stopRecognition()
        } else {
            partialText = ""
            writer.endSession()
        }
    }

    val currentStopDictation by rememberUpdatedState(stopDictation)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                currentStopDictation(true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            currentStopDictation(true)
            releaseRecognition()
        }
    }

    return VoiceDictationHandle(
        isDictating = isDictating,
        partialText = partialText,
        startAction = { startDictation() },
        stopAction = { commitPartial -> currentStopDictation(commitPartial) }
    )
}
