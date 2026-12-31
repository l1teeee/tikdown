package com.personal.tiktokdl.ui

import android.Manifest
import android.content.ClipboardManager
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.tiktokdl.data.LibraryItem
import com.personal.tiktokdl.data.TaskStatus
import com.personal.tiktokdl.data.isActive
import com.personal.tiktokdl.domain.MediaKind
import com.personal.tiktokdl.ui.components.HalftoneField
import com.personal.tiktokdl.ui.components.IconDisc
import com.personal.tiktokdl.ui.components.LivingMark
import com.personal.tiktokdl.ui.components.MenuButton
import com.personal.tiktokdl.ui.components.RevealPanel
import com.personal.tiktokdl.ui.components.Segments
import com.personal.tiktokdl.ui.components.fadingTop
import com.personal.tiktokdl.ui.theme.Motion
import com.personal.tiktokdl.ui.theme.Palette
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

private enum class HomePanel { HOW_TO, MP3, SITES }

@Composable
fun AppRoot(viewModel: DownloadViewModel, onOpenItem: (LibraryItem) -> Unit) {
    val url by viewModel.url.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val format by viewModel.format.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val libraryState by viewModel.libraryState.collectAsStateWithLifecycle()
    val engine by viewModel.engine.collectAsStateWithLifecycle()
    val activeSessions by viewModel.activeSessions.collectAsStateWithLifecycle()
    val login by viewModel.login.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { 2 })
    val homeListState = rememberLazyListState()

    var settingsOpen by rememberSaveable { mutableStateOf(false) }
    val openness = remember { Animatable(if (settingsOpen) 1f else 0f) }
    var menuOrigin by remember { mutableStateOf(Offset.Zero) }
    var activePanel by rememberSaveable { mutableStateOf<HomePanel?>(null) }
    var pendingDelete by remember { mutableStateOf<LibraryItem?>(null) }

    LaunchedEffect(settingsOpen) {
        if (settingsOpen) {
            viewModel.refreshSessions()
        }
        val target = if (settingsOpen) 1f else 0f
        if (openness.targetValue != target) {
            val duration = if (settingsOpen) 560 else 420
            openness.animateTo(target, tween(duration, easing = Motion.Emphasized))
        }
    }

    PredictiveBackHandler(enabled = settingsOpen) { progress ->
        try {
            progress.collect { event ->
                openness.snapTo(1f - 0.35f * event.progress)
            }
            settingsOpen = false
        } catch (e: CancellationException) {
            // The handler's scope is already cancelled on back abort, so spring back on the UI scope.
            scope.launch {
                openness.animateTo(1f, Motion.gentle())
            }
            throw e
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .drop(1)
            .collect {
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            }
    }

    var lastSeenTaskId by rememberSaveable { mutableLongStateOf(0L) }
    val newestTaskId = tasks.maxOfOrNull { it.id } ?: 0L
    LaunchedEffect(newestTaskId) {
        if (newestTaskId > lastSeenTaskId) {
            lastSeenTaskId = newestTaskId
            settingsOpen = false
            activePanel = null
            pendingDelete = null
            pagerState.animateScrollToPage(0, animationSpec = Motion.gentle())
            homeListState.animateScrollToItem(0)
        }
    }

    val working = remember(tasks) { tasks.any { it.isActive } }
    val progress = remember(tasks) {
        val running = tasks.firstOrNull { it.status is TaskStatus.Running }?.status as? TaskStatus.Running
        when {
            running != null -> running.percent?.let { (it / 100f).coerceIn(0f, 1f) }
            tasks.any { it.status is TaskStatus.Saving } -> 1f
            else -> null
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }
    LaunchedEffect(working) {
        if (working && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val thumbnails = remember(viewModel) {
        ThumbnailSource(
            cached = viewModel::cachedThumbnail,
            load = viewModel::loadThumbnail,
        )
    }
    val taskActions = remember(viewModel) {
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
            onDelete = { item -> pendingDelete = item },
        )
    }
    val videos = remember(libraryState) {
        libraryState?.items.orEmpty().filter { it.kind == MediaKind.VIDEO }
    }
    val position: () -> Float = { pagerState.currentPage + pagerState.currentPageOffsetFraction }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Palette.Canvas),
    ) {
        HalftoneField(
            active = working,
            progress = progress,
            drift = { position() * 1.6f },
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .align(Alignment.TopCenter),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(Modifier.size(52.dp))
                IconDisc(
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(0, animationSpec = Motion.gentle())
                            homeListState.animateScrollToItem(0)
                        }
                    },
                    contentDescription = "Ir a Inicio",
                ) {
                    LivingMark(
                        active = working,
                        progress = progress,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Segments(
                labels = listOf("Inicio", "Descargas"),
                selectedIndex = pagerState.currentPage,
                position = position,
                onSelect = { page ->
                    scope.launch {
                        pagerState.animateScrollToPage(page, animationSpec = Motion.gentle())
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
            )

            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .fadingTop(18.dp),
            ) { page ->
                if (page == 0) {
                    HomeScreen(
                        url = url,
                        message = message,
                        format = format,
                        working = working,
                        tasks = tasks,
                        items = libraryState?.items,
                        loginPlatforms = viewModel.loginPlatforms,
                        activeSessions = activeSessions,
                        thumbnails = thumbnails,
                        listState = homeListState,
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
                        onOpenItem = onOpenItem,
                        onOpenDownloads = {
                            scope.launch {
                                pagerState.animateScrollToPage(1, animationSpec = Motion.gentle())
                            }
                        },
                        onHowTo = { activePanel = HomePanel.HOW_TO },
                        onMp3 = { activePanel = HomePanel.MP3 },
                        onAccounts = { settingsOpen = true },
                        onSites = { activePanel = HomePanel.SITES },
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    DownloadsScreen(
                        library = libraryState,
                        thumbnails = thumbnails,
                        actions = itemActions,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }

        RevealPanel(
            fraction = { openness.value },
            origin = menuOrigin,
            modifier = Modifier.fillMaxSize(),
        ) {
            SettingsScreen(
                openness = { openness.value },
                engine = engine,
                canUpdateEngine = !engine.isUpdating && !working,
                loginPlatforms = viewModel.loginPlatforms,
                activeSessions = activeSessions,
                onUpdateEngine = viewModel::updateEngine,
                onSignIn = { platform -> viewModel.openLogin(platform) },
                onSignOut = viewModel::signOut,
                modifier = Modifier.fillMaxSize(),
            )
        }

        MenuButton(
            openness = { openness.value },
            contentDescription = if (settingsOpen) "Cerrar ajustes" else "Abrir ajustes",
            onClick = { settingsOpen = !settingsOpen },
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 20.dp, top = 8.dp)
                .onGloballyPositioned { coords ->
                    menuOrigin = coords.boundsInRoot().center
                },
        )

        HowToPanel(
            visible = activePanel == HomePanel.HOW_TO,
            onDismiss = { activePanel = null },
        )
        SitesPanel(
            visible = activePanel == HomePanel.SITES,
            onDismiss = { activePanel = null },
        )
        Mp3Panel(
            visible = activePanel == HomePanel.MP3,
            videos = videos,
            thumbnails = thumbnails,
            onPick = { video ->
                viewModel.convertToMp3(video)
                activePanel = null
                scope.launch {
                    pagerState.animateScrollToPage(0, animationSpec = Motion.gentle())
                }
            },
            onDismiss = { activePanel = null },
        )
        DeletePanel(
            item = pendingDelete,
            onConfirm = { item ->
                pendingDelete = null
                viewModel.deleteItem(item)
            },
            onDismiss = { pendingDelete = null },
        )

        var lastLogin by remember { mutableStateOf<LoginRequest?>(null) }
        if (login != null) {
            lastLogin = login
        }
        AnimatedVisibility(
            visible = login != null,
            enter = fadeIn(tween(220)) + slideInVertically(Motion.gentle()) { it / 8 },
            exit = fadeOut(tween(180)),
            modifier = Modifier.fillMaxSize(),
        ) {
            val request = lastLogin ?: return@AnimatedVisibility
            LoginScreen(
                platform = request.platform,
                loginUrl = viewModel.loginUrl(request.platform),
                onPageChanged = viewModel::finishLoginIfReady,
                onClose = viewModel::closeLogin,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
