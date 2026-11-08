package com.colectiva.app.models.classic

import com.colectiva.app.models.api.IEmbedded
import com.google.gson.annotations.SerializedName
import java.time.LocalTime

data class ScheduleDto(
    @SerializedName("id") val id: Int,
    @SerializedName("time") val time: LocalTime,
    @SerializedName("route") val route: RouteDto? = null,
    @SerializedName("dock") val dock: DockDto? = null
)

data class Schedule(
    val id: Int,
    val time: LocalTime,
    val route: Route?,
    val dock: Dock?
) {
    constructor(dto: ScheduleDto) : this(
        id = dto.id,
        time = dto.time,
        route = dto.route?.let(::Route),
        dock = dto.dock?.let(::Dock)
    )
}

data class EmbeddedSchedules(
    @SerializedName("schedules") override var items: List<ScheduleDto> = emptyList()
) : IEmbedded<ScheduleDto>
