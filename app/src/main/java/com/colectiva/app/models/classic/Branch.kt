package com.colectiva.app.models.classic

import com.colectiva.app.models.api.IEmbedded
import com.google.gson.annotations.SerializedName
import java.time.LocalTime
import java.util.Date

data class BranchDto(
    @SerializedName("availability") val availability: String = "",
    @SerializedName("company") val company: Company? = null,
    @SerializedName("createdAt") val createdAt: Date?,
    @SerializedName("deletedAt") val deletedAt: Date? = null,
    @SerializedName("updatedAt") val updatedAt: Date? = null,
    @SerializedName("departureDock") val departureDock: DockDto? = null,
    @SerializedName("departureTime") val departureTime: LocalTime,
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("routes") val routes: List<RouteDto>? = null
)

data class Branch(
    val id: Int,
    val name: String,
    val availability: Availability,
    val company: Company?,
    val departureDock: Dock?,
    val departureTime: LocalTime,
    val createdAt: Date?,
    val updatedAt: Date?,
    val deletedAt: Date?,
    val routes: List<Route> = emptyList()
) {
    constructor(dto: BranchDto) : this(
        id = dto.id,
        name = dto.name,
        availability = Availability(dto.availability),
        company = dto.company,
        departureDock = dto.departureDock?.let(::Dock),
        departureTime = dto.departureTime,
        createdAt = dto.createdAt,
        updatedAt = dto.updatedAt,
        deletedAt = dto.deletedAt,
        routes = dto.routes.orEmpty().map(::Route)
    )
}

data class EmbeddedBranches(
    @SerializedName("branches") override var items: List<BranchDto> = emptyList()
) : IEmbedded<BranchDto>
