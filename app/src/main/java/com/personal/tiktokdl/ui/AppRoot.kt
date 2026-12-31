package com.personal.tiktokdl.ui

import android.Manifest
import android.content.ClipboardManager
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.tiktokdl.data.LibraryItem
import com.personal.tiktokdl.data.TaskStatus
import com.personal.tiktokdl.data.isActive
import com.personal.tiktokdl.ui.components.BottomBar
import com.personal.tiktokdl.ui.components.BottomBarItem
import com.personal.tiktokdl.ui.theme.Palette

@Composable
fun AppRoot(viewModel: DownloadViewModel, onOpenItem: (LibraryItem) -> Unit) {
    val url by viewModel.url.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val format by viewModel.format.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val items by viewModel.items.collectAsStateWithLifecycle()
    val engine by viewModel.engine.collectAsStateWithLifecycle()
    val activeSessions by viewModel.activeSessions.collectAsStateWithLifecycle()
    val login by viewModel.login.collectAsStateWithLifecycle()

    var tab by rememberSaveable { mutableIntStateOf(0) }
    var lastSeenTaskId by rememberSaveable { mutableLongStateOf(0L) }
    val newestTaskId = tasks.maxOfOrNull { it.id } ?: 0L
    LaunchedEffect(newestTaskId) {
        if (newestTaskId > lastSeenTaskId) {
            lastSeenTaskId = newestTaskId
            tab = 0
        }
    }

    val context = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }
    val hasActiveTask = tasks.any { it.isActive }
    LaunchedEffect(hasActiveTask) {
        if (hasActiveTask && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val activeLogin = login
    if (activeLogin != null) {
        LoginScreen(
            platform = activeLogin.platform,
            loginUrl = viewModel.loginUrl(activeLogin.platform),
            onPageChanged = viewModel::finishLoginIfReady,
            onClose = viewModel::closeLogin,
        )
        return
    }

    val highlightedUris = remember(tasks) {
        tasks.asSequence()
            .mapNotNull { it.status as? TaskStatus.Saved }
            .flatMap { it.uris.asSequence() }
            .toSet()
    }
    val taskActions = remember(viewModel, onOpenItem) {
        TaskActions(
            onCancel = viewModel::cancelTask,
            onRetry = viewModel::retryTask,
            onSignIn = { task -> viewModel.openLogin(task.platform, task.id) },
            onDismiss = viewModel::dismissTask,
        )
    }
    val itemActions = remember(viewModel, onOpenItem) {
        ItemActions(
            onOpen = onOpenItem,
            onConvert = viewModel::convertToMp3,
            onDelete = viewModel::deleteItem,
        )
    }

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
                    message = message,
                    format = format,
                    tasks = tasks,
                    items = items,
                    loginPlatforms = viewModel.loginPlatforms,
                    activeSessions = activeSessions,
                    highlightedUris = highlightedUris,
                    loadThumbnail = viewModel::loadThumbnail,
                    onUrlChange = viewModel::onUrlChange,
                    onPaste = {
                        val clip = context.getSystemService(ClipboardManager::class.java)?.primaryClip
                        if (clip != null && clip.itemCount > 0) {
                            clip.getItemAt(0)?.coerceToText(context)?.toString()?.let(viewModel::onUrlChange)
                        }
                    },
                    onClear = viewModel::clearUrl,
                    onSubmit = viewModel::submitUrl,
                    onSelectFormat = viewModel::selectFormat,
                    taskActions = taskActions,
                    itemActions = itemActions,
                    modifier = Modifier.fillMaxSize(),
                )
                1 -> LibraryScreen(
                    items = items,
                    highlightedUris = highlightedUris,
                    loadThumbnail = viewModel::loadThumbnail,
                    itemActions = itemActions,
                    modifier = Modifier.fillMaxSize(),
                )
                else -> {
                    LaunchedEffect(Unit) { viewModel.refreshSessions() }
                    SettingsScreen(
                        engine = engine,
                        canUpdateEngine = !engine.isUpdating && !hasActiveTask,
                        loginPlatforms = viewModel.loginPlatforms,
                        activeSessions = activeSessions,
                        onUpdateEngine = viewModel::updateEngine,
                        onSignIn = { platform -> viewModel.openLogin(platform) },
                        onSignOut = viewModel::signOut,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}
