package com.example.kharcha.ui.addexpense

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.kharcha.R
import com.example.kharcha.data.model.ExpenseCategory
import com.example.kharcha.ui.common.presentation
import com.example.kharcha.ui.theme.DarkPlum
import com.example.kharcha.ui.theme.DeepGold
import com.example.kharcha.ui.theme.DeepRose

@Composable
internal fun ExpenseCategoryTiles(
    categories: List<ExpenseCategory>,
    selectedKey: String?,
    onSelect: (ExpenseCategory) -> Unit,
    enabled: Boolean = true,
) {
    val columns = if (LocalDensity.current.fontScale >= 1.3f) 1 else 2
    Column(
        modifier = Modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        for (row in categories.chunked(columns)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (category in row) {
                    ExpenseCategoryTile(
                        category = category,
                        selected = selectedKey == category.storageKey,
                        enabled = enabled,
                        onClick = { onSelect(category) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpenseCategoryTile(
    category: ExpenseCategory,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    val (glyph, tint) = when (category) {
        ExpenseCategory.Sasural -> ExpenseFormGlyph.House to DeepRose
        ExpenseCategory.Maika -> ExpenseFormGlyph.People to DeepGold
        ExpenseCategory.HusbandWife -> ExpenseFormGlyph.Heart to Color(0xFF3B6648)
        ExpenseCategory.Personal -> ExpenseFormGlyph.Person to Color(0xFF654090)
        else -> ExpenseFormGlyph.Tag to DeepRose
    }

    Surface(
        modifier = modifier.clip(shape).selectable(
            selected = selected,
            enabled = enabled,
            role = Role.RadioButton,
            onClick = onClick,
        ),
        shape = shape,
        color = category.presentation.backgroundColor,
        contentColor = DarkPlum,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, tint.copy(alpha = if (selected) 1f else 0.2f)),
    ) {
        Box(Modifier.fillMaxWidth().heightIn(min = 88.dp)) {
            Column(
                modifier = Modifier.align(Alignment.Center).padding(horizontal = 8.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                ExpenseFormIcon(glyph, tint, Modifier.size(29.dp))
                Text(
                    category.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
                if (category.archived) {
                    Text(stringResource(R.string.categories_archived), style = MaterialTheme.typography.bodySmall)
                }
            }
            if (selected) {
                Box(
                    modifier = Modifier.align(Alignment.TopEnd).padding(5.dp).size(20.dp)
                        .background(DeepRose, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    ExpenseFormIcon(ExpenseFormGlyph.Check, Color.White, Modifier.size(14.dp))
                }
            }
        }
    }
}

internal enum class ExpenseFormGlyph(val pathData: String) {
    House("M2 11L12 2L22 11 M5 10V21H10V14H14V21H19V10"),
    People("M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8z M6 21v-2a5 5 0 0 1 5-5h2a5 5 0 0 1 5 5v2z M4 8a2 2 0 1 0 0 4 M20 8a2 2 0 1 1 0 4 M3 15a3 3 0 0 0-2 3v2h2 M21 15a3 3 0 0 1 2 3v2h-2"),
    Heart("M20.8 5a5 5 0 0 0-7.1 0L12 6.7 10.3 5a5 5 0 0 0-7.1 7.1L12 21l8.8-8.9a5 5 0 0 0 0-7.1z"),
    Person("M12 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8z M4 21v-2a6 6 0 0 1 6-6h4a6 6 0 0 1 6 6v2z"),
    Calendar("M5 5h14a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2z M16 3v4 M8 3v4 M3 10h18"),
    Check("M5 12l4 4 10-10"),
    Tag("M3 3h8l10 10-8 8L3 11V3z M7 7h.1"),
}

@Composable
internal fun ExpenseFormIcon(glyph: ExpenseFormGlyph, tint: Color, modifier: Modifier = Modifier) {
    val path = remember(glyph) { PathParser().parsePathString(glyph.pathData).toPath() }
    Canvas(modifier.size(20.dp)) {
        scale(size.width / 24f, size.height / 24f, pivot = Offset.Zero) {
            drawPath(path, tint, style = Stroke(1.65f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}
