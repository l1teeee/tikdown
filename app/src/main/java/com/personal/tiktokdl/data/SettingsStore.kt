package com.personal.tiktokdl.data

import android.content.Context
import androidx.core.content.edit
import com.personal.tiktokdl.domain.DownloadFormat

class SettingsStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var downloadFormat: DownloadFormat
        get() = DownloadFormat.entries.firstOrNull { it.name == prefs.getString("download_format", null) }
            ?: DownloadFormat.BEST
        set(value) {
            prefs.edit { putString("download_format", value.name) }
        }
}
