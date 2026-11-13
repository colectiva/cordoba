package com.colectiva.app.views.core

sealed class Screen(val route: String) {
    object Map : Screen("map")
    object Home : Screen("home")
    object Vias : Screen("vias")
    object Docks : Screen("docks")
    object Companies : Screen("companies")
    object Routes : Screen("routes")
    object Branches : Screen("branches")
    object TripQuery : Screen("trip-query")
    data class TripQueryWithDestination(val destinationId: Int) :
        Screen("trip-query?destinationId=$destinationId") {
        companion object {
            const val routePattern = "trip-query?destinationId={destinationId}"
        }
    }
    data class Trip(
        val originId: Int,
        val destinationId: Int,
        val date: String,
        val time: String
    ) : Screen("trip/$originId/$destinationId/$date/$time") {
        companion object {
            const val routePattern = "trip/{originId}/{destinationId}/{date}/{time}"
        }
    }
    data class DockPicker(val key: String) : Screen("dock-picker/${android.net.Uri.encode(key)}") {
        companion object {
            const val routePattern = "dock-picker/{selectorKey}"
        }
    }
    data class ViaDetail(val id: Int) : Screen("via/$id") {
        companion object {
            const val routePattern = "via/{viaId}"
            const val argumentName = "viaId"
        }
    }
    data class DockDetail(val id: Int) : Screen("dock/$id") {
        companion object {
            const val routePattern = "dock/{dockId}"
            const val argumentName = "dockId"
        }
    }
    data class CompanyDetail(val id: Int) : Screen("company/$id") {
        companion object {
            const val routePattern = "company/{companyId}"
            const val argumentName = "companyId"
        }
    }
    data class RouteDetail(val id: Int) : Screen("route/$id") {
        companion object {
            const val routePattern = "route/{routeId}"
            const val argumentName = "routeId"
        }
    }
    data class BranchDetail(val id: Int) : Screen("branch/$id") {
        companion object {
            const val routePattern = "branch/{branchId}"
            const val argumentName = "branchId"
        }
    }
}