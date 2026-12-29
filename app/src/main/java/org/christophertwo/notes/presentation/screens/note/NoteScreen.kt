package org.christophertwo.notes.presentation.screens.note

import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.mohamedrejeb.richeditor.annotation.ExperimentalRichTextApi
import com.mohamedrejeb.richeditor.coil3.Coil3ImageLoader
import com.mohamedrejeb.richeditor.highlight.CodeBlockColors
import com.mohamedrejeb.richeditor.json.setJson
import com.mohamedrejeb.richeditor.json.toJson
import com.mohamedrejeb.richeditor.model.HeadingStyle
import com.mohamedrejeb.richeditor.model.LocalImageLoader
import com.mohamedrejeb.richeditor.model.RichTextState
import com.mohamedrejeb.richeditor.model.rememberRichTextState
import com.mohamedrejeb.richeditor.ui.QuoteStyle
import com.mohamedrejeb.richeditor.ui.material3.RichTextEditor
import com.mohamedrejeb.richeditor.ui.material3.RichTextEditorDefaults
import com.mohamedrejeb.richeditor.ui.material3.RichTextViewer
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Arrow_back
import com.composables.icons.materialicons.filled.Check
import com.composables.icons.materialicons.filled.Edit
import com.composables.icons.materialicons.filled.Redo
import com.composables.icons.materialicons.filled.Undo
import com.composables.icons.materialicons.filled.Visibility
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun NoteRoot(
    viewModel: NoteViewModel,
    navController: NavController
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            val message = when (event) {
                NoteEvent.NoteSaved -> "Note saved"
                NoteEvent.SaveFailed -> "Couldn't save note"
            }
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    NoteScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        navController = navController,
        onAction = viewModel::onAction,
        onSaveAndExit = viewModel::saveAndExit
    )
}

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalRichTextApi::class
)
@Composable
private fun NoteScreen(
    state: NoteState,
    snackbarHostState: SnackbarHostState,
    navController: NavController,
    onAction: (NoteAction) -> Unit,
    onSaveAndExit: (String, String, () -> Unit) -> Unit
) {
    val richTextState = rememberRichTextState()
    var isContentInitialized by rememberSaveable { mutableStateOf(false) }
    var toolbarExpanded by rememberSaveable { mutableStateOf(true) }
    var showFormatSheet by rememberSaveable { mutableStateOf(false) }
    var showLinkDialog by rememberSaveable { mutableStateOf(false) }
    var showCodeDialog by rememberSaveable { mutableStateOf(false) }
    var showTableDialog by rememberSaveable { mutableStateOf(false) }
    var showFormulaDialog by rememberSaveable { mutableStateOf(false) }
    var isPreview by rememberSaveable { mutableStateOf(false) }

    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()
    val colorScheme = MaterialTheme.colorScheme
    val shapes = MaterialTheme.shapes
    val typography = MaterialTheme.typography

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val imageUri = withContext(Dispatchers.IO) {
                    copyImageToAppStorage(context, uri)
                }
                if (imageUri != null) {
                    richTextState.insertMarkdownAfterSelection("\n![Image]($imageUri)\n")
                }
            }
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
                    onAction(
                        NoteAction.ChangeContent(
                            content = richTextState.toMarkdown(),
                            contentJson = richTextState.toJson()
                        )
                    )
                }
        }
    }

    val handleBack: () -> Unit = {
        if (state.isLoading) {
            navController.popBackStack()
        } else {
            val markdown = richTextState.toMarkdown()
            val json = richTextState.toJson()
            onSaveAndExit(markdown, json) {
                navController.popBackStack()
            }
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
            TopAppBar(
                title = {
                    TextField(
                        value = state.title,
                        placeholder = {
                            Text(
                                text = "Title",
                                style = typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        },
                        singleLine = true,
                        enabled = !state.isLoading && !isPreview,
                        onValueChange = { onAction(NoteAction.ChangeTitle(it)) },
                        maxLines = 1,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledContainerColor = colorScheme.surface,
                        ),
                        textStyle = typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = handleBack,
                        content = {
                            Icon(
                                imageVector = MaterialIcons.Filled.Arrow_back,
                                contentDescription = "Back",
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    )
                },
                actions = {
                    IconButton(
                        onClick = { richTextState.history.undo() },
                        enabled = richTextState.history.canUndo,
                        content = {
                            Icon(
                                imageVector = MaterialIcons.Filled.Undo,
                                contentDescription = "Undo",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    )
                    IconButton(
                        onClick = { richTextState.history.redo() },
                        enabled = richTextState.history.canRedo,
                        content = {
                            Icon(
                                imageVector = MaterialIcons.Filled.Redo,
                                contentDescription = "Redo",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    )
                    IconButton(
                        onClick = {
                            keyboardController?.hide()
                            isPreview = !isPreview
                        },
                        content = {
                            Icon(
                                imageVector = if (isPreview) {
                                    MaterialIcons.Filled.Edit
                                } else {
                                    MaterialIcons.Filled.Visibility
                                },
                                contentDescription = if (isPreview) "Edit note" else "Preview note",
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    )
                    IconButton(
                        onClick = {
                            onAction(
                                NoteAction.SaveNow(
                                    content = richTextState.toMarkdown(),
                                    contentJson = richTextState.toJson()
                                )
                            )
                        },
                        enabled = !state.isLoading,
                        content = {
                            if (state.saveStatus == SaveStatus.Saving) {
                                LoadingIndicator(modifier = Modifier.size(20.dp))
                            } else {
                                Icon(
                                    imageVector = MaterialIcons.Filled.Check,
                                    contentDescription = "Save note",
                                    modifier = Modifier.size(24.dp),
                                    tint = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.surface,
                    scrolledContainerColor = colorScheme.surfaceContainer,
                )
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
                NoteStatusBar(
                    status = state.saveStatus,
                    wordCount = wordCount,
                    charCount = charCount,
                    readingMinutes = readingMinutes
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
                isPreview = isPreview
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
        LinkDialog(richTextState = richTextState, onDismissRequest = { showLinkDialog = false })
    }
    if (showCodeDialog) {
        InsertCodeBlockDialog(richTextState = richTextState, onDismissRequest = { showCodeDialog = false })
    }
    if (showTableDialog) {
        InsertTableDialog(richTextState = richTextState, onDismissRequest = { showTableDialog = false })
    }
    if (showFormulaDialog) {
        InsertFormulaDialog(richTextState = richTextState, onDismissRequest = { showFormulaDialog = false })
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun NoteStatusBar(
    status: SaveStatus,
    wordCount: Int,
    charCount: Int,
    readingMinutes: Int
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

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalRichTextApi::class
)
@Composable
fun NoteContent(
    padding: PaddingValues,
    state: NoteState,
    richTextState: RichTextState,
    typography: androidx.compose.material3.Typography,
    shapes: androidx.compose.material3.Shapes,
    colorScheme: ColorScheme,
    isPreview: Boolean
) {
    if (state.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            LoadingIndicator()
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            CompositionLocalProvider(LocalImageLoader provides Coil3ImageLoader) {
                if (isPreview) {
                    RichTextViewer(
                        document = richTextState.toRichTextDocument(),
                        modifier = Modifier
                            .widthIn(max = 900.dp)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        textStyle = typography.bodyLarge.copy(
                            fontSize = 17.sp,
                            lineHeight = 28.sp,
                            color = colorScheme.onSurface
                        ),
                        imageLoader = Coil3ImageLoader
                    )
                } else {
                    RichTextEditor(
                        state = richTextState,
                        modifier = Modifier
                            .widthIn(max = 900.dp)
                            .fillMaxSize(),
                        textStyle = typography.bodyLarge.copy(
                            fontSize = 17.sp,
                            lineHeight = 28.sp,
                            color = colorScheme.onSurface
                        ),
                        placeholder = {
                            Text(
                                text = "Start writing…",
                                style = typography.bodyLarge.copy(fontSize = 17.sp),
                                color = colorScheme.onSurfaceVariant
                            )
                        },
                        colors = RichTextEditorDefaults.richTextEditorColors(
                            textColor = colorScheme.onSurface,
                            containerColor = Color.Transparent,
                            cursorColor = colorScheme.primary,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent,
                            placeholderColor = colorScheme.onSurfaceVariant
                        ),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
                        shape = shapes.medium
                    )
                }
            }
        }
    }
}

private fun copyImageToAppStorage(context: Context, uri: Uri): String? {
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
