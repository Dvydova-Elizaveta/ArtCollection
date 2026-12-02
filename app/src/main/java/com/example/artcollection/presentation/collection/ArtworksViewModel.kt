package com.example.artcollection.presentation.collection

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.artcollection.data.local.FilterBadgeCache
import com.example.artcollection.domain.model.ArtworkFilter
import com.example.artcollection.domain.repository.FilterRepository
import com.example.artcollection.domain.usecases.GetArtworkUseCase
import com.example.artcollection.domain.usecases.SearchArtworkUseCase
import com.example.artcollection.domain.usecases.impl.GetArtworkUseCaseImpl
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException


@HiltViewModel
class ArtworksViewModel @Inject constructor(
    private val getArtworkUseCase: GetArtworkUseCase,
    private val searchArtworkUseCase: SearchArtworkUseCase,
    private val filterRepository: FilterRepository,
    private val filterBadgeCache: FilterBadgeCache
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<ArtworksUiState>(ArtworksUiState.Loading)

    val uiState: StateFlow<ArtworksUiState> =
        _uiState.asStateFlow()

    private val _activeFilter = MutableStateFlow<ArtworkFilter?>(null)

    val activeFilter: StateFlow<ArtworkFilter?> =
        _activeFilter.asStateFlow()

    private var currentPage = 0
    private var hasNextPage = true
    private var isLoading = false


    private var isFiltering = false

    private var requestJob: Job? = null
    private var requestId = 0

    val shouldShowBadge: StateFlow<Boolean> =
        filterBadgeCache.shouldShowBadge

    init {
        viewModelScope.launch {
            val savedFilter = filterRepository.filters.first()

            val hasSavedFilters =
                savedFilter.artist.isNotBlank() ||
                        savedFilter.title.isNotBlank() ||
                        !savedFilter.artworkType.isNullOrBlank()

            if (hasSavedFilters) {
                applyFilters(savedFilter)
            } else {
                loadNextPage()
            }
        }
    }

    fun loadNextPage() {
        if (isLoading || !hasNextPage) return

        Log.d(
            "ArtworksViewModel",
            "Начинаем загрузку страницы ${currentPage + 1}"
        )

        isLoading = true
        val currentRequestId = ++requestId

        requestJob = viewModelScope.launch {
            val previousState = _uiState.value

            val existingArtworks =
                (previousState as? ArtworksUiState.Content)
                    ?.artworks.orEmpty()

            if (existingArtworks.isEmpty()) {
                _uiState.value = ArtworksUiState.Loading
            } else {
                _uiState.value = ArtworksUiState.Content(
                    artworks = existingArtworks,
                    isLoadingMore = true,
                    hasNextPage = hasNextPage
                )
            }

            try {
                val nextPage = currentPage + 1

                val filter = _activeFilter.value

                val result = if (filter != null) {
                    searchArtworkUseCase.searchArtworks(
                        filter = filter,
                        page = nextPage,
                        limit = 10
                    )
                } else {
                    getArtworkUseCase.getArtwork(
                        page = nextPage,
                        limit = 10
                    )
                }

                currentPage = result.currentPage
                hasNextPage = result.hasNextPage

                _uiState.value = ArtworksUiState.Content(
                    artworks = existingArtworks + result.artworks,
                    hasNextPage = hasNextPage
                )

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = if (existingArtworks.isEmpty()) {
                    ArtworksUiState.Error(
                        message = e.message
                            ?: "Не удалось загрузить произведения"
                    )
                } else {
                    ArtworksUiState.Content(
                        artworks = existingArtworks,
                        hasNextPage = hasNextPage,
                        error = e.message
                            ?: "Не удалось загрузить следующую страницу"
                    )
                }
            } finally {
                if (currentRequestId == requestId) {
                    isLoading = false
                }
            }
        }
    }

    fun applyFilters(filter: ArtworkFilter) {
        requestJob?.cancel()
        isLoading = false

        val normalizedFilter = filter.copy(
            artist = filter.artist.trim(),
            title = filter.title.trim(),
            artworkType = filter.artworkType?.trim()
                ?.takeIf { it.isNotBlank() }
        )

        _activeFilter.value = normalizedFilter

        filterBadgeCache.setShouldShowBadge(
            normalizedFilter.artist.isNotBlank() ||
                    normalizedFilter.title.isNotBlank() ||
                    !normalizedFilter.artworkType.isNullOrBlank()
        )

        isFiltering = true
        currentPage = 0
        hasNextPage = true

        val currentRequestId = ++requestId

        requestJob = viewModelScope.launch {
            isLoading = true
            _uiState.value = ArtworksUiState.Loading

            try {
                filterRepository.saveFilters(normalizedFilter)

                val result = searchArtworkUseCase.searchArtworks(
                    filter = normalizedFilter,
                    page = currentPage,
                    limit = 20
                )

                Log.d(
                    "ArtworkApiSEARCH",
                    "Найдено произведений: ${result.artworks.size}"
                )

                _uiState.value = ArtworksUiState.Content(
                    artworks = result.artworks,
                    hasNextPage = hasNextPage
                )

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = ArtworksUiState.Error(
                    message = e.message
                        ?: "Не удалось выполнить поиск"
                )
            } finally {
                if (currentRequestId == requestId) {
                    isLoading = false
                }
            }
        }
    }

    fun clearFilters() {
        requestJob?.cancel()

        requestId++
        isLoading = false
        isFiltering = false

        currentPage = 0
        hasNextPage = true

        _activeFilter.value = null
        _uiState.value = ArtworksUiState.Loading

        filterBadgeCache.setShouldShowBadge(false)

        viewModelScope.launch {
            try {
                filterRepository.clearFilters()

                loadNextPage()

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = ArtworksUiState.Error(
                    message = e.message ?: "Не удалось сбросить фильтры"
                )
            }
        }
    }
}