package com.colectiva.app.repositories.local

import com.colectiva.app.repositories.local.impl.DockLocalRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DockLocalRepositoryModule {
    @Binds
    abstract fun bindDockLocalRepository(impl: DockLocalRepositoryImpl): DockLocalRepository
}
