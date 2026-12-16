package com.example.kharcha.ui.addexpense

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kharcha.R
import com.example.kharcha.ui.common.ExpensePageHeader
import com.example.kharcha.ui.common.LabeledProgressIndicator
import com.example.kharcha.ui.common.announceChanges

@Composable
fun AddExpenseScreen(
    viewModel: AddExpenseViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val saveState by viewModel.saveState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val photoState by viewModel.photoState.collectAsStateWithLifecycle()
    val returnHome by rememberUpdatedState(onBack)

    BackHandler(enabled = saveState == ExpenseSaveState.Saving) {}
    // Return to Home only after Room has confirmed the save.
    LaunchedEffect(saveState) {
        if (saveState == ExpenseSaveState.Saved) returnHome()
    }

    when (val state = formState) {
        is ExpenseFormState.Ready -> AddExpenseForm(
            onBack = {
                if (viewModel.saveState.value != ExpenseSaveState.Saving) onBack()
            },
            onSave = viewModel::saveExpense,
            saveState = saveState,
            modifier = modifier,
            expense = state.expense,
            categories = categories,
            photoState = photoState,
            onPickPhoto = viewModel::pickPhoto,
            onRemovePhoto = viewModel::removePhoto,
        )
        else -> Column(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            ExpensePageHeader(if (viewModel.isEditing) "Edit Expense" else "Add Expense", onBack, backEnabled = true)
            Box(Modifier.weight(1f).fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                if (state == ExpenseFormState.Loading) {
                    LabeledProgressIndicator(stringResource(R.string.accessibility_loading_expenses))
                } else {
                    Text(
                        text = "Couldn’t open this expense.",
                        modifier = Modifier.announceChanges(),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
        }
    }
}
