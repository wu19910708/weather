package com.example.weather.network

import com.example.weather.data.WeatherListResponse
import com.example.weather.data.WeatherResponse
import com.example.weather.network.KtorClientProvider.API_KEY
import io.ktor.client.call.body
import io.ktor.client.request.get

class WeatherRepository {

    private val client = KtorClientProvider.client


    suspend fun getCurrentWeather(lat: String = "14.59", lon: String = "120.98"): WeatherResponse {
        return client.get("https://api.openweathermap.org/data/2.5/weather?lat=${lat}&lon=${lon}&appid=${API_KEY}")
            .body()
    }

    suspend fun getWeatherList(lat: String = "14.59", lon: String = "120.98"): WeatherListResponse {
        return client.get("https://api.openweathermap.org/data/2.5/forecast?lat=${lat}&lon=${lon}&appid=${API_KEY}")
            .body()
    }

//    suspend fun getCurrentWeatherByLocation(latitude: Double, longitude: Double): WeatherResponse {
//        return client.get("https://api.openweathermap.org/data/2.5/weather?lat=${latitude}&lon=${longitude}&appid=${API_KEY}")
//            .body()
//    }

}