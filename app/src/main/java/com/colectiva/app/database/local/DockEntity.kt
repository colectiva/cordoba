package com.colectiva.app.database.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.colectiva.app.models.classic.DockDto
import com.colectiva.app.models.classic.DockType
import com.colectiva.app.models.classic.ViaDto
import java.util.Date

@Entity(tableName = "docks")
data class DockEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val distance: Double?,
    val viaId: Int?,
    val viaName: String?,
    val createdAt: Long?,
    val updatedAt: Long?,
    val type: String,
    val savedAt: Long,
    val lastRetrieved: Long?
) {
    fun toDto(bookmarked: Boolean, via: ViaDto? = null) = DockDto(
        id = id,
        name = name,
        latitude = latitude,
        longitude = longitude,
        distance = distance,
        viaId = viaId,
        via = via,
        createdAt = createdAt?.let(::Date),
        updatedAt = updatedAt?.let(::Date),
        type = DockType.valueOf(type),
        savedAt = Date(savedAt),
        lastRetrieved = lastRetrieved?.let(::Date),
        isBookmarked = bookmarked,
        isFromLocal = true
    ).also { it.viaNameCache = viaName }

    companion object {
        fun fromDto(dto: DockDto) = DockEntity(
            id = dto.id,
            name = dto.name,
            latitude = dto.latitude,
            longitude = dto.longitude,
            distance = dto.distance,
            viaId = dto.viaId ?: dto.via?.id,
            viaName = dto.via?.name ?: dto.viaNameCache,
            createdAt = dto.createdAt?.time,
            updatedAt = dto.updatedAt?.time,
            type = dto.type.name,
            savedAt = Date().time,
            lastRetrieved = dto.lastRetrieved?.time
        )
    }
}

@Entity(tableName = "bookmark_docks")
data class DockBookmarkEntity(
    @PrimaryKey val dockId: Int,
    val bookmarkedAt: Long
)

@Entity(tableName = "recent_docks")
data class DockRecentEntity(
    @PrimaryKey val dockId: Int,
    val selectedAt: Long
)
