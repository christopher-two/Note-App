package org.christophertwo.notes.feature.notes.presentation.notes.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

object DateRangeConverter {
    fun toUtcMillis(date: LocalDate?): Long? {
        return date?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
    }

    fun fromUtcMillis(millis: Long?): LocalDate? {
        return millis?.let {
            Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
        }
    }
}
