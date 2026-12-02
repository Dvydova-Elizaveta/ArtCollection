package com.example.artcollection.domain.di

import com.example.artcollection.data.repository.FilterRepositoryImpl
import com.example.artcollection.domain.repository.FilterRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class StorageModule {

    @Binds
    @Singleton
    abstract fun bindFilterRepository(
        implementation: FilterRepositoryImpl
    ): FilterRepository
}