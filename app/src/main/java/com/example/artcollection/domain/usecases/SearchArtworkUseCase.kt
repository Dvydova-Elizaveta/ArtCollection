package com.example.artcollection.domain.usecases

import com.example.artcollection.domain.model.ArtworkFilter
import com.example.artcollection.domain.model.ArtworkModel
import com.example.artcollection.domain.model.ArtworkPage
import javax.inject.Inject

interface SearchArtworkUseCase {
    suspend fun searchArtworks(
        filter: ArtworkFilter,
        page: Int = 0,
        limit: Int,
    ) : ArtworkPage
}