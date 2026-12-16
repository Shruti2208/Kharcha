package com.example.kharcha.ui.common

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics

internal fun Modifier.announceChanges(): Modifier = semantics { liveRegion = LiveRegionMode.Polite }

@Composable
internal fun LabeledProgressIndicator(label: String, modifier: Modifier = Modifier) {
    CircularProgressIndicator(modifier.semantics { contentDescription = label })
}
