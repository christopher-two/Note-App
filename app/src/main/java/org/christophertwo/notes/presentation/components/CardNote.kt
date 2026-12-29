package org.christophertwo.notes.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Calendar_today
import com.composables.icons.materialicons.filled.Delete

@Composable
fun CardNote(
    title: String,
    content: String,
    date: String,
    contentColor: Color = colorScheme.onSurface,
    backgroundColor: Color = colorScheme.surfaceContainerHigh,
    modifier: Modifier = Modifier,
    onDeleted: () -> Unit = {},
    onClick: () -> Unit
) {
    val preview = markdownPreview(content)

    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor,
            contentColor = contentColor
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title.ifBlank { "Untitled" },
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (preview.isNotEmpty()) {
                Text(
                    text = preview,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = colorScheme.secondaryContainer,
                    contentColor = colorScheme.onSecondaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = MaterialIcons.Filled.Calendar_today,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = date,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                FilledTonalIconButton(
                    onClick = onDeleted,
                    content = {
                        Icon(
                            imageVector = MaterialIcons.Filled.Delete,
                            contentDescription = "Delete note",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                )
            }
        }
    }
}

private fun markdownPreview(markdown: String): String {
    var text = markdown
    text = text.replace(Regex("!\\[[^\\]]*]\\([^)]*\\)"), "[Image]")
    text = text.replace(Regex("\\[([^\\]]*)]\\([^)]*\\)"), "$1")
    text = text.replace(Regex("```[^\\n]*"), " ")
    text = text.replace(Regex("(?m)^\\s{0,3}#{1,6}\\s*"), "")
    text = text.replace(Regex("(?m)^\\s*>\\s?"), "")
    text = text.replace(Regex("(?m)^\\s*[-*+]\\s+\\[[ xX]]\\s+"), "")
    text = text.replace(Regex("(?m)^\\s*[-*+]\\s+"), "")
    text = text.replace(Regex("(?m)^\\s*\\d+\\.\\s+"), "")
    text = text.replace(Regex("(?m)^\\s*\\|?\\s*:?-{2,}:?\\s*(\\|\\s*:?-{2,}:?\\s*)*\\|?\\s*$"), " ")
    text = text.replace("|", " ")
    text = text.replace(Regex("[*_~`]+"), "")
    text = text.replace("<br>", " ")
    text = text.replace("$$", " ")
    return text.replace(Regex("\\s+"), " ").trim()
}
