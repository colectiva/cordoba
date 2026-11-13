package com.colectiva.app.database.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DockDao {
    @Query("SELECT * FROM docks ORDER BY id ASC")
    fun observeAll(): Flow<List<DockEntity>>

    @Query("SELECT * FROM docks ORDER BY id ASC")
    suspend fun getAll(): List<DockEntity>

    @Query("SELECT * FROM docks WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): DockEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(dock: DockEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(docks: List<DockEntity>)

    @Query("DELETE FROM docks WHERE id = :id")
    suspend fun delete(id: Int)

    @Query("SELECT * FROM bookmark_docks ORDER BY bookmarkedAt DESC")
    suspend fun getBookmarks(): List<DockBookmarkEntity>

    @Query("SELECT * FROM bookmark_docks ORDER BY bookmarkedAt DESC")
    fun observeBookmarks(): Flow<List<DockBookmarkEntity>>

    @Query(
        "SELECT docks.* FROM docks INNER JOIN recent_docks " +
            "ON docks.id = recent_docks.dockId ORDER BY recent_docks.selectedAt DESC LIMIT :limit"
    )
    suspend fun getRecent(limit: Int): List<DockEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addBookmark(bookmark: DockBookmarkEntity)

    @Query("DELETE FROM bookmark_docks WHERE dockId = :dockId")
    suspend fun deleteBookmark(dockId: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addRecent(recent: DockRecentEntity)
}
