package com.personal.tiktokdl

import android.app.ActivityManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.os.PowerManager
import com.personal.tiktokdl.data.MediaTask
import com.personal.tiktokdl.data.TaskSource
import com.personal.tiktokdl.data.TaskStatus
import com.personal.tiktokdl.data.isActive
import com.personal.tiktokdl.domain.Platform
import com.personal.tiktokdl.domain.displayTitle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private data class QueueProgress(val title: String, val percent: Int?, val waiting: Int)

class DownloadService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val queue get() = (application as TikdownApp).container.queue
    private lateinit var notifications: NotificationManager
    private lateinit var wakeLock: PowerManager.WakeLock
    private var lastStartId = 0
    private var collectorsStarted = false

    override fun onCreate() {
        super.onCreate()
        notifications = getSystemService(NotificationManager::class.java)
        notifications.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Descargas", NotificationManager.IMPORTANCE_LOW),
        )
        wakeLock = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "tikdown:downloads")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        lastStartId = startId
        val progress = queueProgress(queue.tasks.value)
        startForeground(
            1,
            progressNotification(progress ?: QueueProgress("Descargando", null, 0)),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
        )
        if (progress == null) {
            stopWhenIdle(startId)
            return START_NOT_STICKY
        }
        if (!wakeLock.isHeld) wakeLock.acquire(6L * 60 * 60 * 1000)
        if (!collectorsStarted) {
            collectorsStarted = true
            collectProgress()
            collectResults()
        }
        return START_NOT_STICKY
    }

    private fun collectProgress() {
        scope.launch {
            queue.tasks.map(::queueProgress).distinctUntilChanged().conflate().collect { progress ->
                if (progress == null) {
                    stopWhenIdle(lastStartId)
                } else {
                    notifications.notify(1, progressNotification(progress))
                    delay(500)
                }
            }
        }
    }

    private fun stopWhenIdle(startId: Int) {
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf(startId)
    }

    private fun collectResults() {
        scope.launch {
            val announced = mutableSetOf<Long>()
            queue.tasks.collect { tasks ->
                announced.retainAll(tasks.map { it.id }.toSet())
                for (task in tasks) {
                    if (task.isActive) {
                        announced.remove(task.id)
                    } else if (announced.add(task.id) && !appIsVisible()) {
                        notifications.notify(task.id.toInt() + 1, resultNotification(task))
                    }
                }
            }
        }
    }

    private fun queueProgress(tasks: List<MediaTask>): QueueProgress? {
        val shown = tasks.firstOrNull { it.status is TaskStatus.Running || it.status is TaskStatus.Saving }
            ?: tasks.firstOrNull { it.status is TaskStatus.Queued }
            ?: return null
        val title = if (shown.status is TaskStatus.Saving) {
            "Guardando"
        } else {
            when (shown.source) {
                is TaskSource.Conversion -> "Convirtiendo a MP3"
                is TaskSource.Link -> if (shown.platform == Platform.OTHER) {
                    "Descargando"
                } else {
                    "Descargando de ${shown.platform.label}"
                }
            }
        }
        val percent = (shown.status as? TaskStatus.Running)?.percent?.toInt()?.coerceIn(0, 100)
        val waiting = tasks.count { it.id != shown.id && it.status is TaskStatus.Queued }
        return QueueProgress(title, percent, waiting)
    }

    private fun progressNotification(progress: QueueProgress): Notification =
        Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_mark)
            .setColor(getColor(R.color.ember))
            .setContentTitle(progress.title)
            .setContentText(if (progress.waiting > 0) "${progress.waiting} en cola" else null)
            .setContentIntent(launchIntent())
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setProgress(100, progress.percent ?: 0, progress.percent == null)
            .build()

    private fun resultNotification(task: MediaTask): Notification {
        val (title, text) = when (val status = task.status) {
            is TaskStatus.Saved -> "Guardado en la galería" to
                if (status.fileNames.size == 1) displayTitle(status.fileNames.single())
                else "${status.fileNames.size} archivos"
            is TaskStatus.Failed -> {
                val failedTitle = if (task.source is TaskSource.Conversion) "No se pudo convertir"
                    else "No se pudo descargar"
                failedTitle to "Abre tikdown para ver el motivo"
            }
            else -> error("Task is still active")
        }
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_mark)
            .setColor(getColor(R.color.ember))
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(launchIntent())
            .setAutoCancel(true)
            .build()
    }

    private fun appIsVisible(): Boolean {
        val state = ActivityManager.RunningAppProcessInfo()
        ActivityManager.getMyMemoryState(state)
        return state.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND
    }

    private fun launchIntent(): PendingIntent {
        val intent = Intent(this, MainActivity::class.java).apply {
            action = Intent.ACTION_MAIN
            addCategory(Intent.CATEGORY_LAUNCHER)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onTimeout(startId: Int, fgsType: Int) {
        stopSelf()
    }

    override fun onDestroy() {
        scope.cancel()
        if (wakeLock.isHeld) wakeLock.release()
        super.onDestroy()
    }

    private companion object {
        const val CHANNEL_ID = "downloads"
    }
}
