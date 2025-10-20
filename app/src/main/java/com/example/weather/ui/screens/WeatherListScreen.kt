package com.example.weather.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weather.data.WeatherListModel
import com.example.weather.data.SampleWeatherData
import com.example.weather.ui.theme.WeatherTheme
import com.example.weather.utils.LocationData
import com.example.weather.viewmodel.WeatherViewModel

@Composable
fun WeatherListScreen(
    modifier: Modifier = Modifier,
    viewModel: WeatherViewModel = viewModel(),
    currentLocation: LocationData? = null,
) {
    LaunchedEffect(Unit) {
        viewModel.getWeatherList(currentLocation?.latitude ?: 44.34, currentLocation?.longitude ?: 10.99)
    }
    val weatherListState = viewModel.weatherList.collectAsState().value?.list
    val cityState = viewModel.weatherList.collectAsState().value?.city
    weatherListState?.let {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = cityState?.name ?: "Weather Report",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            items(weatherListState) { weatherResponse ->
                WeatherListItem(
                    weatherResponse = weatherResponse,
                    cityName = cityState?.name ?: ""
                )
            }
        }
    }
}

@Composable
fun WeatherListItem(
    weatherResponse: WeatherListModel,
    cityName: String
) {
    val weather = weatherResponse.weather.firstOrNull()
    val main = weatherResponse.main
    val wind = weatherResponse.wind

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: City name and weather description
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = cityName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = weather?.description ?: "Unknown",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Humidity ${main.humidity}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Wind ${wind.speed}m/s",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Center: Weather icon
            Text(
                text = getWeatherIcon(weather?.icon ?: "01d"),
                fontSize = 48.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            // Right: Temperature info
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${kelvinToCelsius(main.temp).toInt()}°",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Max ${kelvinToCelsius(main.temp_max).toInt()}°",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "|",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Min ${kelvinToCelsius(main.temp_min).toInt()}°",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

// Weather icon mapping function
private fun getWeatherIcon(iconCode: String): String {
    return when (iconCode) {
        "01d", "01n" -> "☀️" // Sunny
        "02d", "02n" -> "⛅" // Few clouds
        "03d", "03n" -> "☁️" // Cloudy
        "04d", "04n" -> "☁️" // Overcast
        "09d", "09n" -> "🌧️" // Shower rain
        "10d", "10n" -> "🌦️" // Rain
        "11d", "11n" -> "⛈️" // Thunderstorm
        "13d", "13n" -> "❄️" // Snow
        "50d", "50n" -> "🌫️" // Mist
        else -> "🌤️" // Default
    }
}

@Preview(showBackground = true)
@Composable
fun WeatherListScreenPreview() {
    WeatherTheme {
        WeatherListScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun WeatherListItemPreview() {
    WeatherTheme {
        WeatherListItem(
            weatherResponse = SampleWeatherData.weatherListResponse.list[0],
            cityName = SampleWeatherData.weatherListResponse.city.name
        )
    }
}
