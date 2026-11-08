package com.colectiva.app.services.local.impl

import com.colectiva.app.models.api.ApiRequest
import com.colectiva.app.models.api.ApiRequestFactory
import com.colectiva.app.services.local.AuthService
import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import java.net.URI
import javax.inject.Inject
import javax.inject.Singleton

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class LoginResponse(
    @SerializedName("token") val token: String?
)

@Singleton
class AuthServiceImpl @Inject constructor(
    private val httpClient: OkHttpClient
) : AuthService {
    override var isAuthenticated: Boolean = false
        private set

    override var token: String? = null
        private set

    override var baseUrl: String = "http://192.168.0.236:8081"
        private set

    override val baseUri: URI
        get() = URI.create(baseUrl)

    override fun setBaseUrl(url: String) {
        baseUrl = url.trimEnd('/')
    }

    override fun login(email: String, password: String, baseUrl: String): ApiRequest<LoginResponse, LoginResponse> {
        return ApiRequestFactory
            .create<LoginResponse>(httpClient, "$baseUrl/api/login", "POST")
            .setPayload(LoginRequest(email, password))
            .json()
            .debug()
            .map { res ->
                if (res.token != null) {
                    token = res.token
                    setBaseUrl(baseUrl)
                    isAuthenticated = true
                }
                res
            }
    }

    override fun logout() {
        token = null
        isAuthenticated = false
    }
}