package com.colectiva.app.views.screens.docks

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.Popup
import com.colectiva.app.ui.DockSelector
import com.colectiva.app.viewmodels.screens.TripQueryScreenViewModel
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun convertMillisToDate(millis: Long): String {
    val formatter = SimpleDateFormat("dd/MM/y", Locale.getDefault())
    return formatter.format(Date(millis))
}

@Composable
fun TripQueryScreen(
    initialDestinationId: Int? = null,
    onBack: () -> Unit = {},
    onOpenDockPicker: (String) -> Unit = {},
    onQueryDateTimeChanged: (LocalDate, LocalTime) -> Unit = { _, _ -> },
    onContinue: (originId: Int, destinationId: Int, date: LocalDate, time: LocalTime) -> Unit = { _, _, _, _ -> },
    viewModel: TripQueryScreenViewModel = hiltViewModel()
) {
    LaunchedEffect(initialDestinationId) {
        initialDestinationId?.let(viewModel::loadInitialDestination)
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())
    val selectedDate = datePickerState.selectedDateMillis?.let {
        convertMillisToDate(it)
    } ?: ""

    val currentTime = Calendar.getInstance()

    val timePickerState = rememberTimePickerState(
        initialHour = currentTime.get(Calendar.HOUR_OF_DAY),
        initialMinute = currentTime.get(Calendar.MINUTE),
        is24Hour = true,
    )

    val hourFormatted = timePickerState.hour.toString().padStart(2, '0')
    val minuteFormatted = timePickerState.minute.toString().padStart(2, '0')

    val timeString = "$hourFormatted:$minuteFormatted"
    val selectedLocalDate = remember(datePickerState.selectedDateMillis) {
        datePickerState.selectedDateMillis?.let { millis ->
            Calendar.getInstance().apply { timeInMillis = millis }.let { calendar ->
                LocalDate.of(
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH) + 1,
                    calendar.get(Calendar.DAY_OF_MONTH)
                )
            }
        } ?: LocalDate.now()
    }
    val selectedLocalTime = LocalTime.of(timePickerState.hour, timePickerState.minute)

    LaunchedEffect(datePickerState.selectedDateMillis, timePickerState.hour, timePickerState.minute) {
        val selectedMillis = datePickerState.selectedDateMillis ?: return@LaunchedEffect
        val calendar = Calendar.getInstance().apply { timeInMillis = selectedMillis }
        onQueryDateTimeChanged(
            LocalDate.of(
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.DAY_OF_MONTH)
            ),
            LocalTime.of(timePickerState.hour, timePickerState.minute)
        )
    }

    val color = MaterialTheme.colorScheme.surfaceDim

    Box(
        modifier = Modifier
            .drawBehind {
                val strokeWidth = 1.dp.toPx()
                val y = size.height - (strokeWidth / 2)

                drawLine(
                    color = color,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = strokeWidth
                )
            }
            .padding(2.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()){

            // Diálogo de Fecha con Material 3 (DatePickerDialog nativo o AlertDialog personalizado)
            if (showDatePicker) {
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = { showDatePicker = false }) {
                            Text("Aceptar")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker = false }) {
                            Text("Cancelar")
                        }
                    }
                ) {
                    DatePicker(state = datePickerState, showModeToggle = false)
                }
            }

            // Diálogo de Hora profesional con AlertDialog y Surface
            if (showTimePicker) {
                Dialog(onDismissRequest = { showTimePicker = false }) {
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        tonalElevation = 6.dp,
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Seleccionar hora",
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 20.dp)
                            )

                            TimePicker(state = timePickerState)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp),
                                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                            ) {
                                TextButton(onClick = {
                                    timePickerState.hour = currentTime.get(Calendar.HOUR_OF_DAY)
                                    timePickerState.minute = currentTime.get(Calendar.MINUTE)
                                    showTimePicker = false
                                }) {
                                    Text("Ahora")
                                }

                                Row {
                                    Button(onClick = { showTimePicker = false }) {
                                        Text("Aceptar")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(4.dp)
                        .align(Alignment.Top)
                ) {
                    IconButton(
                        onClick = onBack
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(modifier= Modifier.padding(vertical=4.dp),verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            modifier = Modifier.padding(10.dp),
                            imageVector = Icons.Outlined.Stop,
                            tint = MaterialTheme.colorScheme.primary,
                            contentDescription = "Origen"
                        )
                        DockSelector(
                            key = "trip-origin",
                            value = viewModel.originDock,
                            onValueChange = viewModel::updateOriginDock,
                            findNearestDefault = true,
                            onOpenPicker = onOpenDockPicker,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(modifier= Modifier.padding(vertical=4.dp),verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            modifier = Modifier.padding(10.dp),
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = "Destino"
                        )
                        DockSelector(
                            key = "trip-destination",
                            value = viewModel.destinationDock,
                            onValueChange = viewModel::updateDestinationDock,
                            findNearestDefault = false,
                            onOpenPicker = onOpenDockPicker,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                ) {
                    IconButton(
                        modifier= Modifier.padding(8.dp),
                        onClick = viewModel::swapDocks
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SwapVert,
                            contentDescription = "Cambiar",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 0.dp)
            ) {
                TextButton(
                    modifier = Modifier,
                    onClick = {
                        showDatePicker = true
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.CalendarToday,
                        contentDescription = "Fecha de consulta",
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = selectedDate,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
                TextButton(
                    modifier = Modifier
                        .padding(start = 8.dp),
                    onClick = {
                        showTimePicker = true
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = "Hora de consulta",
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = timeString,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            }
            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 16.dp),
                enabled = viewModel.originDock != null && viewModel.destinationDock != null,
                onClick = {
                    val origin = viewModel.originDock ?: return@Button
                    val destination = viewModel.destinationDock ?: return@Button
                    onContinue(origin.id, destination.id, selectedLocalDate, selectedLocalTime)
                }
            ) {
                Text("Buscar viajes")
            }
        }
    }
}

@Preview
@Composable
fun TripQueryScreen__Preview() {
    TripQueryScreen()
}