package com.colectiva.app.database.local

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ViaDatabaseModule {
    private val migration1To2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE vias ADD COLUMN lastRetrieved INTEGER")
        }
    }

    private val migration2To3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS docks (" +
                    "id INTEGER NOT NULL, name TEXT NOT NULL, latitude REAL NOT NULL, longitude REAL NOT NULL, " +
                    "distance REAL, viaId INTEGER, viaName TEXT, createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL, " +
                    "type TEXT NOT NULL, savedAt INTEGER NOT NULL, lastRetrieved INTEGER, PRIMARY KEY(id))"
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS bookmark_docks (" +
                    "dockId INTEGER NOT NULL, bookmarkedAt INTEGER NOT NULL, PRIMARY KEY(dockId))"
            )
        }
    }

    private val migration3To4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS classic_records (" +
                    "collection TEXT NOT NULL, id TEXT NOT NULL, payload TEXT NOT NULL, " +
                    "parentId TEXT, PRIMARY KEY(collection, id))"
            )
        }
    }

    @Provides
    @Singleton
    fun provideViaDatabase(@ApplicationContext context: Context): ViaDatabase =
        Room.databaseBuilder(context, ViaDatabase::class.java, "vias.db")
            .addMigrations(migration1To2, migration2To3, migration3To4)
            .build()

    @Provides
    fun provideViaDao(database: ViaDatabase): ViaDao = database.viaDao()

    @Provides
    fun provideDockDao(database: ViaDatabase): DockDao = database.dockDao()

    @Provides
    fun provideClassicRecordDao(database: ViaDatabase): ClassicRecordDao = database.classicRecordDao()
}
