package com.colectiva.app.database.local

import androidx.room.Entity

@Entity(
    tableName = "classic_records",
    primaryKeys = ["collection", "id"]
)
data class ClassicRecordEntity(
    val collection: String,
    val id: String,
    val payload: String,
    val parentId: String? = null
)
