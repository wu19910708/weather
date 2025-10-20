package com.example.weather.data

import kotlinx.serialization.Serializable

@Serializable
data class WeatherListResponse(
    val cod: String,
    val message: Int,
    val cnt: Int,
    val list: List<WeatherListModel>,
    val city: City
)

@Serializable
data class City(
    val id: Int,
    val name: String,
    val coord: Coord,
    val country: String,
    val population: Int,
    val timezone: Int,
    val sunrise: Long,
    val sunset: Long
)

@Serializable
data class Coord(
    val lat: Double,
    val lon: Double
)

@Serializable
data class WeatherListModel(
    val dt: Long,
    val main: Main,
    val weather: List<WeatherModel>,
    val clouds: CloudsModel,
    val wind: WindModel,
    val visibility: Int,
    val pop: Double,
    val sys: Sys,
    val dt_txt: String
)

@Serializable
data class Main(
    val temp: Double,
    val feels_like: Double,
    val temp_min: Double,
    val temp_max: Double,
    val pressure: Int,
    val sea_level: Int,
    val grnd_level: Int,
    val humidity: Int,
    val temp_kf: Double
)

@Serializable
data class WeatherModel(
    val id: Int,
    val main: String,
    val description: String,
    val icon: String
)

@Serializable
data class CloudsModel(
    val all: Int
)

@Serializable
data class WindModel(
    val speed: Double,
    val deg: Int,
    val gust: Double
)

@Serializable
data class Sys(
    val pod: String
)

// Sample data
object SampleWeatherData {
    val weatherListResponse = WeatherListResponse(
        cod = "200",
        message = 0,
        cnt = 2,
        list = listOf(
            WeatherListModel(
                dt = 1760616000,
                main = Main(
                    temp = 286.13,
                    feels_like = 285.29,
                    temp_min = 285.78,
                    temp_max = 286.13,
                    pressure = 1020,
                    sea_level = 1020,
                    grnd_level = 952,
                    humidity = 69,
                    temp_kf = 0.35
                ),
                weather = listOf(
                    WeatherModel(
                        id = 802,
                        main = "Clouds",
                        description = "scattered clouds",
                        icon = "03d"
                    )
                ),
                clouds = CloudsModel(all = 29),
                wind = WindModel(
                    speed = 3.27,
                    deg = 38,
                    gust = 3.76
                ),
                visibility = 10000,
                pop = 0.0,
                sys = Sys(pod = "d"),
                dt_txt = "2025-10-16 12:00:00"
            ),
            WeatherListModel(
                dt = 1760626800,
                main = Main(
                    temp = 283.82,
                    feels_like = 282.56,
                    temp_min = 282.58,
                    temp_max = 283.82,
                    pressure = 1019,
                    sea_level = 1019,
                    grnd_level = 951,
                    humidity = 62,
                    temp_kf = 1.24
                ),
                weather = listOf(
                    WeatherModel(
                        id = 801,
                        main = "Clouds",
                        description = "few clouds",
                        icon = "02d"
                    )
                ),
                clouds = CloudsModel(all = 21),
                wind = WindModel(
                    speed = 2.96,
                    deg = 38,
                    gust = 3.58
                ),
                visibility = 10000,
                pop = 0.0,
                sys = Sys(pod = "d"),
                dt_txt = "2025-10-16 15:00:00"
            )
        ),
        city = City(
            id = 3163858,
            name = "Zocca",
            coord = Coord(
                lat = 44.34,
                lon = 10.99
            ),
            country = "IT",
            population = 4593,
            timezone = 7200,
            sunrise = 1760592721,
            sunset = 1760632249
        )
    )
}

