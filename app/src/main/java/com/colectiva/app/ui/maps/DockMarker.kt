package com.colectiva.app.ui.maps

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.colectiva.app.models.classic.Dock
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.MarkerState

@Composable
fun DockMarker(
    dock: Dock,
    onClick: (Dock) -> Unit
) {
    MarkerComposable(
        keys = arrayOf<Any>(dock.id, dock.name),
        state = MarkerState(position = LatLng(dock.latitude, dock.longitude)),
        title = dock.name,
        onClick = {
            onClick(dock)
            true
        }
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            shape = MaterialTheme.shapes.small,
            shadowElevation = 4.dp
        ) {
            Text(
                text = dock.name,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }
    }
}
