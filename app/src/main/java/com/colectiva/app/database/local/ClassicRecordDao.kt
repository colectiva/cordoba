package com.colectiva.app.database.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ClassicRecordDao {
    @Query("SELECT * FROM classic_records WHERE collection = :collection ORDER BY id")
    suspend fun getAll(collection: String): List<ClassicRecordEntity>

    @Query("SELECT * FROM classic_records WHERE collection = :collection ORDER BY id")
    fun observeAll(collection: String): Flow<List<ClassicRecordEntity>>

    @Query("SELECT * FROM classic_records WHERE collection = :collection AND id = :id LIMIT 1")
    suspend fun get(collection: String, id: String): ClassicRecordEntity?

    @Query("SELECT * FROM classic_records WHERE collection = :collection AND parentId = :parentId ORDER BY id")
    suspend fun getChildren(collection: String, parentId: String): List<ClassicRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: ClassicRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(records: List<ClassicRecordEntity>)

    @Transaction
    suspend fun upsertBranchWithRoutes(branch: ClassicRecordEntity, routes: List<ClassicRecordEntity>) {
        upsert(branch)
        upsertAll(routes)
    }

    @Query("DELETE FROM classic_records WHERE collection = :collection AND id = :id")
    suspend fun delete(collection: String, id: String)

    @Query("DELETE FROM classic_records WHERE collection = :collection")
    suspend fun clear(collection: String)

    @Query(
        "DELETE FROM classic_records WHERE collection = 'schedule' AND parentId IN " +
            "(SELECT id FROM classic_records WHERE collection = 'route' AND parentId = :branchId)"
    )
    suspend fun deleteSchedulesForBranch(branchId: String)

    @Query("DELETE FROM classic_records WHERE collection = 'schedule' AND parentId = :routeId")
    suspend fun deleteSchedulesForRoute(routeId: String)

    @Query("DELETE FROM classic_records WHERE collection = 'route' AND parentId = :branchId")
    suspend fun deleteRoutesForBranch(branchId: String)

    @Transaction
    suspend fun deleteRoutesAndSchedulesForBranch(branchId: String) {
        deleteSchedulesForBranch(branchId)
        deleteRoutesForBranch(branchId)
    }

    @Transaction
    suspend fun deleteRouteAndSchedules(routeId: String) {
        deleteSchedulesForRoute(routeId)
        delete("route", routeId)
    }

    @Transaction
    suspend fun clearRoutesAndSchedules() {
        clear("schedule")
        clear("route")
    }
}
