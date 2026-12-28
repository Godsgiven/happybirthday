package org.bb.happybirthday.birthday

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class SlideshowAgeTest {
    @Test
    fun monthlyPhotosKeepTheirAgeAcrossBirthdays() {
        val birth = LocalDate(2024, 1, 31)
        assertEquals(Age(1, true), ageOn(birth, LocalDate(2024, 2, 29)))
        assertEquals(Age(11, true), ageOn(birth, LocalDate(2025, 1, 30)))
        assertEquals(Age(1, false), ageOn(birth, LocalDate(2025, 1, 31)))
        assertEquals(Age(1, false, 1), ageOn(birth, LocalDate(2025, 2, 28)))
        assertEquals(Age(1, false, 11), ageOn(birth, LocalDate(2026, 1, 30)))
        assertEquals(Age(2, false), ageOn(birth, LocalDate(2026, 1, 31)))
    }
}
