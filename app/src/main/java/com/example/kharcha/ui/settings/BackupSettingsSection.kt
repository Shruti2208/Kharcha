package com.example.kharcha.ui.settings

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.kharcha.R

@Composable
internal fun BackupSettingsSection(state: BackupUiState, viewModel: BackupViewModel) {
    val createFile = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) viewModel.export(uri)
    }
    val openFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.read(uri)
    }
    val canPickFile = state == BackupUiState.Idle || state is BackupUiState.Message

    SettingsCard(stringResource(R.string.settings_backup_restore)) {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_backup_description),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(
                onClick = {
                    try {
                        createFile.launch("kharcha-backup.json")
                    } catch (_: ActivityNotFoundException) {
                        viewModel.onFilePickerUnavailable()
                    }
                },
                enabled = canPickFile,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.settings_backup_export))
            }
            OutlinedButton(
                onClick = {
                    try {
                        openFile.launch(arrayOf("application/json", "text/plain", "application/octet-stream"))
                    } catch (_: ActivityNotFoundException) {
                        viewModel.onFilePickerUnavailable()
                    }
                },
                enabled = canPickFile,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.settings_backup_restore_file))
            }
            BackupStatus(state)
        }
    }
    if (state is BackupUiState.ConfirmRestore) {
        RestoreConfirmation(state, onConfirm = viewModel::confirmRestore, onCancel = viewModel::cancelRestore)
    }
}

@Composable
private fun BackupStatus(state: BackupUiState) {
    val message = when (state) {
        BackupUiState.Exporting -> R.string.settings_backup_exporting
        BackupUiState.Reading -> R.string.settings_backup_reading
        BackupUiState.Restoring -> R.string.settings_backup_restoring
        BackupUiState.Message.Exported -> R.string.settings_backup_exported
        BackupUiState.Message.Restored -> R.string.settings_backup_restored
        BackupUiState.Message.ExportFailed -> R.string.settings_backup_export_failed
        BackupUiState.Message.ReadFailed -> R.string.settings_backup_read_failed
        BackupUiState.Message.RestoreFailed -> R.string.settings_backup_restore_failed
        BackupUiState.Message.FilePickerUnavailable -> R.string.settings_backup_picker_unavailable
        BackupUiState.Idle, is BackupUiState.ConfirmRestore -> return
    }
    if (state !is BackupUiState.Message) {
        LinearProgressIndicator(Modifier.fillMaxWidth())
    }
    Text(
        text = stringResource(message),
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun RestoreConfirmation(
    state: BackupUiState.ConfirmRestore,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    val expenses = pluralStringResource(R.plurals.settings_backup_expense_count, state.expenseCount, state.expenseCount)
    val categories = pluralStringResource(R.plurals.settings_backup_category_count, state.categoryCount, state.categoryCount)
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.settings_backup_restore_title)) },
        text = { Text(stringResource(R.string.settings_backup_restore_confirmation, expenses, categories)) },
        confirmButton = {
            Button(onClick = onConfirm) { Text(stringResource(R.string.settings_backup_replace)) }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text(stringResource(R.string.settings_backup_cancel)) }
        },
    )
}
