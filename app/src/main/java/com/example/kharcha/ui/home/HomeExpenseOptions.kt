package com.example.kharcha.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ExpenseOptionsSheet(
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    ModalBottomSheet(onDismissRequest = onDismiss) {
        SheetHeading("Expense Options", onDismiss)
        Column(
            Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ExpenseAction("Edit Expense", HomeGlyph.Edit, colors.onSurface, onEdit)
            ExpenseAction("Delete Expense", HomeGlyph.Delete, colors.error, onDelete)
        }
    }
}

@Composable
internal fun DeleteExpenseDialog(
    expenseTitle: String,
    state: ExpenseDeleteState,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val canAct = state == ExpenseDeleteState.Idle || state == ExpenseDeleteState.Failed
    AlertDialog(
        onDismissRequest = { if (canAct) onDismiss() },
        title = { Text("Delete expense?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Remove “$expenseTitle” from your expenses?")
                if (state == ExpenseDeleteState.Failed) {
                    Text("Couldn’t delete the expense. Try again.", color = colors.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = canAct) {
                Text(
                    text = if (state == ExpenseDeleteState.Deleting) "Deleting…" else "Delete",
                    color = if (canAct) colors.error else Color.Unspecified,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = canAct) { Text("Cancel") }
        },
    )
}

@Composable
private fun ExpenseAction(label: String, glyph: HomeGlyph, tint: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = tint,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HomeIcon(glyph, tint)
            Text(label)
        }
    }
}
