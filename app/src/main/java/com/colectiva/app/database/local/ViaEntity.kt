package com.colectiva.app.database.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.colectiva.app.models.classic.ViaCategory
import com.colectiva.app.models.classic.ViaDto
import java.util.Date

@Entity(tableName = "vias")
data class ViaEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val category: String,
    val createdAt: Long?,
    val updatedAt: Long?,
    val deletedAt: Long?,
    val lastRetrieved: Long?
) {
    fun toDto() = ViaDto(
        id = id,
        name = name,
        category = ViaCategory.valueOf(category),
        createdAt = createdAt?.let(::Date),
        updatedAt = updatedAt?.let(::Date),
        deletedAt = deletedAt?.let(::Date),
        lastRetrieved = lastRetrieved?.let(::Date),
        isFromLocal = true
    )

    companion object {
        fun fromDto(dto: ViaDto) = ViaEntity(
            id = dto.id,
            name = dto.name,
            category = dto.category.name,
            createdAt = dto.createdAt?.time,
            updatedAt = dto.updatedAt?.time,
            deletedAt = dto.deletedAt?.time,
            lastRetrieved = (dto.lastRetrieved ?: Date()).time
        )
    }
}
