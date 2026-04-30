package com.codex.lanclipboard.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codex.lanclipboard.ui.components.HistoryPane
import com.codex.lanclipboard.ui.components.PreviewPane
import com.codex.lanclipboard.ui.components.SettingsDialog
import com.codex.lanclipboard.ui.theme.LanClipboardTheme
import com.codex.lanclipboard.ui.theme.ScreenBackground

private const val STATUS_CONNECTED = "\u5df2\u8fde\u63a5"
private const val STATUS_CONNECTING = "\u8fde\u63a5\u4e2d"
private const val STATUS_CONNECTION_FAILED = "\u8fde\u63a5\u5931\u8d25"
private const val STATUS_WAITING = "\u7b49\u5f85\u8fde\u63a5"
private const val STATUS_NO_SERVER = "\u672a\u914d\u7f6e\u4e3b\u673a\u5730\u5740"

@Composable
fun ClipboardApp(
    viewModel: ClipboardViewModel,
    onPresentationModeChanged: (Boolean) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var isSettingsOpen by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.startPolling()
    }

    LaunchedEffect(state.settings.presentationModeEnabled) {
        onPresentationModeChanged(state.settings.presentationModeEnabled)
    }

    LanClipboardTheme {
        Surface(color = ScreenBackground) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isWideLayout = maxWidth >= 920.dp

                    if (isWideLayout) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            HistoryPane(
                                statusText = buildHistoryStatus(state),
                                items = state.items,
                                selectedId = state.selectedId,
                                onSelect = viewModel::select,
                                onOpenSettings = { isSettingsOpen = true },
                                modifier = Modifier
                                    .width(320.dp)
                                    .fillMaxSize()
                            )

                            Spacer(modifier = Modifier.width(16.dp))

                            PreviewPane(
                                item = state.selectedItem,
                                isPinned = state.isPinned,
                                isLoading = state.isLoadingDetail,
                                isRestoring = state.isRestoring,
                                errorMessage = state.errorMessage,
                                onTogglePin = viewModel::pinSelected,
                                onRestore = viewModel::restoreSelected,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                            )
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            HistoryPane(
                                statusText = buildHistoryStatus(state),
                                items = state.items,
                                selectedId = state.selectedId,
                                onSelect = viewModel::select,
                                onOpenSettings = { isSettingsOpen = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(0.42f)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            PreviewPane(
                                item = state.selectedItem,
                                isPinned = state.isPinned,
                                isLoading = state.isLoadingDetail,
                                isRestoring = state.isRestoring,
                                errorMessage = state.errorMessage,
                                onTogglePin = viewModel::pinSelected,
                                onRestore = viewModel::restoreSelected,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(0.58f)
                            )
                        }
                    }
                }
            }

            if (isSettingsOpen) {
                SettingsDialog(
                    initialServerUrl = state.settings.serverUrl,
                    initialPresentationMode = state.settings.presentationModeEnabled,
                    onDismiss = { isSettingsOpen = false },
                    onSave = { serverUrl, presentationModeEnabled ->
                        viewModel.saveSettings(serverUrl, presentationModeEnabled)
                        isSettingsOpen = false
                    }
                )
            }
        }
    }
}

private fun buildHistoryStatus(state: ClipboardUiState): String {
    val connectionText = when (state.connectionStatus) {
        ConnectionStatus.CONNECTED -> STATUS_CONNECTED
        ConnectionStatus.CONNECTING -> STATUS_CONNECTING
        ConnectionStatus.ERROR -> state.errorMessage ?: STATUS_CONNECTION_FAILED
        ConnectionStatus.IDLE -> STATUS_WAITING
    }

    val serverText = state.settings.serverUrl
        .ifBlank { STATUS_NO_SERVER }
        .removePrefix("http://")
        .removePrefix("https://")
        .removeSuffix("/")

    return "$connectionText  |  $serverText"
}
