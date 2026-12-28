package org.bb.happybirthday.birthday

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

data class Age(val value: Int, val inMonths: Boolean)

// Material's picker encodes the calendar date at midnight UTC, even west of UTC.
internal fun pickerDate(millis: Long): LocalDate =
    Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC).date

internal fun ageOn(birth: LocalDate, today: LocalDate): Age {
    var months = (today.year - birth.year) * 12 + today.month.number - birth.month.number
    // Clamp anniversaries such as January 31 to the last day of shorter months.
    if (birth.plus(months, DateTimeUnit.MONTH) > today) months--
    return if (months < 12) {
        Age(months.coerceAtLeast(0), inMonths = true)
    } else {
        Age(months / 12, inMonths = false)
    }
}