package com.example.kharcha.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.kharcha.R
import com.example.kharcha.ui.common.announceChanges
import com.example.kharcha.ui.privacy.AppLockState
import com.example.kharcha.ui.privacy.BiometricAvailability

@Composable
internal fun PrivacySettingsSection(state: AppLockState, onLockEnabledChange: (Boolean) -> Unit) {
    val canToggle = state.request == null && (state.enabled || state.availability == BiometricAvailability.Available)
    val description = when {
        state.enabled || state.availability == BiometricAvailability.Available ->
            R.string.privacy_biometric_description
        state.availability == BiometricAvailability.NotEnrolled -> R.string.privacy_biometric_enroll
        else -> R.string.privacy_biometric_unavailable
    }
    SettingsCard(stringResource(R.string.privacy_title)) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(
                value = state.enabled,
                enabled = canToggle,
                role = Role.Switch,
                onValueChange = onLockEnabledChange,
            ).padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.privacy_biometric_lock), style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = stringResource(description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = state.enabled, enabled = canToggle, onCheckedChange = null)
        }
        state.error?.let { error ->
            Text(
                text = error,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp).announceChanges(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}
