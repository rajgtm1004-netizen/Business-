package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PlayerStateEntity

@Composable
fun TopStatusHeader(
    playerState: PlayerStateEntity,
    onSpeedChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        color = Color(0xFF0F172A),
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 6.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Row 1: Finances & Speed controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Cash & Bank
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Cash
                    Surface(
                        color = Color(0xFF10B981).copy(alpha = 0.2f),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Payments, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$${String.format("%,.0f", playerState.cash)}",
                                color = Color(0xFF10B981),
                                fontSize = 13.sp,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Bank
                    Surface(
                        color = Color(0xFF3B82F6).copy(alpha = 0.2f),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AccountBalance, contentDescription = null, tint = Color(0xFF3B82F6), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$${String.format("%,.0f", playerState.bankBalance)}",
                                color = Color(0xFF3B82F6),
                                fontSize = 13.sp,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }

                // Speed Multipliers (1x, 2x, 5x)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    listOf(1, 2, 5).forEach { speed ->
                        val isSelected = playerState.speedMultiplier == speed
                        IconButton(
                            onClick = { onSpeedChanged(speed) },
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) Color(0xFFF59E0B) else Color(0xFF334155))
                        ) {
                            Text(
                                text = "${speed}x",
                                color = if (isSelected) Color.Black else Color.White,
                                fontSize = 11.sp,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Row 2: Day, Time, Weather & Vitals
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Day & Hour Badge
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (playerState.hourOfDay in 6..18) Icons.Default.WbSunny else Icons.Default.NightsStay,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Day ${playerState.dayCount}, ${String.format("%02d:00", playerState.hourOfDay)}",
                        color = Color.White,
                        fontSize = 12.sp,
                        style = MaterialTheme.typography.labelMedium
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "• ${playerState.weather}",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }

                // Vital Bars (Health, Hunger, Energy)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    VitalBarItem(
                        icon = Icons.Default.Favorite,
                        value = playerState.health,
                        tint = Color(0xFFEF4444)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    VitalBarItem(
                        icon = Icons.Default.Restaurant,
                        value = playerState.hunger,
                        tint = Color(0xFFF97316)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    VitalBarItem(
                        icon = Icons.Default.Bolt,
                        value = playerState.energy,
                        tint = Color(0xFFEAB308)
                    )
                }
            }
        }
    }
}

@Composable
private fun VitalBarItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: Float,
    tint: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(2.dp))
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color(0xFF334155))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth((value / 100f).coerceIn(0f, 1f))
                    .background(tint)
            )
        }
    }
}
