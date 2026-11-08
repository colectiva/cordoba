package com.colectiva.app.services.local.impl

import com.colectiva.app.models.api.ApiRequest
import com.colectiva.app.services.local.AuthService
import com.colectiva.app.services.local.ApiService
import okhttp3.OkHttpClient
import java.lang.reflect.Type
import javax.inject.Inject

class ApiServiceImpl @Inject constructor(
    private val client: OkHttpClient,
    private val authService: AuthService
) : ApiService {

    override fun <R, T> absRequestMapped(url: String, method: String, responseType: Type): ApiRequest<R, T> =
        ApiRequest(client, url, method, responseType)

    override fun <R> absRequest(url: String, method: String, responseType: Type): ApiRequest<R, R> =
        ApiRequest(client, url, method, responseType)

    override fun <R, T> requestMapped(
        relativeUrl: String,
        method: String,
        responseType: Type
    ): ApiRequest<R, T> =
        ApiRequest<R, T>(client, "${authService.baseUrl}$relativeUrl", method, responseType)
            .authenticate(authService.token)

    override fun <R> request(
        relativeUrl: String,
        method: String,
        responseType: Type
    ): ApiRequest<R, R> =
        ApiRequest<R, R>(client, "${authService.baseUrl}$relativeUrl", method, responseType)
            .authenticate(authService.token)
}
