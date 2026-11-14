package com.colectiva.app.core

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import com.colectiva.app.models.classic.Dock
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.abs
import kotlin.math.max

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
    private val dockService: DockService
) {
    companion object {
        const val MAX_VISIBLE_DOCKS = 7
    }

    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    private val viewport = MutableStateFlow<MapBounds?>(null)
    private val onlineDocks = MutableStateFlow<Map<Int, Dock>>(emptyMap())
    private val mutableUserLocation = MutableStateFlow<LatLng?>(null)
    private var viewportLoadJob: Job? = null
    private var viewportLoadGeneration = 0L
    private var lastRequestedBounds: MapBounds? = null
    val userLocation: StateFlow<LatLng?> = mutableUserLocation

    private val scope = kotlinx.coroutines.CoroutineScope(
        kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.Default
    )

    val visibleDocks: StateFlow<List<Dock>> = combine(
        viewport,
        onlineDocks
    ) { bounds, docks ->
        if (bounds == null) {
            emptyList()
        } else {
            visibleDocksWithinBounds(docks.values.toList(), bounds)
        }
    }.stateIn(
        scope,
        SharingStarted.Eagerly,
        emptyList()
    )

    fun updateViewport(bounds: MapBounds) {
        viewport.value = bounds
        if (lastRequestedBounds?.isEquivalentTo(bounds) == true) return
        lastRequestedBounds = bounds

        val generation = ++viewportLoadGeneration
        viewportLoadJob?.cancel()
        val cancellationSignal = CancellationSignal()
        viewportLoadJob = scope.launch {
            var receivedDocks: List<Dock>? = null
            try {
                dockService.findNearestDocksOnline(
                    bounds.centerLatitude,
                    bounds.centerLongitude,
                    MAX_VISIBLE_DOCKS
                )
                    .withCancellation(cancellationSignal)
                    .ok { page -> receivedDocks = page.content }
                    .runAsync()

                if (generation == viewportLoadGeneration) {
                    receivedDocks?.let { docks ->
                        onlineDocks.value = docks.associateBy { it.id }
                    }
                }
            } finally {
                cancellationSignal.cancel()
            }
        }
        viewportLoadJob?.invokeOnCompletion { cancellationSignal.cancel() }
    }

    suspend fun findNearestDock(
        location: LatLng,
        onResult: (Dock?) -> Unit
    ) {
        dockService.findNearestDocksOnline(location.latitude, location.longitude, 1)
            .ok { page -> onResult(page.content.firstOrNull()) }
            .fatalError { onResult(null) }
            .runAsync()
    }

    private fun MapBounds.isEquivalentTo(other: MapBounds): Boolean {
        val latitudeSpan = max(north - south, 0.0001)
        val otherLatitudeSpan = max(other.north - other.south, 0.0001)
        val longitudeSpan = max(longitudeSpan(), 0.0001)
        val otherLongitudeSpan = max(other.longitudeSpan(), 0.0001)

        return abs(centerLatitude - other.centerLatitude) <= max(0.001, latitudeSpan * 0.1) &&
            longitudeDistance(centerLongitude, other.centerLongitude) <=
            max(0.001, longitudeSpan * 0.1) &&
            relativeDifference(latitudeSpan, otherLatitudeSpan) <= 0.1 &&
            relativeDifference(longitudeSpan, otherLongitudeSpan) <= 0.1
    }

    private fun MapBounds.longitudeSpan(): Double =
        if (west <= east) east - west else east + 360 - west

    private fun longitudeDistance(first: Double, second: Double): Double =
        abs((first - second + 540) % 360 - 180)

    private fun relativeDifference(first: Double, second: Double): Double =
        abs(first - second) / max(first, second)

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
