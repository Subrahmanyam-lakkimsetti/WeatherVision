package com.example.weathervision.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weathervision.data.remote.dto.WeatherResponse
import com.example.weathervision.data.repository.WeatherRepository
import kotlinx.coroutines.launch

class WeatherViewModel : ViewModel() {

    private val repository = WeatherRepository()

    private val _weather = MutableLiveData<WeatherResponse?>()
    val weather: LiveData<WeatherResponse> = _weather as LiveData<WeatherResponse>

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadWeather(latitude: Double, longitude: Double) {
        _isLoading.value = true
        _error.value = null

        viewModelScope.launch {
            try {
                val response = repository.fetchWeather(latitude, longitude)

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        _weather.value = body
                    } else {
                        _error.value = "Empty response from server"
                    }
                } else {
                    _error.value = "Server error: ${response.code()} ${response.message()}"
                }

            } catch (e: java.net.UnknownHostException) {
                _error.value = "No internet connection"
            } catch (e: java.net.SocketTimeoutException) {
                _error.value = "Request timed out"
            } catch (e: Exception) {
                _error.value = "Something went wrong: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}