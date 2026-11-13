package com.colectiva.app.services.classic.impl

import com.colectiva.app.models.api.ApiRequest
import com.colectiva.app.models.api.Page
import com.colectiva.app.models.api.SpringPageRes
import com.colectiva.app.models.classic.Dock
import com.colectiva.app.models.classic.DockDto
import com.colectiva.app.models.classic.EmbeddedDocks
import com.colectiva.app.models.classic.ViaDto
import com.colectiva.app.repositories.local.DockLocalRepository
import com.colectiva.app.core.GeoCalculator
import com.colectiva.app.services.classic.DockService
import com.colectiva.app.services.local.ApiService
import com.colectiva.app.services.local.get
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DockServiceImpl @Inject constructor(
    private val api: ApiService,
    private val localRepository: DockLocalRepository
) : DockService {
    override fun find(id: Int): ApiRequest<DockDto, Dock> =
        api.get<DockDto>("/api/docks/$id")
            .query("projection", "populated")
            .beforeSuccess { dto ->
                dto.lastRetrieved = Date()
                localRepository.upsert(dto)
            }
            .offline { localRepository.getById(id) }
            .map(::Dock)
            .json()

    override fun search(
        query: String,
        latitude: Double,
        longitude: Double,
        page: Int,
        size: Int
    ): ApiRequest<SpringPageRes<EmbeddedDocks>, Page<Dock>> =
        api.get<SpringPageRes<EmbeddedDocks>>("/api/docks/search/findNearby")
            .query("lat", latitude.toString())
            .query("lng", longitude.toString())
            .query("page", page)
            .query("size", size)
            .query("projection", "populated")
            .query("q", query)
            .beforeSuccess { saveRetrieved(it) }
            .map(Page.mapper(Dock::mapper))
            .offline { localRepository.page(query, page, size, latitude, longitude) }
            .map { it.withCalculatedDistances(latitude, longitude) }
            .json()

    override fun search(
        query: String,
        page: Int,
        size: Int
    ): ApiRequest<SpringPageRes<EmbeddedDocks>, Page<Dock>> =
        api.get<SpringPageRes<EmbeddedDocks>>("/api/docks/search/findNearby")
            .query("lat", "")
            .query("lng", "")
            .query("page", page)
            .query("size", size)
            .query("projection", "populated")
            .query("q", query)
            .beforeSuccess { saveRetrieved(it) }
            .map(Page.mapper(Dock::mapper))
            .offline { localRepository.page(query, page, size) }
            .json()

    override fun findNearestDocks(
        latitude: Double,
        longitude: Double,
        count: Int
    ): ApiRequest<SpringPageRes<EmbeddedDocks>, Page<Dock>> =
        api.get<SpringPageRes<EmbeddedDocks>>("/api/docks/search/findNearby")
            .query("lat", latitude.toString())
            .query("lng", longitude.toString())
            .query("size", count)
            .query("projection", "populated")
            .beforeSuccess { saveRetrieved(it) }
            .map(Page.mapper(Dock::mapper))
            .offline { localRepository.page("", 0, count, latitude, longitude) }
            .map { it.withCalculatedDistances(latitude, longitude) }
            .json()

    override fun findNearestDocksOnline(
        latitude: Double,
        longitude: Double,
        count: Int
    ): ApiRequest<SpringPageRes<EmbeddedDocks>, Page<Dock>> =
        api.get<SpringPageRes<EmbeddedDocks>>("/api/docks/search/findNearby")
            .query("lat", latitude.toString())
            .query("lng", longitude.toString())
            .query("size", count)
            .query("projection", "populated")
            .beforeSuccess { saveRetrieved(it) }
            .map(Page.mapper(Dock::mapper))
            .map { it.withCalculatedDistances(latitude, longitude) }
            .json()

    override suspend fun bookmark(id: Int) = localRepository.bookmark(id)

    override suspend fun deleteBookmark(id: Int) = localRepository.deleteBookmark(id)

    override suspend fun getBookmarks(): List<Dock> =
        localRepository.getBookmarks().map(::Dock)

    override suspend fun getRecent(limit: Int): List<Dock> =
        localRepository.getRecent(limit).map(::Dock)

    override suspend fun addRecent(dock: Dock) {
        localRepository.addRecent(
            id = dock.id,
            via = dock.via?.let {
                ViaDto(
                    id = it.id,
                    name = it.name,
                    category = it.category,
                    createdAt = it.createdAt,
                    updatedAt = it.updatedAt,
                    deletedAt = it.deletedAt,
                    lastRetrieved = it.lastRetrieved,
                    isFromLocal = it.isFromLocal
                )
            }
        )
    }

    private suspend fun saveRetrieved(response: SpringPageRes<EmbeddedDocks>) {
        val docks = response.embedded?.items.orEmpty()
        val bookmarkedIds = localRepository.getBookmarks().mapTo(mutableSetOf()) { it.id }
        val retrievedAt = Date()
        docks.forEach {
            it.lastRetrieved = retrievedAt
            it.isBookmarked = it.id in bookmarkedIds
        }
        localRepository.upsertAll(docks)
    }

    private fun Page<Dock>.withCalculatedDistances(latitude: Double, longitude: Double): Page<Dock> {
        content.forEach { dock ->
            dock.distance = GeoCalculator.distanceKm(latitude, longitude, dock.latitude, dock.longitude)
        }
        return this
    }
}
