package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MissionEntity
import com.example.data.model.PlayerStateEntity

@Composable
fun MissionsAchievementsScreen(
    playerState: PlayerStateEntity,
    missions: List<MissionEntity>,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Player Wealth Overview Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("👑 Player Empire Statistics", color = Color(0xFFF59E0B), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(6.dp))

                    val totalNetWorth = playerState.cash + playerState.bankBalance + (playerState.goldOwnedOz * 2400.0)
                    Text("Total Net Worth: $${String.format("%,.0f", totalNetWorth)}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Lifetime Earnings: $${String.format("%,.0f", playerState.lifetimeEarnings)}", color = Color(0xFF10B981), fontSize = 13.sp)

                    val rank = when {
                        totalNetWorth >= 1000000000.0 -> "Billionaire Empire Titan (#1 Global)"
                        totalNetWorth >= 1000000.0 -> "Millionaire Tycoon (#15 Global)"
                        totalNetWorth >= 100000.0 -> "Prominent Business Mogul"
                        totalNetWorth >= 10000.0 -> "Rising Investor"
                        else -> "Struggling Citizen"
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("City Status Rank: $rank", color = Color(0xFF38BDF8), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text("🎯 Story Missions & Milestones", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        items(missions) { mission ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (mission.isCompleted) Color(0xFF10B981).copy(alpha = 0.15f) else Color(0xFF1E293B)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mission.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(mission.description, color = Color.Gray, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("Reward: +$${mission.rewardCash.toInt()} Cash", color = Color(0xFFF59E0B), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    if (mission.isCompleted) {
                        Surface(
                            color = Color(0xFF10B981),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Done", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Surface(
                            color = Color(0xFF334155),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("In Progress", color = Color.Gray, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
