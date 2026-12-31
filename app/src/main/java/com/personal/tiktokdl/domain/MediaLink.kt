package com.personal.tiktokdl.domain

private val EXPLICIT_URL = Regex("""https?://[^\s<>"/.]+\.[^\s<>"]+""", RegexOption.IGNORE_CASE)
private val BARE_URL = Regex("""(?<![\w@.-])(?:[a-z0-9-]+\.)+[a-z]{2,}/[^\s<>"]+""", RegexOption.IGNORE_CASE)

fun extractMediaUrl(text: String): String? {
    val url = EXPLICIT_URL.find(text)?.value
        ?: BARE_URL.find(text)?.value?.let { "https://$it" }
        ?: return null
    return url.trimEnd('.', ',', ';', ':', '!', '?', ')', ']', '}', '\'', '…')
}
