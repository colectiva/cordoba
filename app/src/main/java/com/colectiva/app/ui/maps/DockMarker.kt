package com.colectiva.app.ui.maps

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.colectiva.app.core.samples.dockZafiro
import com.colectiva.app.models.classic.Dock
import com.colectiva.app.models.classic.DockType
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.MarkerState


@Composable
private fun DockMarkerInternal(
    dock: Dock,
    isRouteMarker: Boolean = false,
    showLabel: Boolean = true
) {
    val background = when (dock.type) {
        DockType.PUBLIC -> Color(0xFF2196f3)
        DockType.COMMUNITY -> Color(0xFF009688)
        DockType.BUSINESS -> Color(0xFF4caf50)
        DockType.PRIVATE -> Color(0xff795548)
        DockType.REFERENCE -> Color(0xff607d8b)
    }

    Surface(
        color = Color.Transparent,
        contentColor = Color.White,
        shape = MaterialTheme.shapes.extraLarge
    ) {


        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(16.dp),
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 6.dp,
                border = BorderStroke(
                    4.dp,
                    if (isRouteMarker) Color.Black else background
                )
            ) {}

            if (showLabel) {
                Surface(
                    modifier = Modifier.padding(start = 4.dp),
                    color = Color.White,
                    contentColor = Color.Black,
                    shape = MaterialTheme.shapes.small,
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = dock.name,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun DockMarker(
    dock: Dock,
    isRouteMarker: Boolean = false,
    showLabel: Boolean = true,
    onClick: (Dock) -> Unit
) {
    val dockState by remember(dock.id, dock.latitude, dock.longitude) {
        mutableStateOf(MarkerState(position = LatLng(dock.latitude, dock.longitude)))
    }
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val anchorX = if (showLabel) {
        val textWidth = textMeasurer.measure(
            text = dock.name,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1
        ).size.width.toFloat()
        with(density) {
            (16.dp.toPx() / 2f) /
                (16.dp.toPx() + 4.dp.toPx() + 10.dp.toPx() + textWidth)
        }
    } else {
        0.5f
    }

    MarkerComposable(
        keys = arrayOf<Any>(dock.id, dock.name),
        state = dockState,
        anchor = Offset(anchorX, 0.5f),
        title = dock.name,
        onClick = {
            onClick(dock)
            true
        }
    ) {
        DockMarkerInternal(
            dock = dock,
            isRouteMarker = isRouteMarker,
            showLabel = showLabel
        )
    }
}

@Preview @Composable
fun DockMarker__Preview() {
    Box(
        modifier = Modifier.padding(4.dp).background(color = Color.Green)
    ) {
        DockMarkerInternal(dock = dockZafiro)
    }
}