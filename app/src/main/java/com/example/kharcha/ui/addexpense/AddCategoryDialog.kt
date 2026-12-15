package com.example.kharcha.ui.addexpense

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.example.kharcha.data.model.MAX_CATEGORY_NAME_LENGTH

internal sealed interface CategorySaveState {
    data object Idle : CategorySaveState
    data object Saving : CategorySaveState
    data object Duplicate : CategorySaveState
    data object Failed : CategorySaveState
    data class Saved(val categoryKey: String) : CategorySaveState
}

@Composable
internal fun AddCategoryDialog(
    saveState: CategorySaveState,
    onSave: (String) -> Unit,
    onNameChanged: () -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    val saving = saveState == CategorySaveState.Saving || saveState is CategorySaveState.Saved
    val tooLong = name.trim().length > MAX_CATEGORY_NAME_LENGTH
    val error = when {
        tooLong -> "Use up to $MAX_CATEGORY_NAME_LENGTH characters."
        saveState == CategorySaveState.Duplicate -> "A category with this name already exists."
        saveState == CategorySaveState.Failed -> "Couldn’t add the category. Try again."
        else -> null
    }

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text("Add category") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    onNameChanged()
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Category name") },
                singleLine = true,
                enabled = !saving,
                isError = error != null,
                supportingText = if (error == null) null else ({ Text(error) }),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(name) },
                enabled = !saving && name.isNotBlank() && !tooLong && saveState != CategorySaveState.Duplicate,
            ) {
                Text(if (saving) "Adding…" else "Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !saving) { Text("Cancel") }
        },
    )
}
