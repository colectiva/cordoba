package com.colectiva.app.models.api
import com.google.gson.annotations.SerializedName;

interface IEmbedded<T> {
    var items: List<T>
}

data class Page<T>(
    var content: MutableList<T> = mutableListOf(),
    var pageable: PageData? = null
) {
    companion object {
        fun <E, TEmbedded : IEmbedded<E>, T> mapper(data: SpringPageRes<TEmbedded>?, mapper: (E) -> T): Page<T> {
            val page = Page<T>(pageable = data?.page)
            data?.embedded?.items?.let { items ->
                for (item in items) {
                    page.content.add(mapper(item))
                }
            }
            return page
        }

        fun <E, TEmbedded : IEmbedded<E>, T> mapper(mapper: (E) -> T): (SpringPageRes<TEmbedded>?) -> Page<T> {
            return { data ->
                val page = Page<T>(pageable = data?.page)
                data?.embedded?.items?.let { items ->
                    for (item in items) {
                        page.content.add(mapper(item))
                    }
                }
                page
            }
        }

        fun <E, TEmbedded : IEmbedded<E>, T> fromEmbedded(mapper: (E) -> T): (SpringPageRes<TEmbedded>?) -> Page<T> {
            return { data -> mapper(data, mapper) }
        }

        fun <E,T> mapControlled(mapper: (E) -> T): (SpringControlledPageRes<E>?) -> Page<T> {
            return { data ->
                val page = Page<T>(pageable = data?.page)
                data?.content?.let { items ->
                    for (item in items) {
                        page.content.add(mapper(item))
                    }
                }
                page
            }
        }
    }
}

data class PageData(
    var number: Int = 0,
    var size: Int = 0,
    var totalElements: Int = 0,
    var totalPages: Int = 0
) {
    override fun toString(): String {
        return "PageData { Number = $number, Size = $size, TotalElements = $totalElements, TotalPages = $totalPages }"
    }
}

data class SpringPageRes<E> (
    @SerializedName("_embedded") val embedded: E?,
    @SerializedName("page") val page: PageData?
)

data class SpringControlledPageRes<E>(
    val content: MutableList<E> = mutableListOf(),
    val empty: Boolean = false,
    val first: Boolean = false,
    val last: Boolean = false,
    val number: Int = 0,
    val numberOfElements: Int = 0,
    val size: Int = 0,
    val totalElements: Int = 0,
    val totalPages: Int = 0
) {
    val page: PageData
        get() {
            val p = PageData(number, size, totalElements, totalPages)
            println("129A: $p")
            return p
        }
}

data class SpringRes<E>(
    @SerializedName("_embedded") val embedded: E?
)

data class ApiUnprocessableEntityErrorResponse(
    @SerializedName("message") val message: String?,
    @SerializedName("errors") val errors: Map<String, Array<String>>?
)

data class ApiFatalErrorResponse(
    var status: Int? = null,
    var timestamp: String? = null,
    var error: String? = null,
    @SerializedName("message") val message: String?,
    var path: String? = null,
    @SerializedName("trace") val trace: String? = null
) {
    fun printFullError(): String {
        return buildString {
            appendLine("Código de error: $status")
            appendLine("Error: ${error ?: "No informado."}")
            appendLine("Mensaje: ${message ?: "No informado."}")
            appendLine(timestamp ?: "")
            appendLine("Origen: ${path ?: "No informado."}")
            appendLine("Traza: ")
            append(trace ?: "")
        }
    }
}

data class ApiErrorTrace(
    @SerializedName("file") val file: String?,
    @SerializedName("line") val line: Int?,
    @SerializedName("function") val function: String?,
    @SerializedName("class") val clazz: String?,
    @SerializedName("type") val type: String?
) {
    override fun toString(): String {
        val location = if (file != null) "$file:${line ?: 0}" else "Ubicación desconocida"
        val method = if (clazz != null) "$clazz.$function()" else function
        return "[${type ?: "Error"}] $method en $location"
    }
}

data class ApiResponse<T>(
    @SerializedName("data") val data: T?
)