package com.example.kharcha.data.local

import android.content.Context
import com.example.kharcha.data.model.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

private const val THEME_MODE_KEY = "theme_mode"

@Singleton
class ThemePreferences @Inject constructor(@ApplicationContext context: Context) {
    private val preferences = context.getSharedPreferences("kharcha_settings", Context.MODE_PRIVATE)
    private val savedValue = preferences.getString(THEME_MODE_KEY, null)
    private val selectedMode = MutableStateFlow(
        ThemeMode.entries.firstOrNull { it.preferenceValue == savedValue } ?: ThemeMode.System,
    )
    internal val themeMode = selectedMode.asStateFlow()

    internal fun setThemeMode(mode: ThemeMode) {
        if (mode == selectedMode.value) return
        preferences.edit().putString(THEME_MODE_KEY, mode.preferenceValue).apply()
        selectedMode.value = mode
    }
}
