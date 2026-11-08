package com.colectiva.app.database.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ViaDao {
    @Query("SELECT * FROM vias ORDER BY id ASC")
    fun observeAll(): Flow<List<ViaEntity>>

    @Query("SELECT * FROM vias ORDER BY id ASC")
    suspend fun getAll(): List<ViaEntity>

    @Query("SELECT * FROM vias WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): ViaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(via: ViaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(vias: List<ViaEntity>)

    @Query("DELETE FROM vias WHERE id = :id")
    suspend fun delete(id: Int)

    @Query("DELETE FROM vias")
    suspend fun clear()
}
