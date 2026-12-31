package com.personal.tiktokdl

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.personal.tiktokdl.data.LibraryItem
import com.personal.tiktokdl.ui.AppRoot
import com.personal.tiktokdl.ui.DownloadViewModel
import com.personal.tiktokdl.ui.theme.AppTheme

class MainActivity : ComponentActivity() {
    private val viewModel: DownloadViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            splashScreen.setOnExitAnimationListener { splashView ->
                splashView.animate()
                    .alpha(0f)
                    .setDuration(240L)
                    .withEndAction { splashView.remove() }
                    .start()
            }
        }
        setContent {
            AppTheme {
                AppRoot(viewModel, onOpenItem = ::openItem)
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

    private fun openItem(item: LibraryItem) {
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(item.uri, item.mimeType)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            viewModel.showError("No hay una app para abrir el archivo")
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
