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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PlayerStateEntity

@Composable
fun LifeJobsScreen(
    playerState: PlayerStateEntity,
    onWorkJob: (String, Double, Float) -> Unit,
    onEatFood: (String, Double, Float, Float) -> Unit,
    onSleepRest: (String, Double, Float, Float) -> Unit,
    onChangeOutfit: (String) -> Unit,
    onEnrollEducation: (String, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Jobs, 1: Food & Rest, 2: Education & Wardrobe

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
    ) {
        // Tab Selector
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color(0xFF0F172A),
            contentColor = Color(0xFFF59E0B)
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                Text("💼 Jobs", modifier = Modifier.padding(12.dp), color = if (selectedTab == 0) Color(0xFFF59E0B) else Color.Gray)
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                Text("🍔 Food & Rest", modifier = Modifier.padding(12.dp), color = if (selectedTab == 1) Color(0xFFF59E0B) else Color.Gray)
            }
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }) {
                Text("🎓 Education & Style", modifier = Modifier.padding(12.dp), color = if (selectedTab == 2) Color(0xFFF59E0B) else Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (selectedTab) {
                0 -> { // JOBS
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Current Job: ${playerState.jobTitle}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("Education Level: ${playerState.educationLevel}", color = Color.Gray, fontSize = 12.sp)
                            }
                        }
                    }

                    val jobsList = listOf(
                        Triple("Dishwasher", 15.0 to 10f, "Entry level job at diner"),
                        Triple("Delivery Driver", 30.0 to 15f, "Deliver packages around city"),
                        Triple("Farmhand", 25.0 to 12f, "Harvest crops and care for livestock"),
                        Triple("Construction Builder", 50.0 to 25f, "Build houses and towers"),
                        Triple("Office Manager", 120.0 to 20f, "Requires College Degree"),
                        Triple("Chief Executive Officer (CEO)", 500.0 to 30f, "Requires University Master's")
                    )

                    items(jobsList) { (title, payAndEnergy, desc) ->
                        val (pay, energyCost) = payAndEnergy
                        val isLocked = (title == "Office Manager" && playerState.educationLevel == "None") ||
                                (title == "Chief Executive Officer (CEO)" && playerState.educationLevel != "Master's Degree")

                        Card(
                            colors = CardDefaults.cardColors(containerColor = if (isLocked) Color(0xFF1E293B).copy(alpha = 0.5f) else Color(0xFF1E293B)),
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
                                    Text(text = title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(text = desc, color = Color.Gray, fontSize = 11.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row {
                                        Text(text = "+$${pay.toInt()}/shift", color = Color(0xFF10B981), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = "-${energyCost.toInt()} Energy", color = Color(0xFFEAB308), fontSize = 12.sp)
                                    }
                                }

                                Button(
                                    onClick = { onWorkJob(title, pay, energyCost) },
                                    enabled = !isLocked,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                                ) {
                                    Text(if (isLocked) "Locked" else "Work")
                                }
                            }
                        }
                    }
                }

                1 -> { // FOOD & REST
                    item {
                        Text("🍔 Fast Food & Fine Dining", color = Color(0xFFF59E0B), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    val foods = listOf(
                        FoodOption("Street Snack", 10.0, 30f, 0f),
                        FoodOption("Restaurant Meal", 35.0, 70f, 10f),
                        FoodOption("Gourmet Buffet", 80.0, 100f, 30f)
                    )

                    items(foods) { item ->
                        val (name, cost, hunger, health) = item
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = name, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text(text = "Cost: $${cost.toInt()} • +${hunger.toInt()}% Hunger", color = Color.LightGray, fontSize = 12.sp)
                                }
                                Button(
                                    onClick = { onEatFood(name, cost, hunger, health) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B))
                                ) {
                                    Text("Eat")
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("😴 Sleep & Rest", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    val rests = listOf(
                        RestOption("Park Bench", 0.0, 30f, 0f),
                        RestOption("Home Bedroom", 0.0, 100f, 20f),
                        RestOption("5-Star Luxury Hotel", 250.0, 100f, 60f)
                    )

                    items(rests) { item ->
                        val (loc, cost, energy, health) = item
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = loc, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text(text = "Cost: $${cost.toInt()} • +${energy.toInt()}% Energy", color = Color.LightGray, fontSize = 12.sp)
                                }
                                Button(
                                    onClick = { onSleepRest(loc, cost, energy, health) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6))
                                ) {
                                    Text("Sleep")
                                }
                            }
                        }
                    }
                }

                2 -> { // EDUCATION & STYLE
                    item {
                        Text("🎓 University Degrees", color = Color(0xFF3B82F6), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    val degrees = listOf(
                        "Bachelor's College Degree" to 1500.0,
                        "Master's Degree" to 5000.0
                    )

                    items(degrees) { (deg, cost) ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = deg, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text(text = "Tuition: $${cost.toInt()}", color = Color.Gray, fontSize = 12.sp)
                                }
                                Button(
                                    onClick = { onEnrollEducation(deg, cost) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
                                ) {
                                    Text("Enroll")
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("👔 Wardrobe Outfits", color = Color(0xFFEC4899), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    val outfits = listOf("Casual Clothes", "Business Suit", "Farmer", "Luxury Tuxedo")

                    items(outfits) { outfit ->
                        val isSelected = playerState.outfit == outfit
                        Card(colors = CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFF8B5CF6) else Color(0xFF1E293B))) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = outfit, color = Color.White, fontWeight = FontWeight.Bold)
                                Button(
                                    onClick = { onChangeOutfit(outfit) },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (isSelected) Color.White else Color(0xFF8B5CF6))
                                ) {
                                    Text(if (isSelected) "Equipped" else "Wear", color = if (isSelected) Color.Black else Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class FoodOption(val name: String, val cost: Double, val hungerRestore: Float, val healthRestore: Float)
data class RestOption(val location: String, val cost: Double, val energyRestore: Float, val healthRestore: Float)
