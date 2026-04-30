package com.codex.lanclipboard.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.codex.lanclipboard.ui.model.ClipboardItem
import com.codex.lanclipboard.ui.model.ClipboardItemType
import com.codex.lanclipboard.ui.theme.AccentBlueSoft
import com.codex.lanclipboard.ui.theme.RowActiveBackground
import com.codex.lanclipboard.ui.theme.RowBackground
import com.codex.lanclipboard.ui.theme.SurfacePrimary
import com.codex.lanclipboard.ui.theme.TextPrimary
import com.codex.lanclipboard.ui.theme.TextSecondary

private const val TITLE_HISTORY = "\u6700\u8fd1\u526a\u8d34\u677f"
private const val LABEL_RECENT_ONLY = "\u6700\u8fd1 30 \u6761\u6458\u8981"
private const val LABEL_SETTINGS = "\u8bbe\u7f6e"
private const val LABEL_EMPTY_SUMMARY = "(\u7a7a\u5185\u5bb9)"
private const val LABEL_JUST_NOW = "\u521a\u521a"
private const val LABEL_IMAGE = "\u56fe\u7247"
private const val LABEL_RICH_TEXT = "\u5bcc\u6587\u672c"
private const val LABEL_TEXT = "\u6587\u672c"

@Composable
fun HistoryPane(
    statusText: String,
    items: List<ClipboardItem>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val newestItemId = items.firstOrNull()?.id

    LaunchedEffect(newestItemId, selectedId) {
        if (shouldAutoScrollToTop(selectedId = selectedId, newestItemId = newestItemId)) {
            listState.animateScrollToItem(0)
        }
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(SurfacePrimary)
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = TITLE_HISTORY,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = LABEL_SETTINGS,
                    tint = TextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "$statusText  |  $LABEL_RECENT_ONLY",
            color = TextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { it.id }) { item ->
                HistoryRow(
                    item = item,
                    isSelected = item.id == selectedId,
                    onClick = { onSelect(item.id) }
                )
            }
        }
    }
}

internal fun shouldAutoScrollToTop(
    selectedId: String?,
    newestItemId: String?
): Boolean {
    return newestItemId != null && selectedId == newestItemId
}

@Composable
private fun HistoryRow(
    item: ClipboardItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val rowBackground = if (isSelected) RowActiveBackground else RowBackground

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(rowBackground)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            TypeChip(type = item.type)
            Spacer(modifier = Modifier.weight(1f))
            Text(text = formatCreatedAt(item.createdAt), color = TextSecondary)
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = item.summary.ifBlank { LABEL_EMPTY_SUMMARY },
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TypeChip(type: ClipboardItemType) {
    val label = when (type) {
        ClipboardItemType.JSON -> "JSON"
        ClipboardItemType.IMAGE -> LABEL_IMAGE
        ClipboardItemType.RICH_TEXT -> LABEL_RICH_TEXT
        ClipboardItemType.TEXT -> LABEL_TEXT
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(AccentBlueSoft)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text = label, color = TextSecondary)
    }
}

private fun formatCreatedAt(createdAt: String): String {
    return createdAt
        .replace("T", " ")
        .substringBefore("+")
        .substringBefore("Z")
        .takeLast(16)
        .ifBlank { LABEL_JUST_NOW }
}
