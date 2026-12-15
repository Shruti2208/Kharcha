package com.example.kharcha.ui.analytics

import com.example.kharcha.data.model.CategoryTotal
import com.example.kharcha.data.model.MonthlyTotal

internal sealed interface AnalyticsUiState {
    data object Loading : AnalyticsUiState
    data class Loaded(
        val categoryTotals: List<CategoryTotal>,
        val monthlyTrend: List<MonthlyTotal>,
    ) : AnalyticsUiState
    data object LoadFailed : AnalyticsUiState
}
