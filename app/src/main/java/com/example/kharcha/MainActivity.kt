package com.example.kharcha

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kharcha.data.model.ThemeMode
import com.example.kharcha.ui.navigation.KharchaApp
import com.example.kharcha.ui.privacy.AppLockScreen
import com.example.kharcha.ui.privacy.AppLockViewModel
import com.example.kharcha.ui.privacy.BiometricAvailability
import com.example.kharcha.ui.privacy.LockRequest
import com.example.kharcha.ui.settings.SettingsViewModel
import com.example.kharcha.ui.theme.KharchaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    private val appLock: AppLockViewModel by viewModels()
    private lateinit var biometricPrompt: BiometricPrompt

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Reattach the callback if Android recreates the activity while a prompt is open.
        biometricPrompt = BiometricPrompt(this, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                appLock.authenticationSucceeded()
                protectRecents(appLock.state.value.enabled)
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                val canceled = errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
                    errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                    errorCode == BiometricPrompt.ERROR_CANCELED
                appLock.authenticationEnded(if (canceled) null else errString.toString())
            }
        })
        protectRecents(appLock.state.value.enabled)
        enableEdgeToEdge()
        val systemBars = WindowCompat.getInsetsController(window, window.decorView)
        setContent {
            val settings: SettingsViewModel = hiltViewModel()
            val themeMode by settings.themeMode.collectAsStateWithLifecycle()
            val lockState by appLock.state.collectAsState()
            val appState = rememberSaveableStateHolder()
            val darkTheme = when (themeMode) {
                ThemeMode.System -> isSystemInDarkTheme()
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
            }
            SideEffect {
                systemBars.isAppearanceLightStatusBars = !darkTheme
                systemBars.isAppearanceLightNavigationBars = !darkTheme
            }
            KharchaTheme(darkTheme = darkTheme) {
                if (lockState.locked) {
                    AppLockScreen(lockState, onUnlock = { authenticate(LockRequest.Unlock) })
                } else {
                    // Save navigation and UI state while keeping expense screens out of the lock screen.
                    appState.SaveableStateProvider("unlocked-app") {
                        KharchaApp(
                            themeMode = themeMode,
                            onThemeModeChange = settings::setThemeMode,
                            lockState = lockState,
                            onLockEnabledChange = ::setBiometricLock,
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateBiometricAvailability()
    }

    override fun onStop() {
        if (!isChangingConfigurations) appLock.lockAfterBackground()
        super.onStop()
    }

    private fun setBiometricLock(enabled: Boolean) {
        if (enabled) {
            updateBiometricAvailability()
            authenticate(LockRequest.Enable)
        } else {
            appLock.disableLock()
            protectRecents(appLock.state.value.enabled)
        }
    }

    private fun authenticate(request: LockRequest) {
        if (supportFragmentManager.isStateSaved || !appLock.beginAuthentication(request)) return
        val prompt = BiometricPrompt.PromptInfo.Builder()
        when (request) {
            LockRequest.Enable -> prompt
                .setTitle(getString(R.string.privacy_enable_biometrics))
                .setAllowedAuthenticators(BIOMETRIC_WEAK)
                .setNegativeButtonText(getString(R.string.privacy_cancel))
            LockRequest.Unlock -> prompt
                .setTitle(getString(R.string.privacy_unlock))
                .setAllowedAuthenticators(BIOMETRIC_WEAK or DEVICE_CREDENTIAL)
        }
        biometricPrompt.authenticate(prompt.build())
    }

    private fun updateBiometricAvailability() {
        val availability = when (BiometricManager.from(this).canAuthenticate(BIOMETRIC_WEAK)) {
            BiometricManager.BIOMETRIC_SUCCESS -> BiometricAvailability.Available
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricAvailability.NotEnrolled
            else -> BiometricAvailability.Unavailable
        }
        appLock.updateAvailability(availability)
    }

    private fun protectRecents(enabled: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            setRecentsScreenshotEnabled(!enabled)
        } else if (enabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }
}
