package com.example.kharcha.ui.addexpense

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kharcha.R
import com.example.kharcha.money.ExpenseCurrency
import com.example.kharcha.data.model.ExpenseCategory
import com.example.kharcha.data.model.SavedExpense
import com.example.kharcha.ui.theme.DeepRose
import com.example.kharcha.ui.theme.KharchaTheme
import java.util.concurrent.TimeUnit

@Composable
fun AddExpenseScreen(
    viewModel: AddExpenseViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val saveState by viewModel.saveState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val categorySaveState by viewModel.categorySaveState.collectAsStateWithLifecycle()
    val photoState by viewModel.photoState.collectAsStateWithLifecycle()
    val returnHome by rememberUpdatedState(onBack)

    BackHandler(enabled = saveState == ExpenseSaveState.Saving) {}
    // Return to Home only after Room has confirmed the save.
    LaunchedEffect(saveState) {
        if (saveState == ExpenseSaveState.Saved) returnHome()
    }

    when (val state = formState) {
        is ExpenseFormState.Ready -> AddExpenseForm(
            onBack = {
                if (viewModel.saveState.value != ExpenseSaveState.Saving) onBack()
            },
            onSave = viewModel::saveExpense,
            saveState = saveState,
            modifier = modifier,
            expense = state.expense,
            categories = categories,
            categorySaveState = categorySaveState,
            onAddCategory = viewModel::addCategory,
            onResetCategorySave = viewModel::resetCategorySave,
            photoState = photoState,
            onPickPhoto = viewModel::pickPhoto,
            onRemovePhoto = viewModel::removePhoto,
        )
        else -> Column(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            AddExpenseHeader(if (viewModel.isEditing) "Edit Expense" else "Add Expense", onBack, backEnabled = true)
            Box(Modifier.weight(1f).fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                if (state == ExpenseFormState.Loading) {
                    CircularProgressIndicator()
                } else {
                    Text("Couldn’t open this expense.", color = MaterialTheme.colorScheme.onBackground)
                }
            }
        }
    }
}

@Composable
private fun AddExpenseForm(
    onBack: () -> Unit,
    onSave: (title: String, amountInPaise: Long, categoryKey: String, dateMillis: Long) -> Unit,
    saveState: ExpenseSaveState,
    modifier: Modifier = Modifier,
    expense: SavedExpense? = null,
    categories: List<ExpenseCategory> = ExpenseCategory.defaults,
    categorySaveState: CategorySaveState = CategorySaveState.Idle,
    onAddCategory: (String) -> Unit = {},
    onResetCategorySave: () -> Unit = {},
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
    var showCategoryDialog by rememberSaveable { mutableStateOf(false) }
    var showErrors by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(categorySaveState) {
        if (categorySaveState is CategorySaveState.Saved) {
            categoryKey = categorySaveState.categoryKey
            showCategoryDialog = false
            onResetCategorySave()
        }
    }

    val colors = MaterialTheme.colorScheme
    val amountInPaise = remember(amount, locale) { currency.parsePositiveMinorUnits(amount, locale) }
    val validTitle = title.isNotBlank()
    val validCategory = categories.any { it.storageKey == categoryKey }
    val canEdit = saveState == ExpenseSaveState.Idle || saveState == ExpenseSaveState.Failed

    Column(
        modifier = modifier.fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(colors.secondaryContainer, colors.background, colors.surfaceContainer)),
            )
            .imePadding(),
    ) {
        AddExpenseHeader(if (expense == null) "Add Expense" else "Edit Expense", onBack, backEnabled = canEdit)
        Box(Modifier.weight(1f).fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp).padding(top = 4.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ExpenseFieldLabel("Amount")
                    ExpenseTextField(
                        label = "Amount",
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
                    ExpenseFieldLabel("Title")
                    ExpenseTextField(
                        label = "Title",
                        value = title,
                        onValueChange = { title = it },
                        placeholder = "e.g. Gift for Mom, Salon, Groceries",
                        enabled = canEdit,
                        errorMessage = if (showErrors && !validTitle) "Enter a title." else null,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ExpenseFieldLabel("Category")
                        TextButton(onClick = { showCategoryDialog = true }, enabled = canEdit) {
                            Text("Add category")
                        }
                    }
                    ExpenseCategoryTiles(
                        categories = categories,
                        selectedKey = categoryKey,
                        onSelect = { categoryKey = it.storageKey },
                        enabled = canEdit,
                    )
                    if (showErrors && !validCategory) {
                        Text("Choose a category.", color = colors.error, style = MaterialTheme.typography.bodySmall)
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
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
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

    if (showCategoryDialog) {
        AddCategoryDialog(
            saveState = categorySaveState,
            onSave = onAddCategory,
            onNameChanged = onResetCategorySave,
            onDismiss = {
                showCategoryDialog = false
                onResetCategorySave()
            },
        )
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

@Composable
private fun AddExpenseHeader(title: String, onBack: () -> Unit, backEnabled: Boolean) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.fillMaxWidth().heightIn(min = 64.dp)) {
        Image(
            painter = painterResource(R.drawable.expense_floral_sprig),
            contentDescription = null,
            modifier = Modifier.align(Alignment.CenterEnd).size(width = 100.dp, height = 56.dp),
        )
        Row(
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 4.dp, end = 88.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, enabled = backEnabled) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = "Back",
                    tint = colors.onBackground,
                )
            }
            Text(
                text = title,
                modifier = Modifier.semantics { heading() },
                color = colors.onBackground,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineSmall,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 820)
@Composable
private fun AddExpenseScreenPreview() {
    KharchaTheme {
        AddExpenseForm(onBack = {}, onSave = { _, _, _, _ -> }, saveState = ExpenseSaveState.Idle)
    }
}
