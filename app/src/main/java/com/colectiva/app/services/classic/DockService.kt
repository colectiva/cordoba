package com.colectiva.app.services.classic

import com.colectiva.app.models.api.ApiRequest
import com.colectiva.app.models.api.Page
import com.colectiva.app.models.api.SpringPageRes
import com.colectiva.app.models.classic.Dock
import com.colectiva.app.models.classic.DockDto
import com.colectiva.app.models.classic.EmbeddedDocks

interface DockService {
    fun find(id: Int): ApiRequest<DockDto, Dock>
    fun search(query: String, latitude: Double, longitude: Double, page: Int, size: Int): ApiRequest<SpringPageRes<EmbeddedDocks>, Page<Dock>>
    fun search(query: String, page: Int, size: Int): ApiRequest<SpringPageRes<EmbeddedDocks>, Page<Dock>>
    fun findNearestDocks(latitude: Double, longitude: Double, count: Int): ApiRequest<SpringPageRes<EmbeddedDocks>, Page<Dock>>
    fun findNearestDocksOnline(latitude: Double, longitude: Double, count: Int): ApiRequest<SpringPageRes<EmbeddedDocks>, Page<Dock>>
    suspend fun bookmark(id: Int)
    suspend fun deleteBookmark(id: Int)
    suspend fun getBookmarks(): List<Dock>
    suspend fun getRecent(limit: Int): List<Dock>
    suspend fun addRecent(dock: Dock)
}
