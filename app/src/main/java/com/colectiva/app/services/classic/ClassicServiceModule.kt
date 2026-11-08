package com.colectiva.app.services.classic

import com.colectiva.app.services.classic.impl.ViaServiceImpl
import com.colectiva.app.services.classic.impl.DockServiceImpl
import com.colectiva.app.services.classic.impl.QueryServiceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ClassicServiceModule {
    @Binds
    abstract fun bindViaService(impl: ViaServiceImpl): ViaService

    @Binds
    abstract fun bindDockService(impl: DockServiceImpl): DockService

    @Binds
    abstract fun bindQueryService(impl: QueryServiceImpl): QueryService
}