package com.example.kharcha.ui.transactions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kharcha.ui.common.BotanicalSprig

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
