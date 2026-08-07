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
import com.example.data.model.VehicleEntity

@Composable
fun GarageVehiclesScreen(
    vehicles: List<VehicleEntity>,
    onBuyVehicle: (VehicleEntity) -> Unit,
    onEquipVehicle: (VehicleEntity) -> Unit,
    onStartMiniGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    val equippedVehicle = vehicles.find { it.isEquipped }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Active Vehicle & Mini-game Launch Banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("🏎️ Active Vehicle", color = Color.Gray, fontSize = 12.sp)
                            Text(equippedVehicle?.name ?: "Bicycle", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }

                        Button(
                            onClick = onStartMiniGame,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                        ) {
                            Icon(Icons.Default.SportsMotorsports, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Launch Driving Mini-Game")
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text("🚗 Vehicle Showroom & Fleet", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        items(vehicles) { v ->
            Card(
                colors = CardDefaults.cardColors(containerColor = if (v.isEquipped) Color(0xFF3B82F6).copy(alpha = 0.2f) else Color(0xFF1E293B)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(v.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("${v.category} • Speed: ${v.speed} km/h • Comfort: ${v.comfort}", color = Color.Gray, fontSize = 12.sp)
                        if (!v.isOwned) {
                            Text("Price: $${String.format("%,.0f", v.purchasePrice)}", color = Color(0xFFF59E0B), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    if (v.isOwned) {
                        Button(
                            onClick = { onEquipVehicle(v) },
                            enabled = !v.isEquipped,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6))
                        ) {
                            Text(if (v.isEquipped) "Equipped" else "Select")
                        }
                    } else {
                        Button(
                            onClick = { onBuyVehicle(v) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                        ) {
                            Text("Buy")
                        }
                    }
                }
            }
        }
    }
}
