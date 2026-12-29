package org.christophertwo.notes.feature.notes.presentation.note.dictation

object DictatedTextFormatter {
    fun format(rawText: String, prefixChar: Char?): String {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) return ""
        val needsSpace = prefixChar != null &&
            !prefixChar.isWhitespace() &&
            prefixChar !in "([{\"'¡¿" &&
            trimmed.first() !in ".,;:!?)]}%"
        return if (needsSpace) " $trimmed" else trimmed
    }
}
