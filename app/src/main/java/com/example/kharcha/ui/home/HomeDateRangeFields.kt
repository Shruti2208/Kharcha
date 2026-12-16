package com.example.kharcha.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.example.kharcha.R
import com.example.kharcha.ui.common.ExpenseDatePicker
import com.example.kharcha.ui.common.announceChanges
import com.example.kharcha.ui.common.expenseDateLabel
import com.example.kharcha.ui.common.todayForDatePicker
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
internal fun HomeDateRangeFields(
    startDay: Long?,
    endDay: Long?,
    onStartChange: (Long?) -> Unit,
    onEndChange: (Long?) -> Unit,
    invalidRange: Boolean,
    locale: Locale,
) {
    var pickingStart by rememberSaveable { mutableStateOf<Boolean?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(R.string.home_filter_date_range),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(R.string.home_filter_date_hint),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        DateBound(
            label = stringResource(R.string.home_filter_start_date),
            clearLabel = stringResource(R.string.home_filter_clear_start_date),
            day = startDay,
            locale = locale,
            onChoose = { pickingStart = true },
            onClear = { onStartChange(null) },
        )
        DateBound(
            label = stringResource(R.string.home_filter_end_date),
            clearLabel = stringResource(R.string.home_filter_clear_end_date),
            day = endDay,
            locale = locale,
            onChoose = { pickingStart = false },
            onClear = { onEndChange(null) },
        )
        if (invalidRange) {
            Text(
                text = stringResource(R.string.home_filter_date_order),
                modifier = Modifier.announceChanges(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
    pickingStart?.let { chooseStart ->
        val initial = if (chooseStart) startDay ?: endDay else endDay ?: startDay
        ExpenseDatePicker(
            selectedDate = initial?.let(TimeUnit.DAYS::toMillis) ?: todayForDatePicker(),
            onDismiss = { pickingStart = null },
            onSelect = { millis ->
                val day = TimeUnit.MILLISECONDS.toDays(millis)
                if (chooseStart) onStartChange(day) else onEndChange(day)
                pickingStart = null
            },
        )
    }
}

@Composable
private fun DateBound(
    label: String,
    clearLabel: String,
    day: Long?,
    locale: Locale,
    onChoose: () -> Unit,
    onClear: () -> Unit,
) {
    val value = day?.let { expenseDateLabel(TimeUnit.DAYS.toMillis(it), locale) }
        ?: stringResource(R.string.home_filter_unset_date)
    OutlinedButton(onClick = onChoose, modifier = Modifier.fillMaxWidth()) {
        Text("$label · $value")
    }
    if (day != null) TextButton(onClick = onClear) { Text(clearLabel) }
}
