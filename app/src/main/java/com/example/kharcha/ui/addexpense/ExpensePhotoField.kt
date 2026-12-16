package com.example.kharcha.ui.addexpense

import android.content.ActivityNotFoundException
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.kharcha.R
import com.example.kharcha.ui.common.announceChanges
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ExpensePhotoField(
    state: ExpensePhotoState,
    onPickPhoto: (Uri) -> Unit,
    onRemovePhoto: () -> Unit,
    enabled: Boolean,
) {
    var pickerUnavailable by rememberSaveable { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) onPickPhoto(uri)
    }
    val jpeg = state.jpeg
    val preview by produceState<ImageBitmap?>(null, jpeg) {
        value = jpeg?.let {
            withContext(Dispatchers.Default) {
                BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap()
            }
        }
    }
    val canChange = enabled && !state.loading

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(R.string.expense_photo_optional),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.labelLarge,
        )
        preview?.let { bitmap ->
            Image(
                bitmap = bitmap,
                contentDescription = stringResource(R.string.expense_photo_preview),
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().heightIn(max = 200.dp).clip(RoundedCornerShape(16.dp)),
            )
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    pickerUnavailable = false
                    try {
                        picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
                    } catch (_: ActivityNotFoundException) {
                        pickerUnavailable = true
                    }
                },
                enabled = canChange,
            ) {
                Text(stringResource(if (jpeg == null) R.string.expense_photo_add else R.string.expense_photo_change))
            }
            if (jpeg != null) {
                TextButton(onClick = onRemovePhoto, enabled = canChange) {
                    Text(stringResource(R.string.expense_photo_remove))
                }
            }
        }
        if (state.loading) {
            LinearProgressIndicator(Modifier.fillMaxWidth().clearAndSetSemantics {})
            Text(
                text = stringResource(R.string.accessibility_loading_photo),
                modifier = Modifier.announceChanges(),
                style = MaterialTheme.typography.bodySmall,
            )
        }
        if (state.failed || pickerUnavailable) {
            Text(
                text = stringResource(
                    if (pickerUnavailable) R.string.expense_photo_picker_unavailable else R.string.expense_photo_failed,
                ),
                modifier = Modifier.announceChanges(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
