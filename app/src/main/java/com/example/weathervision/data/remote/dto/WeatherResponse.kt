package com.example.weathervision.data.remote.dto

data class WeatherResponse(
    val current_weather: CurrentWeather,
    val hourly: HourlyData?,
    val daily: DailyData?
)

data class CurrentWeather(
    val temperature: Double,
    val windspeed: Double,
    val winddirection: Double,
    val weathercode: Int,
    val time: String
)

data class HourlyData(
    val time: List<String>,
    val relativehumidity_2m: List<Int>,
    val apparent_temperature: List<Double>,
    val precipitation_probability: List<Int>,
    val uv_index: List<Double>
)

data class DailyData(
    val sunrise: List<String>,
    val sunset: List<String>,
    val temperature_2m_max: List<Double>,
    val temperature_2m_min: List<Double>
)