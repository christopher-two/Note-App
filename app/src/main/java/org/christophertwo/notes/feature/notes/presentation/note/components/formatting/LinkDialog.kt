package org.christophertwo.notes.feature.notes.presentation.note.components.formatting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mohamedrejeb.richeditor.model.RichTextState

@Composable
fun LinkDialog(
    richTextState: RichTextState,
    onDismissRequest: () -> Unit
) {
    val isExistingLink = richTextState.isLink
    val hasSelection = !richTextState.selection.collapsed
    var url by remember { mutableStateOf(richTextState.selectedLinkUrl.orEmpty()) }
    var linkText by remember { mutableStateOf(richTextState.selectedLinkText.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(if (isExistingLink) "Edit link" else "Add link") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!hasSelection && !isExistingLink) {
                    OutlinedTextField(
                        value = linkText,
                        onValueChange = { linkText = it },
                        label = { Text("Text") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("URL") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth()
                )
                if (isExistingLink) {
                    TextButton(
                        onClick = {
                            richTextState.removeLink()
                            onDismissRequest()
                        }
                    ) {
                        Text("Remove link")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = url.isNotBlank(),
                onClick = {
                    val trimmedUrl = url.trim()
                    if (richTextState.isLink) {
                        richTextState.updateLink(trimmedUrl)
                    } else if (!richTextState.selection.collapsed) {
                        richTextState.addLinkToSelection(trimmedUrl)
                    } else {
                        richTextState.addLink(
                            text = linkText.trim().ifBlank { trimmedUrl },
                            url = trimmedUrl
                        )
                    }
                    onDismissRequest()
                }
            ) {
                Text(if (isExistingLink) "Update" else "Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    )
}
