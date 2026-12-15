package com.example.kharcha.ui.privacy

import android.content.Context
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

private const val LOCK_ENABLED_KEY = "biometric_lock"

internal enum class BiometricAvailability { Available, NotEnrolled, Unavailable }

internal enum class LockRequest { Enable, Unlock }

internal data class AppLockState(
    val enabled: Boolean,
    val locked: Boolean = enabled,
    val availability: BiometricAvailability = BiometricAvailability.Unavailable,
    val request: LockRequest? = null,
    val error: String? = null,
)

@HiltViewModel
class AppLockViewModel @Inject constructor(@ApplicationContext context: Context) : ViewModel() {
    private val preferences = context.getSharedPreferences("kharcha_privacy", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(AppLockState(enabled = preferences.getBoolean(LOCK_ENABLED_KEY, false)))
    internal val state = _state.asStateFlow()

    internal fun updateAvailability(availability: BiometricAvailability) {
        _state.update { it.copy(availability = availability) }
    }

    internal fun beginAuthentication(request: LockRequest): Boolean {
        val previous = _state.value
        if (previous.request != null) return false
        val canAuthenticate = when (request) {
            LockRequest.Enable -> !previous.enabled && previous.availability == BiometricAvailability.Available
            LockRequest.Unlock -> previous.locked
        }
        return canAuthenticate && _state.compareAndSet(previous, previous.copy(request = request, error = null))
    }

    internal fun authenticationSucceeded() {
        val previous = _state.value
        val request = previous.request ?: return
        if (request == LockRequest.Enable) {
            preferences.edit().putBoolean(LOCK_ENABLED_KEY, true).apply()
        }
        _state.value = previous.copy(enabled = true, locked = false, request = null, error = null)
    }

    internal fun authenticationEnded(error: String?) {
        _state.update { if (it.request == null) it else it.copy(request = null, error = error) }
    }

    internal fun lockAfterBackground() {
        _state.update { if (it.enabled) it.copy(locked = true, error = null) else it }
    }

    internal fun disableLock() {
        val previous = _state.value
        if (!previous.enabled || previous.locked || previous.request != null) return
        preferences.edit().putBoolean(LOCK_ENABLED_KEY, false).apply()
        _state.value = previous.copy(enabled = false, error = null)
    }
}
