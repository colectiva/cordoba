package com.colectiva.app.core

import com.colectiva.app.models.api.ApiFatalErrorResponse
import java.net.HttpURLConnection

class HttpErrorTemplate {
    private val templates = mutableMapOf<Int, ErrorWindowData>()
    private var defaultData = ErrorWindowData().apply { title = "Error inesperado" }

    companion object {
        fun default(): HttpErrorTemplate {
            val template = HttpErrorTemplate()

            template.on(
                HttpURLConnection.HTTP_NOT_FOUND,
                ErrorWindowData().apply {
                    title = "Recurso no encontrado"
                    subtitle = "El recurso solicitado no fue encontrado en la base de datos. "
                    icon = "\uE9CE"
                }
            )
            template.on(
                HttpURLConnection.HTTP_FORBIDDEN,
                ErrorWindowData().apply {
                    title = "Acceso denegado"
                    subtitle = "No tiene los permisos suficientes para realizar esta acción. "
                    icon = "\uE8D7"
                }
            )
            template.on(
                HttpURLConnection.HTTP_UNAUTHORIZED,
                ErrorWindowData().apply {
                    title = "No autorizado"
                    subtitle = "Necesita autenticarse para realizar esta acción. "
                    icon = "\uEA18"
                }
            )
            template.on(
                HttpURLConnection.HTTP_INTERNAL_ERROR,
                ErrorWindowData().apply {
                    title = "Error interno"
                    subtitle = "Ocurrió un error en el servidor. Intente de nuevo más tarde"
                    iconColor = "#D90000"
                    icon = "\uE783"
                }
            )

            return template
        }
    }

    fun notFound(data: ErrorWindowData): HttpErrorTemplate = on(HttpURLConnection.HTTP_NOT_FOUND, data)
    fun forbidden(data: ErrorWindowData): HttpErrorTemplate = on(HttpURLConnection.HTTP_FORBIDDEN, data)
    fun unauthorized(data: ErrorWindowData): HttpErrorTemplate = on(HttpURLConnection.HTTP_UNAUTHORIZED, data)

    fun fallback(data: ErrorWindowData): HttpErrorTemplate {
        defaultData = data
        return this
    }

    fun on(code: Int?, data: ErrorWindowData): HttpErrorTemplate {
        if (code == null) {
            defaultData = data
            return this
        }
        templates[code] = data
        return this
    }

    fun with(err: ApiFatalErrorResponse): HttpErrorTemplate {
        val message = err.message ?: return this
        if (message.contains("Json", ignoreCase = true)) {
            on(
                null,
                ErrorWindowData().apply {
                    title = "Error al procesar la respuesta"
                    subtitle = "El servidor respondió mal, o en un idioma que no conocemos. "
                }
            )
        }
        if (message.contains("HttpRequestException", ignoreCase = true)) {
            on(
                null,
                ErrorWindowData().apply {
                    title = "Error de conexión"
                    subtitle = "Hubo un error al intentar conectarse al servidor. "
                }
            )
        }
        return this
    }

    fun getLocalError(): ErrorWindowData {
        return defaultData
    }

    fun get(code: Int): ErrorWindowData {
        return templates[code] ?: defaultData
    }
}