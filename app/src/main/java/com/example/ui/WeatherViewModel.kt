package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.SavedLocationEntity
import com.example.data.local.WeatherAlertEntity
import com.example.data.local.WeatherDatabase
import com.example.data.model.WeatherInfo
import com.example.data.repository.WeatherRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface WeatherUiState {
    object Idle : WeatherUiState
    object Loading : WeatherUiState
    data class Success(val weatherInfo: WeatherInfo) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

class WeatherViewModel(
    application: Application,
    private val repository: WeatherRepository
) : AndroidViewModel(application) {

    // --- State Observables ---

    val savedLocations: StateFlow<List<SavedLocationEntity>> = repository.allSavedLocations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAlerts: StateFlow<List<WeatherAlertEntity>> = repository.allAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeLocation = MutableStateFlow<SavedLocationEntity?>(null)
    val activeLocation: StateFlow<SavedLocationEntity?> = _activeLocation.asStateFlow()

    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Idle)
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<SavedLocationEntity>>(emptyList())
    val searchResults = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching = _isSearching.asStateFlow()

    private var weatherCollectJob: Job? = null
    private var searchJob: Job? = null

    init {
        // Automatically select the active/default location once presets load
        viewModelScope.launch {
            savedLocations.collect { locations ->
                if (_activeLocation.value == null && locations.isNotEmpty()) {
                    val defaultLoc = locations.firstOrNull { it.isDefault } ?: locations.first()
                    selectLocation(defaultLoc)
                }
            }
        }
    }

    fun selectLocation(location: SavedLocationEntity) {
        _activeLocation.value = location
        fetchWeatherForActive()
    }

    fun refreshWeather() {
        fetchWeatherForActive()
    }

    private fun fetchWeatherForActive() {
        val location = _activeLocation.value ?: return
        weatherCollectJob?.cancel()

        _weatherState.value = WeatherUiState.Loading

        weatherCollectJob = viewModelScope.launch {
            repository.getWeather(
                locationId = location.id,
                latitude = location.latitude,
                longitude = location.longitude,
                locationName = location.name,
                state = location.state
            ).collect { result ->
                result.fold(
                    onSuccess = { weatherInfo ->
                        _weatherState.value = WeatherUiState.Success(weatherInfo)
                    },
                    onFailure = { error ->
                        val current = _weatherState.value
                        // Keep cache displayed if we already have a success cached and network failed
                        if (current !is WeatherUiState.Success) {
                            _weatherState.value = WeatherUiState.Error(
                                error.localizedMessage ?: "Failed to load weather data"
                            )
                        }
                    }
                )
            }
        }
    }

    // --- Search & Autocomplete ---

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()

        if (query.trim().length < 3) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            return
        }

        _isSearching.value = true
        searchJob = viewModelScope.launch {
            delay(500) // Debounce network requests
            val results = repository.searchLocation(query)
            _searchResults.value = results
            _isSearching.value = false
        }
    }

    fun selectAndSaveSearchResult(location: SavedLocationEntity) {
        viewModelScope.launch {
            // Check if city already saved
            val currentList = savedLocations.value
            val alreadyExists = currentList.any {
                it.latitude == location.latitude && it.longitude == location.longitude
            }

            if (!alreadyExists) {
                repository.insertLocation(location)
            }

            // Select this location
            val finalLocation = currentList.firstOrNull {
                it.latitude == location.latitude && it.longitude == location.longitude
            } ?: location

            selectLocation(finalLocation)
            _searchQuery.value = ""
            _searchResults.value = emptyList()
        }
    }

    fun deleteSavedLocation(locationId: String) {
        viewModelScope.launch {
            val currentList = savedLocations.value
            repository.deleteLocation(locationId)

            if (_activeLocation.value?.id == locationId) {
                val remaining = currentList.filter { it.id != locationId }
                if (remaining.isNotEmpty()) {
                    selectLocation(remaining.first())
                } else {
                    _activeLocation.value = null
                    _weatherState.value = WeatherUiState.Idle
                }
            }
        }
    }

    // --- Alerts Engine ---

    fun addCustomAlert(
        locationId: String,
        locationName: String,
        alertType: String,
        thresholdValue: Double
    ) {
        viewModelScope.launch {
            val alert = WeatherAlertEntity(
                locationId = locationId,
                locationName = locationName,
                alertType = alertType,
                thresholdValue = thresholdValue,
                isActive = true
            )
            repository.insertAlert(alert)
        }
    }

    fun deleteAlertRule(alertId: Int) {
        viewModelScope.launch {
            repository.deleteAlert(alertId)
        }
    }

    fun toggleAlertRule(alertId: Int, isActive: Boolean) {
        viewModelScope.launch {
            repository.updateAlertStatus(alertId, isActive)
        }
    }

    // Helper to evaluate triggered alerts for a given loaded weather state
    fun getActiveTriggers(weatherInfo: WeatherInfo): List<TriggeredAlertState> {
        val rules = allAlerts.value.filter { it.locationId == weatherInfo.locationId && it.isActive }
        val triggered = ArrayList<TriggeredAlertState>()

        for (rule in rules) {
            val isTriggered = when (rule.alertType) {
                "TEMP_HOT" -> weatherInfo.current.temperature > rule.thresholdValue
                "TEMP_COLD" -> weatherInfo.current.temperature < rule.thresholdValue
                "RAIN" -> weatherInfo.current.precipitationProb > rule.thresholdValue
                "UV" -> weatherInfo.current.uvIndex > rule.thresholdValue
                "WIND" -> weatherInfo.current.windSpeed > rule.thresholdValue
                else -> false
            }

            if (isTriggered) {
                val currentValueLabel = when (rule.alertType) {
                    "TEMP_HOT", "TEMP_COLD" -> "${weatherInfo.current.temperature}°C"
                    "RAIN" -> "${weatherInfo.current.precipitationProb.toInt()}%"
                    "UV" -> "${weatherInfo.current.uvIndex}"
                    "WIND" -> "${weatherInfo.current.windSpeed} km/h"
                    else -> ""
                }
                triggered.add(TriggeredAlertState(rule, currentValueLabel))
            }
        }
        return triggered
    }

    // --- ViewModel Factory ---

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
                val database = WeatherDatabase.getDatabase(application)
                val repository = WeatherRepository(database.weatherDao())
                @Suppress("UNCHECKED_CAST")
                return WeatherViewModel(application, repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

data class TriggeredAlertState(
    val alert: WeatherAlertEntity,
    val currentValueLabel: String
)
