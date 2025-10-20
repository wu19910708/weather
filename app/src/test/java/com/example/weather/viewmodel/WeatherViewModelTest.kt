package com.example.weather.viewmodel

import com.example.weather.data.WeatherListResponse
import com.example.weather.data.WeatherResponse
import com.example.weather.network.WeatherRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*
import org.mockito.ArgumentMatchers.anyString

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    private lateinit var repo: WeatherRepository
    private lateinit var viewModel: WeatherViewModel

    @Before
    fun setup() {
        repo = mock(WeatherRepository::class.java)
        viewModel = WeatherViewModel()
        val repoField = WeatherViewModel::class.java.getDeclaredField("repo")
        repoField.isAccessible = true
        repoField.set(viewModel, repo)
    }

    @Test
    fun get_weather_success() {
        runTest {
            val mockWeather = mock(WeatherResponse::class.java)
            `when`(repo.getCurrentWeather("1.0", "2.0")).thenReturn(mockWeather)
            viewModel.getWeather(1.0, 2.0)
            advanceUntilIdle()
            assertEquals(mockWeather, viewModel.weather.value)
        }
    }

    @Test
    fun get_weather_list_success() {
        runTest {
            val mockList = mock(WeatherListResponse::class.java)
            `when`(repo.getWeatherList("1.0", "2.0")).thenReturn(mockList)
            viewModel.getWeatherList(1.0, 2.0)
            advanceUntilIdle()
            assertEquals(mockList, viewModel.weatherList.value)
        }
    }

    @Test
    fun getWeather_handles_exception() {
        runTest {
            `when`(
                repo.getCurrentWeather(
                    anyString(),
                    anyString()
                )
            ).thenThrow(RuntimeException("fail"))
            viewModel.getWeather(1.0, 2.0)
            advanceUntilIdle()
            assertNull(viewModel.weather.value)
        }
    }

    @Test
    fun getWeatherList_handles_exception() {
        runTest {
            `when`(
                repo.getWeatherList(
                    anyString(),
                    anyString()
                )
            ).thenThrow(RuntimeException("fail"))
            viewModel.getWeatherList(1.0, 2.0)
            advanceUntilIdle()
            assertNull(viewModel.weatherList.value)
        }
    }
}
