package org.christophertwo.notes.feature.notes.data.local.room

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import org.christophertwo.notes.feature.notes.data.local.room.entity.NoteEntity

@Database(entities = [NoteEntity::class], version = 2, exportSchema = true)
@TypeConverters(Converters::class)
abstract class NoteDatabase : RoomDatabase() {
    abstract val noteDao: NoteDao
}
