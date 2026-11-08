package com.colectiva.app.repositories.local.impl

import com.colectiva.app.database.local.ViaDao
import com.colectiva.app.database.local.ViaEntity
import com.colectiva.app.models.api.PageData
import com.colectiva.app.models.api.SpringPageRes
import com.colectiva.app.models.classic.EmbeddedVias
import com.colectiva.app.models.classic.ViaDto
import com.colectiva.app.repositories.local.ViaLocalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ViaLocalRepositoryImpl @Inject constructor(
    private val viaDao: ViaDao
) : ViaLocalRepository {
    override fun observeAll(): Flow<List<ViaDto>> =
        viaDao.observeAll().map { vias -> vias.map(ViaEntity::toDto) }

    override suspend fun getAll(): List<ViaDto> =
        viaDao.getAll().map(ViaEntity::toDto)

    override suspend fun getById(id: Int): ViaDto? =
        viaDao.getById(id)?.toDto()

    override suspend fun page(page: Int, size: Int): SpringPageRes<EmbeddedVias> {
        val vias = getAll()
        val safePage = page.coerceAtLeast(0)
        val safeSize = size.coerceAtLeast(0)
        val offset = (safePage.toLong() * safeSize).coerceAtMost(vias.size.toLong()).toInt()
        val items = if (safeSize == 0) emptyList() else vias.drop(offset).take(safeSize)
        val totalPages = if (safeSize == 0 || vias.isEmpty()) {
            0
        } else {
            (vias.size - 1) / safeSize + 1
        }

        return SpringPageRes(
            embedded = EmbeddedVias(items),
            page = PageData(
                number = safePage,
                size = safeSize,
                totalElements = vias.size,
                totalPages = totalPages
            )
        )
    }

    override suspend fun upsert(via: ViaDto) {
        viaDao.upsert(ViaEntity.fromDto(via))
    }

    override suspend fun upsertAll(vias: List<ViaDto>) {
        viaDao.upsertAll(vias.map(ViaEntity::fromDto))
    }

    override suspend fun delete(id: Int) {
        viaDao.delete(id)
    }

    override suspend fun clear() {
        viaDao.clear()
    }
}
