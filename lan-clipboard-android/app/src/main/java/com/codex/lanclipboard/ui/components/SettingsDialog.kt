package com.codex.lanclipboard.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private const val TITLE_SETTINGS = "\u8bbe\u7f6e"
private const val LABEL_SERVER_URL = "\u4e3b\u673a\u5730\u5740"
private const val LABEL_PRESENTATION_MODE = "\u6f14\u793a\u6a21\u5f0f"
private const val LABEL_PRESENTATION_HINT =
    "\u9690\u85cf\u7cfb\u7edf\u680f\u5e76\u4fdd\u6301\u5c4f\u5e55\u5e38\u4eae\uff0c" +
        "\u65b9\u4fbf\u5e73\u677f\u7aef\u6301\u7eed\u5c55\u793a\u3002"
private const val LABEL_SAVE = "\u4fdd\u5b58"
private const val LABEL_CANCEL = "\u53d6\u6d88"

@Composable
fun SettingsDialog(
    initialServerUrl: String,
    initialPresentationMode: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, Boolean) -> Unit
) {
    var serverUrl by rememberSaveable(initialServerUrl) { mutableStateOf(initialServerUrl) }
    var presentationModeEnabled by rememberSaveable(initialPresentationMode) {
        mutableStateOf(initialPresentationMode)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(TITLE_SETTINGS) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = serverUrl,
                    onValueChange = { serverUrl = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(LABEL_SERVER_URL) },
                    singleLine = true
                )

                Column {
                    Text(LABEL_PRESENTATION_MODE)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LABEL_PRESENTATION_HINT)
                }

                Switch(
                    checked = presentationModeEnabled,
                    onCheckedChange = { presentationModeEnabled = it }
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(serverUrl, presentationModeEnabled) }) {
                Text(LABEL_SAVE)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(LABEL_CANCEL)
            }
        }
    )
}
