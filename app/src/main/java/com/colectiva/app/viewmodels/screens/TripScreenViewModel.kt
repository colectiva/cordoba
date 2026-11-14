package com.colectiva.app.viewmodels.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.colectiva.app.core.MapService
import com.colectiva.app.models.classic.Dock
import com.colectiva.app.models.classic.DockRouteCoordinate
import com.colectiva.app.models.classic.DockRouteRequest
import com.colectiva.app.models.classic.Leg
import com.colectiva.app.models.classic.Trip
import com.colectiva.app.models.classic.TripQuery
import com.colectiva.app.services.classic.DockService
import com.colectiva.app.services.classic.QueryService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.StateFlow
import com.google.android.gms.maps.model.LatLng
import java.util.concurrent.CancellationException
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

data class TripLegGeometry(
    val legIndex: Int,
    val leg: Leg,
    val coordinates: List<DockRouteCoordinate>
)

@HiltViewModel
class TripScreenViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val queryService: QueryService,
    private val dockService: DockService,
    private val mapService: MapService
) : ViewModel() {
    val userLocation: StateFlow<LatLng?> = mapService.userLocation

    var originId: Int = checkNotNull(savedStateHandle["originId"])
        private set
    var destinationId: Int = checkNotNull(savedStateHandle["destinationId"])
        private set
    var queryDate by mutableStateOf(LocalDate.parse(checkNotNull(savedStateHandle["date"])))
        private set
    var queryTime by mutableStateOf(LocalTime.parse(checkNotNull(savedStateHandle["time"])))
        private set
    var maxTransfers by mutableStateOf(0)
        private set

    var originDock by mutableStateOf<Dock?>(null)
    var destinationDock by mutableStateOf<Dock?>(null)
    var trips by mutableStateOf<List<Trip>>(emptyList())
        private set
    var selectedTrip by mutableStateOf<Trip?>(null)
        private set
    var geometries by mutableStateOf<List<TripLegGeometry>>(emptyList())
        private set
    var loading by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    private var isInitialSearch = true
    private var geometryLoadJob: Job? = null

    init {
        reload(allowAutomaticFallback = true)
    }

    fun reload() {
        reload(allowAutomaticFallback = false)
    }

    private fun reload(allowAutomaticFallback: Boolean) {
        viewModelScope.launch {
            loading = true
            error = null
            loadDocks()
            val shouldFallback = allowAutomaticFallback && isInitialSearch
            isInitialSearch = false
            var result = emptyList<Trip>()
            var failureMessage: String? = null

            suspend fun findTrips(maxTransfers: Int) {
                failureMessage = null
                queryService.findCombinedTrips(
                    TripQuery(
                        origin = originId,
                        destination = destinationId,
                        date = queryDate,
                        time = queryTime,
                        maxTransfers = maxTransfers
                    )
                )
                    .ok { response -> result = response }
                    .fatalError { failure ->
                        failureMessage = failure.message ?: "No se pudieron cargar los viajes."
                    }
                    .runAsync()
            }

            findTrips(maxTransfers)
            if (shouldFallback && maxTransfers == 0 && result.isEmpty() && failureMessage == null) {
                maxTransfers = 1
                findTrips(1)
                if (result.isEmpty() && failureMessage == null) {
                    maxTransfers = 2
                    findTrips(2)
                }
            }

            trips = result
            error = failureMessage
            loading = false
        }
    }

    fun updateMaxTransfers(value: Int) {
        maxTransfers = value
        clearSelectedTrip()
        reload()
    }

    fun updateQueryDate(date: LocalDate) {
        queryDate = date
        clearSelectedTrip()
        reload()
    }

    fun updateQueryTime(time: LocalTime) {
        queryTime = time
        clearSelectedTrip()
        reload()
    }

    fun selectTrip(trip: Trip) {
        geometryLoadJob?.cancel()
        selectedTrip = trip
        geometries = emptyList()
        geometryLoadJob = viewModelScope.launch {
            trip.legs.forEachIndexed { index, leg ->
                queryService.findDockRoute(
                    routeId = leg.route.id,
                    request = DockRouteRequest(
                        originDockId = leg.start.dock.id,
                        destinationDockId = leg.end.dock.id
                    )
                )
                    .ok { response ->
                        if (selectedTrip == trip && response.coordinates.isNotEmpty()) {
                            geometries = geometries + TripLegGeometry(index, leg, response.coordinates)
                        }
                    }
                    .fatalError { failure ->
                        if (selectedTrip == trip) {
                            error = failure.message ?: "No se pudo dibujar un tramo del viaje."
                        }
                    }
                    .runAsync()
            }
        }
    }

    fun clearSelectedTrip() {
        geometryLoadJob?.cancel()
        selectedTrip = null
        geometries = emptyList()
    }

    fun updateDocks(origin: Dock, destination: Dock) {
        originId = origin.id
        destinationId = destination.id
        originDock = origin
        destinationDock = destination
        clearSelectedTrip()
        maxTransfers = 0
        isInitialSearch = true
        reload(allowAutomaticFallback = true)
    }

    fun centerOnUserLocation(onError: (String) -> Unit = {}) {
        viewModelScope.launch {
            try {
                if (mapService.centerOnUserLocation() == null) {
                    onError("No se pudo obtener la ubicación.")
                }
            } catch (ex: Exception) {
                if (ex !is CancellationException) {
                    onError(ex.message ?: "No se pudo obtener la ubicación.")
                }
            }
        }
    }

    private suspend fun loadDocks() {
        dockService.find(originId)
            .ok { originDock = it }
            .fatalError { failure ->
                error = failure.message ?: "No se pudo cargar el muelle de origen."
            }
            .runAsync()
        dockService.find(destinationId)
            .ok { destinationDock = it }
            .fatalError { failure ->
                error = failure.message ?: "No se pudo cargar el muelle de destino."
            }
            .runAsync()
    }
}
