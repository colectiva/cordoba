package com.colectiva.app.services.classic

import com.colectiva.app.models.api.ApiRequest
import com.colectiva.app.models.classic.DockRouteRequest
import com.colectiva.app.models.classic.DockRouteResponse
import com.colectiva.app.models.classic.Trip
import com.colectiva.app.models.classic.TripDto
import com.colectiva.app.models.classic.TripQuery

interface QueryService {
    fun findCombinedTrips(query: TripQuery): ApiRequest<List<TripDto>, List<Trip>>
    fun findDockRoute(routeId: Int, request: DockRouteRequest): ApiRequest<DockRouteResponse, DockRouteResponse>
}
