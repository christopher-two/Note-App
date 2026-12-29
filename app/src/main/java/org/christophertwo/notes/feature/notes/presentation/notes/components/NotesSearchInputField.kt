package org.christophertwo.notes.feature.notes.presentation.notes.components

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarState
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Close
import com.composables.icons.materialicons.filled.Search

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesSearchInputField(
    textFieldState: TextFieldState,
    searchBarState: SearchBarState,
    colors: TextFieldColors
) {
    val query = textFieldState.text.toString()
    SearchBarDefaults.InputField(
        textFieldState = textFieldState,
        searchBarState = searchBarState,
        onSearch = {},
        placeholder = { Text("Search notes") },
        leadingIcon = {
            Icon(
                imageVector = MaterialIcons.Filled.Search,
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = {
                        textFieldState.edit { replace(0, length, "") }
                    }
                ) {
                    Icon(
                        imageVector = MaterialIcons.Filled.Close,
                        contentDescription = "Clear search"
                    )
                }
            }
        },
        colors = colors
    )
}
