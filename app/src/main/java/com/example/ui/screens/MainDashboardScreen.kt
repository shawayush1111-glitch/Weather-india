package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.SavedLocationEntity
import com.example.data.local.WeatherAlertEntity
import com.example.data.model.*
import com.example.ui.TriggeredAlertState
import com.example.ui.WeatherUiState
import com.example.ui.WeatherViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.WeatherAnimationCanvas

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainDashboardScreen(
    viewModel: WeatherViewModel,
    modifier: Modifier = Modifier
) {
    val savedLocations by viewModel.savedLocations.collectAsStateWithLifecycle()
    val activeLocation by viewModel.activeLocation.collectAsStateWithLifecycle()
    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val allAlerts by viewModel.allAlerts.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()

    var showAlertDialog by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF080C14)) // Elegant dark obsidian canvas
            .drawBehind {
                // Draw neon radial glowing blobs underneath the frosted glass layers
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x3300E5FF), Color(0x0000E5FF)),
                        center = Offset(size.width * 0.9f, size.height * 0.15f),
                        radius = size.width * 0.9f
                    ),
                    radius = size.width * 0.9f,
                    center = Offset(size.width * 0.9f, size.height * 0.15f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x287C4DFF), Color(0x007C4DFF)),
                        center = Offset(size.width * 0.1f, size.height * 0.75f),
                        radius = size.width * 0.9f
                    ),
                    radius = size.width * 0.9f,
                    center = Offset(size.width * 0.1f, size.height * 0.75f)
                )
            }
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // --- Header Title with Global Indicator ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "METEO GLASS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.4.sp,
                        color = Color(0xFF00E5FF)
                    )
                    Text(
                        text = "Weather India",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Light,
                        color = Color.White
                    )
                }

                // Alerts Indicator Button
                IconButton(
                    onClick = { showAlertDialog = true },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x15FFFFFF))
                        .testTag("alerts_panel_button")
                ) {
                    val alertCount = allAlerts.filter { it.isActive }.size
                    Box {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Alerts Center",
                            tint = if (alertCount > 0) Color(0xFFFFEA00) else Color.White
                        )
                        if (alertCount > 0) {
                            Badge(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 4.dp, y = (-4).dp),
                                containerColor = Color.Red,
                                contentColor = Color.White
                            ) {
                                Text("$alertCount", fontSize = 8.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // --- Geocoding Search Bar ---
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 14.dp,
                borderWidth = 1.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color(0xB3FFFFFF),
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search any city in India...",
                                color = Color(0x66FFFFFF),
                                fontSize = 15.sp
                            )
                        }
                        androidx.compose.foundation.text.BasicTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.onSearchQueryChange(it) },
                            textStyle = androidx.compose.ui.text.TextStyle(
                                color = Color.White,
                                fontSize = 15.sp
                            ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Search
                            ),
                            keyboardActions = KeyboardActions(onSearch = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                            }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("city_search_input")
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { viewModel.onSearchQueryChange("") },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // --- Inside-Screen Search Results Board ---
            AnimatedVisibility(
                visible = searchQuery.isNotEmpty() && (searchResults.isNotEmpty() || isSearching),
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp)
                        .padding(bottom = 12.dp),
                    cornerRadius = 16.dp
                ) {
                    if (isSearching) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = Color(0xFF00E5FF),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    } else if (searchResults.isEmpty()) {
                        Text(
                            text = "No Indian locations found. Try checking the spelling.",
                            color = Color(0xB3FFFFFF),
                            fontSize = 14.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    } else {
                        LazyColumn {
                            items(searchResults) { result ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.selectAndSaveSearchResult(result)
                                            focusManager.clearFocus()
                                            keyboardController?.hide()
                                        }
                                        .padding(vertical = 12.dp, horizontal = 12.dp)
                                        .testTag("search_result_item_${result.name.lowercase()}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Place,
                                        contentDescription = "Pin",
                                        tint = Color(0xFF00E5FF),
                                        modifier = Modifier.padding(end = 12.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = result.name,
                                            fontWeight = FontWeight.Normal,
                                            color = Color.White,
                                            fontSize = 16.sp
                                        )
                                        Text(
                                            text = result.state,
                                            color = Color(0x99FFFFFF),
                                            fontSize = 12.sp
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Save",
                                        tint = Color.Green
                                    )
                                }
                                Divider(color = Color(0x12FFFFFF))
                            }
                        }
                    }
                }
            }

            // --- Saved Locations Horizontal List ---
            AnimatedVisibility(visible = savedLocations.isNotEmpty() && searchQuery.isEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(savedLocations) { loc ->
                        val isSelected = activeLocation?.id == loc.id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(30.dp))
                                .background(
                                    if (isSelected) Color(0x3800E5FF) else Color(0x0CFFFFFF)
                                )
                                .clickable { viewModel.selectLocation(loc) }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                                .testTag("city_chip_${loc.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = loc.name,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isSelected) Color(0xFFE0FFFF) else Color(0xB3FFFFFF)
                                )
                                if (!loc.isDefault && isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Remove location",
                                        tint = Color(0xCCE74C3C),
                                        modifier = Modifier
                                            .size(15.dp)
                                            .clickable { viewModel.deleteSavedLocation(loc.id) }
                                            .testTag("delete_city_${loc.id}")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // --- Scrollable Detailed Weather Content ---
            Box(modifier = Modifier.weight(1f)) {
                when (val state = weatherState) {
                    is WeatherUiState.Idle -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Initialize by searching your city", color = Color.White)
                        }
                    }

                    is WeatherUiState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = Color(0xFF00E5FF))
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    "Fetching live forecasts...",
                                    color = Color(0xB3FFFFFF),
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }

                    is WeatherUiState.Success -> {
                        val weatherInfo = state.weatherInfo
                        val activeTriggers = viewModel.getActiveTriggers(weatherInfo)

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            // 1. --- Custom Alerts Warning Card (Visible only when triggered) ---
                            if (activeTriggers.isNotEmpty()) {
                                item {
                                    ActiveAlertsBanner(activeTriggers)
                                }
                            }

                            // 2. --- Current Live Weather Main Glass Card ---
                            item {
                                MainLiveWeatherCard(weatherInfo)
                            }

                            // 3. --- 24h Hourly Forecast Scroll ---
                            item {
                                HourlyForecastSection(weatherInfo.hourlyForecast)
                            }

                            // 4. --- Metrics Grid ---
                            item {
                                WeatherMetricsGrid(weatherInfo.current)
                            }

                            // 5. --- 7-Day Forecast Section ---
                            item {
                                SevenDayForecastSection(weatherInfo.dailyForecast)
                            }
                        }
                    }

                    is WeatherUiState.Error -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Error",
                                    tint = Color.Red,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = state.message,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = { viewModel.refreshWeather() },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF))
                                ) {
                                    Text("Retry Connection", color = Color.Black)
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Alerts Configuration Dialog Overlay ---
        if (showAlertDialog && activeLocation != null) {
            CustomAlertsManagerDialog(
                viewModel = viewModel,
                activeCity = activeLocation!!,
                allAlertsForCity = allAlerts.filter { it.locationId == activeLocation!!.id },
                onDismiss = { showAlertDialog = false }
            )
        }
    }
}

// --- Active Triggered Alerts UI Card ---
@Composable
fun ActiveAlertsBanner(triggers: List<TriggeredAlertState>) {
    val duration = 800
    val transition = rememberInfiniteTransition(label = "pulse_glow")
    val alphaAnim by transition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(duration, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_alerts_banner"),
        shape = RoundedCornerShape(16.dp),
        color = Color(0x28FF1744),
        border = BorderStroke(1.dp, Color(0x66FF1744))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Triggered Alert",
                    tint = Color(0xFFFF5252).copy(alpha = alphaAnim)
                )
                Text(
                    text = "CRITICAL WEATHER ALERTS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF5252),
                    letterSpacing = 1.2.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            triggers.forEach { t ->
                val desc = when (t.alert.alertType) {
                    "TEMP_HOT" -> "Temperature (${t.currentValueLabel}) is higher than your set limit of ${t.alert.thresholdValue}°C"
                    "TEMP_COLD" -> "Extreme Cold: Temp matches ${t.currentValueLabel}, lower than your trigger limit of ${t.alert.thresholdValue}°C"
                    "RAIN" -> "Imminent Rain Warning: precipitation probability is ${t.currentValueLabel}, exceeding limit (${t.alert.thresholdValue.toInt()}%)"
                    "UV" -> "High UV Index danger: UV Index is ${t.currentValueLabel}, over safe limit of ${t.alert.thresholdValue}"
                    "WIND" -> "Gale Wind Warning: windspeed is ${t.currentValueLabel}, over threshold ${t.alert.thresholdValue} km/h"
                    else -> "We have hit custom thresholds for this city."
                }
                Text(
                    text = "• $desc",
                    color = Color.White,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}

// --- Primary Current Weather Card ---
@Composable
fun MainLiveWeatherCard(weatherInfo: WeatherInfo) {
    val category = WeatherInterpreter.getCategory(weatherInfo.current.weatherCode)

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("main_weather_card"),
        cornerRadius = 24.dp
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = "Location",
                            tint = Color(0xFF00E5FF),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = weatherInfo.locationName,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = weatherInfo.state,
                        fontSize = 14.sp,
                        color = Color(0xCCFFFFFF)
                    )
                }

                // Native High Performance Canvas Animation
                WeatherAnimationCanvas(
                    category = category,
                    isDay = weatherInfo.current.isDay,
                    modifier = Modifier.size(80.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "${weatherInfo.current.temperature.toInt()}°C",
                        fontSize = 58.sp,
                        fontWeight = FontWeight.ExtraLight,
                        color = Color.White,
                        lineHeight = 58.sp
                    )
                    Text(
                        text = "Feels like ${weatherInfo.current.apparentTemperature.toInt()}°",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Light,
                        color = Color(0xFF00E5FF)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = WeatherInterpreter.getDescription(weatherInfo.current.weatherCode),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color.White
                    )
                    Text(
                        text = weatherInfo.current.time,
                        fontSize = 11.sp,
                        color = Color(0x80FFFFFF)
                    )
                }
            }
        }
    }
}

// --- Horizontally Scrollable Hourly Timeline ---
@Composable
fun HourlyForecastSection(hourlyItems: List<HourlyForecastItem>) {
    Column {
        Text(
            text = "HOURLY TIMELINE",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0x80FFFFFF),
            letterSpacing = 1.6.sp,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
        )
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(hourlyItems) { item ->
                val hourlyCategory = WeatherInterpreter.getCategory(item.weatherCode)

                GlassCard(
                    modifier = Modifier
                        .width(72.dp)
                        .testTag("hourly_card_${item.timeLabel.lowercase().replace(" ", "_")}"),
                    cornerRadius = 16.dp,
                    borderWidth = 0.5.dp
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = item.timeLabel,
                            fontSize = 12.sp,
                            color = Color(0xB3FFFFFF)
                        )
                        // Floating canvas mini graphic
                        WeatherAnimationCanvas(
                            category = hourlyCategory,
                            modifier = Modifier.size(32.dp),
                            size = 32.dp
                        )
                        Text(
                            text = "${item.temp.toInt()}°",
                            fontSize = 15.sp,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "💧${item.precipitationProb.toInt()}%",
                            fontSize = 10.sp,
                            color = Color(0xFF00E5FF)
                        )
                    }
                }
            }
        }
    }
}

// --- Weather Metrics Grids ---
@Composable
fun WeatherMetricsGrid(current: CurrentWeather) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left Column of Metrics
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricCard("HUMIDITY", "💧 ${current.humidity.toInt()}%", "Moisture density")
            MetricCard("WIND", "💨 ${current.windSpeed.toInt()} km/h", "Slight breeze")
        }

        // Right Column of Metrics
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val uvRiskLabel = when {
                current.uvIndex < 3.0 -> "Low"
                current.uvIndex < 6.0 -> "Moderate"
                else -> "Extreme Health Alert"
            }
            MetricCard("UV INDEX", "☀️ ${current.uvIndex}", uvRiskLabel)
            MetricCard("RAIN INTENSITY", "🌧️ ${current.precipitation} mm", "Precipitation")
        }
    }
}

@Composable
fun MetricCard(title: String, value: String, explanation: String) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        borderWidth = 0.5.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0x99FFFFFF), letterSpacing = 1.0.sp)
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Light, color = Color.White)
            Text(explanation, fontSize = 11.sp, color = Color(0x66FFFFFF))
        }
    }
}

// --- Vertical 7-Day Forecast Layout ---
@Composable
fun SevenDayForecastSection(dailyList: List<DailyForecastItem>) {
    Column {
        Text(
            text = "DETAILED 7-DAY FORECASTS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0x80FFFFFF),
            letterSpacing = 1.6.sp,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
        )

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 20.dp
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                dailyList.forEachIndexed { index, day ->
                    val dayCategory = WeatherInterpreter.getCategory(day.weatherCode)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                            .testTag("forecast_row_$index"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Date Details
                        Text(
                            text = day.date,
                            fontSize = 14.sp,
                            color = Color.White,
                            modifier = Modifier.width(96.dp)
                        )

                        // Visual Weather Micro-Canvas element
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            WeatherAnimationCanvas(
                                category = dayCategory,
                                modifier = Modifier.size(24.dp),
                                size = 24.dp
                            )
                            Text(
                                text = WeatherInterpreter.getDescription(day.weatherCode),
                                fontSize = 12.sp,
                                color = Color(0xB3FFFFFF),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Low-High Thermometer Details
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${day.tempMin.toInt()}°",
                                fontSize = 14.sp,
                                color = Color(0x80FFFFFF)
                            )
                            // Customized temperature gradient slider slot block
                            Box(
                                modifier = Modifier
                                    .width(42.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(Color(0xFF00E5FF), Color(0xFFFF9100))
                                        )
                                    )
                            )
                            Text(
                                text = "${day.tempMax.toInt()}°",
                                fontSize = 14.sp,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (index < dailyList.size - 1) {
                        Divider(color = Color(0x0CFFFFFF))
                    }
                }
            }
        }
    }
}

// --- Alerts Engine Setup Dialog ---
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomAlertsManagerDialog(
    viewModel: WeatherViewModel,
    activeCity: SavedLocationEntity,
    allAlertsForCity: List<WeatherAlertEntity>,
    onDismiss: () -> Unit
) {
    var selectedType by remember { mutableStateOf("TEMP_HOT") }
    var scaleValue by remember { mutableStateOf(35f) }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .testTag("alerts_dialog_overlay"),
            cornerRadius = 24.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Details
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "CUSTOM ALERTS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00E5FF),
                            letterSpacing = 1.6.sp
                        )
                        Text(
                            text = activeCity.name,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Light,
                            color = Color.White
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Divider(color = Color(0x1AFFFFFF))

                // Section Action: Set Alert Rule
                Text(
                    text = "CREATE NEW CUSTOM TRIGGER",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0x90FFFFFF)
                )

                // Select Alert Threshold Context
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val activeColor = Color(0xFF00E5FF)
                    val passiveColor = Color(0x18FFFFFF)

                    val itemTypes = listOf(
                        Pair("Heat Wave", "TEMP_HOT"),
                        Pair("Cold Wave", "TEMP_COLD"),
                        Pair("Rain Over", "RAIN"),
                        Pair("High UV", "UV"),
                        Pair("Storm Wind", "WIND")
                    )

                    itemTypes.forEach { item ->
                        val isSelected = selectedType == item.second
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) activeColor.copy(alpha = 0.25f) else passiveColor)
                                .clickable {
                                    selectedType = item.second
                                    // Update defaults depending on types
                                    scaleValue = when (item.second) {
                                        "TEMP_HOT" -> 35f
                                        "TEMP_COLD" -> 12f
                                        "RAIN" -> 50f
                                        "UV" -> 6f
                                        "WIND" -> 25f
                                        else -> 10f
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("alert_type_chip_${item.second.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.first,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) Color.White else Color(0xB3FFFFFF)
                            )
                        }
                    }
                }

                // Slider Form for Values
                val (rangeMin, rangeMax, suffix) = when (selectedType) {
                    "TEMP_HOT", "TEMP_COLD" -> Triple(0f, 50f, "°C")
                    "RAIN" -> Triple(0f, 100f, "% Prob")
                    "UV" -> Triple(0f, 12f, " Index")
                    "WIND" -> Triple(0f, 120f, " km/h")
                    else -> Triple(0f, 100f, "")
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Trigger Threshold", fontSize = 13.sp, color = Color(0xB3FFFFFF))
                        Text(
                            text = "${scaleValue.toInt()}$suffix",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00E5FF)
                        )
                    }
                    Slider(
                        value = scaleValue,
                        onValueChange = { scaleValue = it },
                        valueRange = rangeMin..rangeMax,
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF00E5FF),
                            activeTrackColor = Color(0xFF00E5FF),
                            inactiveTrackColor = Color(0x22FFFFFF)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("alert_slider")
                    )
                }

                Button(
                    onClick = {
                        viewModel.addCustomAlert(
                            locationId = activeCity.id,
                            locationName = activeCity.name,
                            alertType = selectedType,
                            thresholdValue = scaleValue.toDouble()
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("set_alert_submit"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF))
                ) {
                    Text("Enable Trigger", color = Color.Black, fontWeight = FontWeight.Bold)
                }

                Divider(color = Color(0x1AFFFFFF))

                // Active Alerts list section
                Text(
                    text = "ACTIVE ALERTS FOR THIS LOCATION",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0x90FFFFFF)
                )

                if (allAlertsForCity.isEmpty()) {
                    Text(
                        text = "No custom alerts current active around here.",
                        fontSize = 12.sp,
                        color = Color(0x66FFFFFF),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                } else {
                    Box(modifier = Modifier.heightIn(max = 140.dp)) {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(allAlertsForCity) { alert ->
                                val label = when (alert.alertType) {
                                    "TEMP_HOT" -> "Heat > ${alert.thresholdValue}°C"
                                    "TEMP_COLD" -> "Cold < ${alert.thresholdValue}°C"
                                    "RAIN" -> "Rain Chance > ${alert.thresholdValue.toInt()}%"
                                    "UV" -> "UV Index > ${alert.thresholdValue}"
                                    "WIND" -> "Windspeed > ${alert.thresholdValue} km/h"
                                    else -> "Custom alert"
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0x09FFFFFF))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                        .testTag("alert_item_${alert.id}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = label, color = Color.White, fontSize = 13.sp)
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Switch(
                                            checked = alert.isActive,
                                            onCheckedChange = { viewModel.toggleAlertRule(alert.id, it) },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = Color(0xFF00E5FF),
                                                checkedTrackColor = Color(0x4D00E5FF),
                                                uncheckedThumbColor = Color.Gray,
                                                uncheckedTrackColor = Color(0x1DFFFFFF)
                                            ),
                                            modifier = Modifier
                                                .scale(0.7f)
                                                .testTag("alert_toggle_${alert.id}")
                                        )
                                        IconButton(
                                            onClick = { viewModel.deleteAlertRule(alert.id) },
                                            modifier = Modifier
                                                .size(24.dp)
                                                .testTag("alert_delete_${alert.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete Alert",
                                                tint = Color(0xFFE74C3C),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
