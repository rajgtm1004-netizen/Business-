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
import com.example.data.model.BusinessEntity

@Composable
fun BusinessEmpireScreen(
    businesses: List<BusinessEntity>,
    onStartBusiness: (String, String, String, Double, Double, Double) -> Unit,
    onUpgradeBusiness: (BusinessEntity, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("🏬 Your Operating Businesses (${businesses.size})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        if (businesses.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))) {
                    Text("You do not own any businesses yet. Start a grocery store, cafe, or factory below!", color = Color.Gray, modifier = Modifier.padding(16.dp))
                }
            }
        } else {
            items(businesses) { biz ->
                val netProfit = (biz.dailyRevenue * biz.level) - (biz.dailyExpense * biz.workersCount)
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = biz.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(text = "${biz.category} • ${biz.district} • Level ${biz.level}", color = Color.Gray, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "Daily Net Profit: +$${String.format("%,.0f", netProfit)}/day", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        val upgradeCost = biz.dailyRevenue * biz.level * 5.0
                        Button(
                            onClick = { onUpgradeBusiness(biz, upgradeCost) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B))
                        ) {
                            Text("Upgrade ($${upgradeCost.toInt()})", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
            Text("🚀 Start New Business Enterprise", color = Color(0xFFF59E0B), fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        val businessOpportunities = listOf(
            BusinessCatalogItem("Corner Grocery Store", "Grocery", "City Center", 25000.0, 1200.0, 300.0),
            BusinessCatalogItem("Cozy City Cafe", "Cafe", "City Center", 40000.0, 2200.0, 500.0),
            BusinessCatalogItem("Italian Restaurant", "Restaurant", "City Center", 120000.0, 6500.0, 1500.0),
            BusinessCatalogItem("Fresh Bakery", "Bakery", "Village", 30000.0, 1500.0, 400.0),
            BusinessCatalogItem("Trendy Clothing Boutique", "Clothing", "City Center", 85000.0, 4200.0, 900.0),
            BusinessCatalogItem("Electronics Mega Shop", "Electronics", "City Center", 250000.0, 14000.0, 3200.0),
            BusinessCatalogItem("Downtown Pharmacy", "Pharmacy", "City Center", 150000.0, 8000.0, 1800.0),
            BusinessCatalogItem("24/7 Highway Gas Station", "Gas Station", "Industrial", 350000.0, 20000.0, 5000.0),
            BusinessCatalogItem("Multiplex Cinema", "Cinema", "City Center", 1200000.0, 75000.0, 18000.0),
            BusinessCatalogItem("Luxury Auto Dealership", "Car Dealership", "City Center", 3000000.0, 180000.0, 40000.0),
            BusinessCatalogItem("High-Tech Manufacturing Plant", "Factory", "Industrial", 10000000.0, 650000.0, 120000.0)
        )

        items(businessOpportunities) { opp ->
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = opp.title, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(text = "${opp.category} in ${opp.district}", color = Color.Gray, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = "Startup Cost: $${String.format("%,.0f", opp.cost)} • Est. Profit: +$${(opp.revenue - opp.expense).toInt()}/day", color = Color(0xFFF59E0B), fontSize = 12.sp)
                    }

                    Button(
                        onClick = { onStartBusiness(opp.title, opp.category, opp.district, opp.cost, opp.revenue, opp.expense) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                    ) {
                        Text("Open")
                    }
                }
            }
        }
    }
}

private data class BusinessCatalogItem(val title: String, val category: String, val district: String, val cost: Double, val revenue: Double, val expense: Double)
