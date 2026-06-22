package com.anil.travelgenieai.presentation.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.anil.travelgenieai.data.local.PopularDestinationsJsonReader
import com.anil.travelgenieai.data.model.DestinationJson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val reader = PopularDestinationsJsonReader(application.applicationContext)

    private val _popularDestinations = MutableStateFlow<List<DestinationJson>>(emptyList())
    val popularDestinations: StateFlow<List<DestinationJson>> = _popularDestinations.asStateFlow()

    init {
        viewModelScope.launch {
            runCatching { reader.readPopularDestinations() }
                .onSuccess { _popularDestinations.value = it }
        }
    }
}
