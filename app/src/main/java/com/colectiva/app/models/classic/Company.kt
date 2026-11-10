package com.colectiva.app.models.classic

import com.google.gson.annotations.SerializedName
import java.util.Date

data class Company(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("phone") val phone: String?,
    @SerializedName("website") val website: String?,
    @SerializedName("createdAt") val createdAt: Date?,
    @SerializedName("updatedAt") val updatedAt: Date?
)

data class EmbeddedCompanies(
    @SerializedName("companies") val companies: List<Company> = emptyList()
)
