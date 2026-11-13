package com.colectiva.app.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.colectiva.app.core.MapService
import com.colectiva.app.models.classic.Dock
import com.colectiva.app.services.classic.DockService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DockSelectorViewModel @Inject constructor(
    private val dockService: DockService,
    private val mapService: MapService
) : ViewModel() {
    var selected by mutableStateOf<Dock?>(null)
        private set
    var loading by mutableStateOf(false)
        private set

    private var nearestRequested = false

    fun select(dock: Dock?) {
        selected = dock
    }

    fun selectById(id: Int, onSelected: (Dock) -> Unit = {}) {
        if (selected?.id == id) return
        viewModelScope.launch {
            loading = true
            try {
                dockService.find(id)
                    .ok {
                        selected = it
                        onSelected(it)
                        viewModelScope.launch { dockService.addRecent(it) }
                    }
                    .runAsync()
            } finally {
                loading = false
            }
        }
    }

    // Se intenta una sola vez por ViewModel y nunca pisa una selección del usuario.
    fun findNearestIfNeeded(onSelected: (Dock) -> Unit = {}) {
        if (nearestRequested || selected != null) return
        nearestRequested = true
        viewModelScope.launch {
            loading = true
            try {
                val location = mapService.centerOnUserLocation() ?: return@launch
                dockService
                    .findNearestDocks(location.latitude, location.longitude, 1)
                    .ok { page ->
                        if (selected == null) {
                            page.content.firstOrNull()?.let {
                                selected = it
                                onSelected(it)
                                viewModelScope.launch { dockService.addRecent(it) }
                            }
                        }
                    }
                    .runAsync()
            } catch (_: Exception) {
                // Sin ubicación disponible: el usuario puede elegir manualmente.
            } finally {
                loading = false
            }
        }
    }
}