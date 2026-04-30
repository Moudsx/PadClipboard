package com.codex.lanclipboard.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.codex.lanclipboard.ui.theme.CodeBackground
import com.codex.lanclipboard.ui.theme.TextPrimary

@Composable
fun JsonViewer(
    text: String,
    modifier: Modifier = Modifier
) {
    val horizontalScroll = rememberScrollState()
    val verticalScroll = rememberScrollState()

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(CodeBackground)
            .horizontalScroll(horizontalScroll)
            .verticalScroll(verticalScroll)
            .padding(18.dp)
    ) {
        Text(
            text = text,
            color = TextPrimary,
            fontFamily = FontFamily.Monospace
        )
    }
}
