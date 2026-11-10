package com.colectiva.app.core.samples

import com.colectiva.app.models.classic.Dock
import com.colectiva.app.models.classic.DockDto
import com.colectiva.app.models.classic.DockType
import com.colectiva.app.models.classic.Availability
import com.colectiva.app.models.classic.Branch
import com.colectiva.app.models.classic.Leg
import com.colectiva.app.models.classic.Route
import com.colectiva.app.models.classic.RouteStatus
import com.colectiva.app.models.classic.Stop
import com.colectiva.app.models.classic.Trip
import com.colectiva.app.models.classic.Via
import com.colectiva.app.models.classic.ViaCategory
import com.colectiva.app.models.classic.ViaDto
import java.time.LocalTime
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

private val dockPuertoNorte = Dock.mapper(
    DockDto(
        id = 2,
        name = "Puerto Norte",
        type = DockType.PUBLIC,
        latitude = -34.6021,
        longitude = -58.3769,
        via = viaSarmientoDto,
        viaId = viaSarmientoDto.id,
        distance = null,
        createdAt = Date(),
        updatedAt = Date()
    )
)

private val dockIslaVerde = Dock.mapper(
    DockDto(
        id = 3,
        name = "Isla Verde",
        type = DockType.COMMUNITY,
        latitude = -34.5968,
        longitude = -58.3675,
        via = viaLaPerlaDto,
        viaId = viaLaPerlaDto.id,
        distance = null,
        createdAt = Date(),
        updatedAt = Date()
    )
)

private val dockCostaneraSur = Dock.mapper(
    DockDto(
        id = 4,
        name = "Costanera Sur",
        type = DockType.PUBLIC,
        latitude = -34.6112,
        longitude = -58.3637,
        via = viaLaPerlaDto,
        viaId = viaLaPerlaDto.id,
        distance = null,
        createdAt = Date(),
        updatedAt = Date()
    )
)

private val branchCentroNorte = Branch(
    id = 1,
    name = "Centro - Norte",
    availability = Availability("LMXJVSD"),
    company = null,
    departureDock = dockZafiro,
    departureTime = LocalTime.of(8, 15),
    createdAt = Date(),
    updatedAt = Date(),
    deletedAt = null
)

private val branchNorteSur = Branch(
    id = 2,
    name = "Norte - Sur",
    availability = Availability("LMXJVSD"),
    company = null,
    departureDock = dockIslaVerde,
    departureTime = LocalTime.of(10, 10),
    createdAt = Date(),
    updatedAt = Date(),
    deletedAt = null
)

private val routeCentroNorte = Route(
    id = 1,
    name = "Hasta Paraná Guazú",
    description = "Conexión entre el centro y el norte",
    branch = branchCentroNorte,
    createdAt = Date(),
    updatedAt = Date(),
    original = true
)

private val routeNorteSur = Route(
    id = 2,
    name = "Hasta Río de la Plata",
    description = "Conexión entre el norte y la costanera",
    branch = branchNorteSur,
    createdAt = Date(),
    updatedAt = Date(),
    original = true
)

val tripPreview = Trip(
    departureTime = LocalTime.of(8, 15),
    arrivalTime = LocalTime.of(10, 35),
    duration = 140,
    transfers = 1,
    connectionUncertain = false,
    legs = listOf(
        Leg(
            start = Stop(
                id = dockZafiro.id.toLong(),
                time = LocalTime.of(8, 15),
                dock = dockZafiro
            ),
            end = Stop(
                id = dockPuertoNorte.id.toLong(),
                time = LocalTime.of(9, 35),
                dock = dockPuertoNorte
            ),
            route = routeCentroNorte,
            branch = branchCentroNorte,
            status = RouteStatus.OK,
            operation = null
        ),
        Leg(
            start = Stop(
                id = dockIslaVerde.id.toLong(),
                time = LocalTime.of(10, 10),
                dock = dockIslaVerde
            ),
            end = Stop(
                id = dockCostaneraSur.id.toLong(),
                time = LocalTime.of(10, 35),
                dock = dockCostaneraSur
            ),
            route = routeNorteSur,
            branch = branchNorteSur,
            status = RouteStatus.OK,
            operation = null
        )
    )
)
