package com.example.ui.world

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PlayerStateEntity
import com.example.data.model.VehicleEntity
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun World3DCanvas(
    playerState: PlayerStateEntity,
    equippedVehicle: VehicleEntity?,
    onDistrictSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Animation for day-night, water waves, rain particles
    val infiniteTransition = rememberInfiniteTransition(label = "world_anim")
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave"
    )
    val particleAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 500f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle"
    )

    // Player position on canvas
    var playerX by remember { mutableFloatStateOf(0.5f) }
    var playerY by remember { mutableFloatStateOf(0.5f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0F172A))
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { tapOffset ->
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        playerX = (tapOffset.x / w).coerceIn(0.1f, 0.9f)
                        playerY = (tapOffset.y / h).coerceIn(0.1f, 0.9f)

                        // Detect district tap
                        val district = when {
                            tapOffset.x < w * 0.35f && tapOffset.y < h * 0.5f -> "Village"
                            tapOffset.x > w * 0.65f && tapOffset.y < h * 0.5f -> "Mountains"
                            tapOffset.x < w * 0.35f && tapOffset.y > h * 0.5f -> "Beach"
                            tapOffset.x > w * 0.65f && tapOffset.y > h * 0.5f -> "Industrial"
                            else -> "City Center"
                        }
                        onDistrictSelected(district)
                    }
                }
        ) {
            val w = size.width
            val h = size.height

            // 1. Draw Terrain Districts (Isometric map layout)
            drawIsometricMap(w, h, waveOffset)

            // 2. Draw Day/Night Ambient Shading
            drawDayNightOverlay(w, h, playerState.hourOfDay)

            // 3. Draw Weather Effects
            drawWeatherOverlay(w, h, playerState.weather, particleAnim)

            // 4. Draw Player / Vehicle Avatar
            val charX = playerX * w
            val charY = playerY * h
            drawPlayerAvatar(charX, charY, equippedVehicle, playerState.outfit)

            // 5. Draw District Labels & Hotspot Rings
            drawDistrictHotspots(w, h, playerState.currentDistrict)
        }

        // Top-Left Current District Badge overlay
        Surface(
            modifier = Modifier
                .padding(12.dp)
                .align(Alignment.TopStart),
            color = Color(0xDD0F172A),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = when (playerState.currentDistrict) {
                        "Village" -> Icons.Default.Agriculture
                        "Beach" -> Icons.Default.Pool
                        "Industrial" -> Icons.Default.PrecisionManufacturing
                        "Mountains" -> Icons.Default.Terrain
                        else -> Icons.Default.LocationCity
                    },
                    contentDescription = null,
                    tint = Color(0xFFF59E0B),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = playerState.currentDistrict,
                    color = Color.White,
                    fontSize = 12.sp,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        // Bottom-Right Quick Tap Tip
        Text(
            text = "Tap map to travel & explore districts",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 10.sp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
                .background(Color(0x88000000), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

private fun DrawScope.drawIsometricMap(w: Float, h: Float, waveOffset: Float) {
    // Village (Top Left) - Light Green Grass & Farm Grid
    drawRect(
        color = Color(0xFF2E7D32),
        topLeft = Offset(0f, 0f),
        size = Size(w * 0.4f, h * 0.45f)
    )
    // Farm soil patches
    for (i in 0..2) {
        drawRect(
            color = Color(0xFF5D4037),
            topLeft = Offset(w * 0.05f + i * 40f, h * 0.1f),
            size = Size(30f, 60f)
        )
    }

    // Mountains / Forest (Top Right) - Dark Forest Green & Gray Peaks
    drawRect(
        color = Color(0xFF1B5E20),
        topLeft = Offset(w * 0.6f, 0f),
        size = Size(w * 0.4f, h * 0.45f)
    )
    val mountainPath = Path().apply {
        moveTo(w * 0.7f, h * 0.35f)
        lineTo(w * 0.8f, h * 0.1f)
        lineTo(w * 0.9f, h * 0.35f)
        close()
    }
    drawPath(mountainPath, color = Color(0xFF616161))

    // Beach & Harbor (Bottom Left) - Gold Sand & Blue Animated Waves
    drawRect(
        color = Color(0xFFFBC02D),
        topLeft = Offset(0f, h * 0.55f),
        size = Size(w * 0.4f, h * 0.45f)
    )
    drawRect(
        color = Color(0xFF0288D1),
        topLeft = Offset(0f, h * 0.75f),
        size = Size(w * 0.4f, h * 0.25f)
    )
    // Wave lines
    drawLine(
        color = Color.White.copy(alpha = 0.6f),
        start = Offset((waveOffset) % (w * 0.4f), h * 0.8f),
        end = Offset((waveOffset + 50f) % (w * 0.4f), h * 0.8f),
        strokeWidth = 3f
    )

    // Industrial Zone (Bottom Right) - Dark Concrete Asphalt & Factory Boxes
    drawRect(
        color = Color(0xFF37474F),
        topLeft = Offset(w * 0.6f, h * 0.55f),
        size = Size(w * 0.4f, h * 0.45f)
    )
    drawRect(
        color = Color(0xFF263238),
        topLeft = Offset(w * 0.7f, h * 0.65f),
        size = Size(60f, 50f)
    )

    // City Center (Center Hub) - Modern Asphalt & High Rises
    drawRect(
        color = Color(0xFF1E293B),
        topLeft = Offset(w * 0.32f, h * 0.25f),
        size = Size(w * 0.36f, h * 0.5f)
    )

    // Grid Roads
    drawLine(Color(0xFFF59E0B), Offset(w * 0.5f, 0f), Offset(w * 0.5f, h), strokeWidth = 6f)
    drawLine(Color(0xFFF59E0B), Offset(0f, h * 0.5f), Offset(w, h * 0.5f), strokeWidth = 6f)

    // Skyscraper 3D Blocks in City
    drawRect(Color(0xFF3B82F6), Offset(w * 0.42f, h * 0.35f), Size(40f, 70f))
    drawRect(Color(0xFF6366F1), Offset(w * 0.52f, h * 0.4f), Size(35f, 60f))
}

private fun DrawScope.drawDayNightOverlay(w: Float, h: Float, hour: Int) {
    val overlayColor = when (hour) {
        in 6..10 -> Color(0x22F59E0B) // Golden morning tint
        in 11..16 -> Color(0x00000000) // Clear daylight
        in 17..19 -> Color(0x33EA580C) // Sunset orange
        else -> Color(0x88090D16) // Deep night navy
    }
    drawRect(overlayColor, Offset.Zero, Size(w, h))

    // Window light glow at night
    if (hour !in 6..18) {
        drawCircle(Color(0xFFFFD54F), radius = 6f, center = Offset(w * 0.44f, h * 0.38f))
        drawCircle(Color(0xFFFFD54F), radius = 6f, center = Offset(w * 0.54f, h * 0.42f))
    }
}

private fun DrawScope.drawWeatherOverlay(w: Float, h: Float, weather: String, particle: Float) {
    when (weather) {
        "Rain", "Storm" -> {
            for (i in 0..15) {
                val rx = (i * 35f + particle) % w
                val ry = (i * 25f + particle) % h
                drawLine(
                    color = Color(0xB338BDF8),
                    start = Offset(rx, ry),
                    end = Offset(rx - 8f, ry + 16f),
                    strokeWidth = 2f
                )
            }
        }
        "Fog" -> {
            drawRect(Color(0x44CBD5E1), Offset.Zero, Size(w, h))
        }
        "Wind" -> {
            for (i in 0..5) {
                val wx = (i * 70f + particle * 1.5f) % w
                val wy = (i * 45f) % h
                drawCircle(Color(0xAA84CC16), radius = 4f, center = Offset(wx, wy))
            }
        }
    }
}

private fun DrawScope.drawPlayerAvatar(x: Float, y: Float, vehicle: VehicleEntity?, outfit: String) {
    // Pulse shadow underneath
    drawCircle(Color(0x66000000), radius = 18f, center = Offset(x, y + 12f))

    if (vehicle != null && vehicle.isEquipped && vehicle.name != "Bicycle") {
        // Vehicle Body
        val vehColor = when (vehicle.category) {
            "Air" -> Color(0xFFEC4899)
            "Water" -> Color(0xFF06B6D4)
            else -> Color(0xFFEF4444)
        }
        drawRoundRect(
            color = vehColor,
            topLeft = Offset(x - 20f, y - 12f),
            size = Size(40f, 24f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        // Windshield
        drawRect(Color(0xFF93C5FD), Offset(x - 8f, y - 8f), Size(16f, 10f))
    } else {
        // Character Body & Head
        val outfitColor = when (outfit) {
            "Business Suit" -> Color(0xFF1E293B)
            "Farmer" -> Color(0xFF854D0E)
            "Luxury Tuxedo" -> Color(0xFF6B21A8)
            else -> Color(0xFF2563EB)
        }
        // Head
        drawCircle(Color(0xFFFED7AA), radius = 10f, center = Offset(x, y - 16f))
        // Body
        drawRoundRect(
            color = outfitColor,
            topLeft = Offset(x - 10f, y - 6f),
            size = Size(20f, 22f),
            cornerRadius = CornerRadius(6f, 6f)
        )
    }
}

private fun DrawScope.drawDistrictHotspots(w: Float, h: Float, currentDistrict: String) {
    val districts = listOf(
        "Village" to Offset(w * 0.2f, h * 0.2f),
        "City Center" to Offset(w * 0.5f, h * 0.5f),
        "Mountains" to Offset(w * 0.8f, h * 0.2f),
        "Beach" to Offset(w * 0.2f, h * 0.8f),
        "Industrial" to Offset(w * 0.8f, h * 0.8f)
    )

    for ((name, pos) in districts) {
        val isActive = name == currentDistrict
        drawCircle(
            color = if (isActive) Color(0xFFF59E0B) else Color.White.copy(alpha = 0.5f),
            radius = if (isActive) 12f else 8f,
            center = pos,
            style = Stroke(width = 3f)
        )
    }
}
