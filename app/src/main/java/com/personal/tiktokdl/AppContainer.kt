package com.personal.tiktokdl

import android.content.Context
import android.content.Intent
import com.personal.tiktokdl.data.Engine
import com.personal.tiktokdl.data.MediaDownloader
import com.personal.tiktokdl.data.MediaLibrary
import com.personal.tiktokdl.data.MediaSaver
import com.personal.tiktokdl.data.MediaTaskQueue
import com.personal.tiktokdl.data.SessionStore
import com.personal.tiktokdl.data.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val engine = Engine(appContext)
    val sessions = SessionStore()
    val settings = SettingsStore(appContext)
    val library = MediaLibrary(appContext)
    val queue = MediaTaskQueue(
        scope = scope,
        downloader = MediaDownloader(appContext, engine, sessions),
        saver = MediaSaver(appContext),
        onWorkQueued = {
            appContext.startForegroundService(Intent(appContext, DownloadService::class.java))
        },
    )
}
