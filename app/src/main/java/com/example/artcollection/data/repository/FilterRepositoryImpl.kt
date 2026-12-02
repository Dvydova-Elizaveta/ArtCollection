package com.example.artcollection.data.repository


import com.example.artcollection.data.local.preferences.FilterDataStore
import com.example.artcollection.domain.model.ArtworkFilter
import com.example.artcollection.domain.repository.FilterRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FilterRepositoryImpl @Inject constructor(
    private val filterDataStore: FilterDataStore
) : FilterRepository {

    override val filters: Flow<ArtworkFilter>
        get() = filterDataStore.filters

    override suspend fun saveFilters(filter: ArtworkFilter) {
        filterDataStore.saveFilters(filter)
    }

    override suspend fun clearFilters() {
        filterDataStore.clearFilters()
    }
}