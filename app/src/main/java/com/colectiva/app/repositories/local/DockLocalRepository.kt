package com.colectiva.app.repositories.local

import com.colectiva.app.models.api.SpringPageRes
import com.colectiva.app.models.classic.DockDto
import com.colectiva.app.models.classic.EmbeddedDocks
import kotlinx.coroutines.flow.Flow

interface DockLocalRepository {
    fun observeAll(): Flow<List<DockDto>>
    suspend fun getById(id: Int): DockDto?
    suspend fun page(
        query: String,
        page: Int,
        size: Int,
        latitude: Double? = null,
        longitude: Double? = null
    ): SpringPageRes<EmbeddedDocks>
    suspend fun getBookmarks(): List<DockDto>
    suspend fun bookmark(id: Int)
    suspend fun deleteBookmark(id: Int)
    suspend fun upsert(dock: DockDto)
    suspend fun upsertAll(docks: List<DockDto>)
}
