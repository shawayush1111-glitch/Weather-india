package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherDao {

    // --- Saved Locations ---
    @Query("SELECT * FROM saved_locations ORDER BY isDefault DESC, name ASC")
    fun getAllSavedLocations(): Flow<List<SavedLocationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocation(location: SavedLocationEntity)

    @Query("DELETE FROM saved_locations WHERE id = :locationId")
    suspend fun deleteLocation(locationId: String)

    @Query("SELECT COUNT(*) FROM saved_locations")
    suspend fun getLocationCount(): Int

    // --- Custom Location Alerts ---
    @Query("SELECT * FROM weather_alerts ORDER BY createdAt DESC")
    fun getAllAlerts(): Flow<List<WeatherAlertEntity>>

    @Query("SELECT * FROM weather_alerts WHERE locationId = :locationId")
    fun getAlertsForLocation(locationId: String): Flow<List<WeatherAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: WeatherAlertEntity)

    @Query("DELETE FROM weather_alerts WHERE id = :alertId")
    suspend fun deleteAlert(alertId: Int)

    @Query("UPDATE weather_alerts SET isActive = :isActive WHERE id = :alertId")
    suspend fun updateAlertStatus(alertId: Int, isActive: Boolean)

    // --- Cached Weather (Minimal Latency UI) ---
    @Query("SELECT * FROM cached_weather WHERE locationId = :locationId")
    suspend fun getCachedWeather(locationId: String): CachedWeatherEntity?

    @Query("SELECT * FROM cached_weather")
    fun getAllCachedWeather(): Flow<List<CachedWeatherEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedWeather(cached: CachedWeatherEntity)

    @Query("DELETE FROM cached_weather WHERE locationId = :locationId")
    suspend fun deleteCachedWeather(locationId: String)
}
