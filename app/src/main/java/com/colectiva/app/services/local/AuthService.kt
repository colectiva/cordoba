package com.colectiva.app.services.local

import com.colectiva.app.models.api.ApiRequest
import com.colectiva.app.services.local.impl.LoginResponse
import java.net.URI

public interface AuthService {
    val isAuthenticated: Boolean
    val token: String?
    val baseUrl: String
    val baseUri: URI

    fun setBaseUrl(url: String)
    fun login(email: String, password: String, baseUrl: String): ApiRequest<LoginResponse, LoginResponse>
    fun logout()
}