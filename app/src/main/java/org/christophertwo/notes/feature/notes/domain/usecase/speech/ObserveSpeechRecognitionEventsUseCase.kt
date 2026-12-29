package org.christophertwo.notes.feature.notes.domain.usecase.speech

import kotlinx.coroutines.flow.Flow
import org.christophertwo.notes.feature.notes.domain.model.speech.SpeechRecognitionEvent
import org.christophertwo.notes.feature.notes.domain.repository.SpeechRecognitionRepository

class ObserveSpeechRecognitionEventsUseCase(
    private val speechRecognitionRepository: SpeechRecognitionRepository
) {
    operator fun invoke(): Flow<SpeechRecognitionEvent> = speechRecognitionRepository.events
}
