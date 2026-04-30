package com.codex.lanclipboard.ui.components

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertEquals
import org.junit.Test

class ImagePreviewViewportStateTest {
    @Test
    fun applyGestureClampsPanToViewportBounds() {
        val state = ImagePreviewViewportState(
            scale = 1f,
            offset = Offset.Zero
        )

        val updated = state.applyGesture(
            zoomChange = 3f,
            panChange = Offset(x = 500f, y = -500f),
            viewportWidthPx = 200f,
            viewportHeightPx = 100f
        )

        assertEquals(3f, updated.scale)
        assertEquals(Offset(x = 200f, y = -100f), updated.offset)
    }

    @Test
    fun applyGestureResetsOffsetWhenZoomReturnsToBaseScale() {
        val state = ImagePreviewViewportState(
            scale = 2f,
            offset = Offset(x = 40f, y = -24f)
        )

        val updated = state.applyGesture(
            zoomChange = 0.4f,
            panChange = Offset(x = 30f, y = 30f),
            viewportWidthPx = 200f,
            viewportHeightPx = 100f
        )

        assertEquals(1f, updated.scale)
        assertEquals(Offset.Zero, updated.offset)
    }
}
