package com.codex.lanclipboard

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.codex.lanclipboard.data.ClipboardRepository
import com.codex.lanclipboard.data.RetrofitClipboardRemoteDataSource
import com.codex.lanclipboard.data.SettingsStore
import com.codex.lanclipboard.ui.ClipboardApp
import com.codex.lanclipboard.ui.ClipboardViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repository = ClipboardRepository(RetrofitClipboardRemoteDataSource())
        val settingsStore = SettingsStore(applicationContext)
        val viewModel = ClipboardViewModel(repository, settingsStore)

        setContent {
            ClipboardApp(
                viewModel = viewModel,
                onPresentationModeChanged = ::applyPresentationMode
            )
        }
    }

    private fun applyPresentationMode(enabled: Boolean) {
        val controller = WindowInsetsControllerCompat(window, window.decorView)

        WindowCompat.setDecorFitsSystemWindows(window, !enabled)

        if (enabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}
