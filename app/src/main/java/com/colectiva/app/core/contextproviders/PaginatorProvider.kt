package com.colectiva.app.core.contextproviders

import androidx.compose.runtime.compositionLocalOf
import com.colectiva.app.core.Paginator
import com.colectiva.app.models.classic.Via

val LocalPaginator = compositionLocalOf<Paginator<Any>> {
    error("No Paginator provided")
}