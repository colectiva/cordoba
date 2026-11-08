package com.colectiva.app.views.screens

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import com.colectiva.app.viewmodels.screens.ViasScreenViewModel
import com.colectiva.app.views.core.Screen
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.colectiva.app.ui.lists.via.ViaLazyList
import com.colectiva.app.models.classic.Via

@Composable
fun ViasScreen(
    onNavigateRequired: (Screen) -> Unit,
    onViaClick: (Via) -> Unit = {},
    viewModel: ViasScreenViewModel = hiltViewModel()
) {

    val paginator = viewModel.paginator

    ViaLazyList(
        paginator = paginator,
        onClick = onViaClick
    )
}