package org.christophertwo.notes.feature.notes.presentation.note.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.christophertwo.notes.feature.notes.presentation.note.state.SaveStatus

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NoteStatusBar(
    status: SaveStatus,
    wordCount: Int,
    charCount: Int,
    readingMinutes: Int,
    isDictating: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme
    val statusLabel = when (status) {
        SaveStatus.Idle -> "New note"
        SaveStatus.Unsaved -> "Unsaved changes"
        SaveStatus.Saving -> "Saving…"
        SaveStatus.Saved -> "Saved"
        SaveStatus.Error -> "Couldn't save"
    }
    val statusColor = when (status) {
        SaveStatus.Saved -> colorScheme.primary
        SaveStatus.Error -> colorScheme.error
        else -> colorScheme.onSurfaceVariant
    }
    val stats = buildString {
        if (wordCount > 0) {
            append(wordCount).append(if (wordCount == 1) " word" else " words")
            append(" · ")
            append(readingMinutes).append(" min read")
            append(" · ")
        }
        append(charCount).append(if (charCount == 1) " char" else " chars")
    }

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = colorScheme.surfaceContainer,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isDictating) {
                LoadingIndicator(
                    modifier = Modifier.size(14.dp),
                    color = colorScheme.primary
                )
                Text(
                    text = "Listening…",
                    style = MaterialTheme.typography.labelMedium,
                    color = colorScheme.primary
                )
            } else {
                if (status == SaveStatus.Saving) {
                    LoadingIndicator(
                        modifier = Modifier.size(14.dp),
                        color = colorScheme.primary
                    )
                }
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = statusColor
                )
            }
            Text(
                text = "·",
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.onSurfaceVariant
            )
            Text(
                text = stats,
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.onSurfaceVariant
            )
        }
    }
}
