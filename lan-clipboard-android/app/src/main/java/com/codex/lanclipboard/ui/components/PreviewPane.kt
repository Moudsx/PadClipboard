package com.codex.lanclipboard.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import coil.size.Size
import com.codex.lanclipboard.ui.model.ClipboardItem
import com.codex.lanclipboard.ui.model.ClipboardItemType
import com.codex.lanclipboard.ui.theme.SurfacePrimary
import com.codex.lanclipboard.ui.theme.SurfaceSecondary
import com.codex.lanclipboard.ui.theme.TextPrimary
import com.codex.lanclipboard.ui.theme.TextSecondary

private const val LABEL_PREVIEW = "\u9884\u89c8\u533a"
private const val LABEL_UNPIN = "\u53d6\u6d88\u56fa\u5b9a"
private const val LABEL_PIN = "\u56fa\u5b9a"
private const val LABEL_RESTORING = "\u6062\u590d\u4e2d"
private const val LABEL_RESTORE = "\u6062\u590d\u5230\u7535\u8111"
private const val LABEL_LOADING_PREVIEW = "\u6b63\u5728\u52a0\u8f7d\u9884\u89c8..."
private const val LABEL_PREVIEW_UNAVAILABLE = "\u9884\u89c8\u6682\u65f6\u4e0d\u53ef\u7528"
private const val LABEL_PREVIEW_EMPTY = "\u8fd8\u6ca1\u6709\u53ef\u9884\u89c8\u7684\u5185\u5bb9"
private const val LABEL_PREVIEW_HINT =
    "\u5148\u5728\u8bbe\u7f6e\u91cc\u586b\u5199\u4e3b\u673a\u5730\u5740\uff0c" +
        "\u518d\u5728\u7535\u8111\u7aef\u590d\u5236\u5185\u5bb9\u540e\u7b49\u5f85\u81ea\u52a8\u5237\u65b0\u6216\u70b9\u9009\u5217\u8868\u9879\u3002"
private const val LABEL_NO_SUMMARY = "\u65e0\u6458\u8981"
private const val LABEL_IMAGE_UNAVAILABLE = "\u56fe\u7247\u5730\u5740\u4e0d\u53ef\u7528"
private const val LABEL_IMAGE_FULLSCREEN = "\u70b9\u51fb\u67e5\u770b\u5927\u56fe"
private const val LABEL_IMAGE_GESTURE_HINT = "\u53cc\u6307\u7f29\u653e\uff0c\u62d6\u52a8\u67e5\u770b\u7ec6\u8282"
private const val LABEL_CLOSE_FULLSCREEN = "\u5173\u95ed\u5168\u5c4f\u9884\u89c8"

@Composable
fun PreviewPane(
    item: ClipboardItem?,
    isPinned: Boolean,
    isLoading: Boolean,
    isRestoring: Boolean,
    errorMessage: String?,
    onTogglePin: () -> Unit,
    onRestore: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFullscreenImageOpen by remember(item?.id) { mutableStateOf(false) }
    val selectedItem = item

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(SurfacePrimary)
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = LABEL_PREVIEW,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = onTogglePin, enabled = item != null) {
                Text(if (isPinned) LABEL_UNPIN else LABEL_PIN)
            }
            OutlinedButton(onClick = onRestore, enabled = item != null && !isRestoring) {
                Text(if (isRestoring) LABEL_RESTORING else LABEL_RESTORE)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (selectedItem == null) {
            EmptyPreviewState(
                isLoading = isLoading,
                errorMessage = errorMessage,
                modifier = Modifier.fillMaxSize()
            )
            return
        }

        when (selectedItem.type) {
            ClipboardItemType.JSON -> JsonViewer(
                text = selectedItem.formattedText.ifBlank { selectedItem.plainText },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            ClipboardItemType.IMAGE -> ImagePreviewPane(
                imageUrl = selectedItem.imageUrl,
                summary = selectedItem.summary,
                onOpenFullscreen = { isFullscreenImageOpen = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            ClipboardItemType.RICH_TEXT -> ScrollableTextPane(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                selectedItem.richBlocks.forEach { block ->
                    Text(text = block, color = TextPrimary)
                }
            }

            ClipboardItemType.TEXT -> ScrollableTextPane(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Text(text = selectedItem.plainText, color = TextPrimary)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = selectedItem.summary.ifBlank { LABEL_NO_SUMMARY },
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }

    if (isFullscreenImageOpen && selectedItem?.type == ClipboardItemType.IMAGE) {
        FullscreenImageDialog(
            imageUrl = selectedItem.imageUrl,
            summary = selectedItem.summary,
            onDismiss = { isFullscreenImageOpen = false }
        )
    }
}

@Composable
private fun EmptyPreviewState(
    isLoading: Boolean,
    errorMessage: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceSecondary)
            .padding(24.dp)
    ) {
        Text(
            text = when {
                isLoading -> LABEL_LOADING_PREVIEW
                errorMessage != null -> LABEL_PREVIEW_UNAVAILABLE
                else -> LABEL_PREVIEW_EMPTY
            },
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = errorMessage ?: LABEL_PREVIEW_HINT,
            color = TextSecondary
        )
    }
}

@Composable
private fun ScrollableTextPane(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceSecondary)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}

@Composable
private fun ImagePreviewPane(
    imageUrl: String?,
    summary: String,
    onOpenFullscreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceSecondary)
            .padding(12.dp)
    ) {
        if (imageUrl.isNullOrBlank()) {
            Text(
                text = LABEL_IMAGE_UNAVAILABLE,
                color = TextSecondary,
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenFullscreen)
            ) {
                HighQualityAsyncImage(
                    imageUrl = imageUrl,
                    contentDescription = summary,
                    modifier = Modifier.fillMaxSize()
                )

                Text(
                    text = LABEL_IMAGE_FULLSCREEN,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun FullscreenImageDialog(
    imageUrl: String?,
    summary: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.96f))
                .padding(20.dp)
        ) {
            if (imageUrl.isNullOrBlank()) {
                Text(
                    text = LABEL_IMAGE_UNAVAILABLE,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = summary.ifBlank { LABEL_PREVIEW },
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = LABEL_CLOSE_FULLSCREEN,
                                tint = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = LABEL_IMAGE_GESTURE_HINT,
                        color = Color.White.copy(alpha = 0.78f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    ZoomableImageViewport(
                        imageUrl = imageUrl,
                        summary = summary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ZoomableImageViewport(
    imageUrl: String,
    summary: String,
    modifier: Modifier = Modifier
) {
    var viewportState by remember(imageUrl) { mutableStateOf(ImagePreviewViewportState()) }
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color.Black)
            .padding(12.dp)
    ) {
        val viewportWidthPx = with(density) { maxWidth.toPx() }
        val viewportHeightPx = with(density) { maxHeight.toPx() }
        val transformableState = rememberTransformableState { zoomChange, panChange, _ ->
            viewportState = viewportState.applyGesture(
                zoomChange = zoomChange,
                panChange = panChange,
                viewportWidthPx = viewportWidthPx,
                viewportHeightPx = viewportHeightPx
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black)
        ) {
            HighQualityAsyncImage(
                imageUrl = imageUrl,
                contentDescription = summary,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = viewportState.scale
                        scaleY = viewportState.scale
                        translationX = viewportState.offset.x
                        translationY = viewportState.offset.y
                    }
                    .transformable(state = transformableState)
            )
        }
    }
}

@Composable
private fun HighQualityAsyncImage(
    imageUrl: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val request = remember(context, imageUrl) {
        ImageRequest.Builder(context)
            .data(imageUrl)
            .size(Size.ORIGINAL)
            .precision(Precision.EXACT)
            .crossfade(true)
            .build()
    }

    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        filterQuality = FilterQuality.High,
        modifier = modifier
    )
}
