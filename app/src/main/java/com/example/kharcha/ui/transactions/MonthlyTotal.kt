package com.example.kharcha.ui.transactions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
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
            val contentModifier = Modifier.padding(start = 22.dp, end = 13.dp, top = 9.dp, bottom = 9.dp)
                .semantics(mergeDescendants = true) {}
            val label: @Composable (Modifier) -> Unit = { modifier ->
                Text("Total ($monthLabel)", modifier, style = MaterialTheme.typography.labelLarge)
            }
            val amount: @Composable () -> Unit = {
                Text(formattedTotal, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            if (LocalDensity.current.fontScale >= 1.3f) {
                Column(contentModifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    label(Modifier)
                    amount()
                }
            } else {
                Row(
                    modifier = contentModifier,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    label(Modifier.weight(1f))
                    amount()
                }
            }
        }
        BotanicalSprig(Modifier.align(Alignment.BottomStart).size(44.dp, 46.dp))
    }
}
