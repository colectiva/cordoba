package com.colectiva.app.views.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.colectiva.app.views.core.Screen

@Composable
fun HomeScreen(
    onNavigateRequired: (Screen) -> Unit
) {

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { onNavigateRequired(Screen.Vias) }) {
            Text("Vías")
        }
        Button(onClick = { onNavigateRequired(Screen.Docks) }) {
            Text("Muelles")
        }
        Button(onClick = { onNavigateRequired(Screen.Companies) }) {
            Text("Empresas")
        }
        Button(onClick = { onNavigateRequired(Screen.Routes) }) {
            Text("Recorridos")
        }
        Button(onClick = { onNavigateRequired(Screen.Branches) }) {
            Text("Ramas")
        }
    }
}