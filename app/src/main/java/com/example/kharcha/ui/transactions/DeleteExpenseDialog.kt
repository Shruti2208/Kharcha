package com.example.kharcha.ui.transactions

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

@Composable
internal fun DeleteExpenseDialog(
    expenseTitle: String,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val buttonShape = RoundedCornerShape(16.dp)

    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = colors.surface,
        title = { Text("Delete expense?") },
        text = { Text("Remove “$expenseTitle” from your expenses?") },
        dismissButton = {
            OutlinedButton(
                onClick = onCancel,
                shape = buttonShape,
                border = BorderStroke(1.dp, colors.outline),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
            ) { Text("Cancel") }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = buttonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                ),
            ) { Text("Delete") }
        },
    )
}
