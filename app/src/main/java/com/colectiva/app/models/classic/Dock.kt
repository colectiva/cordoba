package com.colectiva.app.models.classic

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import com.colectiva.app.models.api.IEmbedded
import com.google.android.material.color.MaterialColors
import com.google.gson.annotations.SerializedName
import java.util.Date

fun Color.harmonizeWithPrimary(context: Context): Color {
    val colorInt = this.toArgb()
    val harmonizedInt = MaterialColors.harmonizeWithPrimary(context, colorInt)
    return Color(harmonizedInt)
}

// Extensión conveniente para el Enum
@Composable
fun DockType.getHarmonizedColor(): Color {
    val context = LocalContext.current
    return this.color.harmonizeWithPrimary(context)
}

fun DockType.getPrettyShortName(): String {
    return this.short.replaceFirstChar(Char::uppercase)
}

fun DockType.getPrettyLongName(): String {
    return this.long.replaceFirstChar(Char::uppercase)
}

enum class DockType(
    val short: String,
    val long: String,
    val color: Color
) {
    @SerializedName("PUBLIC") PUBLIC(
        short = "público",
        long = "muelle público",
        color = Color(0xFF2196F3)
    ),
    @SerializedName("PRIVATE") PRIVATE(
        short = "privado",
        long = "muelle privado",
        color = Color(0xFFF44336)// MaterialColors.harmonizeWithPrimary()
    ),
    @SerializedName("COMMUNITY") COMMUNITY(
        short = "vecinal",
        long = "muelle vecinal",
        color = Color(0xFF3F51B5) // MaterialColors.harmonizeWithPrimary()
    ),
    @SerializedName("BUSINESS") BUSINESS(
        short = "empresarial",
        long = "muelle empresarial",
        color = Color(0xFFFF5722)//MaterialColors.harmonizeWithPrimary()
    ),
    @SerializedName("REFERENCE") REFERENCE(
        short = "referencia",
        long = "zona de referencia",
        color = Color(0xFF607D8B) // MaterialColors.harmonizeWithPrimary()
    )
}



data class DockDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("distance") val distance: Double? = null,
    @SerializedName("viaId") val viaId: Int? = null,
    @SerializedName("via") val via: ViaDto? = null,
    @SerializedName("createdAt") val createdAt: Date?,
    @SerializedName("updatedAt") val updatedAt: Date?,
    @SerializedName("type") val type: DockType,
    @Transient var savedAt: Date? = null,
    @Transient var lastRetrieved: Date? = null,
    @Transient var isBookmarked: Boolean = false,
    @Transient var isFromLocal: Boolean = false,
    @Transient var viaNameCache: String? = null
)

@Immutable
data class Dock(
    val id: Int,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    var distance: Double?,
    val viaId: Int?,
    val viaName: String?,
    val via: Via?,
    val createdAt: Date?,
    val updatedAt: Date?,
    val type: DockType,
    val savedAt: Date?,
    val lastRetrieved: Date?,
    val isBookmarked: Boolean,
    val isFromLocal: Boolean
) {
    val prettyDistance: String
        get() = distance?.let { "%.2f km".format(it) } ?: ""

    companion object {
        fun mapper(dto: DockDto) = Dock(dto)
    }

    constructor(dto: DockDto) : this(
        id = dto.id,
        name = dto.name,
        latitude = dto.latitude,
        longitude = dto.longitude,
        distance = dto.distance,
        viaId = dto.viaId ?: dto.via?.id,
        viaName = dto.via?.name ?: dto.viaNameCache,
        via = dto.via?.let(::Via),
        createdAt = dto.createdAt,
        updatedAt = dto.updatedAt,
        type = dto.type,
        savedAt = dto.savedAt,
        lastRetrieved = dto.lastRetrieved,
        isBookmarked = dto.isBookmarked,
        isFromLocal = dto.isFromLocal
    )
    constructor(
        id: Int,
        name: String
    ) : this(
        id = id,
        name = name,
        latitude = 0.0,
        longitude = 0.0,
        distance = null,
        viaId = null,
        viaName = null,
        via = null,
        createdAt = Date(),
        updatedAt = Date(),
        type = DockType.REFERENCE,
        savedAt = null,
        lastRetrieved = null,
        isBookmarked = false,
        isFromLocal = false
    )
}

data class BookmarkDockDto(
    val dockId: Int,
    val bookmarkedAt: Date,
    val dock: DockDto?
)

data class EmbeddedDocks(
    @SerializedName("docks") override var items: List<DockDto>
) : IEmbedded<DockDto>
