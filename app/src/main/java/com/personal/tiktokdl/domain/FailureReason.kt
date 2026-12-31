package com.personal.tiktokdl.domain

enum class FailureReason(val sessionMayHelp: Boolean) {
    LOGIN_REQUIRED(true),
    UNSUPPORTED_LINK(true),
    NO_MEDIA(true),
    UNAVAILABLE(true),
    RATE_LIMITED(true),
    BLOCKED_BY_SITE(false),
    DRM(false),
    NO_AUDIO(false),
    NO_SPACE(false),
    NETWORK(false),
    UNKNOWN(false),
}
