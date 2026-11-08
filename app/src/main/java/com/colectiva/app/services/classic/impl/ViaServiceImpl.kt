package com.colectiva.app.services.classic.impl

import com.colectiva.app.models.api.ApiRequest
import com.colectiva.app.models.api.Page
import com.colectiva.app.models.api.SpringPageRes
import com.colectiva.app.models.classic.EmbeddedVias
import com.colectiva.app.models.classic.Via
import com.colectiva.app.models.classic.ViaDto
import com.colectiva.app.repositories.local.ViaLocalRepository
import com.colectiva.app.services.classic.ViaService
import com.colectiva.app.services.local.ApiService
import com.colectiva.app.services.local.get
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ViaServiceImpl @Inject constructor(
    private val api: ApiService,
    private val localRepository: ViaLocalRepository
): ViaService {

    override fun find(id: Int): ApiRequest<ViaDto, Via> {
        return api
            .get<ViaDto>("/api/vias/$id")
            .query("projection", Via.Projections.populated)
            .beforeSuccess {
                it.lastRetrieved = Date()
                localRepository.upsert(it)
            }
            .offline { localRepository.getById(id) }
            .map { Via(it) }
            .json().debug()
    }

    override fun page(page: Int, size: Int): ApiRequest<SpringPageRes<EmbeddedVias>, Page<Via>> {
        return api
            .get<SpringPageRes<EmbeddedVias>>("/api/vias")
            .query(object : Any() {
                val page = page
                val size = size
                val projection = Via.Projections.populated
            })
            .beforeSuccess { response ->
                val retrievedAt = Date()
                val vias = response.embedded?.items.orEmpty()
                vias.forEach { it.lastRetrieved = retrievedAt }
                localRepository.upsertAll(vias)
            }
            .map(Page.mapper(Via::mapper))
            .offline { localRepository.page(page, size) }
            .json().debug()
    }


}