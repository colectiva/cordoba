package com.colectiva.app.models.classic

import com.google.gson.annotations.SerializedName
import java.util.Date

enum class OperationStatus {
    @SerializedName("CONFIRMED") CONFIRMED,
    @SerializedName("DELAYED") DELAYED,
    @SerializedName("CANCELLED") CANCELLED
}

data class DailyOperationDto(
    @SerializedName("id") val id: Int,
    @SerializedName("forcedRoute") val forcedRoute: RouteDto? = null,
    @SerializedName("forcedStatus") val forcedStatus: OperationStatus? = null,
    @SerializedName("operationDate") val operationDate: Date,
    @SerializedName("manualMessage") val manualMessage: String = ""
)

data class DailyOperation(
    val id: Int,
    val forcedRoute: Route?,
    val forcedStatus: OperationStatus?,
    val operationDate: Date,
    val manualMessage: String
) {
    constructor(dto: DailyOperationDto) : this(
        id = dto.id,
        forcedRoute = dto.forcedRoute?.let(::Route),
        forcedStatus = dto.forcedStatus,
        operationDate = dto.operationDate,
        manualMessage = dto.manualMessage
    )
}
