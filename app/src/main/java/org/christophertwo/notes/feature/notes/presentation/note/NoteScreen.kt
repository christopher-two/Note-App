package org.christophertwo.notes.feature.notes.presentation.note

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.mohamedrejeb.richeditor.annotation.ExperimentalRichTextApi
import com.mohamedrejeb.richeditor.highlight.CodeBlockColors
import com.mohamedrejeb.richeditor.json.setJson
import com.mohamedrejeb.richeditor.json.toJson
import com.mohamedrejeb.richeditor.model.HeadingStyle
import com.mohamedrejeb.richeditor.model.RichTextState
import com.mohamedrejeb.richeditor.ui.QuoteStyle
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import org.christophertwo.notes.feature.notes.presentation.note.components.NoteContent
import org.christophertwo.notes.feature.notes.presentation.note.components.NoteDictationPreview
import org.christophertwo.notes.feature.notes.presentation.note.components.NoteStatusBar
import org.christophertwo.notes.feature.notes.presentation.note.components.NoteTopBar
import org.christophertwo.notes.feature.notes.presentation.note.components.dictation.rememberVoiceDictation
import org.christophertwo.notes.feature.notes.presentation.note.components.formatting.InsertCodeBlockDialog
import org.christophertwo.notes.feature.notes.presentation.note.components.formatting.InsertFormulaDialog
import org.christophertwo.notes.feature.notes.presentation.note.components.formatting.InsertTableDialog
import org.christophertwo.notes.feature.notes.presentation.note.components.formatting.LinkDialog
import org.christophertwo.notes.feature.notes.presentation.note.components.formatting.NoteFormattingSheet
import org.christophertwo.notes.feature.notes.presentation.note.components.formatting.NoteFormattingToolbar
import org.christophertwo.notes.feature.notes.presentation.note.intent.ChangeContentIntent
import org.christophertwo.notes.feature.notes.presentation.note.intent.ChangeTitleIntent
import org.christophertwo.notes.feature.notes.presentation.note.intent.InsertImageIntent
import org.christophertwo.notes.feature.notes.presentation.note.intent.NavigateBackIntent
import org.christophertwo.notes.feature.notes.presentation.note.intent.NoteIntent
import org.christophertwo.notes.feature.notes.presentation.note.intent.SaveAndExitIntent
import org.christophertwo.notes.feature.notes.presentation.note.intent.SaveNowIntent
import org.christophertwo.notes.feature.notes.presentation.note.state.NoteState
import org.christophertwo.notes.feature.notes.presentation.note.state.SaveStatus

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalRichTextApi::class
)
@Composable
fun NoteScreen(
    state: NoteState,
    richTextState: RichTextState,
    snackbarHostState: SnackbarHostState,
    onIntent: (NoteIntent) -> Unit
) {
    var isContentInitialized by rememberSaveable { mutableStateOf(false) }
    var toolbarExpanded by rememberSaveable { mutableStateOf(true) }
    var showFormatSheet by rememberSaveable { mutableStateOf(false) }
    var showLinkDialog by rememberSaveable { mutableStateOf(false) }
    var showCodeDialog by rememberSaveable { mutableStateOf(false) }
    var showTableDialog by rememberSaveable { mutableStateOf(false) }
    var showFormulaDialog by rememberSaveable { mutableStateOf(false) }
    var isPreview by rememberSaveable { mutableStateOf(false) }

    val keyboardController = LocalSoftwareKeyboardController.current
    val colorScheme = MaterialTheme.colorScheme
    val shapes = MaterialTheme.shapes
    val typography = MaterialTheme.typography
    val voiceDictation = rememberVoiceDictation(
        richTextState = richTextState,
        snackbarHostState = snackbarHostState
    )

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onIntent(InsertImageIntent(uri.toString()))
        }
    }

    LaunchedEffect(richTextState, colorScheme, shapes, typography) {
        richTextState.config.apply {
            linkColor = colorScheme.primary
            linkTextDecoration = TextDecoration.Underline
            codeSpanColor = colorScheme.onSurface
            codeSpanBackgroundColor = colorScheme.surfaceContainerHighest
            codeSpanStrokeColor = colorScheme.outlineVariant
            codeBlockBackgroundColor = colorScheme.surfaceContainerLow
            codeBlockShape = shapes.medium
            codeBlockColors = CodeBlockColors(
                keyword = SpanStyle(color = colorScheme.primary, fontWeight = FontWeight.SemiBold),
                string = SpanStyle(color = colorScheme.tertiary),
                number = SpanStyle(color = colorScheme.secondary),
                comment = SpanStyle(color = colorScheme.onSurfaceVariant, fontStyle = FontStyle.Italic),
                annotation = SpanStyle(color = colorScheme.error)
            )
            dividerColor = colorScheme.outlineVariant
            quoteStyle = QuoteStyle(
                barColor = colorScheme.primary,
                textColor = colorScheme.onSurfaceVariant
            )
            headingTextStyles = mapOf(
                HeadingStyle.H1 to typography.headlineLarge,
                HeadingStyle.H2 to typography.headlineMedium,
                HeadingStyle.H3 to typography.headlineSmall
            )
            listTypingShortcutsEnabled = true
            autoLinkEnabled = true
            headingTypingShortcutsEnabled = true
            quoteTypingShortcutsEnabled = true
            inlineTypingShortcutsEnabled = true
            preserveSelectionOnFocusLoss = true
            richClipboardEnabled = true
        }
    }

    LaunchedEffect(state.isLoading) {
        if (!state.isLoading && !isContentInitialized) {
            val json = state.contentJson
            val loadedJson = if (!json.isNullOrBlank()) {
                runCatching {
                    richTextState.setJson(json)
                    true
                }.getOrDefault(false)
            } else {
                false
            }
            if (!loadedJson && state.content.isNotEmpty()) {
                richTextState.setMarkdown(state.content)
            }
            isContentInitialized = true
        }
    }

    LaunchedEffect(isContentInitialized, richTextState) {
        if (isContentInitialized) {
            snapshotFlow { richTextState.annotatedString }
                .distinctUntilChanged()
                .drop(1)
                .collect {
                    onIntent(
                        ChangeContentIntent(
                            content = richTextState.toMarkdown(),
                            contentJson = richTextState.toJson()
                        )
                    )
                }
        }
    }

    val handleBack: () -> Unit = {
        voiceDictation.stop(commitPartial = true)
        if (state.isLoading) {
            onIntent(NavigateBackIntent)
        } else {
            onIntent(
                SaveAndExitIntent(
                    content = richTextState.toMarkdown(),
                    contentJson = richTextState.toJson()
                )
            )
        }
    }

    BackHandler {
        handleBack()
    }

    val annotatedText = richTextState.annotatedString
    val plainText = remember(annotatedText) { richTextState.toText() }
    val wordCount = remember(plainText) {
        if (plainText.isBlank()) 0 else plainText.trim().split(Regex("\\s+")).size
    }
    val charCount = plainText.length
    val readingMinutes = if (wordCount == 0) 0 else ((wordCount + 199) / 200).coerceAtLeast(1)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            NoteTopBar(
                title = state.title,
                onTitleChange = { onIntent(ChangeTitleIntent(it)) },
                titleEnabled = !state.isLoading,
                onBack = handleBack,
                onUndo = { richTextState.history.undo() },
                canUndo = richTextState.history.canUndo,
                onRedo = { richTextState.history.redo() },
                canRedo = richTextState.history.canRedo,
                isDictating = voiceDictation.isDictating,
                onDictationToggle = { checked ->
                    if (checked) {
                        keyboardController?.hide()
                        voiceDictation.start()
                    } else {
                        voiceDictation.stop(commitPartial = true)
                    }
                },
                dictationEnabled = !state.isLoading,
                isPreview = isPreview,
                onPreviewToggle = {
                    voiceDictation.stop(commitPartial = true)
                    keyboardController?.hide()
                    isPreview = !isPreview
                },
                onSave = {
                    voiceDictation.stop(commitPartial = true)
                    onIntent(
                        SaveNowIntent(
                            content = richTextState.toMarkdown(),
                            contentJson = richTextState.toJson()
                        )
                    )
                },
                saveEnabled = !state.isLoading,
                isSaving = state.saveStatus == SaveStatus.Saving
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NoteDictationPreview(
                    isDictating = voiceDictation.isDictating,
                    partialText = voiceDictation.partialText
                )
                NoteStatusBar(
                    status = state.saveStatus,
                    wordCount = wordCount,
                    charCount = charCount,
                    readingMinutes = readingMinutes,
                    isDictating = voiceDictation.isDictating
                )
                if (!isPreview) {
                    NoteFormattingToolbar(
                        richTextState = richTextState,
                        expanded = toolbarExpanded,
                        onExpandedChange = { toolbarExpanded = it },
                        onOpenMore = { showFormatSheet = true }
                    )
                }
            }
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        },
        content = { padding ->
            NoteContent(
                padding = padding,
                state = state,
                richTextState = richTextState,
                typography = typography,
                shapes = shapes,
                colorScheme = colorScheme,
                isPreview = isPreview,
                isDictating = voiceDictation.isDictating
            )
        }
    )

    if (showFormatSheet) {
        NoteFormattingSheet(
            richTextState = richTextState,
            onDismissRequest = { showFormatSheet = false },
            onRequestLink = {
                showFormatSheet = false
                showLinkDialog = true
            },
            onRequestImage = {
                showFormatSheet = false
                imagePicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onRequestCodeBlock = {
                showFormatSheet = false
                showCodeDialog = true
            },
            onRequestTable = {
                showFormatSheet = false
                showTableDialog = true
            },
            onRequestFormula = {
                showFormatSheet = false
                showFormulaDialog = true
            }
        )
    }

    if (showLinkDialog) {
        LinkDialog(
            richTextState = richTextState,
            onDismissRequest = { showLinkDialog = false }
        )
    }
    if (showCodeDialog) {
        InsertCodeBlockDialog(
            richTextState = richTextState,
            onDismissRequest = { showCodeDialog = false }
        )
    }
    if (showTableDialog) {
        InsertTableDialog(
            richTextState = richTextState,
            onDismissRequest = { showTableDialog = false }
        )
    }
    if (showFormulaDialog) {
        InsertFormulaDialog(
            richTextState = richTextState,
            onDismissRequest = { showFormulaDialog = false }
        )
    }
}
