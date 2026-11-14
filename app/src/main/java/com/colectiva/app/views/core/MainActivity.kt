package com.colectiva.app.views.core

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshotFlow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.colectiva.app.views.screens.HomeScreen
import com.colectiva.app.views.screens.DockDetailScreen
import com.colectiva.app.views.screens.DocksScreen
import com.colectiva.app.views.screens.ViaDetailScreen
import com.colectiva.app.views.screens.ViasScreen
import com.colectiva.app.views.screens.CompanyScreen
import com.colectiva.app.views.screens.CompanyDetailScreen
import com.colectiva.app.views.screens.RouteScreen
import com.colectiva.app.views.screens.RouteDetailScreen
import com.colectiva.app.views.screens.BranchScreen
import com.colectiva.app.views.screens.BranchDetailScreen
import com.colectiva.app.ui.maps.DockMarker
import com.colectiva.app.models.classic.Dock
import com.colectiva.app.models.classic.getPrettyLongName
import com.colectiva.app.viewmodels.screens.MapScreenViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.FlowPreview
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)
@Composable
fun MainMapScreen(
    onNavigateToTrip: (destination: Dock, origin: Dock?, date: LocalDate, time: LocalTime) -> Unit = { _, _, _, _ -> },
    onNavigateToTripQuery: () -> Unit = {},
    viewModel: MapScreenViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val visibleDocks by viewModel.visibleDocks.collectAsState()
    val userLocation by viewModel.userLocation.collectAsState()
    var locationError by remember { mutableStateOf<String?>(null) }
    var selectedDock by remember { mutableStateOf<Dock?>(null) }
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(-31.4201, -64.1888), 12f)
    }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.values.any { it }) {
            viewModel.centerOnUserLocation { locationError = it }
        }
    }

    LaunchedEffect(Unit) {
        val hasLocationPermission =
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        if (hasLocationPermission) {
            viewModel.centerOnUserLocation { locationError = it }
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(userLocation) {
        userLocation?.let { location ->
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngZoom(location, 14f)
            )
        }
    }

    LaunchedEffect(cameraPositionState) {
        snapshotFlow { cameraPositionState.isMoving }
            .distinctUntilChanged()
            .filter { isMoving -> !isMoving }
            .debounce(300)
            .collect {
                cameraPositionState.projection?.visibleRegion?.latLngBounds?.let {
                    viewModel.onViewportChanged(com.colectiva.app.core.MapBounds.from(it))
                }
            }
    }

    val sheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.PartiallyExpanded
    )
    val scaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = sheetState
    )


    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = 240.dp,
        sheetDragHandle = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 0.dp), // Reducido de los 8.dp predeterminados
                contentAlignment = Alignment.Center
            ) {
                BottomSheetDefaults.DragHandle(modifier = Modifier.padding(vertical = 0.dp).height(1.dp))
            }
        },
        sheetContent = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.85f)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp)
            ) {
                selectedDock?.let { dock ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(text = dock.name, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = dock.type.getPrettyLongName(),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        dock.via?.prettyName?.let { viaName ->
                            Text(text = viaName, style = MaterialTheme.typography.bodyMedium)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = {
                                    viewModel.findNearestDock { origin ->
                                        onNavigateToTrip(
                                            dock,
                                            origin,
                                            LocalDate.now(),
                                            LocalTime.now().withSecond(0).withNano(0)
                                        )
                                    }
                                }
                            ) {
                                Text("Cómo llegar")
                            }
                        }
                    }
                }
            }
        }
    ) { _ -> // Ignoramos el innerPadding para que el mapa quede de fondo absoluto
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xffbbdefb))
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(
                    mapStyleOptions = MapStyleOptions(
                        """[{"featureType":"poi","stylers":[{"visibility":"off"}]}]"""
                    )
                ),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = false,
                    compassEnabled = true
                ),
                onMapLoaded = {
                    cameraPositionState.projection?.visibleRegion?.latLngBounds?.let {
                        viewModel.onViewportChanged(com.colectiva.app.core.MapBounds.from(it))
                    }
                }
            ) {
                val showLabels = cameraPositionState.position.zoom >= 11.5f
                visibleDocks.forEach { dock ->
                    DockMarker(
                        dock = dock,
                        showLabel = showLabels || selectedDock?.id == dock.id
                    ) { selected ->
                        selectedDock = selected
                    }
                }
                userLocation?.let { location ->
                    MarkerComposable(
                        keys = arrayOf(location),
                        state = remember(location) { MarkerState(position = location) },
                        anchor = androidx.compose.ui.geometry.Offset(0.5f, 0.5f),
                        zIndex = 100f
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .shadow(4.dp, CircleShape)
                                .background(Color(0xff4285f4), CircleShape)
                                .border(3.dp, Color.White, CircleShape)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 256.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FloatingActionButton(
                    onClick = onNavigateToTripQuery,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(
                        imageVector = Icons.Filled.Directions,
                        contentDescription = "Indicaciones"
                    )
                }
                FloatingActionButton(
                    onClick = { viewModel.centerOnUserLocation { locationError = it } },
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = "Centrar en mi ubicación"
                    )
                }
            }
            locationError?.let {
                Text(
                    text = it,
                    modifier = Modifier.align(Alignment.TopCenter).padding(12.dp),
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}