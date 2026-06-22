package com.anil.travelgenieai.presentation.explore

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.anil.travelgenieai.data.local.PopularDestinationsJsonReader
import com.anil.travelgenieai.data.model.DestinationJson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExploreViewModel(application: Application) : AndroidViewModel(application) {

    private val reader = PopularDestinationsJsonReader(application.applicationContext)

    private val _allDestinations = MutableStateFlow<List<DestinationJson>>(emptyList())
    private val _searchQuery = MutableStateFlow("")
    private val _catalogReady = MutableStateFlow(false)

    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    val catalogReady: StateFlow<Boolean> = _catalogReady.asStateFlow()

    val destinations: StateFlow<List<DestinationJson>> = combine(
        _allDestinations,
        _searchQuery,
    ) { all, query ->
        filterDestinations(all, query)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    init {
        viewModelScope.launch {
            runCatching { reader.readPopularDestinations() }
                .onSuccess { _allDestinations.value = it }
            _catalogReady.value = true
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    private fun filterDestinations(
        list: List<DestinationJson>,
        query: String,
    ): List<DestinationJson> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return list
        return list.filter { d ->
            d.destination.lowercase().contains(q) ||
                d.country.lowercase().contains(q) ||
                d.city.lowercase().contains(q) ||
                d.continent.lowercase().contains(q) ||
                d.bestSeason.lowercase().contains(q) ||
                d.attractions.any { it.lowercase().contains(q) }
        }
    }
}
