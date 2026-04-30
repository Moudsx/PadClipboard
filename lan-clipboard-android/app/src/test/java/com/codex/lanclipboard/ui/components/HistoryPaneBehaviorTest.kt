package com.codex.lanclipboard.ui.components

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HistoryPaneBehaviorTest {
    @Test
    fun autoScrollsWhenNewestItemIsSelected() {
        assertTrue(shouldAutoScrollToTop(selectedId = "latest", newestItemId = "latest"))
    }

    @Test
    fun doesNotAutoScrollWhenPinnedSelectionIsOlderItem() {
        assertFalse(shouldAutoScrollToTop(selectedId = "older", newestItemId = "latest"))
    }
}
