package com.colectiva.app.core.samples

import com.colectiva.app.models.classic.Dock
import com.colectiva.app.models.classic.DockDto
import com.colectiva.app.models.classic.DockType
import com.colectiva.app.models.classic.Via
import com.colectiva.app.models.classic.ViaCategory
import com.colectiva.app.models.classic.ViaDto
import java.util.Date

private val viaSarmientoDto = ViaDto(
    id = 1,
    name = "Sarmiento",
    category = ViaCategory.RIVER,
    createdAt = Date(),
    updatedAt = Date(),
    deletedAt = null
)

private val viaLaPerlaDto = ViaDto(
    id = 2,
    name = "La Perla",
    category = ViaCategory.STREAM,
    createdAt = Date(),
    updatedAt = Date(),
    deletedAt = null
)
private val viaAbraViejaDto = ViaDto(
    id = 3,
    name = "Abra Vieja",
    category = ViaCategory.STREAM,
    createdAt = Date(),
    updatedAt = Date(),
    deletedAt = null
)

private val viaCapitanDto = ViaDto(
    id = 4,
    name = "Capitán",
    category = ViaCategory.RIVER,
    createdAt = Date(),
    updatedAt = Date(),
    deletedAt = null
)


val viaSarmiento = Via.mapper(viaSarmientoDto)
val viaLaPerla = Via.mapper(viaLaPerlaDto)
val viaAbraVieja = Via.mapper(viaAbraViejaDto)
val viaCapitan = Via.mapper(viaCapitanDto)

val vias = listOf(
    viaSarmiento, viaLaPerla, viaAbraVieja, viaCapitan
)


private val dockZafiroDto = DockDto(
    id = 1,
    name = "Zafiro",
    type = DockType.PUBLIC,
    latitude = -34.6037,
    longitude = -58.3816,
    via = viaSarmientoDto,
    viaId = viaSarmientoDto.id,
    distance = null,
    createdAt = Date(),
    updatedAt = Date()
)

val dockZafiro = Dock.mapper(dockZafiroDto)

