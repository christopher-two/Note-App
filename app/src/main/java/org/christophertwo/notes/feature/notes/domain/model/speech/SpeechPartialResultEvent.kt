package org.christophertwo.notes.feature.notes.domain.model.speech

data class SpeechPartialResultEvent(
    val text: String
) : SpeechRecognitionEvent
