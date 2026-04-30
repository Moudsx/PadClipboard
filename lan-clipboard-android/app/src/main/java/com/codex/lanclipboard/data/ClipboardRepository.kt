package com.codex.lanclipboard.data

import com.codex.lanclipboard.ui.model.ClipboardItem
import com.codex.lanclipboard.ui.model.ClipboardItemType

interface ClipboardRepositoryContract {
    suspend fun fetchHistory(baseUrl: String): List<ClipboardItem>
    suspend fun fetchItem(baseUrl: String, id: String): ClipboardItem
    suspend fun restoreItem(baseUrl: String, id: String)
}

class ClipboardRepository(
    private val remoteDataSource: ClipboardRemoteDataSource
) : ClipboardRepositoryContract {
    override suspend fun fetchHistory(baseUrl: String): List<ClipboardItem> {
        return remoteDataSource.getHistory(baseUrl).map(::mapSummaryItem)
    }

    override suspend fun fetchItem(baseUrl: String, id: String): ClipboardItem {
        return mapDetailedItem(baseUrl, remoteDataSource.getEntry(baseUrl, id))
    }

    override suspend fun restoreItem(baseUrl: String, id: String) {
        remoteDataSource.restoreEntry(baseUrl, id)
    }

    private fun resolveImageUrl(baseUrl: String, imageUrl: String): String {
        if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://")) {
            return imageUrl
        }

        val normalizedBaseUrl = if (baseUrl.endsWith("/")) {
            baseUrl.removeSuffix("/")
        } else {
            baseUrl
        }

        return "$normalizedBaseUrl$imageUrl"
    }

    private fun mapSummaryItem(dto: com.codex.lanclipboard.data.model.ClipboardHistoryItemDto): ClipboardItem {
        return ClipboardItem(
            id = dto.id,
            type = ClipboardItemType.fromWire(dto.type),
            summary = dto.summary,
            plainText = "",
            formattedText = "",
            imageUrl = null,
            createdAt = dto.createdAt,
            richBlocks = emptyList()
        )
    }

    private fun mapDetailedItem(baseUrl: String, dto: com.codex.lanclipboard.data.model.ClipboardItemDto): ClipboardItem {
        return ClipboardItem(
            id = dto.id,
            type = ClipboardItemType.fromWire(dto.type),
            summary = dto.summary,
            plainText = dto.plainText.orEmpty(),
            formattedText = dto.formattedText.orEmpty(),
            imageUrl = dto.imageUrl?.let { resolveImageUrl(baseUrl, it) },
            createdAt = dto.createdAt,
            richBlocks = dto.richBlocks.orEmpty().map { block -> block.text }
        )
    }
}
