package org.christophertwo.notes.feature.notes.presentation.notes.util

import java.time.LocalDate
import org.christophertwo.notes.feature.notes.domain.model.Note
import org.christophertwo.notes.feature.notes.presentation.notes.model.DateFilterOption

object NoteListFilter {
    fun filter(
        notes: List<Note>,
        query: String,
        dateFilter: DateFilterOption,
        customStart: LocalDate?,
        customEnd: LocalDate?
    ): List<Note> {
        val normalizedQuery = query.trim()
        val today = LocalDate.now()
        return notes.filter { note ->
            val matchesQuery = normalizedQuery.isEmpty() ||
                note.title.contains(normalizedQuery, ignoreCase = true) ||
                note.content.contains(normalizedQuery, ignoreCase = true)
            val matchesDate = when (dateFilter) {
                DateFilterOption.Any -> true
                DateFilterOption.Today -> note.date == today
                DateFilterOption.Last7Days ->
                    !note.date.isBefore(today.minusDays(6)) && !note.date.isAfter(today)
                DateFilterOption.Last30Days ->
                    !note.date.isBefore(today.minusDays(29)) && !note.date.isAfter(today)
                DateFilterOption.Custom -> {
                    val afterStart = customStart == null || !note.date.isBefore(customStart)
                    val beforeEnd = customEnd == null || !note.date.isAfter(customEnd)
                    afterStart && beforeEnd
                }
            }
            matchesQuery && matchesDate
        }
    }
}
