package org.christophertwo.notes.feature.notes.presentation.notes.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Date_range
import java.time.LocalDate
import org.christophertwo.notes.feature.notes.presentation.notes.model.DateFilterOption
import org.christophertwo.notes.feature.notes.presentation.notes.util.DateRangeFormatter

@Composable
fun DateFilterRow(
    selected: DateFilterOption,
    customStart: LocalDate?,
    customEnd: LocalDate?,
    onSelect: (DateFilterOption) -> Unit,
    onCustomClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val quickOptions = remember {
        listOf(
            DateFilterOption.Any,
            DateFilterOption.Today,
            DateFilterOption.Last7Days,
            DateFilterOption.Last30Days
        )
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        ButtonGroup(
            overflowIndicator = { menuState -> ButtonGroupDefaults.OverflowIndicator(menuState) },
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
        ) {
            quickOptions.forEach { option ->
                toggleableItem(
                    checked = selected == option,
                    label = option.label,
                    onCheckedChange = { onSelect(option) }
                )
            }
            val customLabel = if (customStart != null) {
                DateRangeFormatter.format(customStart, customEnd ?: customStart)
            } else {
                "Custom"
            }
            toggleableItem(
                checked = selected == DateFilterOption.Custom,
                label = customLabel,
                onCheckedChange = { onCustomClick() },
                icon = {
                    Icon(
                        imageVector = MaterialIcons.Filled.Date_range,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
        }
    }
}
