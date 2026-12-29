package org.christophertwo.notes.feature.notes.domain.model

import java.time.LocalDate

data class Note(
    val id: Int,
    val title: String,
    val content: String,
    val date: LocalDate,
    val contentJson: String? = null
)
