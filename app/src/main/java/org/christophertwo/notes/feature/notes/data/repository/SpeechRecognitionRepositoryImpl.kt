package org.christophertwo.notes.feature.notes.data.repository

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import org.christophertwo.notes.feature.notes.domain.model.speech.SpeechFatalErrorEvent
import org.christophertwo.notes.feature.notes.domain.model.speech.SpeechFinalResultEvent
import org.christophertwo.notes.feature.notes.domain.model.speech.SpeechPartialResultEvent
import org.christophertwo.notes.feature.notes.domain.model.speech.SpeechPhraseCancelledEvent
import org.christophertwo.notes.feature.notes.domain.model.speech.SpeechPhraseStartedEvent
import org.christophertwo.notes.feature.notes.domain.model.speech.SpeechRecognitionEvent
import org.christophertwo.notes.feature.notes.domain.model.speech.SpeechRecognitionStateChangedEvent
import org.christophertwo.notes.feature.notes.domain.repository.SpeechRecognitionRepository

class SpeechRecognitionRepositoryImpl(
    private val context: Context
) : SpeechRecognitionRepository, RecognitionListener {

    private val _events = MutableSharedFlow<SpeechRecognitionEvent>(extraBufferCapacity = 64)
    override val events: Flow<SpeechRecognitionEvent> = _events.asSharedFlow()

    private val handler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    private var active = false
    private var useOnDevice = false
    private var fallbackTried = false
    private var restartPending = false

    private val restartRunnable = Runnable {
        restartPending = false
        if (active) {
            startListeningInternal()
        }
    }

    override fun start(): Boolean {
        if (active) return true
        val onDeviceAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            SpeechRecognizer.isOnDeviceRecognitionAvailable(context)
        val recognitionAvailable = onDeviceAvailable ||
            SpeechRecognizer.isRecognitionAvailable(context)
        if (!recognitionAvailable) {
            emit(SpeechFatalErrorEvent("Speech recognition is not available on this device"))
            return false
        }
        active = true
        fallbackTried = false
        useOnDevice = onDeviceAvailable
        if (!createRecognizer()) {
            active = false
            emit(SpeechFatalErrorEvent("Speech recognition is not available on this device"))
            return false
        }
        emit(SpeechRecognitionStateChangedEvent(true))
        startListeningInternal()
        return true
    }

    override fun stop() {
        if (!active && recognizer == null) return
        active = false
        cancelRestart()
        releaseRecognizer()
        emit(SpeechRecognitionStateChangedEvent(false))
    }

    override fun release() {
        active = false
        cancelRestart()
        releaseRecognizer()
    }

    override fun onReadyForSpeech(params: Bundle?) = Unit

    override fun onBeginningOfSpeech() = Unit

    override fun onRmsChanged(rmsdB: Float) = Unit

    override fun onBufferReceived(buffer: ByteArray?) = Unit

    override fun onEndOfSpeech() = Unit

    override fun onEvent(eventType: Int, params: Bundle?) = Unit

    override fun onError(error: Int) {
        if (!active) return
        handleError(error)
    }

    override fun onResults(results: Bundle?) {
        if (!active) return
        val text = results
            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            ?.firstOrNull()
            .orEmpty()
        emit(SpeechFinalResultEvent(text))
        scheduleRestart()
    }

    override fun onPartialResults(partialResults: Bundle?) {
        if (!active) return
        val text = partialResults
            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            ?.firstOrNull()
            .orEmpty()
        if (text.isNotBlank()) {
            emit(SpeechPartialResultEvent(text))
        }
    }

    private fun emit(event: SpeechRecognitionEvent) {
        _events.tryEmit(event)
    }

    private fun createRecognizer(): Boolean {
        releaseRecognizer()
        var created: SpeechRecognizer? = null
        if (useOnDevice && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            created = runCatching {
                SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
            }.getOrNull()
        }
        if (created == null) {
            useOnDevice = false
            created = runCatching {
                SpeechRecognizer.createSpeechRecognizer(context)
            }.getOrNull()
        }
        if (created == null) return false
        created.setRecognitionListener(this)
        recognizer = created
        return true
    }

    private fun startListeningInternal() {
        if (!active) return
        val currentRecognizer = recognizer ?: if (createRecognizer()) recognizer else null
        if (currentRecognizer == null) {
            failFatal("Speech recognition is not available on this device")
            return
        }
        emit(SpeechPhraseStartedEvent)
        val intent = buildRecognitionIntent()
        try {
            currentRecognizer.startListening(intent)
        } catch (e: Exception) {
            emit(SpeechPhraseCancelledEvent)
            failFatal("Could not start voice dictation")
        }
    }

    private fun buildRecognitionIntent(): Intent {
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                putExtra(
                    RecognizerIntent.EXTRA_ENABLE_FORMATTING,
                    RecognizerIntent.FORMATTING_OPTIMIZE_QUALITY
                )
            }
        }
    }

    private fun handleError(error: Int) {
        when (error) {
            SpeechRecognizer.ERROR_NO_MATCH,
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> {
                emit(SpeechPhraseCancelledEvent)
                scheduleRestart(250L)
            }

            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> {
                emit(SpeechPhraseCancelledEvent)
                scheduleRestart(500L)
            }

            SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
            SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE,
            SpeechRecognizer.ERROR_NETWORK,
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT,
            SpeechRecognizer.ERROR_SERVER,
            SpeechRecognizer.ERROR_SERVER_DISCONNECTED -> {
                if (useOnDevice && !fallbackTried) {
                    fallbackTried = true
                    useOnDevice = false
                    emit(SpeechPhraseCancelledEvent)
                    if (createRecognizer()) {
                        scheduleRestart(200L)
                    } else {
                        failFatal("Speech recognition is not available on this device")
                    }
                } else {
                    val message = when (error) {
                        SpeechRecognizer.ERROR_NETWORK,
                        SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                            "No internet connection for voice dictation"
                        SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
                        SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ->
                            "Voice dictation language is not supported"
                        else -> "Voice dictation service is unavailable"
                    }
                    failFatal(message)
                }
            }

            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                failFatal("Microphone permission is required for voice dictation")

            SpeechRecognizer.ERROR_TOO_MANY_REQUESTS ->
                failFatal("Voice dictation is temporarily unavailable")

            else -> failFatal("Voice dictation error")
        }
    }

    private fun failFatal(message: String) {
        active = false
        cancelRestart()
        releaseRecognizer()
        emit(SpeechRecognitionStateChangedEvent(false))
        emit(SpeechFatalErrorEvent(message))
    }

    private fun scheduleRestart(delayMs: Long = 200L) {
        if (!active || restartPending) return
        restartPending = true
        handler.postDelayed(restartRunnable, delayMs)
    }

    private fun cancelRestart() {
        handler.removeCallbacks(restartRunnable)
        restartPending = false
    }

    private fun releaseRecognizer() {
        val current = recognizer ?: return
        recognizer = null
        try {
            current.cancel()
        } catch (_: Exception) {
            // Ignore errors while releasing an idle recognizer.
        }
        try {
            current.destroy()
        } catch (_: Exception) {
            // Ignore errors while destroying an idle recognizer.
        }
    }
}
