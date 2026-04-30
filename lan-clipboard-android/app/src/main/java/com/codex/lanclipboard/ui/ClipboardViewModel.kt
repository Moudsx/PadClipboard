package com.codex.lanclipboard.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codex.lanclipboard.data.AppSettings
import com.codex.lanclipboard.data.ClipboardRepositoryContract
import com.codex.lanclipboard.data.SettingsStoreContract
import com.codex.lanclipboard.ui.model.ClipboardItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class ConnectionStatus {
    IDLE,
    CONNECTING,
    CONNECTED,
    ERROR
}

data class ClipboardUiState(
    val settings: AppSettings = AppSettings(),
    val items: List<ClipboardItem> = emptyList(),
    val selectedId: String? = null,
    val selectedItem: ClipboardItem? = null,
    val isPinned: Boolean = false,
    val isLoadingHistory: Boolean = false,
    val isLoadingDetail: Boolean = false,
    val isRestoring: Boolean = false,
    val errorMessage: String? = null,
    val connectionStatus: ConnectionStatus = ConnectionStatus.IDLE
) {
    val isLoading: Boolean
        get() = isLoadingHistory || isLoadingDetail
}

class ClipboardViewModel(
    private val repository: ClipboardRepositoryContract,
    private val settingsStore: SettingsStoreContract
) : ViewModel() {
    private val _uiState = MutableStateFlow(ClipboardUiState())
    val uiState: StateFlow<ClipboardUiState> = _uiState.asStateFlow()

    private var pollingJob: Job? = null
    private var detailJob: Job? = null

    init {
        viewModelScope.launch {
            settingsStore.settings.collect { settings ->
                _uiState.update { state -> state.copy(settings = settings) }
            }
        }
    }

    fun select(itemId: String) {
        val serverUrl = uiState.value.settings.serverUrl
        val currentState = uiState.value
        if (currentState.selectedId == itemId && currentState.selectedItem?.id == itemId) {
            return
        }

        _uiState.update { state ->
            state.copy(
                selectedId = itemId,
                selectedItem = state.selectedItem?.takeIf { it.id == itemId },
                errorMessage = null
            )
        }
        loadSelectedItem(serverUrl = serverUrl, itemId = itemId)
    }

    fun pinSelected() {
        _uiState.update { state ->
            if (state.selectedId == null) {
                state
            } else {
                state.copy(isPinned = !state.isPinned)
            }
        }
    }

    fun refresh() {
        refreshWithUrl(uiState.value.settings.serverUrl)
    }

    fun startPolling() {
        if (pollingJob?.isActive == true) {
            refresh()
            return
        }

        pollingJob = viewModelScope.launch {
            while (isActive) {
                refresh()
                delay(3_000)
            }
        }
    }

    fun saveSettings(serverUrl: String, presentationModeEnabled: Boolean) {
        val normalizedUrl = serverUrl.trim()
        viewModelScope.launch {
            settingsStore.updateServerUrl(normalizedUrl)
            settingsStore.updatePresentationMode(presentationModeEnabled)
            refreshWithUrl(normalizedUrl)
        }
    }

    fun restoreSelected() {
        val currentUrl = uiState.value.settings.serverUrl.trim()
        val selectedId = uiState.value.selectedId

        if (currentUrl.isBlank()) {
            _uiState.update {
                it.copy(
                    connectionStatus = ConnectionStatus.ERROR,
                    errorMessage = "\u8bf7\u8f93\u5165\u4e3b\u673a\u5730\u5740\u3002"
                )
            }
            return
        }

        if (selectedId == null) {
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isRestoring = true, errorMessage = null) }

            try {
                repository.restoreItem(currentUrl, selectedId)
                _uiState.update { it.copy(isRestoring = false) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Throwable) {
                _uiState.update {
                    it.copy(
                        isRestoring = false,
                        errorMessage = error.message ?: "\u6062\u590d\u5230\u7535\u8111\u5931\u8d25\u3002"
                    )
                }
            }
        }
    }

    private fun refreshWithUrl(serverUrl: String) {
        val currentUrl = serverUrl.trim()
        if (currentUrl.isBlank()) {
            _uiState.update {
                it.copy(
                    connectionStatus = ConnectionStatus.ERROR,
                    errorMessage = "\u8bf7\u8f93\u5165\u4e3b\u673a\u5730\u5740\u3002"
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingHistory = true,
                    errorMessage = null,
                    connectionStatus = ConnectionStatus.CONNECTING
                )
            }

            try {
                val items = repository.fetchHistory(currentUrl)
                var detailToLoad: String? = null

                _uiState.update { state ->
                    val retainedId = when {
                        state.isPinned &&
                            state.selectedId != null &&
                            items.any { it.id == state.selectedId } -> state.selectedId
                        else -> items.firstOrNull()?.id
                    }
                    val summaryItem = retainedId?.let { id -> items.firstOrNull { it.id == id } }
                    val selectedDetail = when {
                        summaryItem == null -> null
                        state.selectedItem?.id == retainedId -> state.selectedItem.mergeSummary(summaryItem)
                        else -> null
                    }
                    val shouldLoadDetail = retainedId != null && selectedDetail == null
                    if (shouldLoadDetail) {
                        detailToLoad = retainedId
                    }

                    state.copy(
                        items = items,
                        selectedId = retainedId,
                        selectedItem = selectedDetail,
                        isLoadingHistory = false,
                        isLoadingDetail = shouldLoadDetail,
                        connectionStatus = ConnectionStatus.CONNECTED
                    )
                }

                if (detailToLoad == null) {
                    detailJob?.cancel()
                } else {
                    loadSelectedItem(serverUrl = currentUrl, itemId = requireNotNull(detailToLoad))
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Throwable) {
                _uiState.update {
                    it.copy(
                        isLoadingHistory = false,
                        connectionStatus = ConnectionStatus.ERROR,
                        errorMessage = error.message ?: "\u8fde\u63a5\u5931\u8d25\u3002"
                    )
                }
            }
        }
    }

    private fun loadSelectedItem(serverUrl: String, itemId: String) {
        val currentUrl = serverUrl.trim()
        if (currentUrl.isBlank()) {
            return
        }

        detailJob?.cancel()
        detailJob = viewModelScope.launch {
            _uiState.update { state ->
                if (state.selectedId != itemId) {
                    state
                } else {
                    state.copy(isLoadingDetail = true, errorMessage = null)
                }
            }

            try {
                val item = repository.fetchItem(currentUrl, itemId)
                _uiState.update { state ->
                    if (state.selectedId != itemId) {
                        state
                    } else {
                        state.copy(
                            selectedItem = item,
                            isLoadingDetail = false
                        )
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Throwable) {
                _uiState.update { state ->
                    if (state.selectedId != itemId) {
                        state
                    } else {
                        state.copy(
                            selectedItem = null,
                            isLoadingDetail = false,
                            errorMessage = error.message ?: "\u9884\u89c8\u52a0\u8f7d\u5931\u8d25\u3002"
                        )
                    }
                }
            }
        }
    }

    private fun ClipboardItem.mergeSummary(summaryItem: ClipboardItem): ClipboardItem {
        return copy(
            type = summaryItem.type,
            summary = summaryItem.summary,
            createdAt = summaryItem.createdAt
        )
    }
}
