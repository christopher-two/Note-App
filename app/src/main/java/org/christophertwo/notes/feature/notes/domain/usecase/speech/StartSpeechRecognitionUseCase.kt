package org.christophertwo.notes.feature.notes.domain.usecase.speech

import org.christophertwo.notes.feature.notes.domain.repository.SpeechRecognitionRepository

class StartSpeechRecognitionUseCase(
    private val speechRecognitionRepository: SpeechRecognitionRepository
) {
    operator fun invoke(): Boolean = speechRecognitionRepository.start()
}
