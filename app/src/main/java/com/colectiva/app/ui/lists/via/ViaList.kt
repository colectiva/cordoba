@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.colectiva.app.ui.lists.via

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.currentRecomposeScope
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.tooling.preview.Preview
import com.colectiva.app.core.Paginator
import com.colectiva.app.core.samples.vias
import com.colectiva.app.models.classic.Via
import androidx.compose.material3.*
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.colectiva.app.core.IPaginator
import kotlinx.coroutines.launch
import kotlin.collections.mutableListOf


// TODO: Hacer ViaList con Paginator<>, ViaPage? ViaLazyList?

@Composable
fun <T> LoadMoreButton(key: Any = "loadMore", paginator: Paginator<T>) {
    val coroutineScope = rememberCoroutineScope()
    if(paginator.loadingItems) LoadingIndicator()
    else Button(
        onClick = {
            coroutineScope.launch {
                paginator.next()
            }
        },
        enabled = paginator.hasNext
    ) {
        Text(text = "Cargar más")
    }
}


@Composable
fun ViaLazyList(
    paginator: Paginator<Via>,
    selectable: Boolean = false,
    selected: Set<Via> = emptySet(),
    onSelect: (Via) -> Unit = {},
    onBlur: (Via) -> Unit = {},
    onClick: (Via) -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    ViaList(
        items = paginator.items,
        selectable = selectable,
        selected = selected,
        onSelect = onSelect,
        onBlur = onBlur,
        onClick = onClick,
        trailingContent = {
            Box(
                    modifier = Modifier.fillMaxWidth().padding(16.dp).wrapContentHeight(align = Alignment.CenterVertically).wrapContentWidth(align = Alignment.CenterHorizontally)
                ) {
                    LoadMoreButton(key = "loadMore", paginator = paginator)
                }
        }
    )
}

@Composable
fun ViaList(
    items: List<Via>,
    selectable: Boolean = false,
    selected: Set<Via> = emptySet(),
    onSelect: (Via) -> Unit = {},
    onBlur: (Via) -> Unit = {},
    onClick: (Via) -> Unit = {},
    trailingContent: @Composable () -> Unit = {}
) {
    LazyColumn(
        userScrollEnabled = true
    ) {
        items(
            items = items,
            key = { item: Via -> item.id },
            contentType = { "ViaListItem" }
        ) { item ->
            ViaListItem(
                key = item.id,
                data = item,
                selectable = selectable,
                onSelect = onSelect,
                onBlur = onBlur,
                onClick = onClick,
                selected = selected.contains(item)
            )
        }
        item(key="trailingContent") {
            trailingContent()
        }
    }
}


@Composable @Preview
fun ViaList__Preview() {
    val selectedVias = remember { mutableSetOf<Via>() }
    Column {
        ViaList(
            items = vias,
            selectable = true,
            selected = selectedVias,
            onSelect = {
                selectedVias.add(it)
            },
            onBlur = {
                selectedVias.remove(it)
            }
        )
        Text(
            text = "Selected: \n${selectedVias.joinToString { " · ${it.prettyName}\n" }}"
        )
    }
}