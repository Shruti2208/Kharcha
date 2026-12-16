package com.example.kharcha.ui.transactions

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.kharcha.R
import com.example.kharcha.money.ExpenseCurrency
import com.example.kharcha.ui.common.StrokeIcon
import com.example.kharcha.ui.common.announceChanges
import java.math.BigInteger

private const val TRASH_ICON_PATH = "M3 6h18 M9 6V3h6v3 M6 6l1 15h10l1-15 M10 10v7 M14 10v7"

internal fun List<TransactionExpense>.totalInPaise(): BigInteger =
    fold(BigInteger.ZERO) { total, expense -> total + BigInteger.valueOf(expense.amountInPaise) }

@Composable
internal fun ExpenseList(
    expenses: List<TransactionExpense>,
    dateLabels: TransactionDateLabels,
    currencyFormat: ExpenseCurrency,
    onEditExpense: (Int) -> Unit,
    onDeleteExpense: (Int) -> Unit,
    bottomContentPadding: Dp = 68.dp,
    @StringRes emptyMessage: Int = R.string.transactions_no_month_expenses,
    showMatchCount: Boolean = false,
    header: (@Composable () -> Unit)? = null,
) {
    val groups = remember(expenses) {
        expenses.groupBy { it.expenseEpochDay }
            .toSortedMap(compareByDescending<Long> { it })
            .entries.toList()
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 6.dp, bottom = bottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (header != null) item(key = "transaction-list-header") { header() }
        if (showMatchCount) {
            item(key = "transaction-search-result-count") {
                Text(
                    text = if (expenses.isEmpty()) stringResource(emptyMessage)
                    else pluralStringResource(R.plurals.home_search_result_count, expenses.size, expenses.size),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp).announceChanges(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        if (groups.isEmpty() && !showMatchCount) {
            item {
                Text(
                    text = stringResource(emptyMessage),
                    modifier = Modifier.padding(horizontal = 30.dp, vertical = 16.dp).announceChanges(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        } else {
            items(groups, key = { (day, _) -> day }) { (day, dailyExpenses) ->
                ExpenseGroup(
                    dateLabel = dateLabels.dayLabel(day),
                    expenses = dailyExpenses,
                    currencyFormat = currencyFormat,
                    onEditExpense = onEditExpense,
                    onDeleteExpense = onDeleteExpense,
                )
            }
        }
    }
}

@Composable
private fun ExpenseGroup(
    dateLabel: String,
    expenses: List<TransactionExpense>,
    currencyFormat: ExpenseCurrency,
    onEditExpense: (Int) -> Unit,
    onDeleteExpense: (Int) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val largeText = LocalDensity.current.fontScale >= 1.3f
    val formattedTotal = currencyFormat.format(expenses.totalInPaise())
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        shadowElevation = 1.dp,
    ) {
        Column {
            val headerModifier = Modifier.fillMaxWidth().background(colors.secondaryContainer)
                .padding(horizontal = 12.dp, vertical = 5.dp)
            val date: @Composable (Modifier) -> Unit = { modifier ->
                Text(
                    text = dateLabel,
                    modifier = modifier.semantics { heading() },
                    color = colors.onSecondaryContainer,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            val total: @Composable () -> Unit = {
                Text(
                    text = formattedTotal,
                    color = colors.onSecondaryContainer,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            if (largeText) {
                Column(headerModifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    date(Modifier)
                    total()
                }
            } else {
                Row(
                    modifier = headerModifier,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    date(Modifier.weight(1f))
                    total()
                }
            }
            expenses.forEachIndexed { index, expense ->
                if (index > 0) {
                    HorizontalDivider(Modifier.padding(horizontal = 12.dp), color = colors.outlineVariant)
                }
                ExpenseRow(
                    expense = expense,
                    currencyFormat = currencyFormat,
                    onEdit = { onEditExpense(expense.id) },
                    onDelete = { onDeleteExpense(expense.id) },
                )
            }
        }
    }
}

@Composable
private fun ExpenseRow(
    expense: TransactionExpense,
    currencyFormat: ExpenseCurrency,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val largeText = LocalDensity.current.fontScale >= 1.3f
    val editLabel = stringResource(R.string.accessibility_edit_expense)
    val deleteLabel = stringResource(R.string.accessibility_delete_expense, expense.title)
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(
            modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                .clickable(onClickLabel = editLabel, role = Role.Button, onClick = onEdit)
                .padding(horizontal = 12.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val amount: @Composable () -> Unit = {
                Text(
                    currencyFormat.format(expense.amountInPaise),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    expense.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    expense.category?.name ?: "Uncategorized",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
                if (largeText) amount()
            }
            if (!largeText) amount()
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier.semantics { contentDescription = deleteLabel },
        ) {
            StrokeIcon(TRASH_ICON_PATH, colors.error, Modifier.size(18.dp))
        }
    }
}
