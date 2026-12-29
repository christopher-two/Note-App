package org.christophertwo.notes.feature.notes.presentation.notes.model

enum class DateFilterOption(val label: String) {
    Any("Any date"),
    Today("Today"),
    Last7Days("7 days"),
    Last30Days("30 days"),
    Custom("Custom")
}
