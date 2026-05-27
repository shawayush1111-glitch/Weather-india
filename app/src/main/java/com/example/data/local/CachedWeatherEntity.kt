package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_weather")
data class CachedWeatherEntity(
    @PrimaryKey val locationId: String,
    val currentTemp: Double,
    val weatherCode: Int,
    val apparentTemp: Double,
    val humidity: Double,
    val windSpeed: Double,
    val uvIndex: Double,
    val precipitationProb: Double,
    val forecastJson: String,  // JSON serialized 7-day forecast
    val hourlyJson: String,    // JSON serialized 24-hour hourly forecast
    val lastUpdated: Long = System.currentTimeMillis()
)
