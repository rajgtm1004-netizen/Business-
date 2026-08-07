package com.example.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FarmPlotEntity
import com.example.data.model.PropertyEntity

@Composable
fun PropertyFarmScreen(
    properties: List<PropertyEntity>,
    farmPlots: List<FarmPlotEntity>,
    onBuyProperty: (String, String, String, Double, Double) -> Unit,
    onPlantCrop: (FarmPlotEntity, String) -> Unit,
    onHarvestCrop: (FarmPlotEntity, Double) -> Unit,
    onCollectAnimalYield: (FarmPlotEntity, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSubTab by remember { mutableIntStateOf(0) } // 0: Properties, 1: Farm Plots & Animals

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
    ) {
        TabRow(
            selectedTabIndex = activeSubTab,
            containerColor = Color(0xFF0F172A),
            contentColor = Color(0xFF10B981)
        ) {
            Tab(selected = activeSubTab == 0, onClick = { activeSubTab = 0 }) {
                Text("🏡 Real Estate (${properties.size})", modifier = Modifier.padding(12.dp), color = if (activeSubTab == 0) Color(0xFF10B981) else Color.Gray)
            }
            Tab(selected = activeSubTab == 1, onClick = { activeSubTab = 1 }) {
                Text("🌾 Farming & Ranch", modifier = Modifier.padding(12.dp), color = if (activeSubTab == 1) Color(0xFF10B981) else Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (activeSubTab == 0) {
                // Owned Properties Section
                item {
                    Text("🔑 Owned Buildings & Land", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                if (properties.isEmpty()) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))) {
                            Text("You do not own any real estate yet. Buy land or houses below!", color = Color.Gray, modifier = Modifier.padding(16.dp))
                        }
                    }
                } else {
                    items(properties) { prop ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = prop.name, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text(text = "${prop.type} • ${prop.district}", color = Color.Gray, fontSize = 12.sp)
                                    Text(text = "Daily Rent: +$${(prop.rentPerDay * prop.level).toInt()}/day", color = Color(0xFF10B981), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Surface(
                                    color = Color(0xFF10B981).copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Rented", color = Color(0xFF10B981), modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("🛒 Real Estate Market Listings", color = Color(0xFFF59E0B), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                val listings = listOf(
                    PropertyListing("Empty Land Plot", "Land", "Village", 5000.0, 50.0),
                    PropertyListing("Suburban House", "House", "City Center", 45000.0, 350.0),
                    PropertyListing("Modern Apartment Complex", "Apartment", "City Center", 180000.0, 1500.0),
                    PropertyListing("Commercial Office Tower", "Office", "City Center", 650000.0, 5000.0),
                    PropertyListing("Shopping Mall", "Mall", "City Center", 2500000.0, 22000.0),
                    PropertyListing("Luxury Beachfront Hotel", "Hotel", "Beach", 8000000.0, 75000.0),
                    PropertyListing("Industrial Logistics Factory", "Factory", "Industrial", 15000000.0, 140000.0)
                )

                items(listings) { listing ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = listing.title, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(text = "${listing.type} in ${listing.district}", color = Color.Gray, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = "Price: $${String.format("%,.0f", listing.price)} • Yield: +$${listing.rent.toInt()}/day", color = Color(0xFFF59E0B), fontSize = 12.sp)
                            }
                            Button(
                                onClick = { onBuyProperty(listing.type, listing.title, listing.district, listing.price, listing.rent) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                            ) {
                                Text("Buy")
                            }
                        }
                    }
                }
            } else { // FARMING & ANIMALS
                item {
                    Text("🌾 Farm Crop Plots", color = Color(0xFF84CC16), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                items(farmPlots.filter { it.cropType != "None" }) { plot ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = plot.plotName, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(text = "Crop: ${plot.cropType}", color = Color(0xFFF59E0B), fontSize = 12.sp)
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            if (plot.cropType == "Empty") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    listOf("Rice", "Wheat", "Corn", "Tomatoes", "Strawberries").forEach { crop ->
                                        Button(
                                            onClick = { onPlantCrop(plot, crop) },
                                            modifier = Modifier.padding(horizontal = 2.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                                        ) {
                                            Text(crop, fontSize = 10.sp)
                                        }
                                    }
                                }
                            } else {
                                Text(text = "Growth: ${plot.growthProgress.toInt()}%", color = Color.LightGray, fontSize = 12.sp)
                                LinearProgressIndicator(
                                    progress = { plot.growthProgress / 100f },
                                    modifier = Modifier.fillMaxWidth().height(8.dp),
                                    color = Color(0xFF10B981),
                                    trackColor = Color(0xFF334155)
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                if (plot.isHarvestable) {
                                    val harvestVal = when (plot.cropType) {
                                        "Strawberries" -> 800.0
                                        "Tomatoes" -> 500.0
                                        "Corn" -> 350.0
                                        "Wheat" -> 250.0
                                        else -> 180.0
                                    }
                                    Button(
                                        onClick = { onHarvestCrop(plot, harvestVal) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Harvest ${plot.cropType} (+$${harvestVal.toInt()})")
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("🐄 Livestock & Animals", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                items(farmPlots.filter { it.animalType != "None" }) { plot ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = "${plot.animalType} Barn", color = Color.White, fontWeight = FontWeight.Bold)
                                Text(text = "Animals: ${plot.animalCount} • Yield: ${plot.animalYield} units", color = Color.Gray, fontSize = 12.sp)
                            }
                            Button(
                                onClick = { onCollectAnimalYield(plot, 15.0) },
                                enabled = plot.animalYield > 0,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6))
                            ) {
                                Text("Collect")
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class PropertyListing(val title: String, val type: String, val district: String, val price: Double, val rent: Double)
