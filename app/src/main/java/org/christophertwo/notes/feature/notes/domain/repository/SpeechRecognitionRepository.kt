package org.christophertwo.notes.feature.notes.domain.repository

import kotlinx.coroutines.flow.Flow
import org.christophertwo.notes.feature.notes.domain.model.speech.SpeechRecognitionEvent

interface SpeechRecognitionRepository {
    val events: Flow<SpeechRecognitionEvent>
    fun start(): Boolean
    fun stop()
    fun release()
}
