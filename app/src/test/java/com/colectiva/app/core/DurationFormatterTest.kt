package com.colectiva.app.core

import org.junit.Assert.assertEquals
import org.junit.Test

class DurationFormatterTest {
    @Test
    fun formatsMinutesWithoutHours() {
        assertEquals("11 min", formatMinutes(11))
        assertEquals("30 min", formatMinutes(30))
    }

    @Test
    fun formatsHoursAndRemainingMinutes() {
        assertEquals("1h 5m", formatMinutes(65))
    }
}
