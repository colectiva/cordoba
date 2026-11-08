package com.colectiva.app.repositories.local

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ClassicLocalRepositoryModule {
    @Binds abstract fun companyRepository(impl: CompanyLocalRepositoryImpl): CompanyLocalRepository
    @Binds abstract fun branchRepository(impl: BranchLocalRepositoryImpl): BranchLocalRepository
    @Binds abstract fun routeRepository(impl: RouteLocalRepositoryImpl): RouteLocalRepository
    @Binds abstract fun scheduleRepository(impl: ScheduleLocalRepositoryImpl): ScheduleLocalRepository
    @Binds abstract fun operationRepository(impl: DailyOperationLocalRepositoryImpl): DailyOperationLocalRepository
    @Binds abstract fun sourceRepository(impl: NetworkSourceLocalRepositoryImpl): NetworkSourceLocalRepository
    @Binds abstract fun stationRepository(impl: NetworkStationLocalRepositoryImpl): NetworkStationLocalRepository
    @Binds abstract fun tideRepository(impl: TideLocalRepositoryImpl): TideLocalRepository
}
