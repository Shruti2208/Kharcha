package com.example.kharcha.ui.settings.categories

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kharcha.R
import com.example.kharcha.data.model.ManagedCategory
import com.example.kharcha.ui.common.ExpensePageHeader
import com.example.kharcha.ui.common.LabeledProgressIndicator
import com.example.kharcha.ui.common.announceChanges

@Composable
internal fun ManageCategoriesScreen(viewModel: ManageCategoriesViewModel, onBack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val actionState by viewModel.actionState.collectAsStateWithLifecycle()
    var adding by rememberSaveable { mutableStateOf(false) }
    var pendingKey by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingName by rememberSaveable { mutableStateOf("") }
    var pendingArchive by rememberSaveable { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    BackHandler(enabled = actionState.isBusy) {}
    LaunchedEffect(actionState) {
        if (actionState == CategoryActionState.Succeeded) {
            adding = false
            pendingKey = null
            viewModel.resetAction()
        }
    }

    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(colors.secondaryContainer, colors.background)))) {
        ExpensePageHeader(
            title = stringResource(R.string.categories_manage),
            onBack = onBack,
            backEnabled = !actionState.isBusy,
        )
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    text = stringResource(R.string.categories_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
            item {
                Button(
                    onClick = { adding = true },
                    enabled = !actionState.isBusy && uiState is ManageCategoriesUiState.Loaded,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.categories_add))
                }
            }
            when (val state = uiState) {
                ManageCategoriesUiState.Loading -> item {
                    LabeledProgressIndicator(stringResource(R.string.categories_loading))
                }
                ManageCategoriesUiState.LoadFailed -> item {
                    Text(stringResource(R.string.categories_load_failed), Modifier.announceChanges())
                }
                is ManageCategoriesUiState.Loaded -> {
                    if (state.categories.isEmpty()) {
                        item { Text(stringResource(R.string.categories_empty)) }
                    }
                    items(state.categories, key = { it.category.storageKey }) { entry ->
                        ManagedCategoryCard(entry, enabled = !actionState.isBusy) { action ->
                            pendingKey = entry.category.storageKey
                            pendingName = entry.category.name
                            pendingArchive = action == CategoryAction.Archive
                        }
                    }
                }
            }
        }
    }

    if (adding) {
        AddCategoryDialog(
            saveState = actionState,
            onSave = viewModel::add,
            onNameChanged = viewModel::resetAction,
            onDismiss = {
                adding = false
                viewModel.resetAction()
            },
        )
    }
    pendingKey?.let { key ->
        val action = if (pendingArchive) CategoryAction.Archive else CategoryAction.Delete
        ConfirmCategoryAction(
            name = pendingName,
            action = action,
            state = actionState,
            onConfirm = { viewModel.changeCategory(key, action) },
            onCancel = {
                pendingKey = null
                viewModel.resetAction()
            },
        )
    }
}

@Composable
private fun ManagedCategoryCard(
    entry: ManagedCategory,
    enabled: Boolean,
    onAction: (CategoryAction) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val category = entry.category
    val action = when {
        !entry.hasExpenses -> CategoryAction.Delete
        !category.archived -> CategoryAction.Archive
        else -> null
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(category.name, style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(
                    when {
                        category.archived -> R.string.categories_archived
                        entry.hasExpenses -> R.string.categories_in_use
                        else -> R.string.categories_unused
                    },
                ),
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            if (action != null) {
                OutlinedButton(onClick = { onAction(action) }, enabled = enabled) {
                    Text(stringResource(action.label()))
                }
            }
        }
    }
}

@Composable
private fun ConfirmCategoryAction(
    name: String,
    action: CategoryAction,
    state: CategoryActionState,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    val archive = action == CategoryAction.Archive
    AlertDialog(
        onDismissRequest = { if (!state.isBusy) onCancel() },
        title = { Text(stringResource(if (archive) R.string.categories_archive_title else R.string.categories_delete_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(if (archive) R.string.categories_archive_confirmation else R.string.categories_delete_confirmation, name))
                if (state == CategoryActionState.Failed || state == CategoryActionState.CategoryChanged) {
                    Text(
                        text = stringResource(
                            if (state == CategoryActionState.CategoryChanged) R.string.categories_usage_changed
                            else R.string.categories_change_failed,
                        ),
                        modifier = Modifier.announceChanges(),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onConfirm, enabled = !state.isBusy && state != CategoryActionState.CategoryChanged) {
                Text(stringResource(action.label()))
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel, enabled = !state.isBusy) {
                Text(stringResource(R.string.settings_backup_cancel))
            }
        },
    )
}

private fun CategoryAction.label(): Int = when (this) {
    CategoryAction.Delete -> R.string.categories_delete
    CategoryAction.Archive -> R.string.categories_archive
}
