package com.example.artcollection.domain.repository

import com.example.artcollection.domain.model.ArtworkFilter
import kotlinx.coroutines.flow.Flow

interface FilterRepository {

    val filters: Flow<ArtworkFilter>

    suspend fun saveFilters(filter: ArtworkFilter)

    suspend fun clearFilters()
}