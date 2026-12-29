package org.christophertwo.notes.feature.notes.domain.model.speech

data class SpeechRecognitionStateChangedEvent(
    val isActive: Boolean
) : SpeechRecognitionEvent
