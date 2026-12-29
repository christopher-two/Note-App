package org.christophertwo.notes.feature.notes.presentation.notes.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.christophertwo.notes.feature.notes.presentation.notes.util.DateRangeConverter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateRangeFilterDialog(
    initialStart: LocalDate?,
    initialEnd: LocalDate?,
    onDismissRequest: () -> Unit,
    onApply: (LocalDate?, LocalDate?) -> Unit
) {
    val state = rememberDateRangePickerState(
        initialSelectedStartDateMillis = DateRangeConverter.toUtcMillis(initialStart),
        initialSelectedEndDateMillis = DateRangeConverter.toUtcMillis(initialEnd)
    )
    val formatter = remember {
        DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault())
    }

    DatePickerDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(
                enabled = state.selectedStartDateMillis != null,
                onClick = {
                    val startMillis = state.selectedStartDateMillis
                    val endMillis = state.selectedEndDateMillis ?: startMillis
                    onApply(
                        DateRangeConverter.fromUtcMillis(startMillis),
                        DateRangeConverter.fromUtcMillis(endMillis)
                    )
                }
            ) {
                Text("Apply")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    ) {
        DateRangePicker(
            state = state,
            modifier = Modifier.fillMaxWidth(),
            showModeToggle = false,
            title = {
                Text(
                    text = "Select dates",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 4.dp)
                )
            },
            headline = {
                val startDate = DateRangeConverter.fromUtcMillis(state.selectedStartDateMillis)
                val endDate = DateRangeConverter.fromUtcMillis(state.selectedEndDateMillis)
                val headlineText = when {
                    startDate == null -> "Start date – End date"
                    endDate == null -> "${startDate.format(formatter)} – End date"
                    startDate == endDate -> startDate.format(formatter)
                    else -> "${startDate.format(formatter)} – ${endDate.format(formatter)}"
                }
                Text(
                    text = headlineText,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 12.dp)
                )
            }
        )
    }
}
