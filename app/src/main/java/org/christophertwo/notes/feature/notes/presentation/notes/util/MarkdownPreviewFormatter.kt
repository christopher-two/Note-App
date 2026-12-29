package org.christophertwo.notes.feature.notes.presentation.notes.util

object MarkdownPreviewFormatter {
    fun format(markdown: String): String {
        var text = markdown
        text = text.replace(Regex("!\\[[^\\]]*]\\([^)]*\\)"), "[Image]")
        text = text.replace(Regex("\\[([^\\]]*)]\\([^)]*\\)"), "$1")
        text = text.replace(Regex("```[^\\n]*"), " ")
        text = text.replace(Regex("(?m)^\\s{0,3}#{1,6}\\s*"), "")
        text = text.replace(Regex("(?m)^\\s*>\\s?"), "")
        text = text.replace(Regex("(?m)^\\s*[-*+]\\s+\\[[ xX]]\\s+"), "")
        text = text.replace(Regex("(?m)^\\s*[-*+]\\s+"), "")
        text = text.replace(Regex("(?m)^\\s*\\d+\\.\\s+"), "")
        text = text.replace(
            Regex("(?m)^\\s*\\|?\\s*:?-{2,}:?\\s*(\\|\\s*:?-{2,}:?\\s*)*\\|?\\s*$"),
            " "
        )
        text = text.replace("|", " ")
        text = text.replace(Regex("[*_~`]+"), "")
        text = text.replace("<br>", " ")
        text = text.replace("$$", " ")
        return text.replace(Regex("\\s+"), " ").trim()
    }
}
