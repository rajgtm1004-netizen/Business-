package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PlayerStateEntity
import com.example.data.model.VehicleEntity
import com.example.ui.world.World3DCanvas

@Composable
fun WorldScreen(
    playerState: PlayerStateEntity,
    vehicles: List<VehicleEntity>,
    eventLogs: List<String>,
    onDistrictSelected: (String) -> Unit,
    onNavigateToTab: (Int) -> Unit,
    onWorkJob: (String, Double, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val equippedVehicle = vehicles.find { it.isEquipped }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Interactive 3D World Canvas Map
        item {
            World3DCanvas(
                playerState = playerState,
                equippedVehicle = equippedVehicle,
                onDistrictSelected = onDistrictSelected
            )
        }

        // 2. District Quick Navigation Selector
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "🌍 Open World Districts",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf(
                            "City Center" to Icons.Default.LocationCity,
                            "Village" to Icons.Default.Agriculture,
                            "Beach" to Icons.Default.Pool,
                            "Industrial" to Icons.Default.PrecisionManufacturing,
                            "Mountains" to Icons.Default.Terrain
                        ).forEach { (district, icon) ->
                            val isSelected = playerState.currentDistrict == district
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) Color(0xFFF59E0B) else Color(0xFF334155))
                                    .clickable { onDistrictSelected(district) }
                                    .padding(horizontal = 8.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = district,
                                    tint = if (isSelected) Color.Black else Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = district,
                                    color = if (isSelected) Color.Black else Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Current District Actions & Hotspots
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📍 Local Hotspots in ${playerState.currentDistrict}",
                            color = Color(0xFFF59E0B),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = Color(0xFF3B82F6).copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Active",
                                color = Color(0xFF3B82F6),
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    when (playerState.currentDistrict) {
                        "City Center" -> {
                            HotspotActionButton("First National Bank & ATM", "Loans, Credit & Deposits", Icons.Default.AccountBalance) { onNavigateToTab(3) }
                            HotspotActionButton("Commercial Real Estate Agency", "Buy Offices, Malls & Apartments", Icons.Default.Domain) { onNavigateToTab(1) }
                            HotspotActionButton("Dishwasher Job at Diner", "Earn $15/hr (Low Energy)", Icons.Default.Work) { onWorkJob("Dishwasher", 15.0, 10f) }
                            HotspotActionButton("Luxury Car Dealership", "Buy Vehicles & Speedsters", Icons.Default.DirectionsCar) { onNavigateToTab(4) }
                        }
                        "Village" -> {
                            HotspotActionButton("Farm Land & Crop Plots", "Plant Rice, Wheat & Harvest", Icons.Default.Yard) { onNavigateToTab(1) }
                            HotspotActionButton("Livestock Barn & Ranch", "Raise Cows, Chickens & Bees", Icons.Default.Pets) { onNavigateToTab(1) }
                            HotspotActionButton("Farmhand Work", "Earn $25/hr harvesting crops", Icons.Default.Agriculture) { onWorkJob("Farmhand", 25.0, 15f) }
                        }
                        "Beach" -> {
                            HotspotActionButton("Harbor & Yacht Club", "Buy Boats, Yachts & Cruises", Icons.Default.DirectionsBoat) { onNavigateToTab(4) }
                            HotspotActionButton("Seafood Restaurant Business", "Manage beachfront food venue", Icons.Default.Restaurant) { onNavigateToTab(2) }
                            HotspotActionButton("Beach Resort Hotel", "Build & Rent coastal villas", Icons.Default.Hotel) { onNavigateToTab(1) }
                        }
                        "Industrial" -> {
                            HotspotActionButton("Manufacturing Factory", "Start Production & Assembly", Icons.Default.Factory) { onNavigateToTab(2) }
                            HotspotActionButton("Cargo Freight Logistics", "Truck Deliveries & Fleet", Icons.Default.LocalShipping) { onNavigateToTab(4) }
                            HotspotActionButton("Heavy Cargo Builder Job", "Earn $50/hr construction", Icons.Default.Engineering) { onWorkJob("Cargo Builder", 50.0, 25f) }
                        }
                        else -> { // Mountains
                            HotspotActionButton("Gold & Precious Metals Exchange", "Trade physical gold bullion", Icons.Default.Landscape) { onNavigateToTab(3) }
                            HotspotActionButton("Mountain Ski Resort", "Build high-yield hotels", Icons.Default.DownhillSkiing) { onNavigateToTab(1) }
                        }
                    }
                }
            }
        }

        // 4. City Live Simulation Event Feed
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "📰 City News & Activity Log",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    eventLogs.take(5).forEach { log ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "•", color = Color(0xFFF59E0B), fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = log, color = Color.LightGray, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HotspotActionButton(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        color = Color(0xFF1E293B),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(text = subtitle, color = Color.Gray, fontSize = 11.sp)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
        }
    }
}
