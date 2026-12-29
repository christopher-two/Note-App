package org.christophertwo.notes.feature.notes.presentation.notes.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateRangeFormatter {
    fun format(start: LocalDate, end: LocalDate): String {
        val formatter = DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())
        return if (start == end) {
            start.format(formatter)
        } else {
            "${start.format(formatter)} – ${end.format(formatter)}"
        }
    }
}
