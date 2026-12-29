package org.christophertwo.notes.feature.notes.presentation.note.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Arrow_back
import com.composables.icons.materialicons.filled.Check
import com.composables.icons.materialicons.filled.Edit
import com.composables.icons.materialicons.filled.Graphic_eq
import com.composables.icons.materialicons.filled.Mic
import com.composables.icons.materialicons.filled.Redo
import com.composables.icons.materialicons.filled.Undo
import com.composables.icons.materialicons.filled.Visibility

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NoteTopBar(
    title: String,
    onTitleChange: (String) -> Unit,
    titleEnabled: Boolean,
    onBack: () -> Unit,
    onUndo: () -> Unit,
    canUndo: Boolean,
    onRedo: () -> Unit,
    canRedo: Boolean,
    isDictating: Boolean,
    onDictationToggle: (Boolean) -> Unit,
    dictationEnabled: Boolean,
    isPreview: Boolean,
    onPreviewToggle: () -> Unit,
    onSave: () -> Unit,
    saveEnabled: Boolean,
    isSaving: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    TopAppBar(
        title = {
            TextField(
                value = title,
                placeholder = {
                    Text(
                        text = "Title",
                        style = typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                singleLine = true,
                enabled = titleEnabled && !isPreview,
                onValueChange = onTitleChange,
                maxLines = 1,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledContainerColor = colorScheme.surface
                ),
                textStyle = typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        navigationIcon = {
            IconButton(
                onClick = onBack,
                content = {
                    Icon(
                        imageVector = MaterialIcons.Filled.Arrow_back,
                        contentDescription = "Back",
                        modifier = Modifier.size(24.dp)
                    )
                }
            )
        },
        actions = {
            IconButton(
                onClick = onUndo,
                enabled = !isDictating && canUndo,
                content = {
                    Icon(
                        imageVector = MaterialIcons.Filled.Undo,
                        contentDescription = "Undo",
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            IconButton(
                onClick = onRedo,
                enabled = !isDictating && canRedo,
                content = {
                    Icon(
                        imageVector = MaterialIcons.Filled.Redo,
                        contentDescription = "Redo",
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            IconToggleButton(
                checked = isDictating,
                onCheckedChange = onDictationToggle,
                enabled = dictationEnabled && !isPreview,
                colors = IconButtonDefaults.iconToggleButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = colorScheme.onSurfaceVariant,
                    checkedContainerColor = colorScheme.primary,
                    checkedContentColor = colorScheme.onPrimary
                ),
                content = {
                    Icon(
                        imageVector = if (isDictating) {
                            MaterialIcons.Filled.Graphic_eq
                        } else {
                            MaterialIcons.Filled.Mic
                        },
                        contentDescription = if (isDictating) {
                            "Stop voice dictation"
                        } else {
                            "Start voice dictation"
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }
            )
            IconButton(
                onClick = onPreviewToggle,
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
                onClick = onSave,
                enabled = saveEnabled,
                content = {
                    if (isSaving) {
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
            scrolledContainerColor = colorScheme.surfaceContainer
        )
    )
}
