package org.christophertwo.notes.feature.notes.data.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import org.christophertwo.notes.feature.notes.data.local.room.entity.NoteEntity

@Dao
interface NoteDao {
    @Query("SELECT * FROM NoteEntity ORDER BY timestamp DESC, id DESC")
    fun getNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM NoteEntity WHERE id = :id")
    suspend fun getNoteById(id: Int): NoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long

    @Query("DELETE FROM NoteEntity WHERE id = :id")
    suspend fun deleteNoteById(id: Int)
}
