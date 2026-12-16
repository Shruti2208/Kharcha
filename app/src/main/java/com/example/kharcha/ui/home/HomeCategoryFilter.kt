package com.example.kharcha.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kharcha.data.model.ExpenseCategory
import com.example.kharcha.ui.common.presentation
import com.example.kharcha.ui.theme.DarkPlum
import com.example.kharcha.ui.theme.DeepRose
import com.example.kharcha.ui.theme.TextSecondary

@Composable
internal fun CategoryChips(
    categories: List<ExpenseCategory>,
    activeCategory: String?,
    onSelect: (String?) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 4.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        for (category in listOf(null) + categories) {
            val isSelected = category?.storageKey == activeCategory
            val background = if (isSelected) DeepRose else category?.presentation?.backgroundColor ?: colors.surface
            val foreground = when {
                isSelected -> Color.White
                category != null -> DarkPlum
                else -> colors.onSurface
            }
            Surface(
                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).selectable(
                    selected = isSelected,
                    role = Role.RadioButton,
                    onClick = { onSelect(category?.storageKey) },
                ),
                shape = CircleShape,
                color = background,
                contentColor = foreground,
                border = if (isSelected) null else BorderStroke(
                    1.dp, if (category == null) colors.outline else TextSecondary,
                ),
                shadowElevation = 1.dp,
            ) {
                Box(
                    modifier = Modifier.heightIn(min = 48.dp).padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = category?.name ?: "All",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}
