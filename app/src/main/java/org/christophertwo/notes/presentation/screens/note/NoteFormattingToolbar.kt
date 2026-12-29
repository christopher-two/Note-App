@file:OptIn(com.mohamedrejeb.richeditor.annotation.ExperimentalRichTextApi::class)

package org.christophertwo.notes.presentation.screens.note

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonSize
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.BottomSheetDefaults
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Border_color
import com.composables.icons.materialicons.filled.Brush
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
import com.composables.icons.materialicons.filled.More_horiz
import com.composables.icons.materialicons.filled.Strikethrough_s
import com.composables.icons.materialicons.filled.Table_chart
import com.composables.icons.materialicons.filled.Title
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.mohamedrejeb.richeditor.annotation.ExperimentalRichTextApi
import com.mohamedrejeb.richeditor.highlight.CodeLanguage
import com.mohamedrejeb.richeditor.model.HeadingStyle
import com.mohamedrejeb.richeditor.model.RichTextState

private data class ColorOption(val name: String, val color: Color?)

@Composable
private fun FormatToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    enabled: Boolean = true
) {
    ToggleButton(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        buttonSize = ToggleButtonSize.Small,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun FormatToggleLabeled(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    ToggleButton(
        checked = checked,
        onCheckedChange = onCheckedChange,
        buttonSize = ToggleButtonSize.Small,
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
    ) {
        Text(label)
    }
}

@Composable
private fun ActionButton(
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    FilledTonalButton(onClick = onClick) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(label)
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary
    )
}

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

@OptIn(ExperimentalMaterial3Api::class)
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
        ColorOption("Default", null),
        ColorOption("Primary", colorScheme.primary),
        ColorOption("Secondary", colorScheme.secondary),
        ColorOption("Tertiary", colorScheme.tertiary),
        ColorOption("Error", colorScheme.error)
    )
    val highlightColors = listOf(
        ColorOption("None", null),
        ColorOption("Primary", colorScheme.primaryContainer),
        ColorOption("Secondary", colorScheme.secondaryContainer),
        ColorOption("Tertiary", colorScheme.tertiaryContainer),
        ColorOption("Error", colorScheme.errorContainer)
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

            SectionLabel("Paragraph style")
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

            SectionLabel("Text style")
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

            SectionLabel("Lists & blocks")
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
                ActionButton(
                    onClick = { richTextState.insertDivider() },
                    icon = MaterialIcons.Filled.Horizontal_rule,
                    label = "Divider"
                )
            }

            SectionLabel("Text color")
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

            SectionLabel("Highlight")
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

            SectionLabel("Insert")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ActionButton(
                    onClick = onRequestLink,
                    icon = MaterialIcons.Filled.Link,
                    label = "Link"
                )
                ActionButton(
                    onClick = onRequestImage,
                    icon = MaterialIcons.Filled.Image,
                    label = "Image"
                )
                ActionButton(
                    onClick = onRequestCodeBlock,
                    icon = MaterialIcons.Filled.Code,
                    label = "Code block"
                )
                ActionButton(
                    onClick = onRequestTable,
                    icon = MaterialIcons.Filled.Table_chart,
                    label = "Table"
                )
                ActionButton(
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

@Composable
fun InsertCodeBlockDialog(
    richTextState: RichTextState,
    onDismissRequest: () -> Unit
) {
    var selectedLanguage by remember { mutableStateOf(CodeLanguage.Kotlin) }
    var menuExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text("Code block") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Choose a language for syntax highlighting:")
                Box {
                    OutlinedButton(onClick = { menuExpanded = true }) {
                        Text(selectedLanguage.name)
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        CodeLanguage.all.forEach { language ->
                            DropdownMenuItem(
                                text = { Text(language.name) },
                                onClick = {
                                    selectedLanguage = language
                                    menuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    richTextState.insertMarkdownAfterSelection(
                        "\n```${selectedLanguage.name}\n\n```\n"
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
                    richTextState.insertMarkdownAfterSelection(buildTableMarkdown(size))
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

private fun buildTableMarkdown(size: Int): String {
    val header = (1..size).joinToString(" | ", prefix = "| ", postfix = " |") { "Column $it" }
    val divider = (1..size).joinToString(" | ", prefix = "| ", postfix = " |") { "---" }
    val rows = (1..size).joinToString("\n") {
        (1..size).joinToString(" | ", prefix = "| ", postfix = " |") { "Cell" }
    }
    return "\n$header\n$divider\n$rows\n\n"
}
