package com.colectiva.app.repositories.local

import com.colectiva.app.database.local.ClassicRecordDao
import com.colectiva.app.database.local.ClassicRecordEntity
import com.colectiva.app.models.classic.BranchDto
import com.colectiva.app.models.classic.Company
import com.colectiva.app.models.classic.DailyOperationDto
import com.colectiva.app.models.classic.NetworkSource
import com.colectiva.app.models.classic.NetworkStation
import com.colectiva.app.models.classic.RouteDto
import com.colectiva.app.models.classic.ScheduleDto
import com.colectiva.app.models.classic.Tide
import com.colectiva.app.core.ApiGson
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

interface CompanyLocalRepository {
    fun observeAll(): Flow<List<Company>>
    suspend fun getAll(): List<Company>
    suspend fun getById(id: Int): Company?
    suspend fun upsert(company: Company)
    suspend fun upsertAll(companies: List<Company>)
    suspend fun delete(id: Int)
    suspend fun clear()
}

interface BranchLocalRepository {
    fun observeAll(): Flow<List<BranchDto>>
    suspend fun getAll(): List<BranchDto>
    suspend fun getById(id: Int): BranchDto?
    suspend fun upsert(branch: BranchDto)
    suspend fun upsertAll(branches: List<BranchDto>)
    suspend fun delete(id: Int)
    suspend fun deleteRoutes(id: Int)
    suspend fun clear()
}

interface RouteLocalRepository {
    fun observeAll(): Flow<List<RouteDto>>
    suspend fun getAll(): List<RouteDto>
    suspend fun getById(id: Int): RouteDto?
    suspend fun getForBranch(branchId: Int): List<RouteDto>
    suspend fun upsert(route: RouteDto)
    suspend fun upsertAll(routes: List<RouteDto>)
    suspend fun delete(id: Int)
    suspend fun deleteSchedules(id: Int)
    suspend fun deleteAllRoutesAndSchedules()
    suspend fun deleteAllSchedules()
    suspend fun clear()
}

interface ScheduleLocalRepository {
    fun observeAll(): Flow<List<ScheduleDto>>
    suspend fun getAll(): List<ScheduleDto>
    suspend fun getById(id: Int): ScheduleDto?
    suspend fun upsert(schedule: ScheduleDto)
    suspend fun upsertAll(schedules: List<ScheduleDto>)
    suspend fun delete(id: Int)
    suspend fun clear()
}

interface DailyOperationLocalRepository {
    fun observeAll(): Flow<List<DailyOperationDto>>
    suspend fun getAll(): List<DailyOperationDto>
    suspend fun getById(id: Int): DailyOperationDto?
    suspend fun upsert(operation: DailyOperationDto)
    suspend fun upsertAll(operations: List<DailyOperationDto>)
    suspend fun delete(id: Int)
    suspend fun clear()
}

interface NetworkSourceLocalRepository {
    fun observeAll(): Flow<List<NetworkSource>>
    suspend fun getAll(): List<NetworkSource>
    suspend fun getById(id: Long): NetworkSource?
    suspend fun upsert(source: NetworkSource)
    suspend fun upsertAll(sources: List<NetworkSource>)
    suspend fun delete(id: Long)
    suspend fun clear()
}

interface NetworkStationLocalRepository {
    fun observeAll(): Flow<List<NetworkStation>>
    suspend fun getAll(): List<NetworkStation>
    suspend fun getById(id: Int): NetworkStation?
    suspend fun upsert(station: NetworkStation)
    suspend fun upsertAll(stations: List<NetworkStation>)
    suspend fun delete(id: Int)
    suspend fun clear()
}

interface TideLocalRepository {
    fun observeAll(): Flow<List<Tide>>
    suspend fun getAll(): List<Tide>
    suspend fun getById(id: String): Tide?
    suspend fun upsert(tide: Tide)
    suspend fun upsertAll(tides: List<Tide>)
    suspend fun delete(id: String)
    suspend fun clear()
}

abstract class JsonClassicLocalRepository(
    protected val dao: ClassicRecordDao
) {
    protected val gson: Gson = ApiGson.create()

    protected fun <T> decode(records: List<ClassicRecordEntity>, type: Class<T>): List<T> =
        records.map { gson.fromJson(it.payload, type) }

    protected fun <T> observe(collection: String, type: Class<T>): Flow<List<T>> =
        dao.observeAll(collection).map { decode(it, type) }

    protected suspend fun <T> all(collection: String, type: Class<T>): List<T> =
        decode(dao.getAll(collection), type)

    protected suspend fun <T> get(collection: String, id: Any, type: Class<T>): T? =
        dao.get(collection, id.toString())?.let { gson.fromJson(it.payload, type) }

    protected suspend fun <T> save(
        collection: String,
        id: Any,
        value: T,
        parentId: Any? = null
    ) {
        dao.upsert(
            ClassicRecordEntity(
                collection = collection,
                id = id.toString(),
                payload = gson.toJson(value),
                parentId = parentId?.toString()
            )
        )
    }

    protected suspend fun <T> saveAll(
        collection: String,
        values: List<T>,
        id: (T) -> Any,
        parentId: (T) -> Any? = { null }
    ) {
        dao.upsertAll(values.map { value ->
            ClassicRecordEntity(
                collection = collection,
                id = id(value).toString(),
                payload = gson.toJson(value),
                parentId = parentId(value)?.toString()
            )
        })
    }
}

class CompanyLocalRepositoryImpl @Inject constructor(dao: ClassicRecordDao) :
    JsonClassicLocalRepository(dao), CompanyLocalRepository {
    override fun observeAll() = observe(COMPANY, Company::class.java)
    override suspend fun getAll() = all(COMPANY, Company::class.java)
    override suspend fun getById(id: Int) = get(COMPANY, id, Company::class.java)
    override suspend fun upsert(company: Company) = save(COMPANY, company.id, company)
    override suspend fun upsertAll(companies: List<Company>) =
        saveAll(COMPANY, companies, Company::id)
    override suspend fun delete(id: Int) = dao.delete(COMPANY, id.toString())
    override suspend fun clear() = dao.clear(COMPANY)
}

class BranchLocalRepositoryImpl @Inject constructor(dao: ClassicRecordDao) :
    JsonClassicLocalRepository(dao), BranchLocalRepository {
    override fun observeAll() = observe(BRANCH, BranchDto::class.java)
    override suspend fun getAll() = all(BRANCH, BranchDto::class.java).map { withRoutes(it) }
    override suspend fun getById(id: Int) =
        get(BRANCH, id, BranchDto::class.java)?.let { withRoutes(it) }

    override suspend fun upsert(branch: BranchDto) {
        val safeBranch = branch.copy(routes = emptyList())
        val routeRecords = branch.routes.orEmpty().map { route ->
            val safeRoute = route.copy(
                branch = route.branch?.copy(routes = emptyList()) ?: safeBranch
            )
            ClassicRecordEntity(
                collection = ROUTE,
                id = route.id.toString(),
                payload = gson.toJson(safeRoute),
                parentId = branch.id.toString()
            )
        }
        dao.upsertBranchWithRoutes(
            ClassicRecordEntity(BRANCH, branch.id.toString(), gson.toJson(safeBranch)),
            routeRecords
        )
    }

    override suspend fun upsertAll(branches: List<BranchDto>) {
        branches.forEach { upsert(it) }
    }

    override suspend fun delete(id: Int) = dao.delete(BRANCH, id.toString())
    override suspend fun deleteRoutes(id: Int) = dao.deleteRoutesAndSchedulesForBranch(id.toString())
    override suspend fun clear() = dao.clear(BRANCH)

    private suspend fun withRoutes(branch: BranchDto): BranchDto {
        val routes = dao.getChildren(ROUTE, branch.id.toString())
            .map { gson.fromJson(it.payload, RouteDto::class.java) }
        return branch.copy(routes = routes)
    }
}

class RouteLocalRepositoryImpl @Inject constructor(dao: ClassicRecordDao) :
    JsonClassicLocalRepository(dao), RouteLocalRepository {
    override fun observeAll() = observe(ROUTE, RouteDto::class.java)
    override suspend fun getAll() = all(ROUTE, RouteDto::class.java)
    override suspend fun getById(id: Int) = get(ROUTE, id, RouteDto::class.java)
    override suspend fun getForBranch(branchId: Int) =
        dao.getChildren(ROUTE, branchId.toString())
            .map { gson.fromJson(it.payload, RouteDto::class.java) }

    override suspend fun upsert(route: RouteDto) {
        val safeRoute = route.copy(branch = route.branch?.copy(routes = emptyList()))
        save(ROUTE, route.id, safeRoute, route.branch?.id)
    }

    override suspend fun upsertAll(routes: List<RouteDto>) =
        saveAll(
            ROUTE,
            routes.map { it.copy(branch = it.branch?.copy(routes = emptyList())) },
            RouteDto::id,
            { it.branch?.id }
        )

    override suspend fun delete(id: Int) = dao.deleteRouteAndSchedules(id.toString())
    override suspend fun deleteSchedules(id: Int) = dao.deleteSchedulesForRoute(id.toString())
    override suspend fun deleteAllRoutesAndSchedules() = dao.clearRoutesAndSchedules()
    override suspend fun deleteAllSchedules() = dao.clear(SCHEDULE)
    override suspend fun clear() = dao.clearRoutesAndSchedules()
}

class ScheduleLocalRepositoryImpl @Inject constructor(dao: ClassicRecordDao) :
    JsonClassicLocalRepository(dao), ScheduleLocalRepository {
    override fun observeAll() = observe(SCHEDULE, ScheduleDto::class.java)
    override suspend fun getAll() = all(SCHEDULE, ScheduleDto::class.java)
    override suspend fun getById(id: Int) = get(SCHEDULE, id, ScheduleDto::class.java)
    override suspend fun upsert(schedule: ScheduleDto) {
        val safeSchedule = schedule.copy(
            route = schedule.route?.copy(
                branch = schedule.route.branch?.copy(routes = emptyList())
            )
        )
        save(SCHEDULE, schedule.id, safeSchedule, schedule.route?.id)
    }
    override suspend fun upsertAll(schedules: List<ScheduleDto>) =
        saveAll(
            SCHEDULE,
            schedules.map {
                it.copy(route = it.route?.copy(branch = it.route.branch?.copy(routes = emptyList())))
            },
            ScheduleDto::id,
            { it.route?.id }
        )
    override suspend fun delete(id: Int) = dao.delete(SCHEDULE, id.toString())
    override suspend fun clear() = dao.clear(SCHEDULE)
}

class DailyOperationLocalRepositoryImpl @Inject constructor(dao: ClassicRecordDao) :
    JsonClassicLocalRepository(dao), DailyOperationLocalRepository {
    override fun observeAll() = observe(OPERATION, DailyOperationDto::class.java)
    override suspend fun getAll() = all(OPERATION, DailyOperationDto::class.java)
    override suspend fun getById(id: Int) = get(OPERATION, id, DailyOperationDto::class.java)
    override suspend fun upsert(operation: DailyOperationDto) = save(
        OPERATION,
        operation.id,
        operation.copy(
            forcedRoute = operation.forcedRoute?.copy(
                branch = operation.forcedRoute.branch?.copy(routes = emptyList())
            )
        )
    )
    override suspend fun upsertAll(operations: List<DailyOperationDto>) =
        saveAll(
            OPERATION,
            operations.map {
                it.copy(
                    forcedRoute = it.forcedRoute?.copy(
                        branch = it.forcedRoute.branch?.copy(routes = emptyList())
                    )
                )
            },
            DailyOperationDto::id
        )
    override suspend fun delete(id: Int) = dao.delete(OPERATION, id.toString())
    override suspend fun clear() = dao.clear(OPERATION)
}

class NetworkSourceLocalRepositoryImpl @Inject constructor(dao: ClassicRecordDao) :
    JsonClassicLocalRepository(dao), NetworkSourceLocalRepository {
    override fun observeAll() = observe(SOURCE, NetworkSource::class.java)
    override suspend fun getAll() = all(SOURCE, NetworkSource::class.java)
    override suspend fun getById(id: Long) = get(SOURCE, id, NetworkSource::class.java)
    override suspend fun upsert(source: NetworkSource) = save(SOURCE, source.id, source)
    override suspend fun upsertAll(sources: List<NetworkSource>) =
        saveAll(SOURCE, sources, NetworkSource::id)
    override suspend fun delete(id: Long) = dao.delete(SOURCE, id.toString())
    override suspend fun clear() = dao.clear(SOURCE)
}

class NetworkStationLocalRepositoryImpl @Inject constructor(dao: ClassicRecordDao) :
    JsonClassicLocalRepository(dao), NetworkStationLocalRepository {
    override fun observeAll() = observe(STATION, NetworkStation::class.java)
    override suspend fun getAll() = all(STATION, NetworkStation::class.java)
    override suspend fun getById(id: Int) = get(STATION, id, NetworkStation::class.java)
    override suspend fun upsert(station: NetworkStation) = save(STATION, station.id, station)
    override suspend fun upsertAll(stations: List<NetworkStation>) =
        saveAll(STATION, stations, NetworkStation::id)
    override suspend fun delete(id: Int) = dao.delete(STATION, id.toString())
    override suspend fun clear() = dao.clear(STATION)
}

class TideLocalRepositoryImpl @Inject constructor(dao: ClassicRecordDao) :
    JsonClassicLocalRepository(dao), TideLocalRepository {
    override fun observeAll() = observe(TIDE, Tide::class.java)
    override suspend fun getAll() = all(TIDE, Tide::class.java)
    override suspend fun getById(id: String) = get(TIDE, id, Tide::class.java)
    override suspend fun upsert(tide: Tide) = save(TIDE, tide.id, tide)
    override suspend fun upsertAll(tides: List<Tide>) = saveAll(TIDE, tides, Tide::id)
    override suspend fun delete(id: String) = dao.delete(TIDE, id)
    override suspend fun clear() = dao.clear(TIDE)
}

private const val COMPANY = "company"
private const val BRANCH = "branch"
private const val ROUTE = "route"
private const val SCHEDULE = "schedule"
private const val OPERATION = "daily_operation"
private const val SOURCE = "network_source"
private const val STATION = "network_station"
private const val TIDE = "tide"
