package org.christophertwo.notes.di

import android.content.Context
import androidx.room.Room
import org.christophertwo.notes.feature.notes.data.local.room.NoteDao
import org.christophertwo.notes.feature.notes.data.local.room.NoteDatabase
import org.christophertwo.notes.feature.notes.data.local.room.migration.Migration1To2
import org.christophertwo.notes.feature.notes.data.repository.NoteImageRepositoryImpl
import org.christophertwo.notes.feature.notes.data.repository.SpeechRecognitionRepositoryImpl
import org.christophertwo.notes.feature.notes.data.repository.NoteRepositoryImpl
import org.christophertwo.notes.feature.notes.domain.repository.NoteImageRepository
import org.christophertwo.notes.feature.notes.domain.repository.NoteRepository
import org.christophertwo.notes.feature.notes.domain.repository.SpeechRecognitionRepository
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module

object DataModule {
    val module: Module = module {
        single<NoteDatabase> {
            Room.databaseBuilder(
                get<Context>(),
                NoteDatabase::class.java,
                "user_database"
            )
                .addMigrations(Migration1To2())
                .fallbackToDestructiveMigration(true)
                .build()
        }

        single<NoteDao> { get<NoteDatabase>().noteDao }

        single { NoteRepositoryImpl(get()) }.bind(NoteRepository::class)
        single { NoteImageRepositoryImpl(get()) }.bind(NoteImageRepository::class)
        single { SpeechRecognitionRepositoryImpl(get()) }
            .bind(SpeechRecognitionRepository::class)
    }
}
