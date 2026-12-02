package com.example.artcollection.domain.usecases.impl

import com.example.artcollection.domain.model.ArtworkFilter
import com.example.artcollection.domain.model.ArtworkModel
import com.example.artcollection.domain.model.ArtworkPage
import com.example.artcollection.domain.repository.ArtworkRepository
import com.example.artcollection.domain.usecases.SearchArtworkUseCase
import javax.inject.Inject

class SearchArtworkUseCaseImpl @Inject constructor(
    private val repository: ArtworkRepository
) : SearchArtworkUseCase {

    override suspend fun searchArtworks(
        filter: ArtworkFilter,
        page: Int,
        limit: Int
    ): ArtworkPage {
        return repository.searchArtworks(filter, page, limit)
    }
}