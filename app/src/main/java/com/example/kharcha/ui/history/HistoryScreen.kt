package com.example.kharcha.ui.history

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kharcha.R
import com.example.kharcha.data.model.MonthSummary
import com.example.kharcha.ui.theme.KharchaTheme
import java.math.BigInteger
import java.text.DateFormatSymbols

@Composable
internal fun HistoryScreen(
    uiState: HistoryUiState,
    onBack: () -> Unit,
    onOpenMonth: (MonthSummary) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(colors.secondaryContainer, colors.background)),
        ),
    ) {
        HistoryHeader(onBack)
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (uiState) {
                HistoryUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                HistoryUiState.LoadFailed -> HistoryMessage(
                    message = "Couldn’t load expense history.",
                    modifier = Modifier.align(Alignment.Center),
                )
                is HistoryUiState.Loaded -> {
                    if (uiState.months.isEmpty()) {
                        HistoryMessage("No past expenses yet.", Modifier.align(Alignment.Center))
                    } else {
                        HistoryMonthList(uiState.months, onOpenMonth)
                    }
                }
            }
        }
    }
}

@Composable
internal fun HistoryHeader(onBack: () -> Unit, title: String = "History") {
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
            IconButton(onClick = onBack) {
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

@Composable
private fun HistoryMonthList(months: List<MonthSummary>, onOpenMonth: (MonthSummary) -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    val monthNames = remember(locale) { DateFormatSymbols.getInstance(locale).shortMonths }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(months, key = { "${it.year}-${it.month}" }) { summary ->
            val name = summary.month.toIntOrNull()?.let { monthNames.getOrNull(it - 1) }
                ?: summary.month
            HistoryMonthCard(
                monthLabel = "$name ${summary.year}",
                summary = summary,
                onClick = { onOpenMonth(summary) },
            )
        }
    }
}

@Composable
private fun HistoryMessage(message: String, modifier: Modifier = Modifier) {
    Text(
        text = message,
        modifier = modifier.padding(20.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 820)
@Composable
private fun HistoryScreenPreview() {
    KharchaTheme {
        HistoryScreen(
            uiState = HistoryUiState.Loaded(
                listOf(
                    MonthSummary("2026", "11", BigInteger.valueOf(15_000), 2),
                    MonthSummary("2026", "10", BigInteger.valueOf(8_500), 1),
                ),
            ),
            onBack = {},
            onOpenMonth = {},
        )
    }
}
