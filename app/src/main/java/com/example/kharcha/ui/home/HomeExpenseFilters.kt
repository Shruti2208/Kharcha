package com.example.kharcha.ui.home

import androidx.compose.runtime.saveable.mapSaver
import com.example.kharcha.ui.transactions.TransactionExpense

internal data class HomeExpenseFilters(
    val minimumInPaise: Long? = null,
    val maximumInPaise: Long? = null,
    val onlyWithPhoto: Boolean = false,
    val startEpochDay: Long? = null,
    val endEpochDay: Long? = null,
) {
    val hasDateRange: Boolean
        get() = startEpochDay != null || endEpochDay != null

    val isActive: Boolean
        get() = minimumInPaise != null || maximumInPaise != null || onlyWithPhoto || hasDateRange

    fun includesDate(epochDay: Long): Boolean =
        (startEpochDay == null || epochDay >= startEpochDay) &&
            (endEpochDay == null || epochDay <= endEpochDay)

    companion object {
        val Saver = mapSaver<HomeExpenseFilters>(
            save = {
                mapOf(
                    "minimum" to it.minimumInPaise,
                    "maximum" to it.maximumInPaise,
                    "photo" to it.onlyWithPhoto,
                    "startDay" to it.startEpochDay,
                    "endDay" to it.endEpochDay,
                )
            },
            restore = {
                HomeExpenseFilters(
                    minimumInPaise = it["minimum"] as? Long,
                    maximumInPaise = it["maximum"] as? Long,
                    onlyWithPhoto = it["photo"] as? Boolean ?: false,
                    startEpochDay = it["startDay"] as? Long,
                    endEpochDay = it["endDay"] as? Long,
                )
            },
        )
    }
}

internal fun List<TransactionExpense>.matchingHomeFilters(
    category: String?,
    titleQuery: String,
    filters: HomeExpenseFilters,
): List<TransactionExpense> {
    val query = titleQuery.trim()
    return filter { expense ->
        (category == null || expense.category?.storageKey == category) &&
            expense.title.contains(query, ignoreCase = true) &&
            (filters.minimumInPaise == null || expense.amountInPaise >= filters.minimumInPaise) &&
            (filters.maximumInPaise == null || expense.amountInPaise <= filters.maximumInPaise) &&
            (!filters.onlyWithPhoto || expense.hasPhoto)
    }
}
