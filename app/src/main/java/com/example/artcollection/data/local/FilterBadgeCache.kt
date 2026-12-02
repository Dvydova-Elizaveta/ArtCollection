package com.example.artcollection.data.local

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FilterBadgeCache @Inject constructor() {

    private val _shouldShowBadge = MutableStateFlow(false)

    val shouldShowBadge: StateFlow<Boolean> =
        _shouldShowBadge.asStateFlow()

    fun setShouldShowBadge(show: Boolean) {
        _shouldShowBadge.value = show
    }
}