@file:OptIn(com.mohamedrejeb.richeditor.annotation.ExperimentalRichTextApi::class)

package org.christophertwo.notes.feature.notes.presentation.note.components.formatting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Brush
import com.composables.icons.materialicons.filled.Format_bold
import com.composables.icons.materialicons.filled.Format_italic
import com.composables.icons.materialicons.filled.Format_list_bulleted
import com.composables.icons.materialicons.filled.More_horiz
import com.composables.icons.materialicons.filled.Title
import com.mohamedrejeb.richeditor.model.HeadingStyle
import com.mohamedrejeb.richeditor.model.RichTextState

@Composable
fun NoteFormattingToolbar(
    richTextState: RichTextState,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onOpenMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    HorizontalFloatingToolbar(
        expanded = expanded,
        floatingActionButton = {
            ToggleFloatingActionButton(
                checked = expanded,
                onCheckedChange = onExpandedChange,
                content = {
                    Icon(
                        imageVector = MaterialIcons.Filled.Brush,
                        contentDescription = if (expanded) {
                            "Collapse formatting toolbar"
                        } else {
                            "Expand formatting toolbar"
                        }
                    )
                }
            )
        },
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val isBold = richTextState.currentSpanStyle.fontWeight == FontWeight.Bold
            val isItalic = richTextState.currentSpanStyle.fontStyle == FontStyle.Italic
            val isHeading = richTextState.currentHeadingStyle != HeadingStyle.Normal

            FormatToggleButton(
                checked = isBold,
                onCheckedChange = {
                    richTextState.toggleSpanStyle(SpanStyle(fontWeight = FontWeight.Bold))
                },
                icon = MaterialIcons.Filled.Format_bold,
                contentDescription = "Bold"
            )
            FormatToggleButton(
                checked = isItalic,
                onCheckedChange = {
                    richTextState.toggleSpanStyle(SpanStyle(fontStyle = FontStyle.Italic))
                },
                icon = MaterialIcons.Filled.Format_italic,
                contentDescription = "Italic"
            )
            FormatToggleButton(
                checked = isHeading,
                onCheckedChange = {
                    richTextState.setHeadingStyle(
                        if (isHeading) HeadingStyle.Normal else HeadingStyle.H2
                    )
                },
                icon = MaterialIcons.Filled.Title,
                contentDescription = "Heading"
            )
            FormatToggleButton(
                checked = richTextState.isUnorderedList,
                onCheckedChange = { richTextState.toggleUnorderedList() },
                icon = MaterialIcons.Filled.Format_list_bulleted,
                contentDescription = "Bullet list"
            )
            FilledTonalIconButton(
                onClick = onOpenMore,
                content = {
                    Icon(
                        imageVector = MaterialIcons.Filled.More_horiz,
                        contentDescription = "More formatting options"
                    )
                }
            )
        }
    }
}
