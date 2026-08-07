package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_state")
data class PlayerStateEntity(
    @PrimaryKey val id: Int = 1,
    val playerName: String = "Alex",
    val cash: Double = 100.0,
    val bankBalance: Double = 0.0,
    val creditScore: Int = 650,
    val hunger: Float = 100f,
    val energy: Float = 100f,
    val health: Float = 100f,
    val outfit: String = "Casual Clothes",
    val jobTitle: String = "Unemployed",
    val educationLevel: String = "None",
    val maritalStatus: String = "Single",
    val childrenCount: Int = 0,
    val currentDistrict: String = "City Center",
    val dayCount: Int = 1,
    val hourOfDay: Int = 8,
    val weather: String = "Sunny",
    val speedMultiplier: Int = 1,
    val lifetimeEarnings: Double = 100.0,
    val goldOwnedOz: Double = 0.0,
    val policeTickets: Int = 0,
    val inJail: Boolean = false,
    val jailHoursRemaining: Int = 0
)

@Entity(tableName = "properties")
data class PropertyEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // Land, House, Apartment, Office, Mall, Hotel, Factory
    val district: String, // City Center, Village, Beach, Industrial, Mountains
    val name: String,
    val level: Int = 1,
    val purchaseCost: Double,
    val rentPerDay: Double,
    val isRented: Boolean = false,
    val condition: Float = 100f
)

@Entity(tableName = "farm_plots")
data class FarmPlotEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val plotName: String,
    val cropType: String = "Empty", // Rice, Wheat, Corn, Tomatoes, Potatoes, Apples, Mangoes, Bananas, Oranges, Strawberries
    val growthProgress: Float = 0f, // 0 to 100
    val waterLevel: Float = 100f,
    val isHarvestable: Boolean = false,
    val animalType: String = "None", // Chickens, Cows, Pigs, Sheep, Goats, Ducks, Fish, Bees
    val animalCount: Int = 0,
    val animalYield: Int = 0
)

@Entity(tableName = "businesses")
data class BusinessEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String, // Grocery, Restaurant, Cafe, Bakery, Clothing, Electronics, Furniture, Pharmacy, Gas Station, Cinema, Hotel, Car Dealership, Factory, Warehouse
    val district: String,
    val dailyRevenue: Double,
    val dailyExpense: Double,
    val level: Int = 1,
    val workersCount: Int = 1,
    val hasManager: Boolean = false,
    val inventoryLevel: Float = 100f
)

@Entity(tableName = "loans")
data class LoanEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val loanType: String, // Personal, Business, Home, Car
    val principal: Double,
    val remainingAmount: Double,
    val dailyInterestRate: Double,
    val daysRemaining: Int,
    val missedPayments: Int = 0
)

@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String, // Bicycle, Motorcycle, Car, SUV, Pickup, Truck, Tractor, Bus, Boat, Yacht, Helicopter, Airplane
    val category: String, // Land, Water, Air
    val speed: Int,
    val comfort: Int,
    val purchasePrice: Double,
    val isOwned: Boolean = false,
    val isEquipped: Boolean = false
)

@Entity(tableName = "stocks")
data class StockEntity(
    @PrimaryKey val symbol: String,
    val companyName: String,
    val currentPrice: Double,
    val priceChangePercent: Double = 0.0,
    val ownedShares: Int = 0
)

@Entity(tableName = "missions")
data class MissionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val targetAmount: Double,
    val rewardCash: Double,
    val isCompleted: Boolean = false
)
