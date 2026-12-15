package com.example.kharcha.ui.addexpense

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kharcha.data.local.ExpensePhotoReader
import com.example.kharcha.data.model.ExpenseCategory
import com.example.kharcha.data.model.MAX_CATEGORY_NAME_LENGTH
import com.example.kharcha.data.model.SavedExpense
import com.example.kharcha.data.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

internal const val EXPENSE_ID_ARG = "expenseId"

internal enum class ExpenseSaveState {
    Idle, Saving, Saved, Failed,
}

internal sealed interface ExpenseFormState {
    data object Loading : ExpenseFormState
    data object Unavailable : ExpenseFormState
    data class Ready(val expense: SavedExpense?) : ExpenseFormState
}

internal data class ExpensePhotoState(
    val jpeg: ByteArray? = null,
    val loading: Boolean = false,
    val failed: Boolean = false,
)

@HiltViewModel
class AddExpenseViewModel @Inject constructor(
    private val repository: ExpenseRepository,
    private val photoReader: ExpensePhotoReader,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    internal val categories = repository.observeCategories()
        .catch { emit(ExpenseCategory.defaults) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExpenseCategory.defaults)

    private val _categorySaveState = MutableStateFlow<CategorySaveState>(CategorySaveState.Idle)
    internal val categorySaveState = _categorySaveState.asStateFlow()

    private val expenseId = savedStateHandle.get<Int>(EXPENSE_ID_ARG)
    internal val isEditing = expenseId != null
    private val _formState = MutableStateFlow<ExpenseFormState>(
        if (isEditing) ExpenseFormState.Loading else ExpenseFormState.Ready(null),
    )
    internal val formState = _formState.asStateFlow()
    private val _saveState = MutableStateFlow(ExpenseSaveState.Idle)
    internal val saveState = _saveState.asStateFlow()
    private val _photoState = MutableStateFlow(ExpensePhotoState())
    internal val photoState = _photoState.asStateFlow()

    init {
        if (expenseId != null) {
            viewModelScope.launch {
                _formState.value = try {
                    val expense = repository.getExpense(expenseId)
                    if (expense == null) {
                        ExpenseFormState.Unavailable
                    } else {
                        _photoState.value = ExpensePhotoState(jpeg = repository.getExpensePhoto(expenseId))
                        ExpenseFormState.Ready(expense)
                    }
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (_: Exception) {
                    ExpenseFormState.Unavailable
                }
            }
        }
    }

    internal fun pickPhoto(uri: Uri) {
        if (!canChangePhoto()) return
        val previous = _photoState.value
        _photoState.value = previous.copy(loading = true, failed = false)
        viewModelScope.launch {
            _photoState.value = try {
                ExpensePhotoState(jpeg = photoReader.read(uri))
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                previous.copy(failed = true)
            }
        }
    }

    internal fun removePhoto() {
        if (canChangePhoto()) _photoState.value = ExpensePhotoState()
    }

    private fun canChangePhoto(): Boolean =
        _formState.value is ExpenseFormState.Ready && !_photoState.value.loading &&
            (_saveState.value == ExpenseSaveState.Idle || _saveState.value == ExpenseSaveState.Failed)

    internal fun addCategory(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || trimmed.length > MAX_CATEGORY_NAME_LENGTH) return
        val current = _categorySaveState.value
        if (current == CategorySaveState.Saving || current is CategorySaveState.Saved) return
        if (!_categorySaveState.compareAndSet(current, CategorySaveState.Saving)) return

        viewModelScope.launch {
            try {
                val category = repository.addCategory(trimmed)
                _categorySaveState.value = if (category == null) {
                    CategorySaveState.Duplicate
                } else {
                    CategorySaveState.Saved(category.storageKey)
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _categorySaveState.value = CategorySaveState.Failed
            }
        }
    }

    internal fun resetCategorySave() {
        if (_categorySaveState.value != CategorySaveState.Saving) {
            _categorySaveState.value = CategorySaveState.Idle
        }
    }

    internal fun saveExpense(
        title: String,
        amountInPaise: Long,
        categoryKey: String,
        selectedDateUtcMillis: Long,
    ) {
        val form = _formState.value as? ExpenseFormState.Ready ?: return
        val photo = _photoState.value
        if (photo.loading) return
        val current = _saveState.value
        if (current == ExpenseSaveState.Saving || current == ExpenseSaveState.Saved) return
        // Claim the save before starting the coroutine so rapid taps can't launch two inserts.
        if (!_saveState.compareAndSet(current, ExpenseSaveState.Saving)) return

        viewModelScope.launch {
            try {
                val expenseEpochDay = TimeUnit.MILLISECONDS.toDays(selectedDateUtcMillis)
                val original = form.expense
                if (original == null) {
                    repository.addExpense(title.trim(), amountInPaise, categoryKey, expenseEpochDay, photo.jpeg)
                    _saveState.value = ExpenseSaveState.Saved
                } else {
                    val updated = repository.updateExpense(
                        original.copy(
                            title = title.trim(),
                            amountInPaise = amountInPaise,
                            categoryKey = categoryKey,
                            expenseEpochDay = expenseEpochDay,
                        ),
                        photo = photo.jpeg,
                    )
                    _saveState.value = if (updated) ExpenseSaveState.Saved else ExpenseSaveState.Failed
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _saveState.value = ExpenseSaveState.Failed
            }
        }
    }
}
