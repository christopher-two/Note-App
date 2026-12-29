package org.christophertwo.notes.feature.notes.presentation.note.dictation

class VoiceDictationHandle(
    val isDictating: Boolean,
    val partialText: String,
    private val startAction: () -> Unit,
    private val stopAction: (Boolean) -> Unit
) {
    fun start() = startAction()
    fun stop(commitPartial: Boolean = true) = stopAction(commitPartial)
}
