package com.example.weather.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weather.data.WeatherListResponse
import com.example.weather.data.WeatherResponse
import com.example.weather.network.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class WeatherViewModel : ViewModel() {
    private val repo = WeatherRepository()

    private val _weather = MutableStateFlow<WeatherResponse?>(null)
    val weather: StateFlow<WeatherResponse?> = _weather

    private val _weatherList = MutableStateFlow<WeatherListResponse?>(null)
    val weatherList: StateFlow<WeatherListResponse?> = _weatherList

    suspend fun getWeather(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            try {
                val weatherResponse = repo.getCurrentWeather(
                    latitude.toString(), longitude.toString()
                )
                _weather.value = weatherResponse
            } catch (e: Exception) {
                println("error: ${e.message}")
                _weather.value = null
            }
        }
    }

    suspend fun getWeatherList(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            try {
                val weatherResponses = repo.getWeatherList(
                    latitude.toString(), longitude.toString()
                )
                _weatherList.value = weatherResponses
            } catch (e: Exception) {
                println("error: ${e.message}")
                _weatherList.value = null
            }
        }
    }
}