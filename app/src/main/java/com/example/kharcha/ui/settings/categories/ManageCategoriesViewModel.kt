package com.example.kharcha.ui.settings.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kharcha.data.model.MAX_CATEGORY_NAME_LENGTH
import com.example.kharcha.data.model.ManagedCategory
import com.example.kharcha.data.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

internal sealed interface ManageCategoriesUiState {
    data object Loading : ManageCategoriesUiState
    data object LoadFailed : ManageCategoriesUiState
    data class Loaded(val categories: List<ManagedCategory>) : ManageCategoriesUiState
}

internal enum class CategoryAction { Delete, Archive }

internal enum class CategoryActionState {
    Idle, Working, Succeeded, Duplicate, CategoryChanged, Failed;

    val isBusy: Boolean
        get() = this == Working || this == Succeeded
}

@HiltViewModel
class ManageCategoriesViewModel @Inject constructor(private val repository: ExpenseRepository) : ViewModel() {
    internal val uiState = repository.observeManagedCategories()
        .map<List<ManagedCategory>, ManageCategoriesUiState> { ManageCategoriesUiState.Loaded(it) }
        .onStart { emit(ManageCategoriesUiState.Loading) }
        .catch { emit(ManageCategoriesUiState.LoadFailed) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ManageCategoriesUiState.Loading)

    private val _actionState = MutableStateFlow(CategoryActionState.Idle)
    internal val actionState = _actionState.asStateFlow()

    internal fun add(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || trimmed.length > MAX_CATEGORY_NAME_LENGTH) return
        runAction {
            if (repository.addCategory(trimmed) == null) CategoryActionState.Duplicate
            else CategoryActionState.Succeeded
        }
    }

    internal fun changeCategory(key: String, action: CategoryAction) {
        runAction {
            val changed = when (action) {
                CategoryAction.Delete -> repository.deleteUnusedCategory(key)
                CategoryAction.Archive -> repository.archiveUsedCategory(key)
            }
            if (changed) CategoryActionState.Succeeded else CategoryActionState.CategoryChanged
        }
    }

    internal fun resetAction() {
        if (_actionState.value != CategoryActionState.Working) _actionState.value = CategoryActionState.Idle
    }

    private fun runAction(operation: suspend () -> CategoryActionState) {
        val previous = _actionState.value
        if (previous.isBusy || !_actionState.compareAndSet(previous, CategoryActionState.Working)) return
        viewModelScope.launch {
            _actionState.value = try {
                operation()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                CategoryActionState.Failed
            }
        }
    }
}
