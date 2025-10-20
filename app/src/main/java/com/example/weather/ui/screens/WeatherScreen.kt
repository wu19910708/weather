package com.example.weather.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weather.widget.SvgImage
import java.text.SimpleDateFormat
import java.util.*
import com.example.weather.R
import com.example.weather.viewmodel.WeatherViewModel
import com.example.weather.utils.LocationData
import androidx.compose.runtime.LaunchedEffect


@Composable
fun WeatherScreen(
    modifier: Modifier = Modifier,
    viewModel: WeatherViewModel = viewModel(),
    currentLocation: LocationData? = null,
    locationError: String? = null
) {
    LaunchedEffect(currentLocation) {
        viewModel.getWeather(currentLocation?.latitude ?: 44.34, currentLocation?.longitude ?: 10.99)
    }
    val sampleData = viewModel.weather.collectAsState().value
    sampleData?.let {
        val currentTime = System.currentTimeMillis() / 1000
        val sunrise = sampleData.sys.sunrise
        val sunset = sampleData.sys.sunset

        val isDayTime = currentTime in (sunrise + 1) until sunset

        val backgroundBrush = if (isDayTime) {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF1E3A8A),
                    Color(0xFF3B82F6),
                    Color(0xFF60A5FA)
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF0F172A),
                    Color(0xFF1E293B),
                    Color(0xFF334155)
                )
            )
        }

        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(brush = backgroundBrush)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                // Header with location and date
                WeatherHeader(
                    location = sampleData.name,
                    country = sampleData.sys.country,
                    date = sampleData.dt
                )
            }

            item {
                // Main weather card
                MainWeatherCard(
                    temperature = sampleData.main.temp,
                    description = sampleData.weather.firstOrNull()?.description ?: "",
                    icon = sampleData.weather.firstOrNull()?.icon ?: "",
                    feelsLike = sampleData.main.feels_like
                )
            }

            item {
                // Weather details grid
                WeatherDetailsGrid(
                    humidity = sampleData.main.humidity,
                    pressure = sampleData.main.pressure,
                    windSpeed = sampleData.wind.speed,
                    visibility = sampleData.visibility,
                    rain = sampleData.rain?.`1h`,
                    clouds = sampleData.clouds.all
                )
            }

            item {
                // Temperature range
                TemperatureRangeCard(
                    minTemp = sampleData.main.temp_min,
                    maxTemp = sampleData.main.temp_max
                )
            }

            item {
                // Sunrise/Sunset times
                SunTimesCard(
                    sunrise = sampleData.sys.sunrise,
                    sunset = sampleData.sys.sunset
                )
            }
        }
    } ?: @androidx.compose.runtime.Composable {
        ErrorScreen()
    }
}

@Composable
fun WeatherHeader(
    location: String,
    country: String,
    date: Long
) {
    val dateFormat = SimpleDateFormat("EEEE, MMMM dd", Locale.getDefault())
    val formattedDate = dateFormat.format(Date(date * 1000))

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = location,
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = country,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White.copy(alpha = 0.8f)
        )
        Text(
            text = formattedDate,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun MainWeatherCard(
    temperature: Double,
    description: String,
    icon: String,
    feelsLike: Double
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.15f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Weather icon (using emoji as placeholder)
            Text(
                text = getWeatherEmoji(icon),
                fontSize = 80.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Temperature
            Text(
                text = "${kelvinToCelsius(temperature).toInt()}°",
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            // Description
            Text(
                text = description.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            // Feels like
            Text(
                text = "Feels like ${kelvinToCelsius(feelsLike).toInt()}°",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun WeatherDetailsGrid(
    humidity: Int,
    pressure: Int,
    windSpeed: Double,
    visibility: Int,
    rain: Double?,
    clouds: Int
) {
    val details = listOf(
        WeatherDetail("Humidity", "$humidity%", R.mipmap.humidity),
        WeatherDetail("Pressure", "$pressure hPa", R.mipmap.pressure),
        WeatherDetail("Wind", "$windSpeed m/s", R.mipmap.wind),
        WeatherDetail("Visibility", "${visibility / 1000} km", R.mipmap.visibility),
        if (rain != null) WeatherDetail("Rain", "$rain mm/h", R.mipmap.rain) else null,
        WeatherDetail("Clouds", "$clouds%", R.mipmap.clouds)
    ).filterNotNull()

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        details.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { detail ->
                    WeatherDetailCard(
                        detail = detail,
                        modifier = Modifier.weight(1f)
                    )
                }
                // Fill empty space if odd number of items
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun WeatherDetailCard(
    detail: WeatherDetail,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SvgImage(detail.icon, Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = detail.value,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = detail.label,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun TemperatureRangeCard(
    minTemp: Double,
    maxTemp: Double
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.15f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TemperatureRangeItem(
                label = "Min",
                temperature = minTemp,
                icon = R.mipmap.min
            )
            HorizontalDivider(
                modifier = Modifier
                    .height(40.dp)
                    .width(1.dp),
                color = Color.White.copy(alpha = 0.3f)
            )
            TemperatureRangeItem(
                label = "Max",
                temperature = maxTemp,
                icon = R.mipmap.max
            )
        }
    }
}

@Composable
fun TemperatureRangeItem(
    label: String,
    temperature: Double,
    icon: Any
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SvgImage(
            modifier = Modifier.size(20.dp),
            data = icon
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${kelvinToCelsius(temperature).toInt()}°",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun SunTimesCard(
    sunrise: Long,
    sunset: Long
) {
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    val sunriseTime = timeFormat.format(Date(sunrise * 1000))
    val sunsetTime = timeFormat.format(Date(sunset * 1000))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.15f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SunTimeItem(
                label = "Sunrise",
                time = sunriseTime,
                icon = R.mipmap.sunrise
            )
            HorizontalDivider(
                modifier = Modifier
                    .height(40.dp)
                    .width(1.dp),
                color = Color.White.copy(alpha = 0.3f)
            )
            SunTimeItem(
                label = "Sunset",
                time = sunsetTime,
                icon = R.mipmap.sunset
            )
        }
    }
}

@Composable
fun SunTimeItem(
    label: String,
    time: String,
    icon: Any
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SvgImage(
            modifier = Modifier.size(24.dp),
            data = icon
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = time,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun ErrorScreen(message: String = "error") {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFB91C1C)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            color = Color.White,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(16.dp)
        )
    }
}

// Helper functions
fun kelvinToCelsius(kelvin: Double): Double = kelvin - 273.15

fun getWeatherEmoji(icon: String): String {
    return when (icon) {
        "01d", "01n" -> "☀️"
        "02d", "02n" -> "⛅"
        "03d", "03n" -> "☁️"
        "04d", "04n" -> "☁️"
        "09d", "09n" -> "🌧️"
        "10d", "10n" -> "🌦️"
        "11d", "11n" -> "⛈️"
        "13d", "13n" -> "❄️"
        "50d", "50n" -> "🌫️"
        else -> "🌤️"
    }
}

data class WeatherDetail(
    val label: String,
    val value: String,
    val icon: Any
)

// Sample data for preview
//suspend fun getSampleWeatherData(viewModel: WeatherViewModel): WeatherResponse {
//    val response = viewModel.getWeather()
//    return WeatherResponse(
//        coord = Coordinates(7.367, 45.133),
//        weather = listOf(
//            Weather(501, "Rain", "moderate rain", "10d")
//        ),
//        base = "stations",
//        main = MainWeather(
//            temp = 284.2,
//            feels_like = 282.93,
//            temp_min = 283.06,
//            temp_max = 286.82,
//            pressure = 1021,
//            humidity = 60,
//            sea_level = 1021,
//            grnd_level = 910
//        ),
//        visibility = 10000,
//        wind = Wind(4.09, 121, 3.47),
//        rain = Rain(2.73),
//        clouds = Clouds(83),
//        dt = 1726660758,
//        sys = SystemInfo(1, 6736, "IT", 1726636384, 1726680975),
//        timezone = 7200,
//        id = 3165523,
//        name = "Province of Turin",
//        cod = 200
//    )
//}
//
//@Preview(showBackground = true)
//@Composable
//fun WeatherScreenPreview() {
//    WeatherTheme {
//        WeatherScreen()
//    }
//}

