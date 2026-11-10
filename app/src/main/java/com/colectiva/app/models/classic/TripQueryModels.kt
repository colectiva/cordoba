package com.colectiva.app.models.classic

import com.google.gson.annotations.SerializedName
import java.time.LocalDate
import java.time.LocalTime

enum class RouteStatus {
    @SerializedName("OK")
    OK,

    @SerializedName("LOW_TIDE")
    LOW_TIDE,

    @SerializedName("HIGH_TIDE")
    HIGH_TIDE,

    @SerializedName("UNKNOWN")
    UNKNOWN
}

fun RouteStatus.prettyPrint(): String {
    return when (this) {
        RouteStatus.OK -> "Programado"
        RouteStatus.LOW_TIDE -> "Sujeto a marea baja"
        RouteStatus.HIGH_TIDE -> "Sujeto a marea alta"
        RouteStatus.UNKNOWN -> "Programado"
    }
}

data class TripQuery(
    @SerializedName("origin") val origin: Int,
    @SerializedName("destination") val destination: Int,
    @SerializedName("time") val time: LocalTime,
    @SerializedName("date") val date: LocalDate,
    @SerializedName("minTransferMinutes") val minTransferMinutes: Int = 10,
    @SerializedName("maxTransfers") val maxTransfers: Int = 0,
    @SerializedName("limit") val limit: Int = 10
)

data class StopDto(
    @SerializedName("id") val id: Long,
    @SerializedName("time") val time: LocalTime,
    @SerializedName("dock") val dock: DockDto
)

data class Stop(
    val id: Long,
    val time: LocalTime,
    val dock: Dock
) {
    constructor(dto: StopDto) : this(
        id = dto.id,
        time = dto.time,
        dock = Dock(dto.dock)
    )

    companion object {
        fun mapper(dto: StopDto) = Stop(dto)
    }
}

data class LegDto(
    @SerializedName("start") val start: StopDto,
    @SerializedName("end") val end: StopDto,
    @SerializedName("route") val route: RouteDto,
    @SerializedName("branch") val branch: BranchDto,
    @SerializedName("status") val status: RouteStatus,
    @SerializedName("operation") val operation: DailyOperationDto?
)

data class Leg(
    val start: Stop,
    val end: Stop,
    val route: Route,
    val branch: Branch,
    val status: RouteStatus,
    val operation: DailyOperation?
) {
    constructor(dto: LegDto) : this(
        start = Stop.mapper(dto.start),
        end = Stop.mapper(dto.end),
        route = Route(dto.route),
        branch = Branch(dto.branch),
        status = dto.status,
        operation = dto.operation?.let(::DailyOperation)
    )

    companion object {
        fun mapper(dto: LegDto) = Leg(dto)
    }
}

data class TripDto(
    @SerializedName("departureTime") val departureTime: LocalTime,
    @SerializedName("arrivalTime") val arrivalTime: LocalTime,
    @SerializedName("durationMinutes") val duration: Int,
    @SerializedName("transfers") val transfers: Int,
    @SerializedName("connectionUncertain") val connectionUncertain: Boolean,
    @SerializedName("legs") val legs: List<LegDto>
)

data class Trip(
    val departureTime: LocalTime,
    val arrivalTime: LocalTime,
    val duration: Int,
    val transfers: Int,
    val connectionUncertain: Boolean,
    val legs: List<Leg>
) {
    constructor(dto: TripDto) : this(
        departureTime = dto.departureTime,
        arrivalTime = dto.arrivalTime,
        duration = dto.duration,
        transfers = dto.transfers,
        connectionUncertain = dto.connectionUncertain,
        legs = dto.legs.map(Leg::mapper)
    )

    companion object {
        fun mapper(dto: TripDto) = Trip(dto)
    }
}

data class DockRouteRequest(
    @SerializedName("originDockId") val originDockId: Int,
    @SerializedName("destinationDockId") val destinationDockId: Int
)

data class DockRouteResponse(
    @SerializedName("routeId") val routeId: String,
    @SerializedName("originDockId") val originDockId: Long,
    @SerializedName("destinationDockId") val destinationDockId: Long,
    @SerializedName("coordinates") val coordinates: List<DockRouteCoordinate> = emptyList()
)

data class DockRouteCoordinate(
    @SerializedName("sequence") val sequence: Int,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double
)
