package com.colectiva.app.models.classic

import com.google.gson.annotations.SerializedName
import java.time.LocalDate

enum class OperationStatus {
    @SerializedName("CONFIRMED") CONFIRMED,
    @SerializedName("DELAYED") DELAYED,
    @SerializedName("CANCELLED") CANCELLED
}

fun OperationStatus.prettyPrint(): String = when (this) {
    OperationStatus.CONFIRMED -> "Confirmado"
    OperationStatus.DELAYED -> "Demorado"
    OperationStatus.CANCELLED -> "Cancelado"
}

data class DailyOperationDto(
    @SerializedName("id") val id: Int,
    @SerializedName("forcedRoute") val forcedRoute: RouteDto? = null,
    @SerializedName("forcedStatus") val forcedStatus: OperationStatus? = null,
    @SerializedName("operationDate") val operationDate: LocalDate,
    @SerializedName("manualMessage") val manualMessage: String = ""
)

data class DailyOperation(
    val id: Int,
    val forcedRoute: Route?,
    val forcedStatus: OperationStatus?,
    val operationDate: LocalDate,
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

fun DailyOperation.statusLabel(): String =
    forcedStatus?.prettyPrint() ?: "Programado"
