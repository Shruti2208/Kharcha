package com.example.kharcha.ui.settings.categories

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.example.kharcha.R
import com.example.kharcha.data.model.MAX_CATEGORY_NAME_LENGTH
import com.example.kharcha.ui.common.announceChanges

@Composable
internal fun AddCategoryDialog(
    saveState: CategoryActionState,
    onSave: (String) -> Unit,
    onNameChanged: () -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    val saving = saveState.isBusy
    val tooLong = name.trim().length > MAX_CATEGORY_NAME_LENGTH
    val errorMessage = when {
        tooLong -> stringResource(R.string.categories_name_length, MAX_CATEGORY_NAME_LENGTH)
        saveState == CategoryActionState.Duplicate -> stringResource(R.string.categories_duplicate)
        saveState == CategoryActionState.Failed -> stringResource(R.string.categories_add_failed)
        else -> null
    }

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(stringResource(R.string.categories_add)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    onNameChanged()
                },
                modifier = Modifier.fillMaxWidth().semantics {
                    if (errorMessage != null) error(errorMessage)
                },
                label = { Text(stringResource(R.string.categories_name)) },
                singleLine = true,
                enabled = !saving,
                isError = errorMessage != null,
                supportingText = if (errorMessage == null) null else ({
                    Text(errorMessage, modifier = Modifier.announceChanges())
                }),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(name) },
                enabled = !saving && name.isNotBlank() && !tooLong && saveState != CategoryActionState.Duplicate,
            ) {
                Text(stringResource(if (saving) R.string.categories_adding else R.string.categories_add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !saving) { Text(stringResource(R.string.settings_backup_cancel)) }
        },
    )
}
