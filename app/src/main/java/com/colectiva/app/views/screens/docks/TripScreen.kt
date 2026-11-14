package com.colectiva.app.views.screens.docks

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.compose.ui.platform.LocalContext
import com.colectiva.app.core.samples.tripPreview
import com.colectiva.app.ui.DualDockSelector
import com.colectiva.app.ui.maps.DockMarker
import com.colectiva.app.models.classic.Trip
import com.colectiva.app.models.classic.prettyPrint
import com.colectiva.app.models.classic.statusLabel
import com.colectiva.app.viewmodels.screens.TripScreenViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.JointType
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.Dash
import com.google.android.gms.maps.model.Gap
import com.google.android.gms.maps.model.PatternItem
import com.google.android.gms.maps.model.RoundCap
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import com.colectiva.app.core.formatMinutes

private val tripLegColors = listOf(
    Color(0xFF1565C0),
    Color(0xFFE65100),
    Color(0xFF2E7D32),
    Color(0xFF6A1B9A)
)

private const val tripLegGeometryOutlineWidth = 24f
private const val tripLegGeometryWidth = 20f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripScreen(
    onOpenDockPicker: (String) -> Unit = {},
    viewModel: TripScreenViewModel = hiltViewModel()
) {
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(-31.4201, -64.1888), 12f)
    }
    val userLocation by viewModel.userLocation.collectAsState()
    var mapLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(mapLoaded, viewModel.originDock, viewModel.destinationDock) {
        if (!mapLoaded) return@LaunchedEffect

        val docks = listOfNotNull(viewModel.originDock, viewModel.destinationDock)
        centerMapOnPoints(
            cameraPositionState = cameraPositionState,
            points = docks.map { LatLng(it.latitude, it.longitude) }
        )
    }

    LaunchedEffect(mapLoaded, viewModel.selectedTrip) {
        val trip = viewModel.selectedTrip ?: return@LaunchedEffect
        if (!mapLoaded) return@LaunchedEffect

        centerMapOnPoints(
            cameraPositionState = cameraPositionState,
            points = tripRoutePoints(trip, viewModel.geometries)
        )
    }

    val sheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.PartiallyExpanded
    )
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)
    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = 250.dp,
        sheetDragHandle = {
            BottomSheetDefaults.DragHandle()
        },
        sheetContent = {
            viewModel.selectedTrip?.let { trip ->
                TripDetailSheet(
                    trip = trip,
                    onBack = viewModel::clearSelectedTrip,
                    modifier = Modifier.fillMaxWidth()
                )
            } ?: TripResults(
                viewModel = viewModel,
                modifier = Modifier.fillMaxWidth()
            )
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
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
                onMapLoaded = { mapLoaded = true }
            ) {
                val geometryByLeg = viewModel.geometries.associateBy { it.legIndex }

                viewModel.selectedTrip?.legs?.forEachIndexed { index, leg ->
                    if (geometryByLeg[index]?.coordinates?.isNotEmpty() != true) {
                        Polyline(
                            points = curvedDockPath(leg.start.dock, leg.end.dock),
                            color = tripLegColors[index % tripLegColors.size].copy(alpha = 0.7f),
                            width = 5f,
                            pattern = listOf<PatternItem>(Dash(18f), Gap(12f)),
                            jointType = JointType.ROUND,
                            startCap = RoundCap(),
                            endCap = RoundCap()
                        )
                    }
                }

                viewModel.geometries.forEach { geometry ->
                    val points = geometry.coordinates
                        .sortedBy { it.sequence }
                        .map { LatLng(it.latitude, it.longitude) }
                    val baseColor = tripLegColors[geometry.legIndex % tripLegColors.size]
                    val darkColor = baseColor.copy(
                        red = baseColor.red * 0.6f,
                        green = baseColor.green * 0.6f,
                        blue = baseColor.blue * 0.6f
                    )
                    Polyline(
                        points = points,
                        color = darkColor,
                        width = tripLegGeometryOutlineWidth,
                        jointType = JointType.ROUND,
                        startCap = RoundCap(),
                        endCap = RoundCap()
                    )

                    Polyline(
                        points = points,
                        color = baseColor,
                        width = tripLegGeometryWidth,
                        jointType = JointType.ROUND,
                        startCap = RoundCap(),
                        endCap = RoundCap()
                    )
                }

                buildList {
                    viewModel.originDock?.let(::add)
                    viewModel.destinationDock?.let(::add)
                    viewModel.selectedTrip?.legs?.forEach { leg ->
                        add(leg.start.dock)
                        add(leg.end.dock)
                    }
                }
                    .distinctBy { it.id }
                    .forEach { dock ->
                        DockMarker(dock = dock, isRouteMarker = true, onClick = {})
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
                                .shadow(4.dp, androidx.compose.foundation.shape.CircleShape)
                                .background(Color(0xff4285f4), androidx.compose.foundation.shape.CircleShape)
                                .border(
                                    3.dp,
                                    Color.White,
                                    androidx.compose.foundation.shape.CircleShape
                                )
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(12.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = MaterialTheme.shapes.medium
                    )
                    .background(
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.medium
                    )
            ) {
                if (viewModel.originDock != null && viewModel.destinationDock != null) {
                    DualDockSelector(
                        origin = viewModel.originDock,
                        destination = viewModel.destinationDock,
                        onOpenPicker = onOpenDockPicker,
                        onChange = { origin, destination ->
                            viewModel.updateDocks(origin, destination)
                        }
                    )
                }
            }

            FloatingActionButton(
                onClick = {
                    viewModel.centerOnUserLocation()
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 266.dp),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Filled.MyLocation,
                    contentDescription = "Centrar en mi ubicación"
                )
            }
        }
    }
}

private suspend fun centerMapOnPoints(
    cameraPositionState: com.google.maps.android.compose.CameraPositionState,
    points: List<LatLng>
) {
    if (points.isEmpty()) return

    if (points.size == 1) {
        cameraPositionState.animate(
            CameraUpdateFactory.newLatLngZoom(points.first(), 14f)
        )
        return
    }

    val bounds = LatLngBounds.builder()
    points.forEach(bounds::include)
    cameraPositionState.animate(
        CameraUpdateFactory.newLatLngBounds(bounds.build(), 96)
    )
}

private fun tripRoutePoints(
    trip: Trip,
    geometries: List<com.colectiva.app.viewmodels.screens.TripLegGeometry>
): List<LatLng> {
    val geometryByLeg = geometries.associateBy { it.legIndex }
    return trip.legs.flatMapIndexed { index, leg ->
        geometryByLeg[index]?.coordinates
            ?.sortedBy { it.sequence }
            ?.map { LatLng(it.latitude, it.longitude) }
            ?.takeIf { it.isNotEmpty() }
            ?: curvedDockPath(leg.start.dock, leg.end.dock)
    }
}

private fun curvedDockPath(
    start: com.colectiva.app.models.classic.Dock,
    end: com.colectiva.app.models.classic.Dock
): List<LatLng> {
    val deltaLatitude = end.latitude - start.latitude
    val deltaLongitude = end.longitude - start.longitude
    val distance = kotlin.math.sqrt(
        deltaLatitude * deltaLatitude + deltaLongitude * deltaLongitude
    )
    if (distance == 0.0) {
        return listOf(LatLng(start.latitude, start.longitude))
    }

    val curvature = distance * 0.08
    val controlLatitude = (start.latitude + end.latitude) / 2 - deltaLongitude / distance * curvature
    val controlLongitude = (start.longitude + end.longitude) / 2 + deltaLatitude / distance * curvature

    return (0..16).map { step ->
        val progress = step / 16.0
        val inverseProgress = 1 - progress
        LatLng(
            inverseProgress * inverseProgress * start.latitude +
                2 * inverseProgress * progress * controlLatitude +
                progress * progress * end.latitude,
            inverseProgress * inverseProgress * start.longitude +
                2 * inverseProgress * progress * controlLongitude +
                progress * progress * end.longitude
        )
    }
}

@Composable
private fun TripDetailSheet(
    trip: Trip,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 16.dp,
            top = 0.dp,
            end = 16.dp,
            bottom = 16.dp
        )
    ) {
        // Cabecera con botón de volver y duración total
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver a los viajes"
                    )
                }
                Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                    Text(
                        text = "${trip.departureTime.format(tripTimeFormatter)} - ${trip.arrivalTime.format(tripTimeFormatter)}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${formatMinutes(trip.duration)} · " +
                                if (trip.transfers == 0) "Directo" else "${trip.transfers} trasbordo(s)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Recorremos las patas/legs del viaje
        items(trip.legs.size) { index ->
            val leg = trip.legs[index]
            val legColor = tripLegColors[index % tripLegColors.size]
            val isFirst = index == 0
            val isLast = index == trip.legs.size - 1

            Column(modifier = Modifier.fillMaxWidth()) {
                // 1. Parada de origen del Leg
                if (isFirst) {
                    TimelineNodeRow(
                        time = leg.start.time.format(tripTimeFormatter),
                        title = leg.start.dock.name,
                        subtitle = "Punto de partida",
                        lineColor = legColor,
                        showTopLine = false,   // Es el inicio absoluto, no necesita línea arriba
                        showBottomLine = true  // Conecta hacia abajo con el tramo
                    )
                } else {
                    val previousLeg = trip.legs[index - 1]
                    val waitingMinutes = waitingMinutes(
                        from = previousLeg.end.time,
                        to = leg.start.time
                    )

                    if (waitingMinutes > 0) {
                        TimelineWaitRow(waitingMinutes = waitingMinutes)
                    }

                    TimelineNodeRow(
                        time = leg.start.time.format(tripTimeFormatter),
                        title = leg.start.dock.name,
                        subtitle = "Trasbordo",
                        lineColor = legColor,
                        showTopLine = waitingMinutes > 0,
                        showBottomLine = true
                    )
                }

                // 2. Tramo de viaje / Vehículo (Línea central gruesa con color del transporte)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 0.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(6.dp)
                                .background(legColor, shape = MaterialTheme.shapes.extraSmall)
                                .padding(vertical = 8.dp)
                        )
                    }

                    androidx.compose.material3.Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, top = 4.dp, bottom = 4.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                androidx.compose.material3.Surface(
                                    color = legColor,
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text(
                                        text = leg.branch.name,
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = "  ${leg.route.name}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Text(
                                text = buildAnnotatedString {
                                    if (leg.operation != null) {
                                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                            append("${leg.operation.statusLabel()}.")
                                        }
                                        leg.operation.manualMessage
                                            .takeIf { it.isNotBlank() }
                                            ?.let { message ->
                                                append(" $message")
                                            }
                                    } else {
                                        append(leg.status.prettyPrint())
                                    }
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }

                // 3. Parada de destino de este Leg (o transbordo)
                TimelineNodeRow(
                    time = leg.end.time.format(tripTimeFormatter),
                    title = leg.end.dock.name,
                    subtitle = if (isLast) "Destino" else "Transbordo",
                    lineColor = legColor,
                    showTopLine = true,    // Viene conectado desde arriba (del tramo del vehículo)
                    showBottomLine = !isLast // Si hay más transbordos, conecta hacia abajo; si es el último, se corta
                )
            }
        }
    }
}

/**
 * Nodo individual con soporte para líneas punteadas independientes arriba y abajo.
 */
@Composable
private fun TimelineNodeRow(
    time: String,
    title: String,
    subtitle: String,
    lineColor: Color,
    showTopLine: Boolean,
    showBottomLine: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 0.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Columna gráfica lateral (Líneas punteadas + Círculo central)
        Box(
            modifier = Modifier
                .width(24.dp)
                .height(48.dp),
            contentAlignment = Alignment.Center
        ) {
            // Línea punteada superior e inferior dibujada mediante Canvas
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 2.dp.toPx()
                val dashLength = 2.dp.toPx()
                val gapLength = 2.dp.toPx()
                val centerX = size.width / 2
                val centerY = size.height / 2

                val pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                    intervals = floatArrayOf(dashLength, gapLength),
                    phase = 0f
                )

                val paintColor = lineColor.copy(alpha = 0.5f)

                // Línea superior (desde arriba hasta el círculo)
                if (showTopLine) {
                    drawLine(
                        color = paintColor,
                        start = androidx.compose.ui.geometry.Offset(centerX, 0f),
                        end = androidx.compose.ui.geometry.Offset(centerX, centerY - 6.dp.toPx()),
                        strokeWidth = strokeWidth,
                        pathEffect = pathEffect
                    )
                }

                // Línea inferior (desde el círculo hasta abajo)
                if (showBottomLine) {
                    drawLine(
                        color = paintColor,
                        start = androidx.compose.ui.geometry.Offset(centerX, centerY + 6.dp.toPx()),
                        end = androidx.compose.ui.geometry.Offset(centerX, size.height),
                        strokeWidth = strokeWidth,
                        pathEffect = pathEffect
                    )
                }
            }

            // Círculo indicador de la parada
            Box(
                modifier = Modifier
                    .width(12.dp)
                    .height(12.dp)
                    .background(Color.White, shape = androidx.compose.foundation.shape.CircleShape)
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(lineColor, shape = androidx.compose.foundation.shape.CircleShape)
                )
            }
        }

        // Textos descriptivos
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top= 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = time,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TimelineWaitRow(waitingMinutes: Int) {
    val lineColor = MaterialTheme.colorScheme.outlineVariant

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 0.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(24.dp)
                .height(44.dp),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                    intervals = floatArrayOf(2.dp.toPx(), 2.dp.toPx())
                )
                drawLine(
                    color = lineColor,
                    start = androidx.compose.ui.geometry.Offset(size.width / 2, 0f),
                    end = androidx.compose.ui.geometry.Offset(size.width / 2, size.height),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = pathEffect
                )
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 0.dp),
            color = Color.Transparent,
            shape = MaterialTheme.shapes.medium
        ) {
            Text(
                text = "Esperá ${formatMinutes(waitingMinutes)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
            )
        }
    }
}

private fun waitingMinutes(
    from: java.time.LocalTime,
    to: java.time.LocalTime
): Int {
    var duration = Duration.between(from, to)
    if (duration.isNegative) {
        duration = duration.plusHours(24)
    }
    return duration.toMinutes().toInt()
}

@Composable
private fun TripResults(
    viewModel: TripScreenViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var transfersMenuExpanded by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
        ) {
            Box {
                AssistChip(
                    onClick = { transfersMenuExpanded = true },
                    label = { Text(viewModel.maxTransfers.transferOptionLabel()) },
                    trailingIcon = {
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = "Seleccionar trasbordos")
                    }
                )
                DropdownMenu(
                    expanded = transfersMenuExpanded,
                    onDismissRequest = { transfersMenuExpanded = false }
                ) {
                    listOf(
                        0 to "Sin trasbordos",
                        1 to "Hasta un trasbordo",
                        2 to "Hasta 2 trasbordos"
                    ).forEach { (value, label) ->
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = {
                                transfersMenuExpanded = false
                                if (viewModel.maxTransfers != value) {
                                    viewModel.updateMaxTransfers(value)
                                }
                            }
                        )
                    }
                }
            }
            AssistChip(
                onClick = {
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            viewModel.updateQueryDate(LocalDate.of(year, month + 1, day))
                        },
                        viewModel.queryDate.year,
                        viewModel.queryDate.monthValue - 1,
                        viewModel.queryDate.dayOfMonth
                    ).show()
                },
                label = { Text(viewModel.queryDate.format(queryDateFormatter)) },
                leadingIcon = {
                    Icon(Icons.Filled.CalendarToday, contentDescription = "Modificar fecha")
                }
            )
            AssistChip(
                onClick = {
                    TimePickerDialog(
                        context,
                        { _, hour, minute ->
                            viewModel.updateQueryTime(LocalTime.of(hour, minute))
                        },
                        viewModel.queryTime.hour,
                        viewModel.queryTime.minute,
                        true
                    ).show()
                },
                label = { Text(viewModel.queryTime.format(tripTimeFormatter)) },
                leadingIcon = {
                    Icon(Icons.Filled.Schedule, contentDescription = "Modificar hora")
                }
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
        when {
            viewModel.loading && viewModel.trips.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

            }
            viewModel.error != null && viewModel.trips.isEmpty() -> {
                Text(
                    text = viewModel.error.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }
            viewModel.trips.isEmpty() -> {
                Text(
                    text = "No se encontraron viajes.",
                    modifier = Modifier.padding(16.dp)
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = 8.dp
                    )
                ) {
                    items(viewModel.trips) { trip ->
                        TripListItem(
                            trip = trip,
                            legColors = tripLegColors,
                            selected = trip == viewModel.selectedTrip,
                            onClick = { viewModel.selectTrip(trip) }
                        )
                    }
                }

            }
        }
        }
    }
}

private val tripTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val queryDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

private fun Int.transferOptionLabel(): String = when (this) {
    0 -> "Sin trasbordos"
    1 -> "Hasta un trasbordo"
    else -> "Hasta 2 trasbordos"
}

@Composable @Preview
public fun TripDetailSheet__Preview() {
    TripDetailSheet(
        trip = tripPreview,
        onBack = {}
    )
}
