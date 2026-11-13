package com.colectiva.app.ui.maps

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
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
    isRouteMarker: Boolean = false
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


        Row(
            modifier = Modifier.padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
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

            // Contenedor para el texto con borde/sombra
            Box(
                modifier = Modifier.padding(horizontal = 8.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                // 1. Capas traseras en blanco para simular el borde (arriba, abajo, izq, der y diagonales)
                val strokeColor = Color.Black
                val style = MaterialTheme.typography.labelMedium

                for (dx in listOf(-1f, 0f, 1f)) {
                    for (dy in listOf(-1f, 0f, 1f)) {
                        if (dx != 0f || dy != 0f) {
                            Text(
                                text = dock.name,
                                modifier = Modifier.offset(x = dx.dp, y = dy.dp),
                                style = style.copy(color = strokeColor),
                                maxLines = 1
                            )
                        }
                    }
                }

                // 2. Texto principal encima (oscuro o el color que corresponda)
                Text(
                    text = dock.name,
                    style = style,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun DockMarker(
    dock: Dock,
    isRouteMarker: Boolean = false,
    onClick: (Dock) -> Unit
) {
    val dockState by remember(dock.id, dock.latitude, dock.longitude) {
        mutableStateOf(MarkerState(position = LatLng(dock.latitude, dock.longitude)))
    }
    val textMeasurer = rememberTextMeasurer()
    val markerTextStyle = MaterialTheme.typography.labelMedium
    val textWidth = textMeasurer.measure(
        text = dock.name,
        style = markerTextStyle,
        maxLines = 1
    ).size.width.toFloat()
    val density = LocalDensity.current
    val anchorX = with(density) {
        (4.dp.toPx() + 16.dp.toPx() / 2f) /
            (8.dp.toPx() + 16.dp.toPx() + 16.dp.toPx() + textWidth)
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
        DockMarkerInternal(dock = dock, isRouteMarker = isRouteMarker)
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