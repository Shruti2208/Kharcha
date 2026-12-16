package com.example.kharcha.ui.common

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

internal fun todayForDatePicker(): Long {
    val today = Calendar.getInstance()
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis
}

internal fun expenseDateLabel(dateMillis: Long, locale: Locale): String =
    SimpleDateFormat("dd MMM yyyy", locale).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(dateMillis))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ExpenseDatePicker(
    selectedDate: Long,
    onDismiss: () -> Unit,
    onSelect: (Long) -> Unit,
) {
    val state = rememberDatePickerState(initialSelectedDateMillis = selectedDate)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { state.selectedDateMillis?.let(onSelect) },
                enabled = state.selectedDateMillis != null,
            ) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    ) {
        DatePicker(state = state)
    }
}
