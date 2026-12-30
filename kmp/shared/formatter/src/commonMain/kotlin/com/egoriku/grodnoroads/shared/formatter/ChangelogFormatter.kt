package com.egoriku.grodnoroads.shared.formatter

import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.format
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime

object ChangelogFormatter {
    private val defaultTimeZone = TimeZoneContext.System.get("Europe/Minsk")
    private val dayMonthYearFormatter =
        LocalDateTime.Format {
            day(padding = Padding.NONE)
            char(' ')
            monthName(MonthNames.ENGLISH_FULL)
            char(',')
            char(' ')
            year()
        }

    @OptIn(ExperimentalTime::class)
    fun format(timestamp: Long): String {
        return Instant
            .fromEpochMilliseconds(timestamp)
            .toLocalDateTime(defaultTimeZone)
            .format(dayMonthYearFormatter)
    }
}
