package org.christophertwo.notes.feature.notes.domain.usecase.speech

import org.christophertwo.notes.feature.notes.domain.repository.SpeechRecognitionRepository

class StopSpeechRecognitionUseCase(
    private val speechRecognitionRepository: SpeechRecognitionRepository
) {
    operator fun invoke() {
        speechRecognitionRepository.stop()
    }
}
