package com.colectiva.app.models.api

import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class ApiRequestOfflineTest {
    private val offlineClient = OkHttpClient.Builder()
        .addInterceptor { throw IOException("No connection") }
        .build()

    @Test
    fun runAsyncUsesOfflineFallbackAfterNetworkFailureAndMapping() = runBlocking {
        var result: String? = null
        val request = ApiRequest<String, String>(
            offlineClient,
            "https://example.test/data",
            "GET",
            String::class.java
        )
            .offline { "cached" }
            .map { it.uppercase() }
            .ok { result = it }

        request.runAsync()

        assertEquals("CACHED", result)
    }

    @Test
    fun runOfflineUsesConfiguredFallbackWithoutRequestingNetwork() = runBlocking {
        var result: String? = null
        val request = ApiRequest<String, String>(
            offlineClient,
            "https://example.test/data",
            "GET",
            String::class.java
        )
            .offline { "local" }
            .ok { result = it }

        request.runOffline()

        assertEquals("local", result)
    }

    @Test
    fun beforeSuccessRunsBeforeOkForOnlineResponse() = runBlocking {
        val onlineClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("\"remote\"".toResponseBody())
                    .build()
            }
            .build()
        val events = mutableListOf<String>()
        val request = ApiRequest<String, String>(
            onlineClient,
            "https://example.test/data",
            "GET",
            String::class.java
        )
            .beforeSuccess { events.add("before:$it") }
            .ok { events.add("ok:$it") }

        request.runAsync()

        assertEquals(listOf("before:remote", "ok:remote"), events)
    }

    @Test
    fun beforeSuccessIsNotCalledForOfflineFallback() = runBlocking {
        var beforeSuccessCalled = false
        val request = ApiRequest<String, String>(
            offlineClient,
            "https://example.test/data",
            "GET",
            String::class.java
        )
            .beforeSuccess { beforeSuccessCalled = true }
            .offline { "cached" }

        request.runAsync()

        assertEquals(false, beforeSuccessCalled)
    }
}
