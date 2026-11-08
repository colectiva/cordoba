package com.colectiva.app.repositories.local

import com.colectiva.app.repositories.local.impl.ViaLocalRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ViaLocalRepositoryModule {
    @Binds
    abstract fun bindViaLocalRepository(impl: ViaLocalRepositoryImpl): ViaLocalRepository
}
