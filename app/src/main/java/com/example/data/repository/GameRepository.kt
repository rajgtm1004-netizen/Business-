package com.example.data.repository

import com.example.data.local.GameDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

class GameRepository(private val dao: GameDao) {

    val playerState: Flow<PlayerStateEntity?> = dao.getPlayerState()
    val properties: Flow<List<PropertyEntity>> = dao.getAllProperties()
    val farmPlots: Flow<List<FarmPlotEntity>> = dao.getAllFarmPlots()
    val businesses: Flow<List<BusinessEntity>> = dao.getAllBusinesses()
    val loans: Flow<List<LoanEntity>> = dao.getAllLoans()
    val vehicles: Flow<List<VehicleEntity>> = dao.getAllVehicles()
    val stocks: Flow<List<StockEntity>> = dao.getAllStocks()
    val missions: Flow<List<MissionEntity>> = dao.getAllMissions()

    suspend fun initializeSeedDataIfNeeded() {
        val player = dao.getPlayerStateSync()
        if (player == null) {
            // Seed Player
            dao.insertOrUpdatePlayer(PlayerStateEntity())

            // Seed Initial Vehicles
            val defaultVehicles = listOf(
                VehicleEntity(name = "Bicycle", category = "Land", speed = 15, comfort = 20, purchasePrice = 150.0, isOwned = true, isEquipped = true),
                VehicleEntity(name = "Motorcycle", category = "Land", speed = 60, comfort = 40, purchasePrice = 2500.0),
                VehicleEntity(name = "Sedan Car", category = "Land", speed = 110, comfort = 70, purchasePrice = 18000.0),
                VehicleEntity(name = "SUV", category = "Land", speed = 120, comfort = 85, purchasePrice = 45000.0),
                VehicleEntity(name = "Pickup Truck", category = "Land", speed = 90, comfort = 60, purchasePrice = 32000.0),
                VehicleEntity(name = "Heavy Cargo Truck", category = "Land", speed = 75, comfort = 50, purchasePrice = 85000.0),
                VehicleEntity(name = "Farm Tractor", category = "Land", speed = 35, comfort = 30, purchasePrice = 28000.0),
                VehicleEntity(name = "Speed Boat", category = "Water", speed = 80, comfort = 65, purchasePrice = 65000.0),
                VehicleEntity(name = "Luxury Yacht", category = "Water", speed = 50, comfort = 95, purchasePrice = 1200000.0),
                VehicleEntity(name = "Executive Helicopter", category = "Air", speed = 220, comfort = 90, purchasePrice = 2500000.0),
                VehicleEntity(name = "Private Airplane", category = "Air", speed = 600, comfort = 98, purchasePrice = 15000000.0)
            )
            dao.insertVehicles(defaultVehicles)

            // Seed Initial Farm Plots
            val defaultPlots = listOf(
                FarmPlotEntity(plotName = "Village Plot #1", cropType = "Rice", growthProgress = 40f, waterLevel = 80f),
                FarmPlotEntity(plotName = "Village Plot #2", cropType = "Wheat", growthProgress = 10f, waterLevel = 60f),
                FarmPlotEntity(plotName = "Greenhouse #1", animalType = "Chickens", animalCount = 12, animalYield = 8)
            )
            for (p in defaultPlots) dao.insertFarmPlot(p)

            // Seed Initial Stocks
            val defaultStocks = listOf(
                StockEntity(symbol = "APEX", companyName = "Apex Tech Industries", currentPrice = 125.50, priceChangePercent = 2.4),
                StockEntity(symbol = "SOLAR", companyName = "Solaris Clean Energy", currentPrice = 84.20, priceChangePercent = -1.1),
                StockEntity(symbol = "GIGA", companyName = "GigaCorp Real Estate", currentPrice = 310.00, priceChangePercent = 0.8),
                StockEntity(symbol = "BIOH", companyName = "BioHealth Pharma", currentPrice = 45.80, priceChangePercent = 4.2),
                StockEntity(symbol = "FOOD", companyName = "Global Foodworks", currentPrice = 62.10, priceChangePercent = -0.5)
            )
            dao.insertStocks(defaultStocks)

            // Seed Initial Missions
            val defaultMissions = listOf(
                MissionEntity(id = "m1", title = "First Steps", description = "Work a job or farm crops to reach $1,000 net worth.", targetAmount = 1000.0, rewardCash = 250.0),
                MissionEntity(id = "m2", title = "Landowner", description = "Purchase your first property plot or house.", targetAmount = 1.0, rewardCash = 1000.0),
                MissionEntity(id = "m3", title = "Business Pioneer", description = "Establish your first commercial business in the city.", targetAmount = 1.0, rewardCash = 5000.0),
                MissionEntity(id = "m4", title = "Property Tycoon", description = "Own at least 5 rental properties or businesses.", targetAmount = 5.0, rewardCash = 25000.0),
                MissionEntity(id = "m5", title = "Millionaire Club", description = "Accumulate $1,000,000 in cash and assets.", targetAmount = 1000000.0, rewardCash = 100000.0),
                MissionEntity(id = "m6", title = "Billionaire Empire", description = "Build the ultimate $1,000,000,000 business empire!", targetAmount = 1000000000.0, rewardCash = 50000000.0)
            )
            dao.insertMissions(defaultMissions)
        }
    }

    suspend fun savePlayerState(player: PlayerStateEntity) = dao.insertOrUpdatePlayer(player)
    suspend fun getPlayerStateSync(): PlayerStateEntity? = dao.getPlayerStateSync()

    suspend fun addProperty(property: PropertyEntity) = dao.insertProperty(property)
    suspend fun updateProperty(property: PropertyEntity) = dao.updateProperty(property)
    suspend fun deleteProperty(property: PropertyEntity) = dao.deleteProperty(property)

    suspend fun addFarmPlot(plot: FarmPlotEntity) = dao.insertFarmPlot(plot)
    suspend fun updateFarmPlot(plot: FarmPlotEntity) = dao.updateFarmPlot(plot)

    suspend fun addBusiness(business: BusinessEntity) = dao.insertBusiness(business)
    suspend fun updateBusiness(business: BusinessEntity) = dao.updateBusiness(business)

    suspend fun addLoan(loan: LoanEntity) = dao.insertLoan(loan)
    suspend fun updateLoan(loan: LoanEntity) = dao.updateLoan(loan)
    suspend fun deleteLoan(loan: LoanEntity) = dao.deleteLoan(loan)

    suspend fun updateVehicle(vehicle: VehicleEntity) = dao.updateVehicle(vehicle)
    suspend fun updateStock(stock: StockEntity) = dao.updateStock(stock)
    suspend fun updateMission(mission: MissionEntity) = dao.updateMission(mission)

    suspend fun getPropertiesSync() = dao.getAllPropertiesSync()
    suspend fun getBusinessesSync() = dao.getAllBusinessesSync()
    suspend fun getFarmPlotsSync() = dao.getAllFarmPlotsSync()
    suspend fun getLoansSync() = dao.getAllLoansSync()
    suspend fun getVehiclesSync() = dao.getAllVehiclesSync()
    suspend fun getStocksSync() = dao.getAllStocksSync()
    suspend fun getMissionsSync() = dao.getAllMissionsSync()
}
