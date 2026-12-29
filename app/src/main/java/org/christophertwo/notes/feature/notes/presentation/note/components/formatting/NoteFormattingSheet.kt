package org.christophertwo.notes.feature.notes.presentation.note.components.formatting

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Checklist
import com.composables.icons.materialicons.filled.Code
import com.composables.icons.materialicons.filled.Format_align_center
import com.composables.icons.materialicons.filled.Format_align_justify
import com.composables.icons.materialicons.filled.Format_align_left
import com.composables.icons.materialicons.filled.Format_align_right
import com.composables.icons.materialicons.filled.Format_bold
import com.composables.icons.materialicons.filled.Format_clear
import com.composables.icons.materialicons.filled.Format_italic
import com.composables.icons.materialicons.filled.Format_list_bulleted
import com.composables.icons.materialicons.filled.Format_list_numbered
import com.composables.icons.materialicons.filled.Format_quote
import com.composables.icons.materialicons.filled.Format_underlined
import com.composables.icons.materialicons.filled.Functions
import com.composables.icons.materialicons.filled.Horizontal_rule
import com.composables.icons.materialicons.filled.Image
import com.composables.icons.materialicons.filled.Link
import com.composables.icons.materialicons.filled.Strikethrough_s
import com.composables.icons.materialicons.filled.Table_chart
import com.mohamedrejeb.richeditor.annotation.ExperimentalRichTextApi
import com.mohamedrejeb.richeditor.model.HeadingStyle
import com.mohamedrejeb.richeditor.model.RichTextState
import org.christophertwo.notes.feature.notes.presentation.note.model.FormattingColorOption

@OptIn(ExperimentalMaterial3Api::class, ExperimentalRichTextApi::class)
@Composable
fun NoteFormattingSheet(
    richTextState: RichTextState,
    onDismissRequest: () -> Unit,
    onRequestLink: () -> Unit,
    onRequestImage: () -> Unit,
    onRequestCodeBlock: () -> Unit,
    onRequestTable: () -> Unit,
    onRequestFormula: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val headingStyles = listOf(
        "P" to HeadingStyle.Normal,
        "H1" to HeadingStyle.H1,
        "H2" to HeadingStyle.H2,
        "H3" to HeadingStyle.H3
    )
    val alignments = listOf(
        Triple(TextAlign.Start, MaterialIcons.Filled.Format_align_left, "left"),
        Triple(TextAlign.Center, MaterialIcons.Filled.Format_align_center, "center"),
        Triple(TextAlign.End, MaterialIcons.Filled.Format_align_right, "right"),
        Triple(TextAlign.Justify, MaterialIcons.Filled.Format_align_justify, "justify")
    )
    val currentAlign = richTextState.currentParagraphStyle.textAlign
    val textColors = listOf(
        FormattingColorOption("Default", null),
        FormattingColorOption("Primary", colorScheme.primary),
        FormattingColorOption("Secondary", colorScheme.secondary),
        FormattingColorOption("Tertiary", colorScheme.tertiary),
        FormattingColorOption("Error", colorScheme.error)
    )
    val highlightColors = listOf(
        FormattingColorOption("None", null),
        FormattingColorOption("Primary", colorScheme.primaryContainer),
        FormattingColorOption("Secondary", colorScheme.secondaryContainer),
        FormattingColorOption("Tertiary", colorScheme.tertiaryContainer),
        FormattingColorOption("Error", colorScheme.errorContainer)
    )

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = colorScheme.surfaceContainerLow,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Formatting",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )

            FormattingSectionLabel("Paragraph style")
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                headingStyles.forEachIndexed { index, (label, style) ->
                    SegmentedButton(
                        selected = richTextState.currentHeadingStyle == style,
                        onClick = { richTextState.setHeadingStyle(style) },
                        shape = SegmentedButtonDefaults.itemShape(index, headingStyles.size),
                        icon = {},
                        label = { Text(label) }
                    )
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                alignments.forEachIndexed { index, (align, icon, name) ->
                    SegmentedButton(
                        selected = currentAlign == align ||
                            (currentAlign == TextAlign.Unspecified && align == TextAlign.Start),
                        onClick = {
                            richTextState.addParagraphStyle(
                                androidx.compose.ui.text.ParagraphStyle(textAlign = align)
                            )
                        },
                        shape = SegmentedButtonDefaults.itemShape(index, alignments.size),
                        icon = {},
                        label = {
                            Icon(
                                imageVector = icon,
                                contentDescription = "Align $name",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }
            }

            FormattingSectionLabel("Text style")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormatToggleLabeled(
                    checked = richTextState.currentSpanStyle.fontWeight == FontWeight.Bold,
                    onCheckedChange = {
                        richTextState.toggleSpanStyle(SpanStyle(fontWeight = FontWeight.Bold))
                    },
                    icon = MaterialIcons.Filled.Format_bold,
                    label = "Bold"
                )
                FormatToggleLabeled(
                    checked = richTextState.currentSpanStyle.fontStyle == FontStyle.Italic,
                    onCheckedChange = {
                        richTextState.toggleSpanStyle(SpanStyle(fontStyle = FontStyle.Italic))
                    },
                    icon = MaterialIcons.Filled.Format_italic,
                    label = "Italic"
                )
                FormatToggleLabeled(
                    checked = richTextState.currentSpanStyle.textDecoration
                        ?.contains(TextDecoration.Underline) == true,
                    onCheckedChange = {
                        richTextState.toggleSpanStyle(
                            SpanStyle(textDecoration = TextDecoration.Underline)
                        )
                    },
                    icon = MaterialIcons.Filled.Format_underlined,
                    label = "Underline"
                )
                FormatToggleLabeled(
                    checked = richTextState.currentSpanStyle.textDecoration
                        ?.contains(TextDecoration.LineThrough) == true,
                    onCheckedChange = {
                        richTextState.toggleSpanStyle(
                            SpanStyle(textDecoration = TextDecoration.LineThrough)
                        )
                    },
                    icon = MaterialIcons.Filled.Strikethrough_s,
                    label = "Strike"
                )
                FormatToggleLabeled(
                    checked = richTextState.isCodeSpan,
                    onCheckedChange = { richTextState.toggleCodeSpan() },
                    icon = MaterialIcons.Filled.Code,
                    label = "Code"
                )
            }

            FormattingSectionLabel("Lists & blocks")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormatToggleLabeled(
                    checked = richTextState.isUnorderedList,
                    onCheckedChange = { richTextState.toggleUnorderedList() },
                    icon = MaterialIcons.Filled.Format_list_bulleted,
                    label = "Bullets"
                )
                FormatToggleLabeled(
                    checked = richTextState.isOrderedList,
                    onCheckedChange = { richTextState.toggleOrderedList() },
                    icon = MaterialIcons.Filled.Format_list_numbered,
                    label = "Numbered"
                )
                FormatToggleLabeled(
                    checked = richTextState.isTaskList,
                    onCheckedChange = { richTextState.toggleTaskList() },
                    icon = MaterialIcons.Filled.Checklist,
                    label = "Tasks"
                )
                FormatToggleLabeled(
                    checked = richTextState.isQuote,
                    onCheckedChange = { richTextState.toggleQuote() },
                    icon = MaterialIcons.Filled.Format_quote,
                    label = "Quote"
                )
                FormattingActionButton(
                    onClick = { richTextState.insertDivider() },
                    icon = MaterialIcons.Filled.Horizontal_rule,
                    label = "Divider"
                )
            }

            FormattingSectionLabel("Text color")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val currentColor = richTextState.currentSpanStyle.color
                textColors.forEach { option ->
                    FilterChip(
                        selected = if (option.color == null) {
                            !currentColor.isSpecified
                        } else {
                            currentColor == option.color
                        },
                        onClick = {
                            val color = option.color
                            if (currentColor.isSpecified) {
                                richTextState.removeSpanStyle(SpanStyle(color = currentColor))
                            }
                            if (color != null && currentColor != color) {
                                richTextState.addSpanStyle(SpanStyle(color = color))
                            }
                        },
                        label = { Text(option.name) },
                        leadingIcon = option.color?.let { color ->
                            {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .background(color, CircleShape)
                                )
                            }
                        }
                    )
                }
            }

            FormattingSectionLabel("Highlight")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val currentHighlight = richTextState.currentSpanStyle.background
                highlightColors.forEach { option ->
                    FilterChip(
                        selected = if (option.color == null) {
                            !currentHighlight.isSpecified
                        } else {
                            currentHighlight == option.color
                        },
                        onClick = {
                            val color = option.color
                            if (currentHighlight.isSpecified) {
                                richTextState.removeSpanStyle(SpanStyle(background = currentHighlight))
                            }
                            if (color != null && currentHighlight != color) {
                                richTextState.addSpanStyle(SpanStyle(background = color))
                            }
                        },
                        label = { Text(option.name) },
                        leadingIcon = option.color?.let { color ->
                            {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .background(color, CircleShape)
                                )
                            }
                        }
                    )
                }
            }

            FormattingSectionLabel("Insert")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormattingActionButton(
                    onClick = onRequestLink,
                    icon = MaterialIcons.Filled.Link,
                    label = "Link"
                )
                FormattingActionButton(
                    onClick = onRequestImage,
                    icon = MaterialIcons.Filled.Image,
                    label = "Image"
                )
                FormattingActionButton(
                    onClick = onRequestCodeBlock,
                    icon = MaterialIcons.Filled.Code,
                    label = "Code block"
                )
                FormattingActionButton(
                    onClick = onRequestTable,
                    icon = MaterialIcons.Filled.Table_chart,
                    label = "Table"
                )
                FormattingActionButton(
                    onClick = onRequestFormula,
                    icon = MaterialIcons.Filled.Functions,
                    label = "Formula"
                )
            }

            OutlinedButton(
                onClick = {
                    richTextState.clearSpanStyles()
                    richTextState.setHeadingStyle(HeadingStyle.Normal)
                },
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Icon(
                    imageVector = MaterialIcons.Filled.Format_clear,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Clear formatting")
            }
        }
    }
}
