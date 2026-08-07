package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.TopStatusHeader
import com.example.ui.minigame.DrivingMiniGame
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                MainGameApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainGameApp(viewModel: GameViewModel) {
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val properties by viewModel.properties.collectAsStateWithLifecycle()
    val farmPlots by viewModel.farmPlots.collectAsStateWithLifecycle()
    val businesses by viewModel.businesses.collectAsStateWithLifecycle()
    val loans by viewModel.loans.collectAsStateWithLifecycle()
    val vehicles by viewModel.vehicles.collectAsStateWithLifecycle()
    val stocks by viewModel.stocks.collectAsStateWithLifecycle()
    val missions by viewModel.missions.collectAsStateWithLifecycle()
    val eventLogs by viewModel.gameEventLog.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var isMiniGameActive by remember { mutableStateOf(false) }

    val tabs = listOf(
        NavTabItem("World", Icons.Default.Public),
        NavTabItem("Life", Icons.Default.Person),
        NavTabItem("Property", Icons.Default.Domain),
        NavTabItem("Business", Icons.Default.Storefront),
        NavTabItem("Banking", Icons.Default.AccountBalance),
        NavTabItem("Garage", Icons.Default.DirectionsCar)
    )

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090D16)),
        containerColor = Color(0xFF090D16),
        topBar = {
            TopStatusHeader(
                playerState = playerState,
                onSpeedChanged = { viewModel.setSpeedMultiplier(it) }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF0F172A),
                contentColor = Color(0xFFF59E0B)
            ) {
                tabs.forEachIndexed { index, tab ->
                    val isSelected = selectedTab == index
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = if (isSelected) Color(0xFFF59E0B) else Color.Gray
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                color = if (isSelected) Color(0xFFF59E0B) else Color.Gray,
                                fontSize = 10.sp
                            )
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> WorldScreen(
                    playerState = playerState,
                    vehicles = vehicles,
                    eventLogs = eventLogs,
                    onDistrictSelected = { viewModel.travelToDistrict(it) },
                    onNavigateToTab = { selectedTab = it },
                    onWorkJob = { name, pay, energy -> viewModel.workJob(name, pay, energy) }
                )
                1 -> LifeJobsScreen(
                    playerState = playerState,
                    onWorkJob = { name, pay, energy -> viewModel.workJob(name, pay, energy) },
                    onEatFood = { name, cost, hunger, health -> viewModel.eatFood(name, cost, hunger, health) },
                    onSleepRest = { loc, cost, energy, health -> viewModel.sleepRest(loc, cost, energy, health) },
                    onChangeOutfit = { viewModel.changeOutfit(it) },
                    onEnrollEducation = { deg, cost -> viewModel.enrollEducation(deg, cost) }
                )
                2 -> PropertyFarmScreen(
                    properties = properties,
                    farmPlots = farmPlots,
                    onBuyProperty = { type, name, dist, cost, rent -> viewModel.buyProperty(type, name, dist, cost, rent) },
                    onPlantCrop = { plot, crop -> viewModel.plantCrop(plot, crop) },
                    onHarvestCrop = { plot, valAmount -> viewModel.harvestCrop(plot, valAmount) },
                    onCollectAnimalYield = { plot, price -> viewModel.collectAnimalYield(plot, price) }
                )
                3 -> BusinessEmpireScreen(
                    businesses = businesses,
                    onStartBusiness = { title, cat, dist, cost, rev, exp -> viewModel.startBusiness(title, cat, dist, cost, rev, exp) },
                    onUpgradeBusiness = { biz, cost -> viewModel.upgradeBusiness(biz, cost) }
                )
                4 -> BankingInvestScreen(
                    playerState = playerState,
                    loans = loans,
                    stocks = stocks,
                    onDepositBank = { viewModel.depositToBank(it) },
                    onWithdrawBank = { viewModel.withdrawFromBank(it) },
                    onTakeLoan = { type, amt, rate, days -> viewModel.takeBankLoan(type, amt, rate, days) },
                    onRepayLoan = { loan, amt -> viewModel.repayLoan(loan, amt) },
                    onBuyGold = { oz, price -> viewModel.buyGold(oz, price) },
                    onSellGold = { oz, price -> viewModel.sellGold(oz, price) },
                    onTradeStock = { stock, shares, isBuy -> viewModel.tradeStock(stock, shares, isBuy) }
                )
                5 -> Column {
                    GarageVehiclesScreen(
                        vehicles = vehicles,
                        onBuyVehicle = { viewModel.buyVehicle(it) },
                        onEquipVehicle = { viewModel.equipVehicle(it) },
                        onStartMiniGame = { isMiniGameActive = true }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    MissionsAchievementsScreen(
                        playerState = playerState,
                        missions = missions
                    )
                }
            }

            // Interactive Driving Mini-Game Modal
            if (isMiniGameActive) {
                DrivingMiniGame(
                    vehicle = vehicles.find { it.isEquipped },
                    onGameFinished = { coins ->
                        viewModel.addMiniGameReward(coins)
                        isMiniGameActive = false
                    },
                    onCancel = { isMiniGameActive = false }
                )
            }
        }
    }
}

private data class NavTabItem(val label: String, val icon: ImageVector)
