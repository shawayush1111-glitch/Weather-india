package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.WeatherCategory

@Composable
fun WeatherAnimationCanvas(
    category: WeatherCategory,
    isDay: Boolean = true,
    modifier: Modifier = Modifier,
    size: Dp = 120.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "weather_anim_transition")

    // Animations definitions for fluid transitions
    val pulsingAnim by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.15f,
        animationSpec = infiniteTransitionSpec(2000),
        label = "sun_pulse"
    )

    val driftAnim by infiniteTransition.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteTransitionSpec(4000, RepeatMode.Reverse),
        label = "cloud_drift"
    )

    val rainOffsetAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 100f,
        animationSpec = infiniteTransitionSpec(1200),
        label = "rain_offset"
    )

    val lightningAlphaAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteTransitionSpec(1800, RepeatMode.Reverse),
        label = "lightning"
    )

    Canvas(modifier = modifier.size(size)) {
        val width = size.toPx()
        val height = size.toPx()
        val cx = width / 2
        val cy = height / 2

        when (category) {
            WeatherCategory.CLEAR -> {
                if (isDay) {
                    // Pulse Sun
                    val sunRadius = width * 0.22f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFFEA00), Color(0xFFFF9100), Color(0x00FF9100)),
                            center = Offset(cx, cy),
                            radius = sunRadius * pulsingAnim * 2
                        ),
                        radius = sunRadius * pulsingAnim * 1.8f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color(0xFFFFD600),
                        radius = sunRadius,
                        center = Offset(cx, cy)
                    )
                } else {
                    // Pulsing Moon
                    val moonRadius = width * 0.22f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x33E0F7FA), Color(0x1180DEEA), Color(0x0080DEEA)),
                            center = Offset(cx, cy),
                            radius = moonRadius * pulsingAnim * 1.5f
                        ),
                        radius = moonRadius * pulsingAnim * 1.4f,
                        center = Offset(cx, cy)
                    )
                    // Draw moon crescent shape
                    drawCircle(
                        color = Color(0xFFECEFF1),
                        radius = moonRadius,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color(0xFF0F172A), // Matches background dark slate
                        radius = moonRadius * 0.95f,
                        center = Offset(cx - moonRadius * 0.4f, cy - moonRadius * 0.3f)
                    )
                }
            }

            WeatherCategory.PARTLY_CLOUDY -> {
                // Sun behind clouds
                val sunRadius = width * 0.18f
                val sunCenter = Offset(cx * 1.15f, cy * 0.85f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFEA00), Color(0x00FF9100)),
                        center = sunCenter,
                        radius = sunRadius * pulsingAnim * 1.5f
                    ),
                    radius = sunRadius * pulsingAnim * 1.5f,
                    center = sunCenter
                )
                drawCircle(
                    color = Color(0xFFFFC400),
                    radius = sunRadius,
                    center = sunCenter
                )

                // Translucent drifting clouds
                drawCloud(
                    cx = cx + driftAnim,
                    cy = cy * 1.15f,
                    width = width * 0.8f,
                    cloudColor = Color(0xCCE2E8F0),
                    secondaryColor = Color(0x9994A3B8)
                )
            }

            WeatherCategory.FOGGY -> {
                // Stacked glowing horizontal bars
                val barWidth = width * 0.8f
                val barHeight = height * 0.08f
                val barSpeeds = listOf(driftAnim, -driftAnim, driftAnim * 0.5f)
                val barVert = listOf(0.35f, 0.5f, 0.65f)

                for (i in 0..2) {
                    val x = cx - (barWidth / 2) + barSpeeds[i]
                    val y = height * barVert[i]
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0x11FFFFFF), Color(0x77E2E8F0), Color(0x11FFFFFF))
                        ),
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                }
            }

            WeatherCategory.DRIZZLE, WeatherCategory.RAIN -> {
                // Clouds
                drawCloud(cx = cx, cy = cy * 0.75f, width = width * 0.85f, cloudColor = Color(0xBBD1D5DB), secondaryColor = Color(0x88475569))

                // Rain lines falling
                val rainPoints = listOf(
                    Offset(width * 0.3f, height * 0.6f),
                    Offset(width * 0.45f, height * 0.62f),
                    Offset(width * 0.6f, height * 0.61f),
                    Offset(width * 0.75f, height * 0.6f),
                    Offset(width * 0.38f, height * 0.75f),
                    Offset(width * 0.55f, height * 0.72f),
                    Offset(width * 0.68f, height * 0.73f)
                )

                rainPoints.forEachIndexed { idx, pt ->
                    val fallingY = pt.y + (rainOffsetAnim + (idx * 15)) % (height * 0.35f)
                    val slantingX = pt.x - ((rainOffsetAnim + (idx * 15)) % (height * 0.35f)) * 0.2f
                    drawLine(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF00E5FF), Color(0x112979FF))
                        ),
                        start = Offset(slantingX, fallingY),
                        end = Offset(slantingX - 6f, fallingY + 18f),
                        strokeWidth = 3f * (idx % 2 + 1)
                    )
                }
            }

            WeatherCategory.STORM -> {
                // Angry dark cloud
                drawCloud(cx = cx, cy = cy * 0.7f, width = width * 0.9f, cloudColor = Color(0xCC334155), secondaryColor = Color(0xAA1E293B))

                // Lightning flash
                if (lightningAlphaAnim > 0.4f) {
                    val lightningPath = Path().apply {
                        moveTo(cx * 1.05f, cy * 0.75f)
                        lineTo(cx * 0.85f, cy * 1.1f)
                        lineTo(cx * 1.05f, cy * 1.1f)
                        lineTo(cx * 0.9f, cy * 1.5f)
                        lineTo(cx * 1.25f, cy * 1.05f)
                        lineTo(cx * 1.05f, cy * 1.05f)
                        close()
                    }
                    drawPath(
                        path = lightningPath,
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFFF59D), Color(0x00FFEB3B)),
                            center = Offset(cx, cy * 1.1f),
                            radius = width * 0.4f
                        )
                    )
                    drawPath(
                        path = lightningPath,
                        color = Color(0xFFFFFDE7)
                    )
                }
            }

            WeatherCategory.SNOW -> {
                // Soft cloud
                drawCloud(cx = cx, cy = cy * 0.75f, width = width * 0.85f, cloudColor = Color(0xCCECEFF1), secondaryColor = Color(0x9994A3B8))

                // Floating snowflakes
                val snowPositions = listOf(
                    Offset(width * 0.3f, height * 0.65f),
                    Offset(width * 0.5f, height * 0.7f),
                    Offset(width * 0.7f, height * 0.65f),
                    Offset(width * 0.4f, height * 0.82f),
                    Offset(width * 0.6f, height * 0.82f)
                )

                snowPositions.forEachIndexed { index, pos ->
                    val flakeY = pos.y + (rainOffsetAnim * 0.6f + (index * 20)) % (height * 0.3f)
                    val swayX = pos.x + (driftAnim * 0.5f)
                    drawCircle(
                        color = Color.White,
                        radius = 4f + (index % 3),
                        center = Offset(swayX, flakeY)
                    )
                }
            }

            WeatherCategory.UNKNOWN -> {
                // Simple question mark or cloud outline
                drawCloud(cx = cx, cy = cy, width = width * 0.7f, cloudColor = Color(0x44FFFFFF), secondaryColor = Color(0x22FFFFFF))
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCloud(
    cx: Float,
    cy: Float,
    width: Float,
    cloudColor: Color,
    secondaryColor: Color
) {
    val cloudHeight = width * 0.5f
    // Left bubble
    drawCircle(
        color = secondaryColor,
        radius = cloudHeight * 0.42f,
        center = Offset(cx - width * 0.2f, cy + cloudHeight * 0.05f)
    )
    // Right bubble
    drawCircle(
        color = secondaryColor,
        radius = cloudHeight * 0.38f,
        center = Offset(cx + width * 0.22f, cy + cloudHeight * 0.08f)
    )
    // Center big bubble
    drawCircle(
        color = cloudColor,
        radius = cloudHeight * 0.54f,
        center = Offset(cx, cy - cloudHeight * 0.1f)
    )
    // Bottom filling pill
    drawRoundRect(
        color = cloudColor,
        topLeft = Offset(cx - width * 0.35f, cy - cloudHeight * 0.05f),
        size = Size(width * 0.7f, cloudHeight * 0.4f),
        cornerRadius = CornerRadius(cloudHeight * 0.2f, cloudHeight * 0.2f)
    )
}

private fun infiniteTransitionSpec(
    duration: Int,
    repeatMode: RepeatMode = RepeatMode.Restart
): InfiniteRepeatableSpec<Float> {
    return infiniteRepeatable(
        animation = tween(duration, easing = LinearEasing),
        repeatMode = repeatMode
    )
}
