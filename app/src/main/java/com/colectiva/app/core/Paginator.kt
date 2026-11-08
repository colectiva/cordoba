package com.colectiva.app.core

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.colectiva.app.models.api.Page

enum class PaginatorPolicy {
    Paginate, Append
}

interface IPaginator {
    var page: Int
    var size: Int
    val totalPages: Int
    val totalElements: Int
    val canGoLast: Boolean
    val canGoFirst: Boolean
    val hasNext: Boolean
    val hasPrevious: Boolean

    val loadingItems: Boolean
    suspend fun nextPage()
    suspend fun previousPage()
    suspend fun lastPage()
    suspend fun firstPage()
    fun policy(policy: PaginatorPolicy): IPaginator
}

class Paginator<T> : IPaginator {

    var policy: PaginatorPolicy = PaginatorPolicy.Paginate

    override var page: Int by mutableStateOf(1)

    override var size: Int by mutableStateOf(5)

    override var totalPages: Int by mutableStateOf(0)
        private set

    override var totalElements: Int by mutableStateOf(0)
        private set

    override var loadingItems: Boolean by mutableStateOf(false)

    override val hasNext: Boolean
        get() = page < totalPages

    override val hasPrevious: Boolean
        get() = page > 1

    override val canGoLast: Boolean
        get() = page < totalPages

    override val canGoFirst: Boolean
        get() = page != 1



    private var loader: suspend (Int, Int) -> Page<T>? = { _, _ -> null }

    val items = mutableStateListOf<T>()

    fun add(newItems: Iterable<T>) {
        if (policy == PaginatorPolicy.Paginate) {
            items.clear()
        }
        items.addAll(newItems)
    }

    fun clear() {
        items.clear()
    }

    fun loader(loader: suspend (Int, Int) -> Page<T>?): Paginator<T> {
        this.loader = { page, size ->
            loadingItems = true
            val data = loader(page, size)
            loadingItems = false
            data
        }
        return this
    }

    fun pageSize(size: Int): Paginator<T> {
        this.size = size
        return this
    }

    suspend fun load(): Paginator<T> = go(page)

    suspend fun go(targetPage: Int): Paginator<T> {
        if (targetPage < 1 || (totalPages > 0 && targetPage > totalPages)) {
            return this
        }
        try {
            // Spring Boot pagination es 0-indexed, por eso targetPage - 1
            val data = loader(targetPage - 1, size)
            if (data?.pageable != null) {
                add(data.content)
                page = data.pageable!!.number + 1
                totalPages = data.pageable!!.totalPages
                totalElements = data.pageable!!.totalElements
            }
        } catch (_: Exception) {
            // Manejo de errores opcional
        }
        return this
    }

    suspend fun next(): Paginator<T> = if (hasNext) go(page + 1) else this

    suspend fun previous(): Paginator<T> = if (hasPrevious) go(page - 1) else this

    suspend fun first(): Paginator<T> = go(1)

    suspend fun last(): Paginator<T> = go(totalPages)

    override suspend fun nextPage() { next() }
    override suspend fun previousPage() { previous() }
    override suspend fun lastPage() { last() }
    override suspend fun firstPage() { first() }
    override fun policy(policy: PaginatorPolicy): Paginator<T> {
        this.policy = policy
        return this
    }
}