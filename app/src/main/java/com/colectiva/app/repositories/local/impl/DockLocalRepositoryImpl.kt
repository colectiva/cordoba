package com.colectiva.app.repositories.local.impl

import com.colectiva.app.database.local.DockBookmarkEntity
import com.colectiva.app.database.local.DockDao
import com.colectiva.app.database.local.DockEntity
import com.colectiva.app.database.local.DockRecentEntity
import com.colectiva.app.database.local.ViaDao
import com.colectiva.app.database.local.ViaEntity
import com.colectiva.app.core.GeoCalculator
import com.colectiva.app.models.api.PageData
import com.colectiva.app.models.api.SpringPageRes
import com.colectiva.app.models.classic.DockDto
import com.colectiva.app.models.classic.EmbeddedDocks
import com.colectiva.app.models.classic.ViaDto
import com.colectiva.app.repositories.local.DockLocalRepository
import java.util.Date
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class DockLocalRepositoryImpl @Inject constructor(
    private val dockDao: DockDao,
    private val viaDao: ViaDao
) : DockLocalRepository {
    override fun observeAll() = combine(dockDao.observeAll(), dockDao.observeBookmarks()) { docks, bookmarks ->
        val bookmarkedIds = bookmarks.mapTo(mutableSetOf()) { it.dockId }
        docks.map { it.toDto(it.id in bookmarkedIds) }
    }

    override suspend fun getById(id: Int): DockDto? {
        val bookmarkedIds = dockDao.getBookmarks().mapTo(mutableSetOf()) { it.dockId }
        return dockDao.getById(id)?.toDto(id in bookmarkedIds)
    }

    override suspend fun page(
        query: String,
        page: Int,
        size: Int,
        latitude: Double?,
        longitude: Double?
    ): SpringPageRes<EmbeddedDocks> {
        val bookmarks = dockDao.getBookmarks().associateBy { it.dockId }
        val normalizedQuery = query.trim()
        val docks = dockDao.getAll()
            .map { it.toDto(it.id in bookmarks) }
            .filter { dock ->
                normalizedQuery.isEmpty() ||
                    dock.name.contains(normalizedQuery, ignoreCase = true) ||
                    dock.viaNameCache?.contains(normalizedQuery, ignoreCase = true) == true
            }
            .let { filtered ->
                if (latitude != null && longitude != null) {
                    filtered.sortedBy {
                        GeoCalculator.distanceKm(latitude, longitude, it.latitude, it.longitude)
                    }
                } else {
                    filtered
                }
            }

        val safePage = page.coerceAtLeast(0)
        val safeSize = size.coerceAtLeast(0)
        val offset = (safePage.toLong() * safeSize).coerceAtMost(docks.size.toLong()).toInt()
        val items = if (safeSize == 0) emptyList() else docks.drop(offset).take(safeSize)
        val totalPages = if (safeSize == 0 || docks.isEmpty()) 0 else (docks.size - 1) / safeSize + 1

        return SpringPageRes(
            embedded = EmbeddedDocks(items),
            page = PageData(safePage, safeSize, docks.size, totalPages)
        )
    }

    override suspend fun getBookmarks(): List<DockDto> {
        return dockDao.getBookmarks().mapNotNull { bookmark ->
            dockDao.getById(bookmark.dockId)?.toDto(bookmarked = true)
        }
    }

    override suspend fun bookmark(id: Int) {
        dockDao.addBookmark(DockBookmarkEntity(id, Date().time))
    }

    override suspend fun deleteBookmark(id: Int) {
        dockDao.deleteBookmark(id)
    }

    override suspend fun getRecent(limit: Int): List<DockDto> {
        val bookmarks = dockDao.getBookmarks().mapTo(mutableSetOf()) { it.dockId }
        return dockDao.getRecent(limit).map { dock ->
            val via = dock.viaId?.let { viaDao.getById(it)?.toDto() }
            dock.toDto(dock.id in bookmarks, via)
        }
    }

    override suspend fun addRecent(id: Int, via: ViaDto?) {
        via?.let { viaDao.upsert(ViaEntity.fromDto(it)) }
        dockDao.addRecent(DockRecentEntity(id, Date().time))
    }

    override suspend fun upsert(dock: DockDto) {
        dockDao.upsert(DockEntity.fromDto(dock))
    }

    override suspend fun upsertAll(docks: List<DockDto>) {
        dockDao.upsertAll(docks.map(DockEntity::fromDto))
    }

}
