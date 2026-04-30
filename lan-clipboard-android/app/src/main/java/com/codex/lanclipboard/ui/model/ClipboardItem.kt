package com.codex.lanclipboard.ui.model

data class ClipboardItem(
    val id: String,
    val type: ClipboardItemType,
    val summary: String,
    val plainText: String,
    val formattedText: String,
    val imageUrl: String?,
    val createdAt: String,
    val richBlocks: List<String>
)

enum class ClipboardItemType {
    TEXT,
    JSON,
    RICH_TEXT,
    IMAGE;

    companion object {
        fun fromWire(value: String): ClipboardItemType {
            return when (value.lowercase()) {
                "json" -> JSON
                "rich_text" -> RICH_TEXT
                "image" -> IMAGE
                else -> TEXT
            }
        }
    }
}
