package com.codex.lanclipboard.ui.components

import androidx.compose.ui.geometry.Offset

internal data class ImagePreviewViewportState(
    val scale: Float = 1f,
    val offset: Offset = Offset.Zero
) {
    fun applyGesture(
        zoomChange: Float,
        panChange: Offset,
        viewportWidthPx: Float,
        viewportHeightPx: Float,
        minScale: Float = 1f,
        maxScale: Float = 4f
    ): ImagePreviewViewportState {
        val updatedScale = (scale * zoomChange).coerceIn(minScale, maxScale)

        if (updatedScale <= minScale) {
            return ImagePreviewViewportState(scale = minScale, offset = Offset.Zero)
        }

        return ImagePreviewViewportState(
            scale = updatedScale,
            offset = (offset + panChange).coerceWithinBounds(
                scale = updatedScale,
                widthPx = viewportWidthPx,
                heightPx = viewportHeightPx
            )
        )
    }
}

internal fun Offset.coerceWithinBounds(
    scale: Float,
    widthPx: Float,
    heightPx: Float
): Offset {
    val maxX = ((widthPx * scale) - widthPx).coerceAtLeast(0f) / 2f
    val maxY = ((heightPx * scale) - heightPx).coerceAtLeast(0f) / 2f

    return Offset(
        x = x.coerceIn(-maxX, maxX),
        y = y.coerceIn(-maxY, maxY)
    )
}
