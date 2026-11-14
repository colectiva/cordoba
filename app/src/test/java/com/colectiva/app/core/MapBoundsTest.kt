package com.colectiva.app.core

import com.colectiva.app.models.classic.Dock
import com.colectiva.app.models.classic.DockDto
import com.colectiva.app.models.classic.DockType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class MapBoundsTest {
    @Test
    fun containsOnlyCoordinatesInsideVisibleArea() {
        val bounds = MapBounds(
            south = -35.0,
            west = -60.0,
            north = -30.0,
            east = -55.0
        )

        assertTrue(bounds.contains(-32.0, -58.0))
        assertFalse(bounds.contains(-29.0, -58.0))
        assertFalse(bounds.contains(-32.0, -54.0))
    }

    @Test
    fun containsCoordinatesWhenBoundsCrossTheDateLine() {
        val bounds = MapBounds(
            south = -10.0,
            west = 170.0,
            north = 10.0,
            east = -170.0
        )

        assertTrue(bounds.contains(0.0, 175.0))
        assertTrue(bounds.contains(0.0, -175.0))
        assertFalse(bounds.contains(0.0, 0.0))
    }

    @Test
    fun visibleDocksAreCappedAndClosestOnesAreKept() {
        val bounds = MapBounds(-10.0, -10.0, 10.0, 10.0)
        val docks = (1..20).map { id ->
            Dock(
                DockDto(
                    id = id,
                    name = "Dock $id",
                    latitude = 0.0,
                    longitude = id / 2.0,
                    createdAt = Date(0),
                    updatedAt = Date(0),
                    type = DockType.PUBLIC
                )
            )
        }

        val visible = visibleDocksWithinBounds(docks, bounds)

        assertEquals(MapService.MAX_VISIBLE_DOCKS, visible.size)
        assertTrue(visible.any { it.id == 1 })
        assertFalse(visible.any { it.id == 20 })
    }
}
