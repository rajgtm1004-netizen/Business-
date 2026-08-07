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
import com.example.data.model.LoanEntity
import com.example.data.model.PlayerStateEntity
import com.example.data.model.StockEntity

@Composable
fun BankingInvestScreen(
    playerState: PlayerStateEntity,
    loans: List<LoanEntity>,
    stocks: List<StockEntity>,
    onDepositBank: (Double) -> Unit,
    onWithdrawBank: (Double) -> Unit,
    onTakeLoan: (String, Double, Double, Int) -> Unit,
    onRepayLoan: (LoanEntity, Double) -> Unit,
    onBuyGold: (Double, Double) -> Unit,
    onSellGold: (Double, Double) -> Unit,
    onTradeStock: (StockEntity, Int, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var subTab by remember { mutableIntStateOf(0) } // 0: Bank & Loans, 1: Gold & Stocks

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
    ) {
        TabRow(
            selectedTabIndex = subTab,
            containerColor = Color(0xFF0F172A),
            contentColor = Color(0xFF3B82F6)
        ) {
            Tab(selected = subTab == 0, onClick = { subTab = 0 }) {
                Text("🏦 Bank & Loans", modifier = Modifier.padding(12.dp), color = if (subTab == 0) Color(0xFF3B82F6) else Color.Gray)
            }
            Tab(selected = subTab == 1, onClick = { subTab = 1 }) {
                Text("📈 Gold & Stocks", modifier = Modifier.padding(12.dp), color = if (subTab == 1) Color(0xFF3B82F6) else Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (subTab == 0) { // BANK & LOANS
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("🏦 First National Bank Account", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Bank Balance: $${String.format("%,.2f", playerState.bankBalance)}", color = Color(0xFF3B82F6), fontWeight = FontWeight.Bold)
                                Text("Credit Score: ${playerState.creditScore}", color = Color(0xFFF59E0B), fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Button(
                                    onClick = { onDepositBank(1000.0) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                                ) {
                                    Text("Deposit $1k")
                                }
                                Button(
                                    onClick = { onWithdrawBank(1000.0) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6))
                                ) {
                                    Text("ATM Withdraw $1k")
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("💳 Active Loans (${loans.size})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                if (loans.isEmpty()) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))) {
                            Text("No active bank loans.", color = Color.Gray, modifier = Modifier.padding(14.dp))
                        }
                    }
                } else {
                    items(loans) { loan ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(loan.loanType, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text("Remaining: $${String.format("%,.0f", loan.remainingAmount)}", color = Color(0xFFEF4444), fontSize = 13.sp)
                                    Text("Due in ${loan.daysRemaining} days • Missed: ${loan.missedPayments}", color = Color.Gray, fontSize = 11.sp)
                                }
                                Button(
                                    onClick = { onRepayLoan(loan, 1000.0) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                                ) {
                                    Text("Repay $1k")
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("💰 Apply for Bank Loan", color = Color(0xFFF59E0B), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                val loanOptions = listOf(
                    LoanOption("Personal Micro Loan", 5000.0, 0.005, 10),
                    LoanOption("Commercial Business Loan", 50000.0, 0.004, 20),
                    LoanOption("Mortgage Home Loan", 250000.0, 0.003, 30),
                    LoanOption("Luxury Fleet Loan", 1000000.0, 0.002, 40)
                )

                items(loanOptions) { item ->
                    val (title, principal, rate, days) = item
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(title, color = Color.White, fontWeight = FontWeight.Bold)
                                Text("Amount: $${String.format("%,.0f", principal)} • Rate: ${(rate * 100)}%/day", color = Color.Gray, fontSize = 12.sp)
                            }
                            Button(
                                onClick = { onTakeLoan(title, principal, rate, days) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6))
                            ) {
                                Text("Borrow")
                            }
                        }
                    }
                }
            } else { // GOLD & STOCKS
                item {
                    val goldPrice = 2400.0
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("🥇 Gold Bullion Reserve", color = Color(0xFFF59E0B), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("Owned: ${String.format("%.2f", playerState.goldOwnedOz)} oz (Value: $${String.format("%,.0f", playerState.goldOwnedOz * goldPrice)})", color = Color.White, fontSize = 13.sp)
                            Text("Spot Price: $${goldPrice.toInt()}/oz", color = Color.Gray, fontSize = 12.sp)

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Button(
                                    onClick = { onBuyGold(1.0, goldPrice) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B))
                                ) {
                                    Text("Buy 1 oz Gold")
                                }
                                Button(
                                    onClick = { onSellGold(1.0, goldPrice) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                                ) {
                                    Text("Sell 1 oz Gold")
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("📊 Global Stock Exchange", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                items(stocks) { stk ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("${stk.companyName} (${stk.symbol})", color = Color.White, fontWeight = FontWeight.Bold)
                                Text("Price: $${String.format("%.2f", stk.currentPrice)} (${if (stk.priceChangePercent >= 0) "+" else ""}${String.format("%.1f", stk.priceChangePercent)}%)", color = if (stk.priceChangePercent >= 0) Color(0xFF10B981) else Color(0xFFEF4444), fontSize = 12.sp)
                                Text("Owned Shares: ${stk.ownedShares}", color = Color.Gray, fontSize = 12.sp)
                            }

                            Row {
                                Button(
                                    onClick = { onTradeStock(stk, 10, true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                    modifier = Modifier.padding(end = 4.dp)
                                ) {
                                    Text("Buy 10")
                                }
                                Button(
                                    onClick = { onTradeStock(stk, 10, false) },
                                    enabled = stk.ownedShares >= 10,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                                ) {
                                    Text("Sell 10")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class LoanOption(val title: String, val principal: Double, val rate: Double, val days: Int)
