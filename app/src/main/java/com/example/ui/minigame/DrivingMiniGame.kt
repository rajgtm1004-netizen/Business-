package com.example.ui.minigame

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VehicleEntity
import kotlinx.coroutines.delay
import kotlin.random.Random

data class RoadObstacle(
    var x: Float, // 0.1 to 0.9 lane
    var y: Float, // 0 to 1 progress
    val isCoin: Boolean
)

@Composable
fun DrivingMiniGame(
    vehicle: VehicleEntity?,
    onGameFinished: (Int) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var playerLane by remember { mutableFloatStateOf(0.5f) } // 0.2f, 0.5f, 0.8f
    var score by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(3) }
    var timeRemaining by remember { mutableIntStateOf(30) }
    var isGameOver by remember { mutableStateOf(false) }

    val obstacles = remember { mutableStateListOf<RoadObstacle>() }

    // Game loop tick
    LaunchedEffect(isGameOver) {
        if (!isGameOver) {
            while (timeRemaining > 0 && lives > 0) {
                delay(50)

                // Spawn obstacles
                if (Random.nextInt(100) < 15) {
                    val lane = listOf(0.2f, 0.5f, 0.8f).random()
                    val isCoin = Random.nextBoolean()
                    obstacles.add(RoadObstacle(lane, 0f, isCoin))
                }

                // Move obstacles down
                val toRemove = mutableListOf<RoadObstacle>()
                for (obs in obstacles) {
                    obs.y += 0.04f

                    // Collision check with player
                    if (obs.y in 0.75f..0.95f && kotlin.math.abs(obs.x - playerLane) < 0.15f) {
                        if (obs.isCoin) {
                            score += 10
                        } else {
                            lives -= 1
                        }
                        toRemove.add(obs)
                    } else if (obs.y > 1.1f) {
                        toRemove.add(obs)
                    }
                }
                obstacles.removeAll(toRemove)
            }
            isGameOver = true
            onGameFinished(score)
        }
    }

    // Countdown Timer
    LaunchedEffect(isGameOver) {
        if (!isGameOver) {
            while (timeRemaining > 0 && lives > 0) {
                delay(1000)
                timeRemaining -= 1
            }
            isGameOver = true
        }
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        color = Color(0xFF0F172A),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = Color(0xFFF59E0B))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Coins: $score", color = Color.White, fontSize = 16.sp, style = MaterialTheme.typography.titleMedium)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Timer, contentDescription = null, tint = Color(0xFF38BDF8))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "${timeRemaining}s", color = Color.White, fontSize = 16.sp, style = MaterialTheme.typography.titleMedium)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(lives) {
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Game Road Canvas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1E293B))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Draw Asphalt & Lane markings
                    drawRect(Color(0xFF334155), Offset.Zero, Size(w, h))

                    // Lanes
                    val lane1X = w * 0.35f
                    val lane2X = w * 0.65f
                    drawLine(Color.Yellow, Offset(lane1X, 0f), Offset(lane1X, h), strokeWidth = 4f)
                    drawLine(Color.Yellow, Offset(lane2X, 0f), Offset(lane2X, h), strokeWidth = 4f)

                    // Draw Obstacles & Coins
                    for (obs in obstacles) {
                        val obsX = obs.x * w
                        val obsY = obs.y * h
                        if (obs.isCoin) {
                            drawCircle(Color(0xFFF59E0B), radius = 18f, center = Offset(obsX, obsY))
                        } else {
                            drawRect(Color(0xFFEF4444), Offset(obsX - 16f, obsY - 16f), Size(32f, 32f))
                        }
                    }

                    // Draw Player Car
                    val playerX = playerLane * w
                    val playerY = h * 0.85f
                    drawRoundRect(
                        color = Color(0xFF10B981),
                        topLeft = Offset(playerX - 25f, playerY - 35f),
                        size = Size(50f, 70f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    // Windshield
                    drawRect(Color(0xFF93C5FD), Offset(playerX - 18f, playerY - 25f), Size(36f, 20f))
                }

                if (isGameOver) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = Color(0xDD000000)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(text = "🏁 MISSION COMPLETE!", color = Color(0xFFF59E0B), fontSize = 22.sp, style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Coins Collected: $score", color = Color.White, fontSize = 18.sp)
                            Text(text = "Cash Earned: +$${score * 10}", color = Color(0xFF10B981), fontSize = 20.sp, style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { onGameFinished(score) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                            ) {
                                Text("Claim Cash Reward")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Steering Lane Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = { playerLane = 0.2f },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Left Lane", tint = Color.White)
                }

                Button(
                    onClick = { playerLane = 0.5f },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(Icons.Default.Navigation, contentDescription = "Center Lane", tint = Color.White)
                }

                Button(
                    onClick = { playerLane = 0.8f },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(Icons.Default.ArrowForward, contentDescription = "Right Lane", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(onClick = onCancel) {
                Text("Exit Mini-Game", color = Color.Gray)
            }
        }
    }
}
