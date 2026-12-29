package org.christophertwo.notes.feature.notes.presentation.note.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.Shapes
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mohamedrejeb.richeditor.annotation.ExperimentalRichTextApi
import com.mohamedrejeb.richeditor.coil3.Coil3ImageLoader
import com.mohamedrejeb.richeditor.model.LocalImageLoader
import com.mohamedrejeb.richeditor.model.RichTextState
import com.mohamedrejeb.richeditor.ui.material3.RichTextEditor
import com.mohamedrejeb.richeditor.ui.material3.RichTextEditorDefaults
import com.mohamedrejeb.richeditor.ui.material3.RichTextViewer
import org.christophertwo.notes.feature.notes.presentation.note.state.NoteState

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
    typography: Typography,
    shapes: Shapes,
    colorScheme: ColorScheme,
    isPreview: Boolean,
    isDictating: Boolean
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
                        readOnly = isDictating,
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
