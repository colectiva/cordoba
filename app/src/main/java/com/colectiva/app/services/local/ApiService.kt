package com.colectiva.app.services.local

import com.colectiva.app.models.api.ApiRequest
import com.google.gson.reflect.TypeToken
import java.lang.reflect.Type

interface ApiService {
    fun <R, T> absRequestMapped(url: String, method: String, responseType: Type): ApiRequest<R, T>
    fun <R> absRequest(url: String, method: String, responseType: Type): ApiRequest<R, R>
    fun <R, T> requestMapped(relativeUrl: String, method: String, responseType: Type): ApiRequest<R, T>
    fun <R> request(relativeUrl: String, method: String, responseType: Type): ApiRequest<R, R>
}

@PublishedApi
internal inline fun <reified T> apiResponseType(): Type =
    object : TypeToken<T>() {}.type

inline fun <reified R, T> ApiService.absRequestMapped(url: String, method: String): ApiRequest<R, T> =
    absRequestMapped(url, method, apiResponseType<R>())

inline fun <reified R> ApiService.absRequest(url: String, method: String): ApiRequest<R, R> =
    absRequest(url, method, apiResponseType<R>())

inline fun <reified R, T> ApiService.absGetMapped(url: String): ApiRequest<R, T> =
    absRequestMapped(url, "GET")
inline fun <reified R> ApiService.absGet(url: String): ApiRequest<R, R> = absRequest(url, "GET")

inline fun <reified R, T> ApiService.absHeadMapped(url: String): ApiRequest<R, T> =
    absRequestMapped(url, "HEAD")
inline fun <reified R> ApiService.absHead(url: String): ApiRequest<R, R> = absRequest(url, "HEAD")

inline fun <reified R, T> ApiService.absOptionsMapped(url: String): ApiRequest<R, T> =
    absRequestMapped(url, "OPTIONS")
inline fun <reified R> ApiService.absOptions(url: String): ApiRequest<R, R> = absRequest(url, "OPTIONS")

inline fun <reified R, T> ApiService.absPatchMapped(url: String): ApiRequest<R, T> =
    absRequestMapped(url, "PATCH")
inline fun <reified R> ApiService.absPatch(url: String): ApiRequest<R, R> = absRequest(url, "PATCH")

inline fun <reified R, T> ApiService.absPostMapped(url: String): ApiRequest<R, T> =
    absRequestMapped(url, "POST")
inline fun <reified R> ApiService.absPost(url: String): ApiRequest<R, R> = absRequest(url, "POST")

inline fun <reified R, T> ApiService.absPutMapped(url: String): ApiRequest<R, T> =
    absRequestMapped(url, "PUT")
inline fun <reified R> ApiService.absPut(url: String): ApiRequest<R, R> = absRequest(url, "PUT")

inline fun <reified R, T> ApiService.absDeleteMapped(url: String): ApiRequest<R, T> =
    absRequestMapped(url, "DELETE")
inline fun <reified R> ApiService.absDelete(url: String): ApiRequest<R, R> = absRequest(url, "DELETE")

inline fun <reified R, T> ApiService.deleteMapped(relativeUrl: String): ApiRequest<R, T> =
    requestMapped(relativeUrl, "DELETE")
inline fun <reified R> ApiService.delete(relativeUrl: String): ApiRequest<R, R> =
    request(relativeUrl, "DELETE")

inline fun <reified R, T> ApiService.getMapped(relativeUrl: String): ApiRequest<R, T> =
    requestMapped(relativeUrl, "GET")
inline fun <reified R> ApiService.get(relativeUrl: String): ApiRequest<R, R> =
    request(relativeUrl, "GET")

inline fun <reified R, T> ApiService.headMapped(relativeUrl: String): ApiRequest<R, T> =
    requestMapped(relativeUrl, "HEAD")
inline fun <reified R> ApiService.head(relativeUrl: String): ApiRequest<R, R> =
    request(relativeUrl, "HEAD")

inline fun <reified R, T> ApiService.optionsMapped(relativeUrl: String): ApiRequest<R, T> =
    requestMapped(relativeUrl, "OPTIONS")
inline fun <reified R> ApiService.options(relativeUrl: String): ApiRequest<R, R> =
    request(relativeUrl, "OPTIONS")

inline fun <reified R, T> ApiService.patchMapped(relativeUrl: String): ApiRequest<R, T> =
    requestMapped(relativeUrl, "PATCH")
inline fun <reified R> ApiService.patch(relativeUrl: String): ApiRequest<R, R> =
    request(relativeUrl, "PATCH")

inline fun <reified R, T> ApiService.postMapped(relativeUrl: String): ApiRequest<R, T> =
    requestMapped(relativeUrl, "POST")
inline fun <reified R> ApiService.post(relativeUrl: String): ApiRequest<R, R> =
    request(relativeUrl, "POST")

inline fun <reified R, T> ApiService.putMapped(relativeUrl: String): ApiRequest<R, T> =
    requestMapped(relativeUrl, "PUT")
inline fun <reified R> ApiService.put(relativeUrl: String): ApiRequest<R, R> =
    request(relativeUrl, "PUT")

inline fun <reified R, T> ApiService.requestMapped(relativeUrl: String, method: String): ApiRequest<R, T> =
    requestMapped(relativeUrl, method, apiResponseType<R>())
inline fun <reified R> ApiService.request(relativeUrl: String, method: String): ApiRequest<R, R> =
    request(relativeUrl, method, apiResponseType<R>())
