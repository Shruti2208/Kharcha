package com.example.kharcha.ui.addexpense

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kharcha.R
import com.example.kharcha.data.model.ExpenseCategory
import com.example.kharcha.data.model.SavedExpense
import com.example.kharcha.money.ExpenseCurrency
import com.example.kharcha.ui.common.ExpenseDatePicker
import com.example.kharcha.ui.common.ExpensePageHeader
import com.example.kharcha.ui.common.expenseDateLabel
import com.example.kharcha.ui.common.todayForDatePicker
import com.example.kharcha.ui.common.announceChanges
import com.example.kharcha.ui.theme.DeepRose
import java.util.concurrent.TimeUnit
import com.example.kharcha.ui.theme.KharchaTheme

@Composable
internal fun AddExpenseForm(
    onBack: () -> Unit,
    onSave: (title: String, amountInPaise: Long, categoryKey: String, dateMillis: Long) -> Unit,
    saveState: ExpenseSaveState,
    modifier: Modifier = Modifier,
    expense: SavedExpense? = null,
    categories: List<ExpenseCategory> = ExpenseCategory.defaults,
    photoState: ExpensePhotoState = ExpensePhotoState(),
    onPickPhoto: (Uri) -> Unit = {},
    onRemovePhoto: () -> Unit = {},
) {
    val locale = LocalConfiguration.current.locales[0]
    val currency = ExpenseCurrency.Default
    var amount by rememberSaveable(expense?.id) {
        mutableStateOf(expense?.let { currency.formatForInput(it.amountInPaise, locale) }.orEmpty())
    }
    var title by rememberSaveable(expense?.id) { mutableStateOf(expense?.title.orEmpty()) }
    var categoryKey by rememberSaveable(expense?.id) {
        mutableStateOf(expense?.categoryKey ?: ExpenseCategory.Sasural.storageKey)
    }
    var date by rememberSaveable(expense?.id) {
        mutableStateOf(expense?.let { TimeUnit.DAYS.toMillis(it.expenseEpochDay) } ?: todayForDatePicker())
    }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showErrors by rememberSaveable { mutableStateOf(false) }

    val colors = MaterialTheme.colorScheme
    val amountInPaise = remember(amount, locale) { currency.parsePositiveMinorUnits(amount, locale) }
    val validTitle = title.isNotBlank()
    val selectableCategories = categories.filter { !it.archived || it.storageKey == expense?.categoryKey }
    val validCategory = selectableCategories.any { it.storageKey == categoryKey }
    val canEdit = saveState == ExpenseSaveState.Idle || saveState == ExpenseSaveState.Failed

    Column(
        modifier = modifier.fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(colors.secondaryContainer, colors.background, colors.surfaceContainer)),
            )
            .imePadding(),
    ) {
        ExpensePageHeader(if (expense == null) "Add Expense" else "Edit Expense", onBack, backEnabled = canEdit)
        Box(Modifier.weight(1f).fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp).padding(top = 4.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ExpenseTextField(
                        label = stringResource(R.string.expense_amount_required),
                        value = amount,
                        onValueChange = { amount = it },
                        placeholder = "0",
                        enabled = canEdit,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (currency.fractionDigits == 0) KeyboardType.Number else KeyboardType.Decimal,
                            imeAction = ImeAction.Next,
                        ),
                        prefix = { Text(currency.symbol, modifier = Modifier.padding(end = 8.dp)) },
                        errorMessage = if (showErrors && amountInPaise == null) {
                            when (currency.fractionDigits) {
                                0 -> "Enter a positive whole amount."
                                1 -> "Enter a positive amount with up to 1 decimal place."
                                else -> "Enter a positive amount with up to ${currency.fractionDigits} decimal places."
                            }
                        } else {
                            null
                        },
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ExpenseTextField(
                        label = stringResource(R.string.expense_title_required),
                        value = title,
                        onValueChange = { title = it },
                        placeholder = "e.g. Gift for Mom, Salon, Groceries",
                        enabled = canEdit,
                        errorMessage = if (showErrors && !validTitle) "Enter a title." else null,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ExpenseFieldLabel("Category")
                    ExpenseCategoryTiles(
                        categories = selectableCategories,
                        selectedKey = categoryKey,
                        onSelect = { categoryKey = it.storageKey },
                        enabled = canEdit,
                    )
                    if (showErrors && !validCategory) {
                        Text(
                            text = "Choose a category.",
                            modifier = Modifier.announceChanges(),
                            color = colors.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ExpenseFieldLabel("Date")
                    ExpenseDateField(
                        dateLabel = expenseDateLabel(date, locale),
                        onClick = { showDatePicker = true },
                        enabled = canEdit,
                    )
                }
                ExpensePhotoField(
                    state = photoState,
                    onPickPhoto = onPickPhoto,
                    onRemovePhoto = onRemovePhoto,
                    enabled = canEdit,
                )
                Image(
                    painter = painterResource(R.drawable.expense_journal_illustration),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(104.dp),
                )
            }
        }
        if (saveState == ExpenseSaveState.Failed) {
            Text(
                text = "Couldn’t save the expense. Try again.",
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).announceChanges(),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.error,
            )
        }
        Button(
            onClick = {
                showErrors = true
                if (amountInPaise != null && validTitle && validCategory) {
                    onSave(title, amountInPaise, categoryKey, date)
                }
            },
            enabled = canEdit && !photoState.loading,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
                .heightIn(min = 50.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DeepRose, contentColor = Color.White),
        ) {
            Text(
                text = when {
                    saveState == ExpenseSaveState.Saving -> "Saving…"
                    expense != null -> "Save Changes"
                    else -> "Save Expense"
                },
                fontWeight = FontWeight.SemiBold,
            )
        }
    }

    if (showDatePicker) {
        ExpenseDatePicker(
            selectedDate = date,
            onDismiss = { showDatePicker = false },
            onSelect = {
                date = it
                showDatePicker = false
            },
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 820)
@Composable
private fun AddExpenseFormPreview() {
    KharchaTheme {
        AddExpenseForm(onBack = {}, onSave = { _, _, _, _ -> }, saveState = ExpenseSaveState.Idle)
    }
}
