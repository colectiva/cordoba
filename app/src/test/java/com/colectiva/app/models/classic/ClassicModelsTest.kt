package com.colectiva.app.models.classic

import com.colectiva.app.core.ApiGson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

class ClassicModelsTest {
    @Test
    fun gsonParsesBranchDepartureTime() {
        val branch = ApiGson.create().fromJson(
            """{"id":7,"name":"Centro","createdAt":"2026-10-30T10:00:00Z","departureTime":"08:30:00"}""",
            BranchDto::class.java
        )

        assertEquals(LocalTime.of(8, 30), branch.departureTime)
    }

    @Test
    fun availabilityAggregateSetterUpdatesIndividualDays() {
        val availability = Availability()

        availability.workingDays = true

        assertTrue(availability.monday)
        assertTrue(availability.friday)
        assertEquals("LMXJV", availability.raw)
    }
}
