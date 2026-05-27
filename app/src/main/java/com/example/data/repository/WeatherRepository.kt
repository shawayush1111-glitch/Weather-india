package com.example.data.repository

import com.example.data.local.CachedWeatherEntity
import com.example.data.local.SavedLocationEntity
import com.example.data.local.WeatherAlertEntity
import com.example.data.local.WeatherDao
import com.example.data.model.*
import com.example.data.remote.RetrofitClient
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.text.SimpleDateFormat
import java.util.*

class WeatherRepository(private val weatherDao: WeatherDao) {

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    // Moshi parameter adapters for serializing Lists to JSON strings inside the cache
    private val dailyListAdapterType = Types.newParameterizedType(List::class.java, DailyForecastItem::class.java)
    private val hourlyListAdapterType = Types.newParameterizedType(List::class.java, HourlyForecastItem::class.java)

    private val dailyAdapter = moshi.adapter<List<DailyForecastItem>>(dailyListAdapterType)
    private val hourlyAdapter = moshi.adapter<List<HourlyForecastItem>>(hourlyListAdapterType)

    // --- Saved Locations ---
    val allSavedLocations: Flow<List<SavedLocationEntity>> = weatherDao.getAllSavedLocations()

    suspend fun insertLocation(location: SavedLocationEntity) {
        weatherDao.insertLocation(location)
    }

    suspend fun deleteLocation(locationId: String) {
        weatherDao.deleteLocation(locationId)
        weatherDao.deleteCachedWeather(locationId)
    }

    // --- Custom Location Alerts ---
    val allAlerts: Flow<List<WeatherAlertEntity>> = weatherDao.getAllAlerts()

    fun getAlertsForLocation(locationId: String): Flow<List<WeatherAlertEntity>> {
        return weatherDao.getAlertsForLocation(locationId)
    }

    suspend fun insertAlert(alert: WeatherAlertEntity) {
        weatherDao.insertAlert(alert)
    }

    suspend fun deleteAlert(alertId: Int) {
        weatherDao.deleteAlert(alertId)
    }

    suspend fun updateAlertStatus(alertId: Int, isActive: Boolean) {
        weatherDao.updateAlertStatus(alertId, isActive)
    }

    // --- Search Locations (Geocoding API) ---
    suspend fun searchLocation(query: String): List<SavedLocationEntity> {
        return try {
            val response = RetrofitClient.geocodingService.searchLocation(query)
            val results = response.results
            if (results.isNullOrEmpty()) return emptyList()

            // Map standard geocoding results to SavedLocationEntities, filtering or marking India priorities
            results
                .filter { it.country?.equals("India", ignoreCase = true) == true }
                .map { result ->
                    SavedLocationEntity(
                        id = "geo_${result.latitude}_${result.longitude}".replace(".", "_"),
                        name = result.name,
                        state = result.admin1 ?: "India",
                        latitude = result.latitude,
                        longitude = result.longitude,
                        isDefault = false,
                        isUserAdded = true
                    )
                }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // --- Get Weather (Instant Cache + Background Network Refresh) ---
    fun getWeather(
        locationId: String,
        latitude: Double,
        longitude: Double,
        locationName: String,
        state: String
    ): Flow<Result<WeatherInfo>> = flow {
        // Step 1: Query and emit cached weather if available (Minimal Latency)
        val cached = weatherDao.getCachedWeather(locationId)
        if (cached != null) {
            try {
                val dailyForecast = dailyAdapter.fromJson(cached.forecastJson) ?: emptyList()
                val hourlyForecast = hourlyAdapter.fromJson(cached.hourlyJson) ?: emptyList()

                val info = WeatherInfo(
                    locationId = locationId,
                    locationName = locationName,
                    state = state,
                    current = CurrentWeather(
                        time = "Cached ${formatEpoch(cached.lastUpdated)}",
                        temperature = cached.currentTemp,
                        humidity = cached.humidity,
                        apparentTemperature = cached.apparentTemp,
                        isDay = true, // Default placeholder
                        precipitation = 0.0,
                        weatherCode = cached.weatherCode,
                        windSpeed = cached.windSpeed,
                        uvIndex = cached.uvIndex,
                        precipitationProb = cached.precipitationProb
                    ),
                    dailyForecast = dailyForecast,
                    hourlyForecast = hourlyForecast,
                    lastUpdated = cached.lastUpdated
                )
                emit(Result.success(info))
            } catch (e: Exception) {
                // If parsing cache fails, continue to make network call
                e.printStackTrace()
            }
        }

        // Step 2: Query Live Forecast from Web
        try {
            val response = RetrofitClient.weatherService.getForecast(latitude, longitude)
            val currentResponse = response.current
            val dailyResponse = response.daily
            val hourlyResponse = response.hourly

            if (currentResponse != null && dailyResponse != null && hourlyResponse != null) {
                // Process hourly forecast (grab first 24 hours)
                val hourlyCount = hourlyResponse.time.size.coerceAtMost(24)
                val hourlyItems = ArrayList<HourlyForecastItem>()
                for (i in 0 until hourlyCount) {
                    val rawTime = hourlyResponse.time[i]
                    val timeLabel = formatHourlyTime(rawTime)
                    val rawHour = parseHour(rawTime)
                    hourlyItems.add(
                        HourlyForecastItem(
                            timeLabel = timeLabel,
                            temp = hourlyResponse.temperatures[i],
                            rawHour = rawHour,
                            apparentTemp = hourlyResponse.apparentTemperatures[i],
                            weatherCode = hourlyResponse.weatherCodes[i],
                            precipitationProb = hourlyResponse.precipitationProbabilities[i],
                            windSpeed = hourlyResponse.windSpeeds[i]
                        )
                    )
                }

                // Process daily forecast (grab 7 days)
                val dailyCount = dailyResponse.time.size.coerceAtMost(7)
                val dailyItems = ArrayList<DailyForecastItem>()
                for (i in 0 until dailyCount) {
                    val rawTime = dailyResponse.time[i]
                    val dateLabel = formatDailyDate(rawTime)
                    dailyItems.add(
                        DailyForecastItem(
                            date = dateLabel,
                            weatherCode = dailyResponse.weatherCodes[i],
                            tempMax = dailyResponse.temperaturesMax[i],
                            tempMin = dailyResponse.temperaturesMin[i],
                            apparentMax = dailyResponse.apparentTemperaturesMax[i],
                            apparentMin = dailyResponse.apparentTemperaturesMin[i],
                            uvMax = dailyResponse.uvIndexesMax?.getOrNull(i) ?: 0.0,
                            precipitationProbMax = dailyResponse.precipitationProbabilitiesMax?.getOrNull(i) ?: 0.0
                        )
                    )
                }

                // Get average UV or current hour precipitation probability
                val currUv = hourlyResponse.uvIndexes?.getOrNull(0) ?: 0.0
                val currPrecipProb = hourlyResponse.precipitationProbabilities[0]

                val liveInfo = WeatherInfo(
                    locationId = locationId,
                    locationName = locationName,
                    state = state,
                    current = CurrentWeather(
                        time = "Live Updated",
                        temperature = currentResponse.temperature,
                        humidity = currentResponse.humidity,
                        apparentTemperature = currentResponse.apparentTemperature,
                        isDay = currentResponse.isDay == 1,
                        precipitation = currentResponse.precipitation,
                        weatherCode = currentResponse.weatherCode,
                        windSpeed = currentResponse.windSpeed,
                        uvIndex = currUv,
                        precipitationProb = currPrecipProb
                    ),
                    dailyForecast = dailyItems,
                    hourlyForecast = hourlyItems,
                    lastUpdated = System.currentTimeMillis()
                )

                // Step 3: Parse and insert cache in DB
                val cachedEntity = CachedWeatherEntity(
                    locationId = locationId,
                    currentTemp = liveInfo.current.temperature,
                    weatherCode = liveInfo.current.weatherCode,
                    apparentTemp = liveInfo.current.apparentTemperature,
                    humidity = liveInfo.current.humidity,
                    windSpeed = liveInfo.current.windSpeed,
                    uvIndex = liveInfo.current.uvIndex,
                    precipitationProb = liveInfo.current.precipitationProb,
                    forecastJson = dailyAdapter.toJson(dailyItems),
                    hourlyJson = hourlyAdapter.toJson(hourlyItems),
                    lastUpdated = liveInfo.lastUpdated
                )
                weatherDao.insertCachedWeather(cachedEntity)

                // Emit live parsed result
                emit(Result.success(liveInfo))
            } else {
                if (cached == null) {
                    emit(Result.failure(Exception("Could not fetch server weather.")))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // If network failed and we had no cache, emit failure. Otherwise, cache is already emitted.
            if (cached == null) {
                emit(Result.failure(e))
            }
        }
    }.flowOn(Dispatchers.IO)

    // --- Helper Formatting Utilities ---

    private fun formatEpoch(epoch: Long): String {
        val date = Date(epoch)
        val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
        return sdf.format(date)
    }

    private fun parseHour(rawTime: String): Int {
        return try {
            // "2026-05-26T10:00" -> extract "10"
            val timePart = rawTime.substringAfter('T')
            timePart.substringBefore(':').toInt()
        } catch (e: Exception) {
            12
        }
    }

    private fun formatHourlyTime(rawTime: String): String {
        return try {
            val sdfInput = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.getDefault())
            val date = sdfInput.parse(rawTime) ?: return rawTime
            val sdfOutput = SimpleDateFormat("h a", Locale.getDefault())
            sdfOutput.format(date)
        } catch (e: Exception) {
            rawTime
        }
    }

    private fun formatDailyDate(rawTime: String): String {
        return try {
            val sdfInput = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = sdfInput.parse(rawTime) ?: return rawTime
            val sdfOutput = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
            sdfOutput.format(date)
        } catch (e: Exception) {
            rawTime
        }
    }
}
