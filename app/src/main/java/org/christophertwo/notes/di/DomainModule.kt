package org.christophertwo.notes.di

import org.christophertwo.notes.feature.notes.domain.usecase.DeleteNoteUseCase
import org.christophertwo.notes.feature.notes.domain.usecase.GetNoteUseCase
import org.christophertwo.notes.feature.notes.domain.usecase.GetNotesUseCase
import org.christophertwo.notes.feature.notes.domain.usecase.SaveNoteImageUseCase
import org.christophertwo.notes.feature.notes.domain.usecase.SaveNoteUseCase
import org.christophertwo.notes.feature.notes.domain.usecase.speech.ObserveSpeechRecognitionEventsUseCase
import org.christophertwo.notes.feature.notes.domain.usecase.speech.ReleaseSpeechRecognitionUseCase
import org.christophertwo.notes.feature.notes.domain.usecase.speech.StartSpeechRecognitionUseCase
import org.christophertwo.notes.feature.notes.domain.usecase.speech.StopSpeechRecognitionUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

object DomainModule {
    val module: Module = module {
        factoryOf(::GetNotesUseCase)
        factoryOf(::DeleteNoteUseCase)
        factoryOf(::GetNoteUseCase)
        factoryOf(::SaveNoteUseCase)
        factoryOf(::SaveNoteImageUseCase)
        factoryOf(::StartSpeechRecognitionUseCase)
        factoryOf(::StopSpeechRecognitionUseCase)
        factoryOf(::ReleaseSpeechRecognitionUseCase)
        factoryOf(::ObserveSpeechRecognitionEventsUseCase)
    }
}
