package org.christophertwo.notes.feature.notes.domain.model.speech

data class SpeechFinalResultEvent(
    val text: String
) : SpeechRecognitionEvent
