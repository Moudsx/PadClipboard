package com.codex.lanclipboard.data.model

data class ClipboardHistoryItemDto(
    val id: String,
    val type: String,
    val summary: String,
    val createdAt: String
)

data class ClipboardItemDto(
    val id: String,
    val type: String,
    val summary: String,
    val plainText: String?,
    val formattedText: String?,
    val imageUrl: String?,
    val richBlocks: List<RichTextBlockDto>?,
    val createdAt: String
)

data class RichTextBlockDto(
    val kind: String,
    val text: String
)
