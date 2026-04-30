package com.codex.lanclipboard.data

import com.codex.lanclipboard.data.model.ClipboardItemDto
import com.codex.lanclipboard.data.model.ClipboardHistoryItemDto

interface ClipboardRemoteDataSource {
    suspend fun getHistory(baseUrl: String): List<ClipboardHistoryItemDto>
    suspend fun getEntry(baseUrl: String, id: String): ClipboardItemDto
    suspend fun restoreEntry(baseUrl: String, id: String)
}
