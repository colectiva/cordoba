package com.colectiva.app.services.classic

import com.colectiva.app.models.api.ApiRequest
import com.colectiva.app.models.api.Page
import com.colectiva.app.models.api.SpringPageRes
import com.colectiva.app.models.classic.EmbeddedVias
import com.colectiva.app.models.classic.Via
import com.colectiva.app.models.classic.ViaDto

interface ViaService {
    fun find(id: Int): ApiRequest<ViaDto, Via>
    fun page(page: Int, size: Int): ApiRequest<SpringPageRes<EmbeddedVias>,Page<Via>>
}