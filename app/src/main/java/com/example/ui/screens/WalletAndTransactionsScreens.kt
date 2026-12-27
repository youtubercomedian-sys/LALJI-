package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.COINS_PER_INR
import com.example.data.CoinTransaction
import com.example.data.L
import com.example.data.WalletState
import com.example.ui.components.CoinPill
import com.example.ui.components.ComplianceNoticeCard
import com.example.ui.components.GoldSurfaceCard
import com.example.ui.components.MagicTopBar
import com.example.ui.components.StatusBadge

@Composable
fun WalletScreen(
    isHindi: Boolean,
    wallet: WalletState?,
    transactions: List<CoinTransaction>,
    onNavigate: (AppDestination) -> Unit,
) {
    val available = wallet?.availableCoins ?: 0L
    val pendingFromTx = transactions.filter { it.status == "pending" && it.type == "credit" }.sumOf { it.coins }
    val pending = maxOf(wallet?.pendingCoins ?: 0L, pendingFromTx)
    val locked = wallet?.lockedForWithdrawalCoins ?: 0L
    val earned = wallet?.totalEarnedCoins ?: 0L
    val redeemed = wallet?.totalRedeemedCoins ?: 0L

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                text = L(isHindi, "मैजिक कॉइन वॉलेट", "Magic Coin Wallet"),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = L(isHindi, "100 मैजिक कॉइन = ₹1 (सर्वर-नियंत्रित लेजर)", "100 Magic Coins = ₹1 (Server-controlled ledger)"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            GoldSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = L(isHindi, "उपलब्ध सत्यापित बैलेंस", "AVAILABLE VERIFIED BALANCE"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Text(
                            text = "$available",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "≈ ₹${available / COINS_PER_INR}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = { onNavigate(AppDestination.Withdraw) },
                            modifier = Modifier.weight(1f).testTag("wallet_withdraw_button"),
                        ) {
                            Icon(Icons.Filled.Payments, contentDescription = null)
                            Spacer(Modifier.height(0.dp))
                            Text(L(isHindi, " निकासी", " Withdraw"))
                        }
                        OutlinedButton(
                            onClick = { onNavigate(AppDestination.Redeem) },
                            modifier = Modifier.weight(1f).testTag("wallet_redeem_button"),
                        ) {
                            Icon(Icons.Filled.CardGiftcard, contentDescription = null)
                            Text(L(isHindi, " रिडीम", " Redeem"))
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricBox(L(isHindi, "सत्यापन लंबित", "Pending Coins"), "$pending", Modifier.weight(1f))
                MetricBox(L(isHindi, "होल्ड कॉइन", "Locked"), "$locked", Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricBox(L(isHindi, "कुल अर्जित", "Total Earned"), "$earned", Modifier.weight(1f))
                MetricBox(L(isHindi, "कुल रिडीम", "Redeemed"), "$redeemed", Modifier.weight(1f))
            }
        }

        item {
            OutlinedButton(
                onClick = { onNavigate(AppDestination.Transactions) },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("wallet_history_button"),
            ) {
                Icon(Icons.Filled.History, contentDescription = null)
                Text(L(isHindi, " पूरा लेन-देन इतिहास देखें (${transactions.size})", " View Full Ledger History (${transactions.size})"))
            }
        }

        item {
            ComplianceNoticeCard(
                title = L(isHindi, "सुरक्षा नियम", "Security Invariant"),
                message = L(
                    isHindi,
                    "उपयोगकर्ता अपना वॉलेट बैलेंस सीधे नहीं बदल सकते। सभी लेन-देन अपरिवर्तनीय रिकॉर्ड के रूप में सर्वर पर जांचे जाते हैं।",
                    "Users can never directly edit wallet balances. All coin credits require server-side verification inside the immutable ledger.",
                ),
            )
        }
    }
}

@Composable
private fun MetricBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun TransactionsScreen(
    isHindi: Boolean,
    transactions: List<CoinTransaction>,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    Column(modifier = Modifier.fillMaxSize()) {
        MagicTopBar(
            title = L(isHindi, "लेन-देन इतिहास", "Transaction History"),
            subtitle = L(isHindi, "अपरिवर्तनीय कॉइन लेजर", "Immutable Coin Ledger"),
            onBack = onBack,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (transactions.isEmpty()) {
                item {
                    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
                        Text(
                            text = L(
                                isHindi,
                                "अभी कोई लेन-देन नहीं है। चेक-इन या मिनी गेम खेलकर शुरुआत करें!",
                                "No transactions recorded yet. Try Daily Check-In or a skill game to start!",
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                        )
                    }
                }
            } else {
                items(transactions) { tx ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = L(isHindi, tx.titleHi, tx.titleEn),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = tx.transactionCode,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                val (statusText, bg, fg) = when (tx.status) {
                                    "verified" -> Triple(
                                        L(isHindi, "सत्यापित", "Verified"),
                                        MaterialTheme.colorScheme.tertiaryContainer,
                                        MaterialTheme.colorScheme.onTertiaryContainer,
                                    )
                                    "rejected" -> Triple(
                                        L(isHindi, "अस्वीकृत", "Rejected"),
                                        MaterialTheme.colorScheme.errorContainer,
                                        MaterialTheme.colorScheme.onErrorContainer,
                                    )
                                    else -> Triple(
                                        L(isHindi, "सत्यापन लंबित", "Pending Verification"),
                                        MaterialTheme.colorScheme.secondaryContainer,
                                        MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                                StatusBadge(statusText, bg, fg)
                            }
                            CoinPill(coins = tx.coins)
                        }
                    }
                }
            }
        }
    }
}
