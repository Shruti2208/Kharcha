package com.example.kharcha.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import java.math.BigInteger

internal fun List<HomeExpense>.totalInPaise(): BigInteger =
    fold(BigInteger.ZERO) { total, expense -> total + BigInteger.valueOf(expense.amountInPaise) }

@Composable
internal fun HomeExpenseList(
    month: HomeMonth,
    expenses: List<HomeExpense>,
    category: String?,
    dateLabels: HomeDateLabels,
    currencyFormat: ExpenseCurrency,
    onEditExpense: (Int) -> Unit,
    onDeleteExpense: (Int) -> Unit,
    bottomContentPadding: Dp = 68.dp,
    titleQuery: String = "",
) {
    val query = titleQuery.trim()
    val groups = remember(expenses, category, query) {
        expenses.filter { expense ->
            (category == null || expense.category?.storageKey == category) &&
                expense.title.contains(query, ignoreCase = true)
        }
            .groupBy { it.dayOfMonth }
            .toSortedMap(compareByDescending<Int> { it })
            .entries.toList()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = bottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (groups.isEmpty()) {
            item {
                Text(
                    text = when {
                        expenses.isEmpty() -> "No expenses for this month."
                        query.isNotEmpty() -> stringResource(R.string.home_no_search_results)
                        else -> "No expenses in this category."
                    },
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        } else {
            items(groups, key = { (day, _) -> "${month.year}-${month.month}-$day" }) { (day, dailyExpenses) ->
                ExpenseGroup(
                    dateLabel = dateLabels.dayLabel(month, day),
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
    expenses: List<HomeExpense>,
    currencyFormat: ExpenseCurrency,
    onEditExpense: (Int) -> Unit,
    onDeleteExpense: (Int) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        shadowElevation = 1.dp,
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().background(colors.secondaryContainer)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = dateLabel,
                    modifier = Modifier.weight(1f).semantics { heading() },
                    color = colors.onSecondaryContainer,
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    text = currencyFormat.format(expenses.totalInPaise()),
                    color = colors.onSecondaryContainer,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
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
    expense: HomeExpense,
    currencyFormat: ExpenseCurrency,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(
            modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                .clickable(onClickLabel = "Edit expense", role = Role.Button, onClick = onEdit)
                .padding(horizontal = 12.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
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
            }
            Text(
                currencyFormat.format(expense.amountInPaise),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier.semantics { contentDescription = "Delete ${expense.title}" },
        ) {
            HomeIcon(HomeGlyph.Delete, colors.error, Modifier.size(18.dp))
        }
    }
}

@Composable
internal fun MonthlyTotal(monthLabel: String, formattedTotal: String) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(start = 26.dp, end = 14.dp),
            shape = RoundedCornerShape(16.dp),
            color = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
            shadowElevation = 2.dp,
        ) {
            Row(
                modifier = Modifier.padding(start = 22.dp, end = 13.dp, top = 9.dp, bottom = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Total ($monthLabel)",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(formattedTotal, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
        BotanicalSprig(Modifier.align(Alignment.BottomStart).size(44.dp, 46.dp))
    }
}
