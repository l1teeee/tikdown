package com.personal.tiktokdl.domain

import java.time.Instant
import java.time.ZonedDateTime

enum class DateRange { ALL, TODAY, WEEK, MONTH }

fun DateRange.contains(addedEpochSeconds: Long, now: ZonedDateTime): Boolean = when (this) {
    DateRange.ALL -> true
    DateRange.TODAY -> Instant.ofEpochSecond(addedEpochSeconds).atZone(now.zone).toLocalDate() == now.toLocalDate()
    DateRange.WEEK -> !Instant.ofEpochSecond(addedEpochSeconds).isBefore(now.minusDays(7).toInstant())
    DateRange.MONTH -> !Instant.ofEpochSecond(addedEpochSeconds).isBefore(now.minusDays(30).toInstant())
}
