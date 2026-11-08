package com.colectiva.app.core

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Date

class ApiGsonTest {
    @Test
    fun parsesLocalDateTimeWithoutTimeZone() {
        val parsed = ApiGson.create().fromJson(
            "\"2026-08-29T18:30:04.582808\"",
            Date::class.java
        )
        val expected = Date.from(
            LocalDateTime.parse("2026-08-29T18:30:04.582808")
                .atZone(ZoneId.systemDefault())
                .toInstant()
        )

        assertEquals(expected, parsed)
    }

    @Test
    fun parsesDateTimeWithTimeZone() {
        val parsed = ApiGson.create().fromJson(
            "\"2026-08-29T18:30:04.582808Z\"",
            Date::class.java
        )

        assertEquals(Date.from(Instant.parse("2026-08-29T18:30:04.582808Z")), parsed)
    }
}
