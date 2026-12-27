package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppCatalog
import com.example.data.COINS_PER_INR
import com.example.data.CoinTransaction
import com.example.data.L
import com.example.data.TaskCatalogItem
import com.example.data.TaskCompletion
import com.example.data.UserProfile
import com.example.data.WalletState
import com.example.ui.components.AsyncDrawableBanner
import com.example.ui.components.CoinPill
import com.example.ui.components.ComplianceNoticeCard
import com.example.ui.components.GoldSurfaceCard
import com.example.ui.components.StatusBadge

@Composable
fun HomeScreen(
    isHindi: Boolean,
    profile: UserProfile?,
    wallet: WalletState?,
    completions: List<TaskCompletion>,
    transactions: List<CoinTransaction>,
    todayKey: String,
    onClaimDaily: (TaskCatalogItem) -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onToggleLanguage: () -> Unit,
) {
    val available = wallet?.availableCoins ?: 0L
    val pendingFromTx = transactions.filter { it.status == "pending" && it.type == "credit" }.sumOf { it.coins }
    val pendingTotal = maxOf(wallet?.pendingCoins ?: 0L, pendingFromTx)
    val dailyTask = AppCatalog.tasks.first()
    val dailyClaimedToday = completions.any { it.taskKey == dailyTask.key && it.dateKey == todayKey }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = L(isHindi, "नमस्ते,", "Welcome back,"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = profile?.displayName?.ifBlank { "Magic Player" } ?: "Magic Player",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Surface(
                    onClick = onToggleLanguage,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.testTag("home_language_toggle"),
                ) {
                    Text(
                        text = if (isHindi) "हिंदी | EN" else "EN | हिंदी",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }
        }

        item {
            // Luxury Hero Wallet Banner with generated obsidian-gold constellation art
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(MaterialTheme.colorScheme.surfaceContainer),
            ) {
                AsyncDrawableBanner(
                    drawableRes = R.drawable.img_hero_dashboard,
                    contentDescription = "Magic Earn dashboard banner",
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.65f),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = L(isHindi, "मैजिक कॉइन वॉलेट", "MAGIC COIN WALLET"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        StatusBadge(
                            text = L(isHindi, "₹${available / COINS_PER_INR}", "₹${available / COINS_PER_INR}"),
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            contentColor = MaterialTheme.colorScheme.primary,
                        )
                    }

                    Column {
                        Text(
                            text = "$available",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = L(isHindi, "सत्यापित उपलब्ध कॉइन", "Verified Available Coins"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StatusBadge(
                            text = L(isHindi, "लंबित: $pendingTotal", "Pending: $pendingTotal"),
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        StatusBadge(
                            text = L(isHindi, "स्ट्रीक: ${profile?.dailyStreak ?: 0} दिन", "Streak: ${profile?.dailyStreak ?: 0}d"),
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                }
            }
        }

        item {
            GoldSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (dailyClaimedToday) Icons.Filled.CheckCircle else Icons.Filled.LocalFireDepartment,
                            contentDescription = "Daily Check-In",
                            tint = if (dailyClaimedToday) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = L(isHindi, dailyTask.titleHi, dailyTask.titleEn),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = L(isHindi, "+${dailyTask.rewardCoins} कॉइन (सत्यापन लंबित)", "+${dailyTask.rewardCoins} coins (server-verified)"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = { onClaimDaily(dailyTask) },
                        enabled = !dailyClaimedToday,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier.testTag("home_daily_checkin_button"),
                    ) {
                        Text(
                            text = if (dailyClaimedToday) {
                                L(isHindi, "दर्ज", "Claimed")
                            } else {
                                L(isHindi, "चेक-इन", "Check In")
                            },
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = L(isHindi, "त्वरित सेवाएं", "Quick Actions"),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(10.dp))
            val actions = listOf(
                Triple(L(isHindi, "मिनी गेम्स", "Mini Games"), Icons.Filled.SportsEsports, AppDestination.Games),
                Triple(L(isHindi, "GK क्विज़", "GK Quiz"), Icons.Filled.Quiz, AppDestination.Quiz),
                Triple(L(isHindi, "दैनिक टास्क", "Daily Tasks"), Icons.Filled.Checklist, AppDestination.Tasks),
                Triple(L(isHindi, "रेफर करें", "Refer"), Icons.Filled.GroupAdd, AppDestination.Referral),
                Triple(L(isHindi, "रिडीम स्टोर", "Redeem Store"), Icons.Filled.CardGiftcard, AppDestination.Redeem),
                Triple(L(isHindi, "निकासी", "Withdraw"), Icons.Filled.Payments, AppDestination.Withdraw),
                Triple(L(isHindi, "वॉलेट", "Wallet"), Icons.Filled.AccountBalanceWallet, AppDestination.Wallet),
                Triple(L(isHindi, "इतिहास", "History"), Icons.Filled.History, AppDestination.Transactions),
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                actions.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        pair.forEach { (label, icon, dest) ->
                            QuickActionTile(
                                title = label,
                                icon = icon,
                                onClick = { onNavigate(dest) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_action_${dest.name.lowercase()}"),
                            )
                        }
                    }
                }
            }
        }

        if (transactions.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = L(isHindi, "हाल के लेन-देन", "Recent Activity"),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = L(isHindi, "सभी देखें", "View all"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onNavigate(AppDestination.Transactions) }
                            .padding(horizontal = 8.dp, vertical = 12.dp),
                    )
                }
            }
            items(minOf(3, transactions.size)) { index ->
                val tx = transactions[index]
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = L(isHindi, tx.titleHi, tx.titleEn),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = when (tx.status) {
                                    "verified" -> L(isHindi, "सत्यापित", "Verified")
                                    "rejected" -> L(isHindi, "अस्वीकृत", "Rejected")
                                    else -> L(isHindi, "सर्वर सत्यापन लंबित", "Pending server verification")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        CoinPill(coins = tx.coins)
                    }
                }
            }
        }

        item {
            ComplianceNoticeCard(
                title = L(isHindi, "पारदर्शी और सुरक्षित इनाम", "Transparent & Compliant"),
                message = L(
                    isHindi,
                    "उपलब्ध बैलेंस केवल सर्वर सत्यापन के बाद अपडेट होता है। कोई सट्टा, नकली बैलेंस या नकली कोड नहीं।",
                    "Available balance updates strictly via server verification. No gambling, no fake balances, and no fabricated codes.",
                ),
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}
