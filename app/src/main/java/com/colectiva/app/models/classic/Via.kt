package com.colectiva.app.models.classic

import androidx.compose.runtime.Immutable
import com.colectiva.app.models.api.IEmbedded
import com.google.gson.annotations.SerializedName
import java.util.Date

enum class ViaCategory(val description: String) {
    @SerializedName("RIVER") RIVER("Río"),
    @SerializedName("CANAL") CANAL("Canal"),
    @SerializedName("STREAM") STREAM("Arroyo"),
    @SerializedName("WALKWAY") WALKWAY("Camino de sirga"),
    @SerializedName("BRIDGE") BRIDGE("Puente")
}

data class ViaDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("category") val category: ViaCategory,
    @SerializedName("createdAt") val createdAt: Date?,
    @SerializedName("updatedAt") val updatedAt: Date?,
    @SerializedName("deletedAt") val deletedAt: Date?,
    @Transient var lastRetrieved: Date? = null,
    @Transient var isFromLocal: Boolean = false
)

@Immutable
data class Via(
    val id: Int,
    val name: String,
    val category: ViaCategory,
    val createdAt: Date?,
    val updatedAt: Date?,
    val deletedAt: Date?,
    val lastRetrieved: Date? = null,
    val isFromLocal: Boolean = false
) {

    object Projections {
        val populated = "populated";
    }

    companion object {
        fun mapper(obj: ViaDto): Via {
            return Via(obj)
        }
    }



    constructor(dto: ViaDto) : this(
        id = dto.id,
        name = dto.name,
        category = dto.category,
        createdAt = dto.createdAt,
        updatedAt = dto.updatedAt,
        deletedAt = dto.deletedAt,
        lastRetrieved = dto.lastRetrieved,
        isFromLocal = dto.isFromLocal
    )

    val isNavigable: Boolean
        get() = category == ViaCategory.RIVER || category == ViaCategory.CANAL || category == ViaCategory.STREAM

    val isWalkable: Boolean
        get() = category == ViaCategory.WALKWAY || category == ViaCategory.BRIDGE

    val prettyName: String
        get() = "${category.description} $name"

    val prettyCategory: String
        get() = category.description


}

data class ViaCreationRequest(
    @SerializedName("name") val name: String,
    @SerializedName("category") val category: ViaCategory
)

data class EmbeddedVias(
    @SerializedName("vias") override var items: List<ViaDto>
) : IEmbedded<ViaDto>