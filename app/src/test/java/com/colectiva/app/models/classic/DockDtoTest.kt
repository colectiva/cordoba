package com.colectiva.app.models.classic

import com.colectiva.app.core.ApiGson
import org.junit.Assert.assertEquals
import org.junit.Test

class DockDtoTest {
    @Test
    fun gsonParsesCoordinatesAndDistanceAsNumbersOrStrings() {
        val json = """
            {
              "id": 8,
              "name": "Muelle",
              "latitude": "-34.60",
              "longitude": -58.38,
              "distance": "1.25",
              "createdAt": "2026-10-30T12:00:00Z",
              "updatedAt": "2026-10-30T12:30:00Z",
              "type": "PUBLIC",
              "viaId": 2
            }
        """.trimIndent()

        val dock = ApiGson.create().fromJson(json, DockDto::class.java)

        assertEquals(-34.60, dock.latitude, 0.0001)
        assertEquals(-58.38, dock.longitude, 0.0001)
        assertEquals(1.25, dock.distance!!, 0.0001)
        assertEquals(2, dock.viaId)
    }
}
