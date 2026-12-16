package com.example.kharcha.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kharcha.R
import com.example.kharcha.ui.common.BotanicalSprig
import com.example.kharcha.ui.common.announceChanges
import com.example.kharcha.ui.transactions.TransactionDateLabels
import com.example.kharcha.ui.transactions.TransactionMonth

@Composable
internal fun HomeMonthSelector(
    monthLabel: String,
    fullMonthLabel: String,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onChooseMonth: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val chooseMonth = stringResource(R.string.home_choose_month_description, fullMonthLabel)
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
                GlyphButton(HomeGlyph.Previous, stringResource(R.string.home_previous_month), onPreviousMonth)
                TextButton(
                    onClick = onChooseMonth,
                    modifier = Modifier.weight(1f, fill = false).heightIn(min = 48.dp)
                        .semantics { contentDescription = chooseMonth },
                ) {
                    HomeIcon(HomeGlyph.Calendar, colors.onSurface, Modifier.size(18.dp))
                    Text(
                        text = monthLabel,
                        modifier = Modifier.padding(start = 9.dp).clearAndSetSemantics {},
                        color = colors.onSurface,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                GlyphButton(HomeGlyph.Next, stringResource(R.string.home_next_month), onNextMonth)
            }
        }
    }
}

@Composable
internal fun MonthPickerDialog(
    selected: TransactionMonth,
    dateLabels: TransactionDateLabels,
    onDismiss: () -> Unit,
    onSelect: (TransactionMonth) -> Unit,
) {
    var displayedYear by rememberSaveable { mutableStateOf(selected.year) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.home_choose_month)) },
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
                    GlyphButton(HomeGlyph.Previous, stringResource(R.string.home_previous_year)) { displayedYear-- }
                    Text(
                        displayedYear.toString(),
                        modifier = Modifier.announceChanges(),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    GlyphButton(HomeGlyph.Next, stringResource(R.string.home_next_year)) { displayedYear++ }
                }
                Column(Modifier.selectableGroup()) {
                    (1..12).chunked(3).forEach { months ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            months.forEach { month ->
                                val choice = TransactionMonth(displayedYear, month)
                                val description = dateLabels.fullMonthLabel(choice)
                                FilterChip(
                                    selected = choice == selected,
                                    onClick = { onSelect(choice) },
                                    label = {
                                        Text(dateLabels.shortMonths[month - 1], Modifier.clearAndSetSemantics {})
                                    },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                        .semantics { contentDescription = description },
                                )
                            }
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
