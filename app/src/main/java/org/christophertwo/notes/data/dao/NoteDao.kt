package org.christophertwo.notes.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import org.christophertwo.notes.data.entity.NoteEntity

@Dao
interface NoteDao {
    @Query("SELECT * FROM NoteEntity ORDER BY timestamp DESC, id DESC")
    fun getNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM NoteEntity WHERE id = :id")
    suspend fun getNoteById(id: Int): NoteEntity?

    @Query("SELECT COUNT(*) FROM NoteEntity")
    suspend fun getSizeNotes(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long

    @Query("DELETE FROM NoteEntity WHERE id = :id")
    suspend fun deleteNoteById(id: Int)
}
