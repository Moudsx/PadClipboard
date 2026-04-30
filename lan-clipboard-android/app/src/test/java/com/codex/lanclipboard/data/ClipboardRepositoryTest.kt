package com.codex.lanclipboard.data

import com.codex.lanclipboard.data.model.ClipboardItemDto
import com.codex.lanclipboard.data.model.ClipboardHistoryItemDto
import com.codex.lanclipboard.ui.model.ClipboardItemType
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipboardRepositoryTest {
    @Test
    fun fetchHistoryMapsSummaryDtosWithoutHeavyFields() = runTest {
        val remote = object : ClipboardRemoteDataSource {
            override suspend fun getHistory(baseUrl: String): List<ClipboardHistoryItemDto> {
                return listOf(
                    ClipboardHistoryItemDto(
                        id = "1",
                        type = "json",
                        summary = "A",
                        createdAt = "2026-04-30T10:42:18+08:00"
                    )
                )
            }

            override suspend fun getEntry(baseUrl: String, id: String): ClipboardItemDto {
                return ClipboardItemDto(
                    id = id,
                    type = "json",
                    summary = "A",
                    plainText = "{}",
                    formattedText = "{\n}",
                    imageUrl = null,
                    richBlocks = null,
                    createdAt = "2026-04-30T10:42:18+08:00"
                )
            }

            override suspend fun restoreEntry(baseUrl: String, id: String) = Unit
        }

        val repository = ClipboardRepository(remote)
        val items = repository.fetchHistory("http://127.0.0.1:5337/")

        assertEquals("1", items.first().id)
        assertEquals(ClipboardItemType.JSON, items.first().type)
        assertEquals("", items.first().plainText)
        assertEquals("", items.first().formattedText)
        assertTrue(items.first().richBlocks.isEmpty())
    }

    @Test
    fun fetchItemMapsDetailedPayloadAndResolvesImageUrl() = runTest {
        val remote = object : ClipboardRemoteDataSource {
            override suspend fun getHistory(baseUrl: String): List<ClipboardHistoryItemDto> {
                return emptyList()
            }

            override suspend fun getEntry(baseUrl: String, id: String): ClipboardItemDto {
                return ClipboardItemDto(
                    id = id,
                    type = "image",
                    summary = "Image",
                    plainText = null,
                    formattedText = null,
                    imageUrl = "/media/example.png",
                    richBlocks = null,
                    createdAt = "2026-04-30T10:42:18+08:00"
                )
            }

            override suspend fun restoreEntry(baseUrl: String, id: String) = Unit
        }

        val repository = ClipboardRepository(remote)
        val item = repository.fetchItem("http://127.0.0.1:5337/", "img-1")

        assertEquals("img-1", item.id)
        assertEquals(ClipboardItemType.IMAGE, item.type)
        assertEquals("http://127.0.0.1:5337/media/example.png", item.imageUrl)
    }

    @Test
    fun restoreItemDelegatesToRemoteSource() = runTest {
        var restoredId: String? = null
        val remote = object : ClipboardRemoteDataSource {
            override suspend fun getHistory(baseUrl: String): List<ClipboardHistoryItemDto> {
                return emptyList()
            }

            override suspend fun getEntry(baseUrl: String, id: String): ClipboardItemDto {
                throw UnsupportedOperationException("Not used in this test")
            }

            override suspend fun restoreEntry(baseUrl: String, id: String) {
                restoredId = id
            }
        }

        val repository = ClipboardRepository(remote)
        repository.restoreItem("http://127.0.0.1:5337/", "item-7")

        assertEquals("item-7", restoredId)
    }
}
