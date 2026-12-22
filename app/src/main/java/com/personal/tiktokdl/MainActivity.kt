package com.personal.tiktokdl

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.personal.tiktokdl.data.DownloadedVideo
import com.personal.tiktokdl.ui.AppRoot
import com.personal.tiktokdl.ui.DownloadViewModel
import com.personal.tiktokdl.ui.theme.AppTheme

class MainActivity : ComponentActivity() {
    private val viewModel: DownloadViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            AppTheme {
                AppRoot(viewModel, onOpenVideo = ::openVideo)
            }
        }
        if (savedInstanceState == null) {
            handleShareIntent(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshLibrary()
    }

    private fun openVideo(video: DownloadedVideo) {
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(video.uri, video.mimeType)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            viewModel.showError("No hay una app para reproducir el video")
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShareIntent(intent)
    }

    private fun handleShareIntent(intent: Intent) {
        if (intent.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            intent.getStringExtra(Intent.EXTRA_TEXT)?.let { viewModel.onSharedText(it) }
        }
    }
}
