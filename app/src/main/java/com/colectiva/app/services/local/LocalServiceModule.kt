package com.colectiva.app.services.local

import com.colectiva.app.services.local.impl.ApiServiceImpl
import com.colectiva.app.services.local.impl.AuthServiceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class LocalServiceModule {

    @Binds
    abstract fun bindApiService(impl: ApiServiceImpl): ApiService

    @Binds
    abstract fun bindAuthService(impl: AuthServiceImpl): AuthService

}