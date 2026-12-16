package com.example.kharcha.ui.analytics

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.kharcha.R
import com.example.kharcha.ui.common.ExpensePageHeader
import com.example.kharcha.ui.common.LabeledProgressIndicator
import com.example.kharcha.ui.common.announceChanges
import java.text.DateFormatSymbols

@Composable
internal fun AnalyticsScreen(
    uiState: AnalyticsUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(colors.secondaryContainer, colors.background)),
        ),
    ) {
        ExpensePageHeader(title = "Analytics", onBack = onBack)
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            when (uiState) {
                AnalyticsUiState.Loading -> LabeledProgressIndicator(stringResource(R.string.accessibility_loading_analytics))
                AnalyticsUiState.LoadFailed -> Text(
                    text = "Couldn’t load spending analytics.",
                    modifier = Modifier.padding(16.dp).announceChanges(),
                    textAlign = TextAlign.Center,
                    color = colors.onSurfaceVariant,
                )
                is AnalyticsUiState.Loaded -> AnalyticsContent(uiState)
            }
        }
    }
}

@Composable
private fun AnalyticsContent(state: AnalyticsUiState.Loaded) {
    val locale = LocalConfiguration.current.locales[0]
    val monthNames = remember(locale) { DateFormatSymbols.getInstance(locale) }
    val reportingMonth = state.monthlyTrend.last()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AnalyticsCard(
            title = "Spending by category",
            subtitle = "${monthNames.months[reportingMonth.month - 1]} ${reportingMonth.year}",
        ) {
            CategoryDonutChart(state.categoryTotals, state.categories)
        }
        AnalyticsCard(title = "Monthly spending", subtitle = "Last six months") {
            MonthlySpendingChart(state.monthlyTrend, monthNames)
        }
    }
}

@Composable
private fun AnalyticsCard(title: String, subtitle: String, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
            content()
        }
    }
}
