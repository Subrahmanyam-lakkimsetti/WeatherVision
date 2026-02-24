package com.example.weathervision.data.repository

import com.example.weathervision.data.remote.network.RetrofitInstance

class WeatherRepository {

    suspend fun fetchWeather(latitude: Double, longitude: Double) =
        RetrofitInstance.api.getWeather(latitude, longitude)
}