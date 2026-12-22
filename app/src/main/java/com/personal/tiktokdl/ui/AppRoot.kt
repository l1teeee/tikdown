package com.personal.tiktokdl.ui

import android.content.ClipboardManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.tiktokdl.data.DownloadedVideo
import com.personal.tiktokdl.ui.components.BottomBar
import com.personal.tiktokdl.ui.components.BottomBarItem
import com.personal.tiktokdl.ui.theme.Palette

@Composable
fun AppRoot(viewModel: DownloadViewModel, onOpenVideo: (DownloadedVideo) -> Unit) {
    val url by viewModel.url.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val videos by viewModel.videos.collectAsStateWithLifecycle()
    val engineVersion by viewModel.engineVersion.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val highlightedUri = (state as? DownloadUiState.Saved)?.uri
    val context = LocalContext.current

    Scaffold(
        containerColor = Palette.Background,
        bottomBar = {
            BottomBar(
                items = listOf(
                    BottomBarItem(Icons.Rounded.Home, "Inicio"),
                    BottomBarItem(Icons.AutoMirrored.Rounded.List, "Biblioteca"),
                    BottomBarItem(Icons.Rounded.Settings, "Ajustes"),
                ),
                selectedIndex = tab,
                onSelect = { tab = it },
            )
        },
    ) { innerPadding ->
        val screenModifier = Modifier.fillMaxSize().padding(innerPadding)
        AnimatedContent(
            targetState = tab,
            transitionSpec = {
                val direction = if (targetState > initialState) 1 else -1
                val enter = fadeIn(tween(durationMillis = 280, easing = FastOutSlowInEasing)) +
                    slideInHorizontally(tween(durationMillis = 280, easing = FastOutSlowInEasing)) { width -> direction * width / 12 }
                val exit = fadeOut(tween(durationMillis = 200)) +
                    slideOutHorizontally(tween(durationMillis = 280, easing = FastOutSlowInEasing)) { width -> -direction * width / 12 }
                (enter togetherWith exit).using(SizeTransform(clip = false))
            },
            label = "tab",
            modifier = screenModifier,
        ) { targetTab ->
            when (targetTab) {
                0 -> HomeScreen(
                    url = url,
                    state = state,
                    videos = videos,
                    highlightedUri = highlightedUri,
                    loadThumbnail = viewModel::loadThumbnail,
                    onUrlChange = viewModel::onUrlChange,
                    onPaste = {
                        val clip = context.getSystemService(ClipboardManager::class.java)?.primaryClip
                        if (clip != null && clip.itemCount > 0) {
                            clip.getItemAt(0)?.coerceToText(context)?.toString()?.let(viewModel::onUrlChange)
                        }
                    },
                    onClear = viewModel::clearUrl,
                    onDownload = viewModel::startDownload,
                    onOpenVideo = onOpenVideo,
                    onDeleteVideo = viewModel::deleteVideo,
                    modifier = Modifier.fillMaxSize(),
                )
                1 -> LibraryScreen(
                    videos = videos,
                    highlightedUri = highlightedUri,
                    loadThumbnail = viewModel::loadThumbnail,
                    onOpenVideo = onOpenVideo,
                    onDeleteVideo = viewModel::deleteVideo,
                    modifier = Modifier.fillMaxSize(),
                )
                else -> SettingsScreen(state, engineVersion, viewModel::updateEngine, modifier = Modifier.fillMaxSize())
            }
        }
    }
}
