package com.example.kharcha.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kharcha.ui.common.BotanicalSprig
import com.example.kharcha.ui.transactions.TransactionMonth

@Composable
internal fun HomeMonthSelector(
    monthLabel: String,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onChooseMonth: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        BotanicalSprig(Modifier.align(Alignment.CenterStart).size(61.dp, 52.dp))
        Surface(
            shape = CircleShape,
            color = colors.surface,
            shadowElevation = 2.dp,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GlyphButton(HomeGlyph.Previous, "Previous month", onPreviousMonth)
                TextButton(onClick = onChooseMonth) {
                    HomeIcon(HomeGlyph.Calendar, colors.onSurface, Modifier.size(18.dp))
                    Text(
                        text = monthLabel,
                        modifier = Modifier.padding(start = 9.dp),
                        color = colors.onSurface,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                GlyphButton(HomeGlyph.Next, "Next month", onNextMonth)
            }
        }
    }
}

@Composable
internal fun MonthPickerDialog(
    selected: TransactionMonth,
    monthNames: Array<String>,
    onDismiss: () -> Unit,
    onSelect: (TransactionMonth) -> Unit,
) {
    var displayedYear by rememberSaveable { mutableStateOf(selected.year) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose month") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = { displayedYear-- }) { Text("Previous") }
                    Text(displayedYear.toString(), style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = { displayedYear++ }) { Text("Next") }
                }
                (1..12).chunked(3).forEach { months ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        months.forEach { month ->
                            val choice = TransactionMonth(displayedYear, month)
                            FilterChip(
                                selected = choice == selected,
                                onClick = { onSelect(choice) },
                                label = { Text(monthNames[month - 1]) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
