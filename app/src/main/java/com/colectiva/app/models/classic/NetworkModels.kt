package com.colectiva.app.models.classic

import com.colectiva.app.models.api.IEmbedded
import com.google.gson.annotations.SerializedName
import java.text.DateFormat
import java.util.Date

data class NetworkSource(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String
)

data class EmbeddedNetworkSource(
    @SerializedName("networkSources") val networkSources: List<NetworkSource> = emptyList()
)

data class Tide(
    @SerializedName("id") val id: String,
    @SerializedName("start") val start: Date,
    @SerializedName("end") val end: Date,
    @SerializedName("value") val value: Double,
    @SerializedName("forecast") val isForecast: Boolean,
    @SerializedName("lastRetrieved") val lastRetrieved: Date
)

data class EmbeddedTides(
    @SerializedName("tides") val tides: List<Tide> = emptyList()
)

data class NetworkStation(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("river") val river: String,
    @SerializedName("warningLevel") val warningLevel: Double?,
    @SerializedName("evacuationLevel") val evacuationLevel: Double?,
    @SerializedName("lowTideLevel") val lowTideLevel: Double?,
    @SerializedName("source") val source: NetworkSource?,
    @SerializedName("lastTide") val lastTide: Tide?
) {
    val lowTideLevelText get() = lowTideLevel?.let { "$it mts" } ?: "—"
    val warningLevelText get() = warningLevel?.let { "$it mts" } ?: "—"
    val evacuationLevelText get() = evacuationLevel?.let { "$it mts" } ?: "—"
    val sourceName get() = source?.name ?: "—"
    val lastTideHeight get() = lastTide?.let { "%.2f mts".format(it.value) } ?: "—"
    val lastTideTime: String
        get() {
            val tide = lastTide ?: return "—"
            val time = DateFormat.getTimeInstance(DateFormat.SHORT).format(tide.start)
            val tideDate = DateFormat.getDateInstance(DateFormat.SHORT).format(tide.start)
            val today = DateFormat.getDateInstance(DateFormat.SHORT).format(Date())
            return if (tideDate == today) time else "$tideDate, $time"
        }
    val lastTideFull get() = if (lastTide == null) "—" else "$lastTideHeight a las $lastTideTime"
}

data class EmbeddedNetworkStations(
    @SerializedName("networkStations") override var items: List<NetworkStation> = emptyList()
) : IEmbedded<NetworkStation>
