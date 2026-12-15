package com.example.kharcha.ui.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kharcha.data.backup.BackupRepository
import com.example.kharcha.data.backup.BackupSnapshot
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

internal sealed interface BackupUiState {
    data object Idle : BackupUiState
    data object Exporting : BackupUiState
    data object Reading : BackupUiState
    data object Restoring : BackupUiState
    data class ConfirmRestore(val expenseCount: Int, val categoryCount: Int) : BackupUiState

    enum class Message : BackupUiState {
        Exported, Restored, ExportFailed, ReadFailed, RestoreFailed, FilePickerUnavailable,
    }
}

@HiltViewModel
class BackupViewModel @Inject constructor(private val repository: BackupRepository) : ViewModel() {
    private val _state = MutableStateFlow<BackupUiState>(BackupUiState.Idle)
    internal val state = _state.asStateFlow()
    private var pendingRestore: BackupSnapshot? = null

    internal fun export(uri: Uri) {
        runOperation(BackupUiState.Exporting, BackupUiState.Message.ExportFailed) {
            repository.exportTo(uri)
            BackupUiState.Message.Exported
        }
    }

    internal fun read(uri: Uri) {
        runOperation(BackupUiState.Reading, BackupUiState.Message.ReadFailed) {
            val snapshot = repository.readFrom(uri)
            pendingRestore = snapshot
            BackupUiState.ConfirmRestore(snapshot.expenses.size, snapshot.customCategories.size)
        }
    }

    internal fun cancelRestore() {
        if (_state.value !is BackupUiState.ConfirmRestore) return
        pendingRestore = null
        _state.value = BackupUiState.Idle
    }

    internal fun confirmRestore() {
        val snapshot = pendingRestore ?: return
        cancelRestore()
        runOperation(BackupUiState.Restoring, BackupUiState.Message.RestoreFailed) {
            repository.restore(snapshot)
            BackupUiState.Message.Restored
        }
    }

    internal fun onFilePickerUnavailable() {
        _state.value = BackupUiState.Message.FilePickerUnavailable
    }

    private fun runOperation(
        active: BackupUiState,
        failure: BackupUiState.Message,
        operation: suspend () -> BackupUiState,
    ) {
        val previous = _state.value
        if (previous != BackupUiState.Idle && previous !is BackupUiState.Message) return
        if (!_state.compareAndSet(previous, active)) return
        viewModelScope.launch {
            _state.value = try {
                operation()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                failure
            }
        }
    }
}
