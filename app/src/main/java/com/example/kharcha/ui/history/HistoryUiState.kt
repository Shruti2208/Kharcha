package com.example.kharcha.ui.history

import com.example.kharcha.data.model.MonthSummary

internal sealed interface HistoryUiState {
    data object Loading : HistoryUiState
    data class Loaded(val months: List<MonthSummary>) : HistoryUiState
    data object LoadFailed : HistoryUiState
}
