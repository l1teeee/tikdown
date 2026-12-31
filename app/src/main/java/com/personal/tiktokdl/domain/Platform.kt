package com.personal.tiktokdl.domain

enum class Platform(val label: String, private val hostPattern: Regex?) {
    TIKTOK("TikTok", Regex("""(?:^|\.)tiktok\.com$""")),
    INSTAGRAM("Instagram", Regex("""(?:^|\.)instagram\.com$""")),
    FACEBOOK("Facebook", Regex("""(?:^|\.)(?:facebook\.com|fb\.watch|fb\.com)$""")),
    YOUTUBE("YouTube", Regex("""(?:^|\.)(?:youtube\.com|youtu\.be)$""")),
    X("X", Regex("""(?:^|\.)(?:x\.com|twitter\.com)$""")),
    REDDIT("Reddit", Regex("""(?:^|\.)(?:reddit\.com|redd\.it)$""")),
    PINTEREST("Pinterest", Regex("""(?:^|\.)(?:pinterest\.[a-z.]{2,6}|pin\.it)$""")),
    VIMEO("Vimeo", Regex("""(?:^|\.)vimeo\.com$""")),
    TWITCH("Twitch", Regex("""(?:^|\.)twitch\.tv$""")),
    SOUNDCLOUD("SoundCloud", Regex("""(?:^|\.)soundcloud\.com$""")),
    OTHER("Otros", null);

    internal fun matchesHost(host: String): Boolean = hostPattern?.containsMatchIn(host) == true
}

fun hostOf(url: String): String? =
    Regex("""^https?://(?:[^/@]*@)?([^/:?#]+)""", RegexOption.IGNORE_CASE)
        .find(url)?.groupValues?.get(1)?.lowercase()?.removePrefix("www.")

fun platformOf(url: String): Platform {
    val host = hostOf(url) ?: return Platform.OTHER
    return Platform.entries.firstOrNull { it.matchesHost(host) } ?: Platform.OTHER
}
