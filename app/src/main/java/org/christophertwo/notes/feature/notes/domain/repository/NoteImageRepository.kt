package org.christophertwo.notes.feature.notes.domain.repository

interface NoteImageRepository {
    suspend fun saveImage(uri: String): String?
}
