package com.example.kharcha.ui.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.kharcha.R
import com.example.kharcha.data.model.CategoryTotal
import com.example.kharcha.data.model.ExpenseCategory
import com.example.kharcha.money.ExpenseCurrency
import com.example.kharcha.ui.common.presentation
import ir.ehsannarmani.compose_charts.PieChart
import ir.ehsannarmani.compose_charts.models.LabelHelperProperties
import ir.ehsannarmani.compose_charts.models.Pie

@Composable
internal fun CategoryDonutChart(totals: List<CategoryTotal>, availableCategories: List<ExpenseCategory>) {
    val colors = MaterialTheme.colorScheme
    val unknownColor = colors.outline
    val categories = remember(totals, availableCategories, unknownColor) {
        val categoriesByKey = availableCategories.associateBy { it.storageKey }
        totals.filter { it.totalInPaise.signum() > 0 }.map { total ->
            val category = categoriesByKey[total.category]
            CategorySlice(
                total = total,
                label = category?.name ?: "Uncategorized",
                color = category?.presentation?.chartColor ?: unknownColor,
            )
        }
    }
    if (categories.isEmpty()) {
        Text(
            text = "No expenses this month.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
        return
    }

    val currency = ExpenseCurrency.Default
    val total = remember(categories) { categories.sumOf { it.total.totalInPaise } }
    val formattedTotal = currency.format(total)
    val largeText = LocalDensity.current.fontScale >= 1.3f
    // Charts use Double for geometry. The displayed amounts keep the original paise totals.
    val slices = remember(categories) {
        categories.map { Pie(label = it.label, data = it.total.totalInPaise.toDouble(), color = it.color) }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            PieChart(
                modifier = Modifier.size(196.dp).clearAndSetSemantics {},
                data = slices,
                startDegree = -90f,
                style = Pie.Style.Stroke(width = 26.dp),
                labelHelperProperties = LabelHelperProperties(enabled = false),
            )
            if (!largeText) {
                CategoryChartTotal(
                    formattedTotal,
                    Modifier.matchParentSize().padding(horizontal = 30.dp),
                )
            }
        }
        if (largeText) {
            CategoryChartTotal(formattedTotal, Modifier.fillMaxWidth())
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            categories.forEach { category ->
                Row(
                    modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(Modifier.size(10.dp).background(category.color, CircleShape))
                    val amount = currency.format(category.total.totalInPaise)
                    if (largeText) {
                        Column(Modifier.weight(1f)) {
                            Text(category.label, style = MaterialTheme.typography.bodyMedium)
                            Text(amount, style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        Text(category.label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        Text(amount, textAlign = TextAlign.End, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryChartTotal(amount: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(amount, textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
        Text(
            text = stringResource(R.string.analytics_total_spent),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private data class CategorySlice(val total: CategoryTotal, val label: String, val color: Color)
