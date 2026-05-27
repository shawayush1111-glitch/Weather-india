package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ForecastResponse(
    val latitude: Double,
    val longitude: Double,
    val current: CurrentResponse?,
    val hourly: HourlyResponse?,
    val daily: DailyResponse?
)

@JsonClass(generateAdapter = true)
data class CurrentResponse(
    val time: String,
    @Json(name = "temperature_2m") val temperature: Double,
    @Json(name = "relative_humidity_2m") val humidity: Double,
    @Json(name = "apparent_temperature") val apparentTemperature: Double,
    @Json(name = "is_day") val isDay: Int,
    val precipitation: Double,
    @Json(name = "weather_code") val weatherCode: Int,
    @Json(name = "wind_speed_10m") val windSpeed: Double
)

@JsonClass(generateAdapter = true)
data class HourlyResponse(
    val time: List<String>,
    @Json(name = "temperature_2m") val temperatures: List<Double>,
    @Json(name = "apparent_temperature") val apparentTemperatures: List<Double>,
    @Json(name = "precipitation_probability") val precipitationProbabilities: List<Double>,
    @Json(name = "weather_code") val weatherCodes: List<Int>,
    @Json(name = "wind_speed_10m") val windSpeeds: List<Double>,
    @Json(name = "uv_index") val uvIndexes: List<Double>?
)

@JsonClass(generateAdapter = true)
data class DailyResponse(
    val time: List<String>,
    @Json(name = "weather_code") val weatherCodes: List<Int>,
    @Json(name = "temperature_2m_max") val temperaturesMax: List<Double>,
    @Json(name = "temperature_2m_min") val temperaturesMin: List<Double>,
    @Json(name = "apparent_temperature_max") val apparentTemperaturesMax: List<Double>,
    @Json(name = "apparent_temperature_min") val apparentTemperaturesMin: List<Double>,
    @Json(name = "uv_index_max") val uvIndexesMax: List<Double>?,
    @Json(name = "precipitation_probability_max") val precipitationProbabilitiesMax: List<Double>?
)

// --- Domain Models ---

data class WeatherInfo(
    val locationId: String,
    val locationName: String,
    val state: String,
    val current: CurrentWeather,
    val dailyForecast: List<DailyForecastItem>,
    val hourlyForecast: List<HourlyForecastItem>,
    val lastUpdated: Long = System.currentTimeMillis()
)

data class CurrentWeather(
    val time: String,
    val temperature: Double,
    val humidity: Double,
    val apparentTemperature: Double,
    val isDay: Boolean,
    val precipitation: Double,
    val weatherCode: Int,
    val windSpeed: Double,
    val uvIndex: Double = 0.0,
    val precipitationProb: Double = 0.0
)

@JsonClass(generateAdapter = true)
data class DailyForecastItem(
    val date: String, // e.g. "Monday, May 26"
    val weatherCode: Int,
    val tempMax: Double,
    val tempMin: Double,
    val apparentMax: Double,
    val apparentMin: Double,
    val uvMax: Double,
    val precipitationProbMax: Double
)

@JsonClass(generateAdapter = true)
data class HourlyForecastItem(
    val timeLabel: String, // e.g. "10:00 AM" or "22:00"
    val temp: Double,
    val rawHour: Int,
    val apparentTemp: Double,
    val weatherCode: Int,
    val precipitationProb: Double,
    val windSpeed: Double
)

// --- Weather Code Interpretation ---

enum class WeatherCategory {
    CLEAR, PARTLY_CLOUDY, FOGGY, DRIZZLE, RAIN, SNOW, STORM, UNKNOWN
}

object WeatherInterpreter {
    fun getCategory(code: Int): WeatherCategory {
        return when (code) {
            0 -> WeatherCategory.CLEAR
            1, 2, 3 -> WeatherCategory.PARTLY_CLOUDY
            45, 48 -> WeatherCategory.FOGGY
            51, 53, 55, 56, 57 -> WeatherCategory.DRIZZLE
            61, 63, 65, 66, 67, 80, 81, 82 -> WeatherCategory.RAIN
            71, 73, 75, 77, 85, 86 -> WeatherCategory.SNOW
            95, 96, 99 -> WeatherCategory.STORM
            else -> WeatherCategory.UNKNOWN
        }
    }

    fun getDescription(code: Int): String {
        return when (code) {
            0 -> "Clear Sky"
            1 -> "Mainly Clear"
            2 -> "Partly Cloudy"
            3 -> "Overcast"
            45 -> "Fog"
            48 -> "Depositing Rime Fog"
            51 -> "Light Drizzle"
            53 -> "Moderate Drizzle"
            55 -> "Dense Drizzle"
            56 -> "Light Freezing Drizzle"
            57 -> "Dense Freezing Drizzle"
            61 -> "Slight Rain"
            63 -> "Moderate Rain"
            65 -> "Heavy Rain"
            66 -> "Light Freezing Rain"
            67 -> "Heavy Freezing Rain"
            71 -> "Slight Snow Fall"
            73 -> "Moderate Snow Fall"
            75 -> "Heavy Snow Fall"
            77 -> "Snow Grains"
            80 -> "Slight Rain Showers"
            81 -> "Moderate Rain Showers"
            82 -> "Violent Rain Showers"
            85 -> "Slight Snow Showers"
            86 -> "Heavy Snow Showers"
            95 -> "Thunderstorm"
            96 -> "Thunderstorm with Slight Hail"
            99 -> "Thunderstorm with Heavy Hail"
            else -> "Unknown Weather"
        }
    }
}
