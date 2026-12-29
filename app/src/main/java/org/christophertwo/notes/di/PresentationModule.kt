package org.christophertwo.notes.di

import org.christophertwo.notes.feature.notes.presentation.note.NoteViewModel
import org.christophertwo.notes.feature.notes.presentation.notes.NotesViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

object PresentationModule {
    val module: Module = module {
        viewModelOf(::NotesViewModel)
        viewModelOf(::NoteViewModel)
    }
}
