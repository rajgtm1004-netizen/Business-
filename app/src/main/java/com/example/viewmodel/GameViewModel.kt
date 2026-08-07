package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.repository.GameRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GameRepository
    private var timerJob: Job? = null

    init {
        val dao = AppDatabase.getDatabase(application).gameDao()
        repository = GameRepository(dao)

        viewModelScope.launch {
            repository.initializeSeedDataIfNeeded()
            startGameTicker()
        }
    }

    val playerState: StateFlow<PlayerStateEntity> = repository.playerState
        .filterNotNull()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerStateEntity())

    val properties: StateFlow<List<PropertyEntity>> = repository.properties
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val farmPlots: StateFlow<List<FarmPlotEntity>> = repository.farmPlots
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val businesses: StateFlow<List<BusinessEntity>> = repository.businesses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val loans: StateFlow<List<LoanEntity>> = repository.loans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vehicles: StateFlow<List<VehicleEntity>> = repository.vehicles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stocks: StateFlow<List<StockEntity>> = repository.stocks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val missions: StateFlow<List<MissionEntity>> = repository.missions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Toast / Message Event State
    private val _gameEventLog = MutableStateFlow<List<String>>(
        listOf("Welcome to Life Business Simulator 3D! Work hard and build your empire.")
    )
    val gameEventLog: StateFlow<List<String>> = _gameEventLog.asStateFlow()

    // Active Driving Mini-Game State
    private val _miniGameScore = MutableStateFlow(0)
    val miniGameScore: StateFlow<Int> = _miniGameScore.asStateFlow()

    fun logEvent(message: String) {
        val current = _gameEventLog.value.toMutableList()
        current.add(0, message)
        if (current.size > 20) current.removeAt(current.lastIndex)
        _gameEventLog.value = current
    }

    private fun startGameTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                val speed = playerState.value.speedMultiplier
                val delayMs = (1500L / speed.coerceAtLeast(1)).coerceAtLeast(200L)
                delay(delayMs)
                processHourlyTick()
            }
        }
    }

    private suspend fun processHourlyTick() {
        val p = repository.getPlayerStateSync() ?: return

        var newHour = p.hourOfDay + 1
        var newDay = p.dayCount
        var newWeather = p.weather

        if (newHour >= 24) {
            newHour = 0
            newDay += 1
            // Weather change chance each day
            val weathers = listOf("Sunny", "Sunny", "Rain", "Sunny", "Storm", "Fog", "Wind")
            newWeather = weathers.random()
            processDailyTick(p)
        }

        // Hunger & Energy drain
        var newHunger = (p.hunger - 0.8f).coerceAtLeast(0f)
        var newEnergy = (p.energy - 1.2f).coerceAtLeast(0f)
        var newHealth = p.health

        if (newHunger <= 0f) newHealth = (newHealth - 2f).coerceAtLeast(0f)
        if (newEnergy <= 0f) newHealth = (newHealth - 1.5f).coerceAtLeast(0f)

        // Process Farm Plots growth
        val plots = repository.getFarmPlotsSync()
        for (plot in plots) {
            if (plot.cropType != "Empty" && !plot.isHarvestable) {
                val growthBoost = if (newWeather == "Rain") 12f else 7f
                val newGrowth = (plot.growthProgress + growthBoost).coerceAtMost(100f)
                val isDone = newGrowth >= 100f
                val newWater = (plot.waterLevel - 3f).coerceAtLeast(0f)
                repository.updateFarmPlot(plot.copy(growthProgress = newGrowth, isHarvestable = isDone, waterLevel = newWater))
            }
            if (plot.animalType != "None" && plot.animalCount > 0) {
                val newYield = (plot.animalYield + Random.nextInt(1, 3)).coerceAtMost(50)
                repository.updateFarmPlot(plot.copy(animalYield = newYield))
            }
        }

        val updatedPlayer = p.copy(
            hourOfDay = newHour,
            dayCount = newDay,
            weather = newWeather,
            hunger = newHunger,
            energy = newEnergy,
            health = newHealth
        )
        repository.savePlayerState(updatedPlayer)
        checkMissions(updatedPlayer)
    }

    private suspend fun processDailyTick(player: PlayerStateEntity) {
        var cashDelta = 0.0
        var bankDelta = 0.0

        // Rental Income from Properties
        val props = repository.getPropertiesSync()
        for (prop in props) {
            if (prop.isRented) {
                val dailyRent = prop.rentPerDay * prop.level
                bankDelta += dailyRent
            }
        }

        // Business Profits
        val bizList = repository.getBusinessesSync()
        for (biz in bizList) {
            val netProfit = (biz.dailyRevenue * biz.level) - (biz.dailyExpense * biz.workersCount)
            if (netProfit > 0) {
                bankDelta += netProfit
            }
        }

        // Bank Loans Interest & Repayments
        val loansList = repository.getLoansSync()
        for (loan in loansList) {
            val interest = loan.remainingAmount * loan.dailyInterestRate
            val newRemaining = loan.remainingAmount + interest
            val newDays = loan.daysRemaining - 1

            if (newDays <= 0) {
                // Payment overdue! Repossess or penalize credit score
                val newMissed = loan.missedPayments + 1
                if (newMissed >= 3) {
                    logEvent("⚠️ Bank repossession alert! Loan defaulted.")
                    repository.deleteLoan(loan)
                } else {
                    repository.updateLoan(loan.copy(remainingAmount = newRemaining, daysRemaining = 5, missedPayments = newMissed))
                }
            } else {
                repository.updateLoan(loan.copy(remainingAmount = newRemaining, daysRemaining = newDays))
            }
        }

        // Fluctuate Stocks
        val stockList = repository.getStocksSync()
        for (stk in stockList) {
            val pct = Random.nextDouble(-5.0, 5.5)
            val newPrice = (stk.currentPrice * (1 + pct / 100.0)).coerceAtLeast(1.0)
            repository.updateStock(stk.copy(currentPrice = newPrice, priceChangePercent = pct))
        }

        // Random Events (15% chance daily)
        if (Random.nextInt(100) < 15) {
            val events = listOf(
                "🎉 Festival in City! Business revenue doubled today!" to 1000.0,
                "📈 Stock Market Surge! Asset values rising!" to 500.0,
                "🌦 Perfect Harvest Season! Farm yields increased!" to 300.0,
                "⚡ Power Outage! Minor utility repairs cost $150." to -150.0
            )
            val (msg, bonus) = events.random()
            logEvent(msg)
            cashDelta += bonus
        }

        val finalCash = (player.cash + cashDelta).coerceAtLeast(0.0)
        val finalBank = (player.bankBalance + bankDelta).coerceAtLeast(0.0)
        val finalLifetime = player.lifetimeEarnings + (if (cashDelta > 0) cashDelta else 0.0) + (if (bankDelta > 0) bankDelta else 0.0)

        repository.savePlayerState(player.copy(cash = finalCash, bankBalance = finalBank, lifetimeEarnings = finalLifetime))
        if (bankDelta > 0) {
            logEvent("💵 Daily Income: +$${String.format("%.2f", bankDelta)} deposited into Bank!")
        }
    }

    // --- PLAYER ACTIONS ---

    fun setSpeedMultiplier(multiplier: Int) {
        viewModelScope.launch {
            val p = repository.getPlayerStateSync() ?: return@launch
            repository.savePlayerState(p.copy(speedMultiplier = multiplier))
            startGameTicker()
        }
    }

    fun travelToDistrict(district: String) {
        viewModelScope.launch {
            val p = repository.getPlayerStateSync() ?: return@launch
            repository.savePlayerState(p.copy(currentDistrict = district))
            logEvent("🗺️ Traveled to $district.")
        }
    }

    fun workJob(jobName: String, payPerHour: Double, energyCost: Float) {
        viewModelScope.launch {
            val p = repository.getPlayerStateSync() ?: return@launch
            if (p.energy < energyCost) {
                logEvent("⚠️ Too exhausted! Sleep or eat to recover energy.")
                return@launch
            }
            val newEnergy = (p.energy - energyCost).coerceAtLeast(0f)
            val newCash = p.cash + payPerHour
            val newLifetime = p.lifetimeEarnings + payPerHour

            repository.savePlayerState(
                p.copy(
                    cash = newCash,
                    energy = newEnergy,
                    jobTitle = jobName,
                    lifetimeEarnings = newLifetime
                )
            )
            logEvent("💼 Worked as $jobName: +$${payPerHour.toInt()} Cash!")
        }
    }

    fun eatFood(foodName: String, cost: Double, hungerRestore: Float, healthRestore: Float) {
        viewModelScope.launch {
            val p = repository.getPlayerStateSync() ?: return@launch
            if (p.cash < cost) {
                logEvent("⚠️ Not enough cash for $foodName!")
                return@launch
            }
            val newCash = p.cash - cost
            val newHunger = (p.hunger + hungerRestore).coerceAtMost(100f)
            val newHealth = (p.health + healthRestore).coerceAtMost(100f)

            repository.savePlayerState(p.copy(cash = newCash, hunger = newHunger, health = newHealth))
            logEvent("🍔 Ate $foodName: -$${cost.toInt()} Cash, Hunger restored!")
        }
    }

    fun sleepRest(location: String, cost: Double, energyRestore: Float, healthRestore: Float) {
        viewModelScope.launch {
            val p = repository.getPlayerStateSync() ?: return@launch
            if (p.cash < cost) {
                logEvent("⚠️ Not enough cash to rest at $location!")
                return@launch
            }
            val newCash = p.cash - cost
            val newEnergy = (p.energy + energyRestore).coerceAtMost(100f)
            val newHealth = (p.health + healthRestore).coerceAtMost(100f)

            repository.savePlayerState(p.copy(cash = newCash, energy = newEnergy, health = newHealth))
            logEvent("😴 Rested at $location: Fully refreshed!")
        }
    }

    fun changeOutfit(outfitName: String) {
        viewModelScope.launch {
            val p = repository.getPlayerStateSync() ?: return@launch
            repository.savePlayerState(p.copy(outfit = outfitName))
            logEvent("👔 Changed outfit to $outfitName!")
        }
    }

    fun enrollEducation(degree: String, cost: Double) {
        viewModelScope.launch {
            val p = repository.getPlayerStateSync() ?: return@launch
            if (p.cash < cost) {
                logEvent("⚠️ Need $${cost.toInt()} cash for $degree!")
                return@launch
            }
            repository.savePlayerState(p.copy(cash = p.cash - cost, educationLevel = degree))
            logEvent("🎓 Graduated with $degree!")
        }
    }

    // --- BANKING & INVESTMENTS ---

    fun depositToBank(amount: Double) {
        viewModelScope.launch {
            val p = repository.getPlayerStateSync() ?: return@launch
            if (p.cash < amount) {
                logEvent("⚠️ Insufficient cash!")
                return@launch
            }
            repository.savePlayerState(p.copy(cash = p.cash - amount, bankBalance = p.bankBalance + amount))
            logEvent("🏦 Deposited $${amount.toInt()} into Bank.")
        }
    }

    fun withdrawFromBank(amount: Double) {
        viewModelScope.launch {
            val p = repository.getPlayerStateSync() ?: return@launch
            if (p.bankBalance < amount) {
                logEvent("⚠️ Insufficient bank balance!")
                return@launch
            }
            repository.savePlayerState(p.copy(cash = p.cash + amount, bankBalance = p.bankBalance - amount))
            logEvent("🏧 Withdrew $${amount.toInt()} from ATM.")
        }
    }

    fun takeBankLoan(loanType: String, amount: Double, interestRate: Double, days: Int) {
        viewModelScope.launch {
            val p = repository.getPlayerStateSync() ?: return@launch
            if (p.creditScore < 550) {
                logEvent("⚠️ Credit score too low for a bank loan!")
                return@launch
            }
            val newLoan = LoanEntity(
                loanType = loanType,
                principal = amount,
                remainingAmount = amount,
                dailyInterestRate = interestRate,
                daysRemaining = days
            )
            repository.addLoan(newLoan)
            repository.savePlayerState(p.copy(bankBalance = p.bankBalance + amount))
            logEvent("🏦 Bank Loan Approved: +$${amount.toInt()} credited to Bank Account!")
        }
    }

    fun repayLoan(loan: LoanEntity, amount: Double) {
        viewModelScope.launch {
            val p = repository.getPlayerStateSync() ?: return@launch
            if (p.bankBalance < amount) {
                logEvent("⚠️ Insufficient funds in bank!")
                return@launch
            }
            val newRemaining = loan.remainingAmount - amount
            val newBank = p.bankBalance - amount
            val newCredit = (p.creditScore + 10).coerceAtMost(850)

            if (newRemaining <= 0) {
                repository.deleteLoan(loan)
                logEvent("🎉 Loan fully paid off! Credit score increased to $newCredit.")
            } else {
                repository.updateLoan(loan.copy(remainingAmount = newRemaining))
                logEvent("💳 Paid $${amount.toInt()} towards ${loan.loanType}.")
            }
            repository.savePlayerState(p.copy(bankBalance = newBank, creditScore = newCredit))
        }
    }

    fun buyGold(oz: Double, pricePerOz: Double) {
        viewModelScope.launch {
            val p = repository.getPlayerStateSync() ?: return@launch
            val cost = oz * pricePerOz
            if (p.cash < cost) {
                logEvent("⚠️ Insufficient cash to buy gold!")
                return@launch
            }
            repository.savePlayerState(p.copy(cash = p.cash - cost, goldOwnedOz = p.goldOwnedOz + oz))
            logEvent("🥇 Purchased $oz oz of Gold!")
        }
    }

    fun sellGold(oz: Double, pricePerOz: Double) {
        viewModelScope.launch {
            val p = repository.getPlayerStateSync() ?: return@launch
            if (p.goldOwnedOz < oz) {
                logEvent("⚠️ You don't own that much gold!")
                return@launch
            }
            val revenue = oz * pricePerOz
            repository.savePlayerState(p.copy(cash = p.cash + revenue, goldOwnedOz = p.goldOwnedOz - oz))
            logEvent("🥇 Sold $oz oz of Gold for +$${revenue.toInt()}!")
        }
    }

    fun tradeStock(stock: StockEntity, shares: Int, isBuy: Boolean) {
        viewModelScope.launch {
            val p = repository.getPlayerStateSync() ?: return@launch
            val cost = shares * stock.currentPrice
            if (isBuy) {
                if (p.cash < cost) {
                    logEvent("⚠️ Insufficient cash for stock trade!")
                    return@launch
                }
                repository.updateStock(stock.copy(ownedShares = stock.ownedShares + shares))
                repository.savePlayerState(p.copy(cash = p.cash - cost))
                logEvent("📈 Bought $shares shares of ${stock.symbol}!")
            } else {
                if (stock.ownedShares < shares) {
                    logEvent("⚠️ Not enough shares to sell!")
                    return@launch
                }
                repository.updateStock(stock.copy(ownedShares = stock.ownedShares - shares))
                repository.savePlayerState(p.copy(cash = p.cash + cost))
                logEvent("📉 Sold $shares shares of ${stock.symbol} for +$${cost.toInt()}!")
            }
        }
    }

    // --- PROPERTY & FARMING & BUSINESS ---

    fun buyProperty(type: String, name: String, district: String, cost: Double, rentPerDay: Double) {
        viewModelScope.launch {
            val p = repository.getPlayerStateSync() ?: return@launch
            if (p.cash < cost) {
                logEvent("⚠️ Insufficient cash for $name!")
                return@launch
            }
            val prop = PropertyEntity(type = type, name = name, district = district, purchaseCost = cost, rentPerDay = rentPerDay, isRented = true)
            repository.addProperty(prop)
            repository.savePlayerState(p.copy(cash = p.cash - cost))
            logEvent("🏡 Purchased $name in $district!")
        }
    }

    fun plantCrop(plot: FarmPlotEntity, cropName: String) {
        viewModelScope.launch {
            repository.updateFarmPlot(
                plot.copy(cropType = cropName, growthProgress = 0f, isHarvestable = false, waterLevel = 100f)
            )
            logEvent("🌾 Planted $cropName on ${plot.plotName}!")
        }
    }

    fun harvestCrop(plot: FarmPlotEntity, harvestValue: Double) {
        viewModelScope.launch {
            val p = repository.getPlayerStateSync() ?: return@launch
            val crop = plot.cropType
            repository.updateFarmPlot(plot.copy(cropType = "Empty", growthProgress = 0f, isHarvestable = false))
            repository.savePlayerState(p.copy(cash = p.cash + harvestValue, lifetimeEarnings = p.lifetimeEarnings + harvestValue))
            logEvent("🚜 Harvested $crop: +$${harvestValue.toInt()} Cash!")
        }
    }

    fun collectAnimalYield(plot: FarmPlotEntity, unitPrice: Double) {
        viewModelScope.launch {
            val p = repository.getPlayerStateSync() ?: return@launch
            val revenue = plot.animalYield * unitPrice
            repository.updateFarmPlot(plot.copy(animalYield = 0))
            repository.savePlayerState(p.copy(cash = p.cash + revenue))
            logEvent("🥛 Collected products from ${plot.animalType}: +$${revenue.toInt()} Cash!")
        }
    }

    fun startBusiness(name: String, category: String, district: String, cost: Double, dailyRevenue: Double, dailyExpense: Double) {
        viewModelScope.launch {
            val p = repository.getPlayerStateSync() ?: return@launch
            if (p.cash < cost) {
                logEvent("⚠️ Need $${cost.toInt()} cash to open $name!")
                return@launch
            }
            val biz = BusinessEntity(name = name, category = category, district = district, dailyRevenue = dailyRevenue, dailyExpense = dailyExpense)
            repository.addBusiness(biz)
            repository.savePlayerState(p.copy(cash = p.cash - cost))
            logEvent("🏢 Opened new business: $name in $district!")
        }
    }

    fun upgradeBusiness(biz: BusinessEntity, cost: Double) {
        viewModelScope.launch {
            val p = repository.getPlayerStateSync() ?: return@launch
            if (p.cash < cost) {
                logEvent("⚠️ Need $${cost.toInt()} cash to upgrade!")
                return@launch
            }
            val newLevel = biz.level + 1
            repository.updateBusiness(biz.copy(level = newLevel, dailyRevenue = biz.dailyRevenue * 1.5))
            repository.savePlayerState(p.copy(cash = p.cash - cost))
            logEvent("✨ Upgraded ${biz.name} to Level $newLevel!")
        }
    }

    // --- VEHICLES & MINI-GAME ---

    fun buyVehicle(vehicle: VehicleEntity) {
        viewModelScope.launch {
            val p = repository.getPlayerStateSync() ?: return@launch
            if (p.cash < vehicle.purchasePrice) {
                logEvent("⚠️ Need $${vehicle.purchasePrice.toInt()} to buy ${vehicle.name}!")
                return@launch
            }
            repository.updateVehicle(vehicle.copy(isOwned = true))
            repository.savePlayerState(p.copy(cash = p.cash - vehicle.purchasePrice))
            logEvent("🚗 Purchased ${vehicle.name}!")
        }
    }

    fun equipVehicle(selectedVehicle: VehicleEntity) {
        viewModelScope.launch {
            val allVehicles = repository.getVehiclesSync()
            for (v in allVehicles) {
                repository.updateVehicle(v.copy(isEquipped = (v.id == selectedVehicle.id)))
            }
            logEvent("🏎️ Equipped ${selectedVehicle.name} for exploration!")
        }
    }

    fun addMiniGameReward(coinsEarned: Int) {
        viewModelScope.launch {
            val p = repository.getPlayerStateSync() ?: return@launch
            val cashBonus = coinsEarned * 10.0
            repository.savePlayerState(p.copy(cash = p.cash + cashBonus, lifetimeEarnings = p.lifetimeEarnings + cashBonus))
            logEvent("🏁 Delivery Mission Complete! +$${cashBonus.toInt()} Bonus Cash!")
        }
    }

    private fun checkMissions(p: PlayerStateEntity) {
        viewModelScope.launch {
            val missionList = repository.getMissionsSync()
            val totalAssets = p.cash + p.bankBalance + (p.goldOwnedOz * 2400.0)
            for (m in missionList) {
                if (!m.isCompleted) {
                    var completed = false
                    when (m.id) {
                        "m1" -> if (totalAssets >= m.targetAmount) completed = true
                        "m2" -> if (properties.value.isNotEmpty()) completed = true
                        "m3" -> if (businesses.value.isNotEmpty()) completed = true
                        "m4" -> if ((properties.value.size + businesses.value.size) >= m.targetAmount) completed = true
                        "m5" -> if (totalAssets >= m.targetAmount) completed = true
                        "m6" -> if (totalAssets >= m.targetAmount) completed = true
                    }
                    if (completed) {
                        repository.updateMission(m.copy(isCompleted = true))
                        repository.savePlayerState(p.copy(cash = p.cash + m.rewardCash))
                        logEvent("🏆 Mission Completed: '${m.title}'! +$${m.rewardCash.toInt()} Reward!")
                    }
                }
            }
        }
    }
}
