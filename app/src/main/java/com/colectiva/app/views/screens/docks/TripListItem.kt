package com.colectiva.app.views.screens.docks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.colectiva.app.core.formatMinutes
import com.colectiva.app.core.samples.tripPreview
import com.colectiva.app.models.classic.Trip
import com.colectiva.app.models.classic.statusLabel
import java.time.format.DateTimeFormatter

@Composable
fun TripListItem(
    trip: Trip,
    legColors: List<Color>,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        }
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${trip.departureTime.format(timeFormatter)} - ${trip.arrivalTime.format(timeFormatter)}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = formatMinutes(trip.duration),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Text(
                text = if (trip.transfers == 0) "Directo" else "${trip.transfers} trasbordo(s)",
                style = MaterialTheme.typography.bodyMedium
            )
            Column(
                modifier = Modifier.padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                trip.legs.forEachIndexed { index, leg ->
                    Row(
                        modifier = Modifier,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(12.dp),
                            shape = MaterialTheme.shapes.small,
                            color = legColors.getOrElse(index) { MaterialTheme.colorScheme.primary }
                        ) {}
                        Text(
                            text = " ${leg.route.name}",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        )
                        leg.operation?.let { operation ->
                            Surface(
                                color = Color(0xFFFFC107),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = operation.statusLabel(),
                                    color = Color.Black,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
            if (trip.connectionUncertain) {
                Text(
                    text = "Conexión incierta",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

private val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@Preview
@Composable
fun TripListItem__Preview() {
    TripListItem(
        trip = tripPreview,
        legColors = listOf(Color(0xFF1565C0), Color(0xFFE65100)),
        selected = false,
        onClick = {}
    )
}
