package org.christophertwo.notes.feature.notes.presentation.note.components.formatting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mohamedrejeb.richeditor.model.RichTextState

@Composable
fun InsertTableDialog(
    richTextState: RichTextState,
    onDismissRequest: () -> Unit
) {
    var size by remember { mutableIntStateOf(2) }
    val sizes = listOf(2, 3, 4)

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text("Insert table") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Select table size:")
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    sizes.forEachIndexed { index, value ->
                        SegmentedButton(
                            selected = size == value,
                            onClick = { size = value },
                            shape = SegmentedButtonDefaults.itemShape(index, sizes.size),
                            icon = {},
                            label = { Text("${value}×${value}") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    richTextState.insertMarkdownAfterSelection(TableMarkdownBuilder.build(size))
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
