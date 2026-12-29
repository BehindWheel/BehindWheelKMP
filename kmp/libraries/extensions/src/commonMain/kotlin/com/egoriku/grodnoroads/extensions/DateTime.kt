package com.egoriku.grodnoroads.extensions

import androidx.annotation.VisibleForTesting
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime

object DateTime {

    @VisibleForTesting
    var defaultTimeZone = TimeZoneContext.System.get("Europe/Minsk")

    fun formatToTime(date: Long): String {
        val instant = Instant.fromEpochMilliseconds(date)
        val localDateTime = instant.toLocalDateTime(defaultTimeZone)

        val hour = localDateTime.hour
        val minute = localDateTime.minute.toString().padStart(2, '0')
        return "$hour:$minute"
    }

    fun currentTimeMillis(): Long = Clock.System.now().toEpochMilliseconds()

    fun currentDateTime(): LocalDateTime {
        return Clock.System.now().toLocalDateTime(TimeZoneContext.System.currentTimeZone())
    }
}
