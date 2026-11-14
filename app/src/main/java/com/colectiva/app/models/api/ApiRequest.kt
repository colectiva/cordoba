package com.colectiva.app.models.api

import android.os.CancellationSignal
import com.colectiva.app.core.ApiGson
import com.colectiva.app.core.ErrorHandler
import com.colectiva.app.core.HttpErrorTemplate
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.IOException
import java.lang.reflect.Type
import java.net.HttpURLConnection

class ApiRequest<R, T>(
    private val client: OkHttpClient,
    val url: String,
    val method: String,
    private val responseType: Type,
    private val mapper: ((R) -> T)? = null
) {
    var payload: Any? = null
        private set

    private val queryParams = mutableMapOf<String, Any?>()
    private var acceptHeader: String? = null
    private var token: String? = null
    private var cancellationSignal: CancellationSignal? = null
    private var progressCallback: ((Int) -> Unit)? = null
    private var isLogEnabled: Boolean = false

    private var onSuccess: ((T) -> Unit)? = null
    private var beforeSuccess: (suspend (R) -> Unit)? = null
    private var onEmptyResponse: ((Int) -> Unit)? = null
    private var onValidationError: ((ApiUnprocessableEntityErrorResponse) -> Unit)? = null
    private var onFatalError: ((ApiFatalErrorResponse) -> Unit)? = ErrorHandler.defaultHandler()
    private var expectNoContent: Boolean = false
    private var offlineFallback: (suspend () -> R?)? = null

    private val gson: Gson = ApiGson.create()

    fun expectNoContent(): ApiRequest<R, T> = apply {
        expectNoContent = true
    }

    fun authenticate(token: String?): ApiRequest<R, T> = apply {
        this.token = token
    }

    fun offline(fallback: suspend () -> R?): ApiRequest<R, T> = apply {
        this.offlineFallback = fallback
    }

    fun withCancellation(signal: CancellationSignal): ApiRequest<R, T> = apply {
        this.cancellationSignal = signal
    }

    fun reportProgress(progress: (Int) -> Unit): ApiRequest<R, T> = apply {
        this.progressCallback = progress
    }

    fun query(name: String, value: Any?): ApiRequest<R, T> = apply {
        queryParams[name] = value
    }

    fun query(parameters: Any): ApiRequest<R, T> = apply {
        val clazz = parameters::class
        for (property in clazz.members) {
            try {
                val value = property.call(parameters)
                queryParams[property.name] = value
            } catch (_: Exception) {}
        }
    }

    private fun buildUrl(): String {
        if (queryParams.isEmpty()) return url
        val httpUrlBuilder = url.toHttpUrlOrNull()?.newBuilder() ?: return url
        for ((key, value) in queryParams) {
            if (value != null) {
                httpUrlBuilder.addQueryParameter(key, value.toString())
            }
        }
        return httpUrlBuilder.build().toString()
    }

    fun accept(accept: String): ApiRequest<R, T> = apply {
        this.acceptHeader = accept
    }

    fun json(): ApiRequest<R, T> = accept("application/json")

    fun setPayload(payload: Any): ApiRequest<R, T> = apply {
        this.payload = payload
    }

    fun ok(action: (T) -> Unit): ApiRequest<R, T> = apply {
        this.onSuccess = action
    }

    fun beforeSuccess(action: suspend (R) -> Unit): ApiRequest<R, T> = apply {
        val previous = this.beforeSuccess
        this.beforeSuccess = { response ->
            previous?.invoke(response)
            action(response)
        }
    }

    fun noContent(action: (Int) -> Unit): ApiRequest<R, T> = apply {
        this.onEmptyResponse = action
    }

    fun error(action: (ApiUnprocessableEntityErrorResponse) -> Unit): ApiRequest<R, T> = apply {
        this.onValidationError = action
    }

    fun fatalError(action: (ApiFatalErrorResponse) -> Unit): ApiRequest<R, T> = apply {
        this.onFatalError = action
    }

    fun debug(): ApiRequest<R, T> = apply {
        this.isLogEnabled = true
    }

    @Suppress("UNCHECKED_CAST")
    fun <T2> map(newMapper: (T) -> T2): ApiRequest<R, T2> {
        val currentMapper = this.mapper ?: { (it as Any) as T }
        val combinedMapper: (R) -> T2 = { raw -> newMapper(currentMapper(raw)) }

        val req = ApiRequest(client, url, method, responseType, combinedMapper).apply {
            this.payload = this@ApiRequest.payload
            this.isLogEnabled = this@ApiRequest.isLogEnabled
            this.token = this@ApiRequest.token
            this.cancellationSignal = this@ApiRequest.cancellationSignal
            this.progressCallback = this@ApiRequest.progressCallback
            this.onSuccess = null // Se configuran aparte si es necesario
            this.beforeSuccess = this@ApiRequest.beforeSuccess
            this.onEmptyResponse = this@ApiRequest.onEmptyResponse
            this.onValidationError = this@ApiRequest.onValidationError
            this.onFatalError = this@ApiRequest.onFatalError
            this.expectNoContent = this@ApiRequest.expectNoContent
            this.offlineFallback = this@ApiRequest.offlineFallback
        }

        for (q in queryParams) {
            req.query(q.key, q.value)
        }
        return req
    }

    suspend fun downloadAsync(destinationFilePath: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val targetUrl = buildUrl()
            val requestBuilder = Request.Builder().url(targetUrl)

            token?.let { requestBuilder.addHeader("Authorization", "Bearer $it") }

            if (isLogEnabled) println("\n---> DOWNLOAD $method $targetUrl")

            val call = client.newCall(requestBuilder.build())
            val response = call.execute()

            if (!response.isSuccessful) {
                onFatalError?.invoke(ApiFatalErrorResponse(message = "Error HTTP: ${response.code}"))
                return@withContext false
            }

            val body = response.body ?: return@withContext false
            val inputStream = body.byteStream()
            val totalBytes = body.contentLength()

            File(destinationFilePath).outputStream().use { fileOut ->
                val buffer = ByteArray(8192)
                var bytesRead: Int
                var totalRead = 0L

                while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                    if (cancellationSignal?.isCanceled == true) return@withContext false
                    fileOut.write(buffer, 0, bytesRead)
                    totalRead += bytesRead

                    if (totalBytes > 0 && progressCallback != null) {
                        val percentage = ((totalRead.toDouble() / totalBytes) * 100).toInt()
                        progressCallback?.invoke(percentage)
                    }
                }

            }

            if (isLogEnabled) println("<--- DESCARGA COMPLETADA: $destinationFilePath")
            true
        } catch (ex: Exception) {
            if (isLogEnabled) println("<--- EXCEPCIÓN: ${ex.message}")
            onFatalError?.invoke(
                ApiFatalErrorResponse(
                    message = ex::class.simpleName,
                    error = "${ex::class.simpleName}: ${ex.message}",
                    trace = ex.stackTraceToString()
                )
            )
            false
        }
    }

    suspend fun runAsync(): Unit = withContext(Dispatchers.IO) {
        try {
            val targetUrl = buildUrl()
            if (isLogEnabled) println("\n---> $method $targetUrl")

            val requestBuilder = Request.Builder().url(targetUrl)
            acceptHeader?.let { requestBuilder.addHeader("Accept", it) }
            token?.let {
                requestBuilder.addHeader("Authorization", "Bearer $it")
                if (isLogEnabled) println("---> Token: $it")
            }

            if (payload != null) {
                val jsonBody = gson.toJson(payload)
                requestBuilder.method(method, jsonBody.toRequestBody("application/json; charset=utf-8".toMediaTypeOrNull()))
                if (isLogEnabled) println("---> Body: $jsonBody")
            } else {
                if (method == "GET") {
                    requestBuilder.get()
                } else if (method == "POST") {
                    "".toRequestBody(null).let { requestBuilder.post(it) }
                }
            }

            val call = client.newCall(requestBuilder.build())
            cancellationSignal?.setOnCancelListener { call.cancel() }
            val (response, responseBodyString) = try {
                call.execute().use { response ->
                    response to (response.body?.string() ?: "")
                }
            } catch (ex: IOException) {
                if (cancellationSignal?.isCanceled == true || offlineFallback == null) {
                    throw ex
                }

                runOfflineFallback()
                return@withContext
            }

            if (isLogEnabled) {
                println("<--- HTTP ${response.code} ${response.message}")
                println("<--- Body: $responseBodyString\n")
            }

            // SUCCESS
            if (response.isSuccessful) {
                if (expectNoContent || responseBodyString.isBlank()) {
                    onEmptyResponse?.invoke(response.code)
                    return@withContext
                }

                val raw = gson.fromJson<R>(responseBodyString, responseType)

                if (raw != null) {
                    beforeSuccess?.invoke(raw)
                    val finalMapper = mapper ?: {
                        @Suppress("UNCHECKED_CAST")
                        it as Any as T
                    }
                    val result = finalMapper(raw)
                    onSuccess?.invoke(result)
                }
                return@withContext
            }

            // VALIDATION ERROR - 422
            if (response.code == HttpURLConnection.HTTP_UNAVAILABLE || response.code == 422) {
                val errorResponse = gson.fromJson(responseBodyString, ApiUnprocessableEntityErrorResponse::class.java)
                if (errorResponse != null) {
                    onValidationError?.invoke(errorResponse)
                }
                return@withContext
            }

            // FATAL ERROR
            val fatalError = if (responseBodyString.isBlank()) {
                ApiFatalErrorResponse(message = "Error HTTP: ${response.code}")
            } else {
                gson.fromJson(responseBodyString, ApiFatalErrorResponse::class.java) ?: ApiFatalErrorResponse(message="Error desconocido")
            }

            fatalError.status = response.code
            onFatalError?.invoke(fatalError)

        } catch (ex: Exception) {
            if (isLogEnabled) {
                println("<--- EXCEPCIÓN: ${ex.message}\n${ex.stackTraceToString()}")
            }
            onFatalError?.invoke(
                ApiFatalErrorResponse(
                    status = null,
                    message = ex::class.simpleName,
                    error = "${ex::class.simpleName}: ${ex.message}",
                    trace = ex.stackTraceToString()
                )
            )
        }
    }

    suspend fun runOffline(): Unit = withContext(Dispatchers.IO) {
        try {
            runOfflineFallback()
        } catch (ex: Exception) {
            reportFatalError(ex)
        }
    }

    private suspend fun runOfflineFallback() {
        val fallback = offlineFallback
            ?: throw IllegalStateException("No se configuró un fallback offline. Usá .offline() primero.")
        val offlineData = fallback()

        if (offlineData == null) {
            onEmptyResponse?.invoke(HttpURLConnection.HTTP_NO_CONTENT)
            return
        }

        val finalMapper = mapper ?: {
            @Suppress("UNCHECKED_CAST")
            it as Any as T
        }
        onSuccess?.invoke(finalMapper(offlineData))
    }

    private fun reportFatalError(ex: Exception) {
        if (isLogEnabled) {
            println("<--- EXCEPCIÓN: ${ex.message}\n${ex.stackTraceToString()}")
        }
        onFatalError?.invoke(
            ApiFatalErrorResponse(
                status = null,
                message = ex::class.simpleName,
                error = "${ex::class.simpleName}: ${ex.message}",
                trace = ex.stackTraceToString()
            )
        )
    }
}

class ApiRequestFactory {
    companion object {
        inline fun <reified R> create(client: OkHttpClient, url: String, method: String): ApiRequest<R, R> {
            val responseType = object : com.google.gson.reflect.TypeToken<R>() {}.type
            return ApiRequest(client, url, method, responseType)
        }

        inline fun <reified R, T> createMapped(client: OkHttpClient, url: String, method: String): ApiRequest<R, T> {
            val responseType = object : com.google.gson.reflect.TypeToken<R>() {}.type
            return ApiRequest(client, url, method, responseType)
        }
    }
}