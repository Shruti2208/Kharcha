package com.example.kharcha.ui.home

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.kharcha.data.model.ExpenseCategory
import com.example.kharcha.ui.common.presentation
import com.example.kharcha.ui.theme.DarkPlum
import com.example.kharcha.ui.theme.DeepRose

private val ExpenseCategory.glyph: HomeGlyph
    get() = when (this) {
        ExpenseCategory.Sasural -> HomeGlyph.House
        ExpenseCategory.Maika -> HomeGlyph.People
        ExpenseCategory.HusbandWife -> HomeGlyph.Heart
        ExpenseCategory.Personal -> HomeGlyph.Person
        else -> HomeGlyph.More
    }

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
                onClick = { onSelect(category?.storageKey) },
                modifier = Modifier.semantics { selected = isSelected },
                shape = CircleShape,
                color = background,
                contentColor = foreground,
                shadowElevation = 1.dp,
            ) {
                Box(
                    modifier = Modifier.heightIn(min = 40.dp).padding(horizontal = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(category?.name ?: "All", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CategoryFilterSheet(
    categories: List<ExpenseCategory>,
    activeCategory: String?,
    onDismiss: () -> Unit,
    onSelect: (String?) -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        SheetHeading("Filter by Category", onDismiss)
        Column(
            Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp).padding(bottom = 20.dp).selectableGroup(),
        ) {
            for (category in listOf(null) + categories) {
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                        .selectable(
                            selected = category?.storageKey == activeCategory,
                            role = Role.RadioButton,
                            onClick = { onSelect(category?.storageKey) },
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    RadioButton(selected = category?.storageKey == activeCategory, onClick = null)
                    HomeIcon(category?.glyph ?: HomeGlyph.More, MaterialTheme.colorScheme.primary)
                    Text(category?.name ?: "All Categories")
                }
            }
        }
    }
}
