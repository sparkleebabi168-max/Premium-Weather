package com.premium.weather.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.premium.weather.data.api.OpenMeteoResponse
import com.premium.weather.data.local.PreferencesManager
import com.premium.weather.data.local.WeatherEntity
import com.premium.weather.data.repository.Resource
import com.premium.weather.data.repository.WeatherRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class WeatherViewModel(
    private val repository: WeatherRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    val cachedWeather: StateFlow<WeatherEntity?> = repository.getCachedWeather()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _weatherState = MutableStateFlow<Resource<OpenMeteoResponse>>(Resource.Loading())
    val weatherState: StateFlow<Resource<OpenMeteoResponse>> = _weatherState.asStateFlow()

    val tempUnit = preferencesManager.tempUnitFlow
    val iconPack = preferencesManager.iconPackFlow
    val themeMode = preferencesManager.themeModeFlow
    val isAutoLocation = preferencesManager.isAutoLocationFlow

    fun loadWeather(cityName: String, lat: Double, lon: Double) {
        viewModelScope.launch {
            _weatherState.value = Resource.Loading()
            val result = repository.fetchWeather(cityName, lat, lon)
            _weatherState.value = result
        }
    }
}
