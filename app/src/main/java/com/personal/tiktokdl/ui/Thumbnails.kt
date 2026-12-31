package com.personal.tiktokdl.ui

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import java.io.IOException

class ThumbnailSource(
    val cached: (Uri, Int) -> Bitmap?,
    val load: suspend (Uri, Int) -> Bitmap,
)

@Composable
fun rememberThumbnail(
    source: ThumbnailSource,
    uri: Uri?,
    size: Dp,
): ImageBitmap? {
    val sizePx = with(LocalDensity.current) { size.roundToPx() }
    val initial = remember(source, uri, sizePx) {
        uri?.let { source.cached(it, sizePx)?.asImageBitmap() }
    }
    val image by produceState(initialValue = initial, key1 = uri) {
        if (uri == null) {
            value = null
            return@produceState
        }
        val cached = source.cached(uri, sizePx)
        if (cached != null) {
            value = cached.asImageBitmap()
            return@produceState
        }
        value = null
        value = try {
            source.load(uri, sizePx).asImageBitmap()
        } catch (_: IOException) {
            null
        }
    }
    return image
}
