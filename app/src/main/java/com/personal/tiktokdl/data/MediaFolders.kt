package com.personal.tiktokdl.data

import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import com.personal.tiktokdl.domain.MediaKind
import com.personal.tiktokdl.domain.Platform

internal fun collectionFor(kind: MediaKind): Uri = when (kind) {
    MediaKind.VIDEO -> MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
    MediaKind.AUDIO -> MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
    MediaKind.IMAGE -> MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
}

internal fun rootFolder(kind: MediaKind): String {
    val directory = when (kind) {
        MediaKind.VIDEO -> Environment.DIRECTORY_MOVIES
        MediaKind.AUDIO -> Environment.DIRECTORY_MUSIC
        MediaKind.IMAGE -> Environment.DIRECTORY_PICTURES
    }
    return "$directory/tikdown/"
}

internal fun folderFor(kind: MediaKind, platform: Platform): String = rootFolder(kind) + platform.label

internal fun platformFromFolder(kind: MediaKind, relativePath: String): Platform {
    val root = rootFolder(kind)
    if (!relativePath.startsWith(root)) return Platform.OTHER
    val remainder = relativePath.removePrefix(root).trim('/')
    // Files saved before per-platform folders are all from TikTok.
    if (remainder.isEmpty()) return Platform.TIKTOK
    val folder = remainder.substringBefore('/')
    return Platform.entries.firstOrNull { it.label == folder } ?: Platform.OTHER
}
