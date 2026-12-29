package org.christophertwo.notes.presentation.navigation

object NavigationRoutes {
    const val NOTES = "notes"
    const val NOTE = "note"
    const val NOTE_ID_ARG = "id"

    fun noteRoute(noteId: Int): String = "$NOTE/$noteId"
}
