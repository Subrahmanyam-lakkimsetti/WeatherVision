package com.example.weathervision.ui.home

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.weathervision.databinding.ActivityHomeBinding
import com.example.weathervision.viewModel.WeatherViewModel
import java.text.SimpleDateFormat
import java.util.*

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private val viewModel: WeatherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                        View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                )

        hideAllViews()

        observeWeather()
        viewModel.loadWeather(30.5352, 76.7010)
    }


    private fun hideAllViews() {
        listOf(
            binding.tvLocation,
            binding.tvWeatherEmoji,
            binding.tvTemperature,
            binding.tvCondition,
            binding.tvHighLow,
            binding.tvHumidity,
            binding.tvFeelsLike,
            binding.tvRainChance,
            binding.tvUvIndex,
            binding.tvSunrise,
            binding.tvSunset,
            binding.tvLastUpdated,
            binding.tvWind,
            binding.tvWindDir,
            binding.ivWindArrow
        ).forEach { view ->
            view.alpha = 0f
            view.translationY = 40f
        }
    }


    private fun runEntranceAnimation() {
        val views = listOf(
            binding.tvLocation,        // 0ms
            binding.tvWeatherEmoji,    // 100ms
            binding.tvTemperature,     // 200ms
            binding.tvCondition,       // 320ms
            binding.tvHighLow,         // 420ms
            binding.tvWind,            // 520ms
            binding.tvWindDir,         // 580ms
            binding.ivWindArrow,       // 620ms
            binding.tvHumidity,        // 700ms
            binding.tvFeelsLike,       // 760ms
            binding.tvRainChance,      // 820ms
            binding.tvUvIndex,         // 880ms
            binding.tvSunrise,         // 960ms
            binding.tvSunset,          // 1000ms
            binding.tvLastUpdated      // 1080ms
        )

        val delays = listOf(
            0L, 100L, 200L, 320L, 420L,
            520L, 580L, 620L,
            700L, 760L, 820L, 880L,
            960L, 1000L, 1080L
        )

        views.forEachIndexed { index, view ->
            view.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(500)
                .setStartDelay(delays[index])
                .setInterpolator(OvershootInterpolator(0.7f))
                .start()
        }
    }

    @SuppressLint("SetTextI18n")
    private fun observeWeather() {
        viewModel.isLoading.observe(this) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { error ->
            if (error != null) {
                binding.tvError.visibility = View.VISIBLE
                binding.tvError.text = "⚠️ $error"
                binding.weatherCard.visibility = View.GONE
            }
        }

        viewModel.weather.observe(this) { weather ->
            val current = weather.current_weather
            val hourly  = weather.hourly
            val daily   = weather.daily

            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            binding.animatedSky.setDaytime(hour in 6..18)

            binding.tvTemperature.text  = "${current.temperature.toInt()}°"
            binding.tvCondition.text    = getConditionText(current.weathercode)
            binding.tvWeatherEmoji.text = getConditionEmoji(current.weathercode)
            binding.tvWind.text         = "${current.windspeed.toInt()} km/h"
            binding.tvWindDir.text      = "${current.winddirection.toInt()}°"

            binding.ivWindArrow.animate()
                .rotation(current.winddirection.toFloat())
                .setDuration(800)
                .setInterpolator(OvershootInterpolator())
                .start()

            hourly?.let {
                binding.tvHumidity.text   = "${it.relativehumidity_2m.getOrNull(hour) ?: "--"}%"
                binding.tvFeelsLike.text  = "${it.apparent_temperature.getOrNull(hour)?.toInt() ?: "--"}°"
                binding.tvRainChance.text = "${it.precipitation_probability.getOrNull(hour) ?: "--"}%"
                binding.tvUvIndex.text    = "${it.uv_index.getOrNull(hour)?.toInt() ?: "--"}"
            }

            daily?.let {
                binding.tvHighLow.text = "↑${it.temperature_2m_max.getOrNull(0)?.toInt() ?: "--"}°   ↓${it.temperature_2m_min.getOrNull(0)?.toInt() ?: "--"}°"
                binding.tvSunrise.text = "🌅 ${it.sunrise.getOrNull(0)?.takeLast(5) ?: "--"}"
                binding.tvSunset.text  = "🌇 ${it.sunset.getOrNull(0)?.takeLast(5) ?: "--"}"
            }

            val fmt = SimpleDateFormat("hh:mm a", Locale.getDefault())
            binding.tvLastUpdated.text = "Updated: ${fmt.format(Date())}"

            binding.tvError.visibility = View.GONE


            revealWeatherCard {
                runEntranceAnimation()
            }
        }
    }


    private fun revealWeatherCard(onComplete: () -> Unit) {
        binding.weatherCard.apply {
            alpha = 0f
            translationY = 60f
            visibility = View.VISIBLE
            animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(400)
                .setInterpolator(AccelerateDecelerateInterpolator())
                .withEndAction { onComplete() }
                .start()
        }
    }

    private fun getConditionText(code: Int): String = when (code) {
        0 -> "Clear Sky"
        1, 2, 3 -> "Partly Cloudy"
        45, 48 -> "Foggy"
        51, 53, 55 -> "Drizzle"
        61, 63, 65 -> "Rain"
        71, 73, 75 -> "Snow"
        80, 81, 82 -> "Rain Showers"
        95 -> "Thunderstorm"
        else -> "Mixed Weather"
    }

    private fun getConditionEmoji(code: Int): String = when (code) {
        0 -> "☀️"
        1, 2, 3 -> "⛅"
        45, 48 -> "🌫️"
        51, 53, 55 -> "🌦️"
        61, 63, 65 -> "🌧️"
        71, 73, 75 -> "❄️"
        80, 81, 82 -> "🌩️"
        95 -> "⛈️"
        else -> "🌡️"
    }
}