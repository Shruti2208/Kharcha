package com.example.kharcha.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kharcha.R
import com.example.kharcha.data.model.ThemeMode
import com.example.kharcha.ui.common.ExpensePageHeader
import com.example.kharcha.ui.privacy.AppLockState

@Composable
internal fun SettingsScreen(
    selectedMode: ThemeMode,
    onSelectMode: (ThemeMode) -> Unit,
    backupViewModel: BackupViewModel,
    lockState: AppLockState,
    onLockEnabledChange: (Boolean) -> Unit,
    onOpenCategories: () -> Unit,
    onBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val backupState by backupViewModel.state.collectAsStateWithLifecycle()
    val backupBusy = backupState == BackupUiState.Exporting || backupState == BackupUiState.Reading ||
        backupState == BackupUiState.Restoring
    BackHandler(enabled = backupBusy) {}
    Column(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(colors.secondaryContainer, colors.background)),
        ),
    ) {
        ExpensePageHeader(title = stringResource(R.string.settings_title), onBack = onBack, backEnabled = !backupBusy)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AppearanceCard(selectedMode, onSelectMode)
            SettingsCard(stringResource(R.string.categories_title)) {
                OutlinedButton(
                    onClick = onOpenCategories,
                    enabled = !backupBusy,
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                ) {
                    Text(stringResource(R.string.categories_manage))
                }
            }
            BackupSettingsSection(backupState, backupViewModel)
            PrivacySettingsSection(lockState, onLockEnabledChange)
        }
    }
}

@Composable
private fun AppearanceCard(selectedMode: ThemeMode, onSelectMode: (ThemeMode) -> Unit) {
    val colors = MaterialTheme.colorScheme
    SettingsCard(stringResource(R.string.settings_appearance)) {
        Column(Modifier.selectableGroup()) {
            ThemeMode.entries.forEachIndexed { index, mode ->
                if (index > 0) {
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = colors.outlineVariant)
                }
                ThemeOptionRow(mode, selected = mode == selectedMode, onClick = { onSelectMode(mode) })
            }
        }
    }
}

@Composable
internal fun SettingsCard(title: String, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colors.surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Column {
            Text(
                text = title,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
                    .semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
            content()
        }
    }
}

@Composable
private fun ThemeOptionRow(mode: ThemeMode, selected: Boolean, onClick: () -> Unit) {
    val label = when (mode) {
        ThemeMode.System -> R.string.settings_theme_system
        ThemeMode.Light -> R.string.settings_theme_light
        ThemeMode.Dark -> R.string.settings_theme_dark
    }
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(stringResource(label), style = MaterialTheme.typography.bodyLarge)
            if (mode == ThemeMode.System) {
                Text(
                    text = stringResource(R.string.settings_theme_system_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        RadioButton(selected = selected, onClick = null)
    }
}
