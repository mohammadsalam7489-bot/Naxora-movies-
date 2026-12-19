package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.PremiumCatalogData
import com.example.data.network.LiveOtaPatchService
import com.example.data.network.MoviePosterLookupService
import com.example.model.PremiumMovieEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WebNexusViewModel(application: Application) : AndroidViewModel(application) {

    private val posterLookupService = MoviePosterLookupService(application)

    private val _premiumMovies = MutableStateFlow(
        LiveOtaPatchService.mergeMovies(PremiumCatalogData.allCatalogMovies, application)
    )
    val premiumMovies: StateFlow<List<PremiumMovieEntry>> = _premiumMovies.asStateFlow()

    private val _resolvedPosterUrls = MutableStateFlow(posterLookupService.loadCachedPosters())
    val resolvedPosterUrls: StateFlow<Map<String, String>> = _resolvedPosterUrls.asStateFlow()

    private val _isFetchingPosters = MutableStateFlow(false)
    val isFetchingPosters: StateFlow<Boolean> = _isFetchingPosters.asStateFlow()

    init {
        refreshMoviePosters(forceRefresh = false)
    }

    fun refreshMoviePosters(forceRefresh: Boolean = true) {
        if (_isFetchingPosters.value) return
        viewModelScope.launch {
            _isFetchingPosters.value = true
            try {
                val updated = posterLookupService.resolveMissingPosters(
                    movies = _premiumMovies.value,
                    existingCache = _resolvedPosterUrls.value,
                    forceRefresh = forceRefresh
                )
                _resolvedPosterUrls.value = updated
            } finally {
                _isFetchingPosters.value = false
            }
        }
    }
}
