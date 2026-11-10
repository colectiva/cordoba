package com.colectiva.app.models.classic

import com.colectiva.app.models.api.IEmbedded
import com.google.gson.annotations.SerializedName
import java.util.Date

data class RouteDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String?,
    @SerializedName("branch") val branch: BranchDto? = null,
    @SerializedName("createdAt") val createdAt: Date?,
    @SerializedName("updatedAt") val updatedAt: Date?,
    @SerializedName("original") val original: Boolean = false
)

data class Route(
    val id: Int,
    val name: String,
    val description: String?,
    val branch: Branch?,
    val createdAt: Date?,
    val updatedAt: Date?,
    val original: Boolean
) {
    constructor(dto: RouteDto) : this(
        id = dto.id,
        name = dto.name,
        description = dto.description,
        branch = dto.branch?.let { Branch(it.copy(routes = emptyList())) },
        createdAt = dto.createdAt,
        updatedAt = dto.updatedAt,
        original = dto.original
    )
}

data class EmbeddedRoutes(
    @SerializedName("routes") override var items: List<RouteDto> = emptyList()
) : IEmbedded<RouteDto>
