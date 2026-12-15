package com.example.kharcha.ui.privacy

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.kharcha.R

@Composable
internal fun AppLockScreen(state: AppLockState, onUnlock: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier = Modifier.fillMaxSize(), color = colors.background, contentColor = colors.onBackground) {
        Column(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        ) {
            Image(
                painter = painterResource(R.drawable.expense_floral_sprig),
                contentDescription = null,
                modifier = Modifier.size(width = 120.dp, height = 64.dp),
            )
            Text(stringResource(R.string.privacy_locked), style = MaterialTheme.typography.headlineSmall)
            Text(
                text = state.error ?: stringResource(R.string.privacy_unlock_description),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                color = if (state.error == null) colors.onSurfaceVariant else colors.error,
            )
            Button(onClick = onUnlock, enabled = state.request == null) {
                Text(stringResource(R.string.privacy_unlock))
            }
        }
    }
}
