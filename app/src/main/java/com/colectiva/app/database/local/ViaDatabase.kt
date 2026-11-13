package com.colectiva.app.database.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        ViaEntity::class, DockEntity::class, DockBookmarkEntity::class, DockRecentEntity::class,
        ClassicRecordEntity::class
    ],
    version = 7,
    exportSchema = false
)
abstract class ViaDatabase : RoomDatabase() {
    abstract fun viaDao(): ViaDao
    abstract fun dockDao(): DockDao
    abstract fun classicRecordDao(): ClassicRecordDao
}
