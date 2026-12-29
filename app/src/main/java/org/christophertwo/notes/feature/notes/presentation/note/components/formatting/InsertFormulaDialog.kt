package org.christophertwo.notes.feature.notes.presentation.note.components.formatting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.unit.dp
import com.mohamedrejeb.richeditor.model.RichTextState

@Composable
fun InsertFormulaDialog(
    richTextState: RichTextState,
    onDismissRequest: () -> Unit
) {
    var latex by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text("Insert formula") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Enter a LaTeX expression:")
                OutlinedTextField(
                    value = latex,
                    onValueChange = { latex = it },
                    label = { Text("LaTeX") },
                    placeholder = { Text("E = mc^2") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = latex.isNotBlank(),
                onClick = {
                    richTextState.insertMarkdownAfterSelection(
                        "\n$$\n${latex.trim()}\n$$\n"
                    )
                    onDismissRequest()
                }
            ) {
                Text("Insert")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    )
}
