package com.example.kharcha.ui.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.kharcha.R
import com.example.kharcha.data.model.MonthSummary
import com.example.kharcha.money.ExpenseCurrency

@Composable
internal fun HistoryMonthCard(monthLabel: String, summary: MonthSummary, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val count = summary.expenseCount
    val largeText = LocalDensity.current.fontScale >= 1.3f
    val openMonth = stringResource(R.string.accessibility_open_month)
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().semantics {
            role = Role.Button
            onClick(label = openMonth, action = null)
        },
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        shadowElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_calendar),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = colors.primary,
            )
            val total: @Composable (TextAlign) -> Unit = { alignment ->
                Text(
                    text = ExpenseCurrency.Default.format(summary.totalInPaise),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = alignment,
                )
            }
            Column(Modifier.weight(1f)) {
                Text(monthLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    text = pluralStringResource(R.plurals.history_expense_count, count, count),
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
                if (largeText) total(TextAlign.Start)
            }
            if (!largeText) total(TextAlign.End)
        }
    }
}
