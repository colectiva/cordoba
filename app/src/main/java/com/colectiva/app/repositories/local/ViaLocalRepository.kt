package com.colectiva.app.repositories.local

import com.colectiva.app.models.api.SpringPageRes
import com.colectiva.app.models.classic.EmbeddedVias
import com.colectiva.app.models.classic.ViaDto
import kotlinx.coroutines.flow.Flow

interface ViaLocalRepository {
    fun observeAll(): Flow<List<ViaDto>>
    suspend fun getAll(): List<ViaDto>
    suspend fun getById(id: Int): ViaDto?
    suspend fun page(page: Int, size: Int): SpringPageRes<EmbeddedVias>
    suspend fun upsert(via: ViaDto)
    suspend fun upsertAll(vias: List<ViaDto>)
    suspend fun delete(id: Int)
    suspend fun clear()
}
