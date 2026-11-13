package com.colectiva.app.core

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonParseException
import com.google.gson.JsonPrimitive
import com.google.gson.Strictness
import java.lang.reflect.Type
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Date

object ApiGson {
    fun create(): Gson =
        GsonBuilder()
            .setStrictness(Strictness.LENIENT)
            .registerTypeAdapter(Date::class.java, ApiDateDeserializer())
            .registerTypeAdapter(Double::class.java, NumericStringDoubleDeserializer())
            .registerTypeAdapter(LocalDate::class.java, LocalDateAdapter())
            .registerTypeAdapter(LocalTime::class.java, LocalTimeAdapter())
            .create()
}

private class LocalDateAdapter : com.google.gson.JsonDeserializer<LocalDate>,
    com.google.gson.JsonSerializer<LocalDate> {
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): LocalDate = try {
        LocalDate.parse(json.asString)
    } catch (ex: Exception) {
        throw JsonParseException("Invalid date value: $json", ex)
    }

    override fun serialize(
        src: LocalDate,
        typeOfSrc: Type,
        context: com.google.gson.JsonSerializationContext
    ): JsonElement = JsonPrimitive(src.toString())
}

private class LocalTimeAdapter : com.google.gson.JsonDeserializer<LocalTime>,
    com.google.gson.JsonSerializer<LocalTime> {
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): LocalTime = try {
        LocalTime.parse(json.asString)
    } catch (ex: Exception) {
        throw JsonParseException("Invalid time value: $json", ex)
    }

    override fun serialize(
        src: LocalTime,
        typeOfSrc: Type,
        context: com.google.gson.JsonSerializationContext
    ): JsonElement = com.google.gson.JsonPrimitive(src.toString())
}

private class NumericStringDoubleDeserializer : JsonDeserializer<Double> {
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): Double? {
        if (json.isJsonNull) return null
        val primitive: JsonPrimitive = json.asJsonPrimitive
        return primitive.asString.toDoubleOrNull()
            ?: throw JsonParseException("Invalid numeric value: $json")
    }
}

private class ApiDateDeserializer : JsonDeserializer<Date> {
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): Date {
        val value = json.asString

        return try {
            Date.from(OffsetDateTime.parse(value, DateTimeFormatter.ISO_DATE_TIME).toInstant())
        } catch (ex: DateTimeParseException) {
            try {
                Date.from(
                    LocalDateTime.parse(value, DateTimeFormatter.ISO_DATE_TIME)
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
                )
            } catch (localEx: DateTimeParseException) {
                throw JsonParseException("Invalid API date: $value", localEx)
            }
        }
    }
}
