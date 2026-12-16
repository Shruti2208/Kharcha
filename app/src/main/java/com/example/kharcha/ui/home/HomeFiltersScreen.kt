package com.example.kharcha.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.kharcha.R
import com.example.kharcha.money.ExpenseCurrency
import com.example.kharcha.ui.common.ExpensePageHeader
import com.example.kharcha.ui.common.announceChanges

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HomeFiltersScreen(
    filters: HomeExpenseFilters,
    onApply: (HomeExpenseFilters) -> Unit,
    onReset: () -> Unit,
    onBack: () -> Unit,
    onOpenCategories: () -> Unit,
) {
    val locale = LocalConfiguration.current.locales[0]
    val currency = ExpenseCurrency.Default
    var minimum by rememberSaveable {
        mutableStateOf(filters.minimumInPaise?.let { currency.formatForInput(it, locale) }.orEmpty())
    }
    var maximum by rememberSaveable {
        mutableStateOf(filters.maximumInPaise?.let { currency.formatForInput(it, locale) }.orEmpty())
    }
    var onlyWithPhoto by rememberSaveable { mutableStateOf(filters.onlyWithPhoto) }
    var startDay by rememberSaveable { mutableStateOf(filters.startEpochDay) }
    var endDay by rememberSaveable { mutableStateOf(filters.endEpochDay) }
    val lower = remember(minimum, locale) { currency.parseNonnegativeMinorUnits(minimum, locale) }
    val upper = remember(maximum, locale) { currency.parseNonnegativeMinorUnits(maximum, locale) }
    val invalidAmount = stringResource(R.string.home_filter_amount_invalid)
    val minimumError = if (minimum.isNotBlank() && lower == null) invalidAmount else null
    val maximumError = when {
        maximum.isNotBlank() && upper == null -> invalidAmount
        lower != null && upper != null && lower > upper -> stringResource(R.string.home_filter_amount_order)
        else -> null
    }
    val keyboardType = if (currency.fractionDigits == 0) KeyboardType.Number else KeyboardType.Decimal
    val start = startDay
    val end = endDay
    val invalidDates = start != null && end != null && start > end
    val colors = MaterialTheme.colorScheme

    Column(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(colors.secondaryContainer, colors.background)),
        ).imePadding(),
    ) {
        ExpensePageHeader(stringResource(R.string.home_more_filters), onBack)
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            HomeDateRangeFields(
                startDay = start,
                endDay = end,
                onStartChange = { startDay = it },
                onEndChange = { endDay = it },
                invalidRange = invalidDates,
                locale = locale,
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.home_filter_amount_range),
                        modifier = Modifier.semantics { heading() },
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(R.string.home_filter_amount_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                AmountBoundField(
                    label = stringResource(R.string.home_filter_minimum_amount),
                    value = minimum,
                    onValueChange = { minimum = it },
                    symbol = currency.symbol,
                    errorMessage = minimumError,
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Next),
                )
                AmountBoundField(
                    label = stringResource(R.string.home_filter_maximum_amount),
                    value = maximum,
                    onValueChange = { maximum = it },
                    symbol = currency.symbol,
                    errorMessage = maximumError,
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Done),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(
                        value = onlyWithPhoto,
                        role = Role.Switch,
                        onValueChange = { onlyWithPhoto = it },
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.home_filter_photo_attached),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Switch(checked = onlyWithPhoto, onCheckedChange = null)
                }
                TextButton(onClick = onOpenCategories) { Text(stringResource(R.string.categories_manage)) }
            }
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        ) {
            TextButton(
                onClick = onReset,
                enabled = filters.isActive || minimum.isNotEmpty() || maximum.isNotEmpty() ||
                    onlyWithPhoto || start != null || end != null,
            ) {
                Text(stringResource(R.string.home_filter_reset))
            }
            Button(
                onClick = { onApply(HomeExpenseFilters(lower, upper, onlyWithPhoto, start, end)) },
                enabled = minimumError == null && maximumError == null && !invalidDates,
            ) {
                Text(stringResource(R.string.home_filter_apply))
            }
        }
    }
}

@Composable
private fun AmountBoundField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    symbol: String,
    errorMessage: String?,
    keyboardOptions: KeyboardOptions,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().semantics { if (errorMessage != null) error(errorMessage) },
        label = { Text(label) },
        prefix = { Text(symbol) },
        singleLine = true,
        keyboardOptions = keyboardOptions,
        isError = errorMessage != null,
        supportingText = if (errorMessage == null) null else {
            { Text(errorMessage, modifier = Modifier.announceChanges()) }
        },
    )
}
