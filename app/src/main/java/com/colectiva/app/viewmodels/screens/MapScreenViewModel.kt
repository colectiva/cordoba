package com.colectiva.app.viewmodels.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.colectiva.app.core.MapBounds
import com.colectiva.app.core.MapService
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.CancellationException

@HiltViewModel
class MapScreenViewModel @Inject constructor(
    private val mapService: MapService
) : ViewModel() {
    val visibleDocks = mapService.visibleDocks
    val userLocation: StateFlow<LatLng?> = mapService.userLocation

    fun onViewportChanged(bounds: MapBounds) {
        mapService.updateViewport(bounds)
    }

    fun centerOnUserLocation(onError: (String) -> Unit = {}) {
        viewModelScope.launch {
            try {
                val location = mapService.centerOnUserLocation()
                if (location == null) onError("No se pudo obtener la ubicación.")
            } catch (ex: Exception) {
                if (ex !is CancellationException) {
                    onError(ex.message ?: "No se pudo obtener la ubicación.")
                }
            }
        }
    }

    fun findNearestDock(onResult: (com.colectiva.app.models.classic.Dock?) -> Unit) {
        viewModelScope.launch {
            val location = userLocation.value
            if (location == null) {
                onResult(null)
                return@launch
            }

            var nearest: com.colectiva.app.models.classic.Dock? = null
            mapService.findNearestDock(location) { dock ->
                nearest = dock
            }
            onResult(nearest)
        }
    }
}
