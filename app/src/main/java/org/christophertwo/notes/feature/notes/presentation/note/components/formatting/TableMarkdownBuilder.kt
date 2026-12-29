package org.christophertwo.notes.feature.notes.presentation.note.components.formatting

object TableMarkdownBuilder {
    fun build(size: Int): String {
        val header = (1..size).joinToString(" | ", prefix = "| ", postfix = " |") { "Column $it" }
        val divider = (1..size).joinToString(" | ", prefix = "| ", postfix = " |") { "---" }
        val rows = (1..size).joinToString("\n") {
            (1..size).joinToString(" | ", prefix = "| ", postfix = " |") { "Cell" }
        }
        return "\n$header\n$divider\n$rows\n\n"
    }
}
