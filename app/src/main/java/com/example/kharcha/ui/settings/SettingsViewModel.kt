package com.example.kharcha.ui.settings

import androidx.lifecycle.ViewModel
import com.example.kharcha.data.local.ThemePreferences
import com.example.kharcha.data.model.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(private val preferences: ThemePreferences) : ViewModel() {
    internal val themeMode = preferences.themeMode

    internal fun setThemeMode(mode: ThemeMode) {
        preferences.setThemeMode(mode)
    }
}
