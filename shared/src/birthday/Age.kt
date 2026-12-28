package org.bb.happybirthday.birthday

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.Instant

data class Age(val value: Int, val inMonths: Boolean, val remainingMonths: Int = 0) {
    internal val totalMonths: Int get() = if (inMonths) value else value * 12 + remainingMonths

    companion object {
        internal fun fromMonths(months: Int): Age = if (months < 12) {
            Age(months, inMonths = true)
        } else {
            Age(months / 12, inMonths = false, remainingMonths = months % 12)
        }
    }
}

internal fun currentAge(birthday: Long): Age =
    ageOn(pickerDate(birthday), Clock.System.todayIn(TimeZone.currentSystemDefault()))

// Material's picker encodes the calendar date at midnight UTC, even west of UTC.
internal fun pickerDate(millis: Long): LocalDate =
    Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC).date

internal fun ageOn(birth: LocalDate, today: LocalDate): Age {
    var months = (today.year - birth.year) * 12 + today.month.number - birth.month.number
    // Clamp anniversaries such as January 31 to the last day of shorter months.
    if (birth.plus(months, DateTimeUnit.MONTH) > today) months--
    return Age.fromMonths(months.coerceAtLeast(0))
}
