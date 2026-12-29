package org.christophertwo.notes.feature.notes.domain.usecase.speech

import org.christophertwo.notes.feature.notes.domain.repository.SpeechRecognitionRepository

class ReleaseSpeechRecognitionUseCase(
    private val speechRecognitionRepository: SpeechRecognitionRepository
) {
    operator fun invoke() {
        speechRecognitionRepository.release()
    }
}
