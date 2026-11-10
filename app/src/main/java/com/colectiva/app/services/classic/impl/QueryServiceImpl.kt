package com.colectiva.app.services.classic.impl

import com.colectiva.app.models.api.ApiRequest
import com.colectiva.app.models.classic.DockRouteRequest
import com.colectiva.app.models.classic.DockRouteResponse
import com.colectiva.app.models.classic.Trip
import com.colectiva.app.models.classic.TripDto
import com.colectiva.app.models.classic.TripQuery
import com.colectiva.app.services.classic.QueryService
import com.colectiva.app.services.local.ApiService
import com.colectiva.app.services.local.get
import com.colectiva.app.services.local.post
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QueryServiceImpl @Inject constructor(
    private val api: ApiService
) : QueryService {
    override fun findCombinedTrips(query: TripQuery): ApiRequest<List<TripDto>, List<Trip>> {
        return (if(query.maxTransfers == 0)
            api.get<List<TripDto>>("/api/next-trips")
                .query(
                    object: Any() {
                        val origin = query.origin
                        val destination = query.destination
                        val time = query.time.format(TIME_QUERY_FORMATTER)
                        val date = query.date.toString()
                    }
                )
        else api.get<List<TripDto>>("/api/combined-trips")
            .query(
                object : Any() {
                    val origin = query.origin
                    val destination = query.destination
                    val time = query.time.format(TIME_QUERY_FORMATTER)
                    val date = query.date.toString()
                    val minTransferMinutes = query.minTransferMinutes
                    val maxTransfers = query.maxTransfers
                    val limit = query.limit
                }
            ))
            .map { trips -> trips.map(Trip::mapper) }
            .json()
            .debug()
    }



    override fun findDockRoute(
        routeId: Int,
        request: DockRouteRequest
    ): ApiRequest<DockRouteResponse, DockRouteResponse> =
        api.post<DockRouteResponse>("/routes/$routeId/geometry")
            .json()
            .setPayload(request)
            .debug()

    companion object {
        private val TIME_QUERY_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    }
}
