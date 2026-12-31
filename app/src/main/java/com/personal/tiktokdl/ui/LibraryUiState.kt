package com.personal.tiktokdl.ui

import com.personal.tiktokdl.data.LibraryItem
import com.personal.tiktokdl.data.StorageSpace

/**
 * Items and storage are published together because a list keeps its first visible item, so a
 * storage card that arrived later would land above the screen.
 */
data class LibraryUiState(
    val items: List<LibraryItem>,
    val storage: StorageSpace?,
)
