package com.codex.lanclipboard.ui

import com.codex.lanclipboard.data.AppSettings
import com.codex.lanclipboard.data.ClipboardRepositoryContract
import com.codex.lanclipboard.data.SettingsStoreContract
import com.codex.lanclipboard.ui.model.ClipboardItem
import com.codex.lanclipboard.ui.model.ClipboardItemType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ClipboardViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun keepsPinnedItemSelectedAfterRefreshWhenIdStillExists() = runTest(dispatcher) {
        val repository = FakeClipboardRepository(
            first = listOf(sampleItem(id = "1"), sampleItem(id = "2")),
            second = listOf(sampleItem(id = "2"), sampleItem(id = "1"))
        )
        val settingsStore = FakeSettingsStore()

        val viewModel = ClipboardViewModel(repository, settingsStore)
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.refresh()
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.select("2")
        viewModel.pinSelected()
        viewModel.refresh()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals("2", viewModel.uiState.value.selectedId)
        assertTrue(viewModel.uiState.value.isPinned)
    }

    @Test
    fun refreshSelectsNewestItemWhenNotPinnedAndNewContentArrives() = runTest(dispatcher) {
        val repository = FakeClipboardRepository(
            first = listOf(sampleItem(id = "1"), sampleItem(id = "2")),
            second = listOf(sampleItem(id = "3"), sampleItem(id = "1"), sampleItem(id = "2")),
            detailItems = mapOf(
                "1" to sampleItem(id = "1", plainText = "detail-1"),
                "2" to sampleItem(id = "2", plainText = "detail-2"),
                "3" to sampleItem(id = "3", plainText = "detail-3")
            )
        )
        val settingsStore = FakeSettingsStore(AppSettings(serverUrl = "http://127.0.0.1:5337/"))

        val viewModel = ClipboardViewModel(repository, settingsStore)
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.refresh()
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.select("2")
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.refresh()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals("3", viewModel.uiState.value.selectedId)
        assertEquals("detail-3", viewModel.uiState.value.selectedItem?.plainText)
    }

    @Test
    fun saveSettingsUpdatesServerUrlAndPresentationMode() = runTest(dispatcher) {
        val repository = FakeClipboardRepository(
            first = listOf(sampleItem(id = "1")),
            second = listOf(sampleItem(id = "1"))
        )
        val settingsStore = FakeSettingsStore()

        val viewModel = ClipboardViewModel(repository, settingsStore)
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.saveSettings("http://10.0.0.8:5337/", true)
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals("http://10.0.0.8:5337/", viewModel.uiState.value.settings.serverUrl)
        assertTrue(viewModel.uiState.value.settings.presentationModeEnabled)
    }

    @Test
    fun refreshDoesNotReloadSelectedDetailWhenSelectionStaysTheSame() = runTest(dispatcher) {
        val repository = FakeClipboardRepository(
            first = listOf(sampleItem(id = "1"), sampleItem(id = "2")),
            second = listOf(sampleItem(id = "1"), sampleItem(id = "2")),
            detailItems = mapOf(
                "1" to sampleItem(id = "1", plainText = "detail-1")
            )
        )
        val settingsStore = FakeSettingsStore(AppSettings(serverUrl = "http://127.0.0.1:5337/"))

        val viewModel = ClipboardViewModel(repository, settingsStore)
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.refresh()
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.refresh()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, repository.fetchItemCalls)
        assertEquals("detail-1", viewModel.uiState.value.selectedItem?.plainText)
    }

    @Test
    fun restoreSelectedDelegatesToRepository() = runTest(dispatcher) {
        val repository = FakeClipboardRepository(
            first = listOf(sampleItem(id = "1")),
            second = listOf(sampleItem(id = "1")),
            detailItems = mapOf(
                "1" to sampleItem(id = "1", plainText = "detail-1")
            )
        )
        val settingsStore = FakeSettingsStore(AppSettings(serverUrl = "http://127.0.0.1:5337/"))

        val viewModel = ClipboardViewModel(repository, settingsStore)
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.refresh()
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.restoreSelected()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals("1", repository.restoredItemId)
        assertTrue(!viewModel.uiState.value.isRestoring)
    }

    private class FakeClipboardRepository(
        private val first: List<ClipboardItem>,
        private val second: List<ClipboardItem>,
        private val detailItems: Map<String, ClipboardItem> = emptyMap()
    ) : ClipboardRepositoryContract {
        private var count = 0
        var fetchItemCalls = 0
            private set
        var restoredItemId: String? = null
            private set

        override suspend fun fetchHistory(baseUrl: String): List<ClipboardItem> {
            count += 1
            return if (count == 1) first else second
        }

        override suspend fun fetchItem(baseUrl: String, id: String): ClipboardItem {
            fetchItemCalls += 1
            return detailItems[id] ?: fallbackItem(id)
        }

        override suspend fun restoreItem(baseUrl: String, id: String) {
            restoredItemId = id
        }

        private fun fallbackItem(id: String): ClipboardItem {
            return ClipboardItem(
                id = id,
                type = ClipboardItemType.JSON,
                summary = id,
                plainText = "{}",
                formattedText = "{\n}",
                imageUrl = null,
                createdAt = "2026-04-30T10:42:18+08:00",
                richBlocks = emptyList()
            )
        }
    }

    private class FakeSettingsStore(
        initialSettings: AppSettings = AppSettings()
    ) : SettingsStoreContract {
        private val settingsState = MutableStateFlow(initialSettings)
        override val settings: Flow<AppSettings> = settingsState.asStateFlow()

        override suspend fun updateServerUrl(value: String) {
            settingsState.value = settingsState.value.copy(serverUrl = value)
        }

        override suspend fun updatePresentationMode(enabled: Boolean) {
            settingsState.value = settingsState.value.copy(presentationModeEnabled = enabled)
        }
    }

    private fun sampleItem(
        id: String,
        plainText: String = "{}"
    ): ClipboardItem {
        return ClipboardItem(
            id = id,
            type = ClipboardItemType.JSON,
            summary = id,
            plainText = plainText,
            formattedText = "{\n}",
            imageUrl = null,
            createdAt = "2026-04-30T10:42:18+08:00",
            richBlocks = emptyList()
        )
    }
}
