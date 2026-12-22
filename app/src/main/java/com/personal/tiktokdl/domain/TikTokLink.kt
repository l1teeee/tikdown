package com.personal.tiktokdl.domain

private val TIKTOK_URL = Regex("""https?://(?:[A-Za-z0-9-]+\.)*tiktok\.com/\S+""")

fun extractTikTokUrl(text: String): String? = TIKTOK_URL.find(text)?.value
