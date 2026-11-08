package com.colectiva.app.core

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.colectiva.app.models.classic.Dock
import com.colectiva.app.repositories.local.DockLocalRepository
import com.colectiva.app.services.classic.DockService
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.CancellationException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class MapBounds(
    val south: Double,
    val west: Double,
    val north: Double,
    val east: Double
) {
    val centerLatitude: Double
        get() = (south + north) / 2

    val centerLongitude: Double
        get() {
            val longitudeSpan = if (west <= east) east - west else east + 360 - west
            val center = west + longitudeSpan / 2
            return if (center > 180) center - 360 else center
        }

    fun contains(latitude: Double, longitude: Double): Boolean {
        val insideLongitude = if (west <= east) {
            longitude in west..east
        } else {
            longitude >= west || longitude <= east
        }
        return latitude in south..north && insideLongitude
    }

    companion object {
        fun from(bounds: com.google.android.gms.maps.model.LatLngBounds) = MapBounds(
            south = bounds.southwest.latitude,
            west = bounds.southwest.longitude,
            north = bounds.northeast.latitude,
            east = bounds.northeast.longitude
        )
    }
}

internal fun visibleDocksWithinBounds(
    docks: List<Dock>,
    bounds: MapBounds,
    limit: Int = MapService.MAX_VISIBLE_DOCKS
): List<Dock> = docks.asSequence()
    .filter { bounds.contains(it.latitude, it.longitude) }
    .sortedBy {
        GeoCalculator.distanceKm(
            bounds.centerLatitude,
            bounds.centerLongitude,
            it.latitude,
            it.longitude
        )
    }
    .take(limit.coerceAtLeast(0))
    .toList()

@Singleton
class MapService @Inject constructor(
    @ApplicationContext private val context: Context,
    dockRepository: DockLocalRepository,
    private val dockService: DockService
) {
    companion object {
        const val MAX_VISIBLE_DOCKS = 15
        private const val PREFERENCES_NAME = "map_preferences"
        private const val INITIAL_DOCKS_LOADED_KEY = "initial_docks_loaded"
    }

    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    private val viewport = MutableStateFlow<MapBounds?>(null)
    private val mutableUserLocation = MutableStateFlow<LatLng?>(null)
    private val initialDocksLoadInProgress = java.util.concurrent.atomic.AtomicBoolean(false)
    val userLocation: StateFlow<LatLng?> = mutableUserLocation

    private val scope = kotlinx.coroutines.CoroutineScope(
        kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.Default
    )

    val visibleDocks: StateFlow<List<Dock>> = combine(
        dockRepository.observeAll(),
        viewport
    ) { docks, bounds ->
        if (bounds == null) {
            emptyList()
        } else {
            visibleDocksWithinBounds(docks.map(::Dock), bounds)
        }
    }.stateIn(
        scope,
        SharingStarted.Eagerly,
        emptyList()
    )

    fun updateViewport(bounds: MapBounds) {
        viewport.value = bounds
    }

    suspend fun loadInitialDocksIfNeeded(location: LatLng, onError: (String) -> Unit = {}) {
        if (preferences.getBoolean(INITIAL_DOCKS_LOADED_KEY, false)) return
        if (!initialDocksLoadInProgress.compareAndSet(false, true)) return

        try {
            var receivedOnlineResponse = false
            var loadError: String? = null
            dockService.findNearestDocks(
                location.latitude,
                location.longitude,
                MAX_VISIBLE_DOCKS
            )
                .beforeSuccess { receivedOnlineResponse = true }
                .fatalError { error ->
                    loadError = error.message ?: "No se pudieron cargar los muelles iniciales."
                }
                .runAsync()

            if (receivedOnlineResponse) {
                preferences.edit().putBoolean(INITIAL_DOCKS_LOADED_KEY, true).apply()
            } else {
                loadError?.let(onError)
            }
        } finally {
            initialDocksLoadInProgress.set(false)
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun centerOnUserLocation(): LatLng? {
        val hasFineLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarseLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasFineLocation && !hasCoarseLocation) return null

        val cancellationToken = CancellationTokenSource()
        val location = suspendCancellableCoroutine { continuation ->
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                cancellationToken.token
            )
                .addOnSuccessListener { result ->
                    if (continuation.isActive) {
                        continuation.resume(result)
                    }
                }
                .addOnFailureListener { error ->
                    if (continuation.isActive) {
                        continuation.resumeWithException(error)
                    }
                }
            continuation.invokeOnCancellation { cancellationToken.cancel() }
        } ?: fusedLocationClient.lastLocation.awaitLocation()
        return location?.let { LatLng(it.latitude, it.longitude) }?.also {
            mutableUserLocation.value = it
        }
    }
}

private suspend fun com.google.android.gms.tasks.Task<android.location.Location?>.awaitLocation():
    android.location.Location? = suspendCancellableCoroutine { continuation ->
    addOnSuccessListener { location ->
        if (continuation.isActive) continuation.resume(location)
    }
    addOnFailureListener { error ->
        if (continuation.isActive) continuation.resumeWithException(error)
    }
}
