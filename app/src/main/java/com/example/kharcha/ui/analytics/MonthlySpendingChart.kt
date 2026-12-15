package com.example.kharcha.ui.analytics

import android.icu.text.CompactDecimalFormat
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.kharcha.data.model.MonthlyTotal
import com.example.kharcha.money.ExpenseCurrency
import ir.ehsannarmani.compose_charts.ColumnChart
import ir.ehsannarmani.compose_charts.models.BarProperties
import ir.ehsannarmani.compose_charts.models.Bars
import ir.ehsannarmani.compose_charts.models.HorizontalIndicatorProperties
import ir.ehsannarmani.compose_charts.models.IndicatorCount
import ir.ehsannarmani.compose_charts.models.LabelHelperProperties
import ir.ehsannarmani.compose_charts.models.LabelProperties
import ir.ehsannarmani.compose_charts.models.PopupProperties
import java.text.DateFormatSymbols
import kotlin.math.pow

@Composable
internal fun MonthlySpendingChart(months: List<MonthlyTotal>, monthNames: DateFormatSymbols) {
    val colors = MaterialTheme.colorScheme
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = colors.onSurfaceVariant)
    val currency = ExpenseCurrency.Default
    val locale = LocalConfiguration.current.locales[0]
    val compactNumbers = remember(locale) {
        CompactDecimalFormat.getInstance(locale, CompactDecimalFormat.CompactStyle.SHORT)
    }
    val paisePerUnit = 10.0.pow(currency.fractionDigits)
    val bars = remember(months, monthNames, colors.primary, colors.secondary) {
        months.mapIndexed { index, month ->
            Bars(
                label = monthNames.shortMonths[month.month - 1],
                values = listOf(
                    Bars.Data(
                        value = month.totalInPaise.toDouble() / paisePerUnit,
                        color = SolidColor(if (index == months.lastIndex) colors.primary else colors.secondary),
                    ),
                ),
            )
        }
    }
    val summary = months.joinToString { month ->
        "${monthNames.months[month.month - 1]} ${month.year}, ${currency.format(month.totalInPaise)}"
    }

    ColumnChart(
        modifier = Modifier.fillMaxWidth().height(208.dp).semantics { contentDescription = summary },
        data = bars,
        barProperties = BarProperties(
            thickness = 18.dp,
            cornerRadius = Bars.Data.Radius.Rectangle(topLeft = 5.dp, topRight = 5.dp),
        ),
        labelProperties = LabelProperties(enabled = true, textStyle = labelStyle),
        labelHelperProperties = LabelHelperProperties(enabled = false),
        indicatorProperties = HorizontalIndicatorProperties(
            textStyle = labelStyle,
            count = IndicatorCount.CountBased(4),
            contentBuilder = { "${currency.symbol}${compactNumbers.format(it)}" },
        ),
        popupProperties = PopupProperties(
            containerColor = colors.inverseSurface,
            textStyle = labelStyle.copy(color = colors.inverseOnSurface),
            contentBuilder = { popup ->
                currency.format(months[popup.dataIndex].totalInPaise)
            },
        ),
        // A positive range still gives the chart a baseline when all six months are empty.
        maxValue = maxOf(1.0, bars.maxOf { it.values.single().value } * 1.15),
        minValue = minOf(0.0, bars.minOf { it.values.single().value }),
    )
}
