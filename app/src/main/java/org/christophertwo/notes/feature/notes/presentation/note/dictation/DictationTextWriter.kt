package org.christophertwo.notes.feature.notes.presentation.note.dictation

import androidx.compose.ui.text.TextRange
import com.mohamedrejeb.richeditor.model.RichTextState

class DictationTextWriter(
    private val state: RichTextState
) {
    private var sessionActive = false
    private var anchor = 0

    fun beginSession() {
        if (sessionActive) return
        val selection = state.selection
        anchor = selection.max
        if (!selection.collapsed) {
            state.selection = TextRange(anchor)
        }
        sessionActive = true
    }

    fun commitPhrase(rawText: String) {
        if (!sessionActive) beginSession()
        val prefixChar = state.annotatedString.text.getOrNull(anchor - 1)
        val formatted = DictatedTextFormatter.format(rawText, prefixChar)
        if (formatted.isEmpty()) return
        state.selection = TextRange(anchor)
        state.replaceTextRange(TextRange(anchor, anchor), formatted)
        anchor += formatted.length
        state.selection = TextRange(anchor)
    }

    fun endSession() {
        sessionActive = false
    }
}
