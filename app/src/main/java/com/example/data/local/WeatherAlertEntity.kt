package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather_alerts")
data class WeatherAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val locationId: String,
    val locationName: String,
    val alertType: String, // "TEMP_HOT" (> X), "TEMP_COLD" (< X), "RAIN" (> X%), "UV" (> X), "WIND" (> X km/h)
    val thresholdValue: Double,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
