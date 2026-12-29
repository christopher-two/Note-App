package org.christophertwo.notes.feature.notes.presentation.note.dictation

import androidx.compose.ui.text.TextRange
import com.mohamedrejeb.richeditor.model.RichTextState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DictationTextWriterTest {
    @Test
    fun dictatedPhraseIsInsertedAtCursorAndUndoableInOneStep() {
        val state = RichTextState()
        state.setText("hello", TextRange(5))
        state.history.clear()
        val writer = DictationTextWriter(state)

        writer.beginSession()
        writer.commitPhrase("world")
        assertEquals("hello world", state.toText())
        assertTrue(state.history.canUndo)

        state.history.undo()
        assertEquals("hello", state.toText())
        assertFalse(state.history.canUndo)
    }

    @Test
    fun consecutivePhrasesGetSeparatingSpaces() {
        val state = RichTextState()
        state.setText("", TextRange(0))
        state.history.clear()
        val writer = DictationTextWriter(state)

        writer.beginSession()
        writer.commitPhrase("hello")
        writer.commitPhrase("world")
        assertEquals("hello world", state.toText())
    }

    @Test
    fun punctuationDoesNotGetLeadingSpace() {
        val state = RichTextState()
        state.setText("hello", TextRange(5))
        state.history.clear()
        val writer = DictationTextWriter(state)

        writer.beginSession()
        writer.commitPhrase("!")
        assertEquals("hello!", state.toText())
    }
}
