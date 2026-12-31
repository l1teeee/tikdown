package com.personal.tiktokdl.ui

data class EngineUiState(
    val version: String? = null,
    val isUpdating: Boolean = false,
    val message: String? = null,
    val failed: Boolean = false,
)
