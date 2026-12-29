package org.christophertwo.notes.feature.notes.data.repository

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.christophertwo.notes.feature.notes.domain.repository.NoteImageRepository

class NoteImageRepositoryImpl(
    private val context: Context
) : NoteImageRepository {
    override suspend fun saveImage(uri: String): String? = withContext(Dispatchers.IO) {
        copyImageToAppStorage(uri)
    }

    private fun copyImageToAppStorage(uriString: String): String? {
        val uri = Uri.parse(uriString)
        val directory = File(context.filesDir, "note_images").apply { mkdirs() }
        val mimeType = context.contentResolver.getType(uri)
        val extension = when (mimeType) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            "image/gif" -> "gif"
            else -> "jpg"
        }
        val destination = File(directory, "${UUID.randomUUID()}.$extension")
        return try {
            val input = context.contentResolver.openInputStream(uri) ?: return null
            input.use { stream ->
                destination.outputStream().use { output ->
                    stream.copyTo(output)
                }
            }
            Uri.fromFile(destination).toString()
        } catch (e: Exception) {
            destination.delete()
            null
        }
    }
}
