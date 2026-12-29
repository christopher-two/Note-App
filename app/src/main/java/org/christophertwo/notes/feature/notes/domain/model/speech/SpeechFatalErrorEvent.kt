package org.christophertwo.notes.feature.notes.domain.model.speech

data class SpeechFatalErrorEvent(
    val message: String
) : SpeechRecognitionEvent
