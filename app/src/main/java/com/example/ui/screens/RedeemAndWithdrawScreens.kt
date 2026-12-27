package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AppCatalog
import com.example.data.COINS_PER_INR
import com.example.data.L
import com.example.data.MIN_WITHDRAWAL_COINS
import com.example.data.MIN_WITHDRAWAL_INR
import com.example.data.RedeemRequest
import com.example.data.RewardCatalogItem
import com.example.data.WalletState
import com.example.data.WithdrawalRequest
import com.example.ui.components.CoinPill
import com.example.ui.components.ComplianceNoticeCard
import com.example.ui.components.MagicTopBar
import com.example.ui.components.StatusBadge

@Composable
fun RedeemStoreScreen(
    isHindi: Boolean,
    wallet: WalletState?,
    redemptions: List<RedeemRequest>,
    onBack: () -> Unit,
    onRequestRedeem: (RewardCatalogItem) -> Unit,
) {
    BackHandler(onBack = onBack)
    val available = wallet?.availableCoins ?: 0L

    Column(modifier = Modifier.fillMaxSize()) {
        MagicTopBar(
            title = L(isHindi, "रिडीम स्टोर", "Redeem Store"),
            subtitle = L(isHindi, "केवल अधिकृत गिफ्ट कार्ड प्रदाता", "Authorized reward providers only"),
            onBack = onBack,
            trailing = { CoinPill(coins = available) },
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                ComplianceNoticeCard(
                    title = L(isHindi, "कोई नकली कोड नहीं", "Zero Fake Codes"),
                    message = L(
                        isHindi,
                        "रिडीम कोड केवल अधिकृत और वित्तपोषित प्रदाता स्टॉक से जारी होते हैं। अभी उपलब्ध बैलेंस: $available कॉइन।",
                        "Gift codes are only issued from authorized, funded reward inventory—never generated locally. Available verified balance: $available coins.",
                    ),
                )
            }

            items(AppCatalog.rewards) { item ->
                val canAfford = available >= item.coinCost
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.brand, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = L(isHindi, item.titleHi, item.titleEn),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            CoinPill(coins = item.coinCost)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatusBadge(
                                text = L(isHindi, "प्रदाता स्टॉक आवश्यक", "Authorized Stock Pending"),
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Button(
                                onClick = { onRequestRedeem(item) },
                                enabled = canAfford,
                                modifier = Modifier.testTag("redeem_btn_${item.sku.lowercase()}"),
                            ) {
                                Text(
                                    if (canAfford) L(isHindi, "अनुरोध करें", "Request")
                                    else L(isHindi, "कॉइन कम हैं", "Locked"),
                                )
                            }
                        }
                    }
                }
            }

            if (redemptions.isNotEmpty()) {
                item {
                    Text(
                        text = L(isHindi, "रिडीम इतिहास", "Redemption History"),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                items(redemptions) { req ->
                    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainer) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(L(isHindi, req.titleHi, req.titleEn), style = MaterialTheme.typography.titleMedium)
                                Text(req.redeemCode, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            StatusBadge(
                                text = req.status,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WithdrawScreen(
    isHindi: Boolean,
    wallet: WalletState?,
    ageConfirmed: Boolean,
    withdrawals: List<WithdrawalRequest>,
    onBack: () -> Unit,
    onSubmitWithdrawal: (method: String, inrAmount: Long, accountInput: String, ifscCode: String, onDone: () -> Unit) -> Unit,
    onCancelWithdrawal: (String) -> Unit,
) {
    BackHandler(onBack = onBack)
    val available = wallet?.availableCoins ?: 0L
    var method by remember { mutableStateOf("upi") }
    var amountInput by remember { mutableStateOf("100") }
    var accountInput by remember { mutableStateOf("") }
    var ifscInput by remember { mutableStateOf("") }

    val parsedInr = amountInput.toLongOrNull() ?: 0L
    val coinsNeeded = parsedInr * COINS_PER_INR
    val canSubmit = ageConfirmed && available >= MIN_WITHDRAWAL_COINS && coinsNeeded in MIN_WITHDRAWAL_COINS..available && accountInput.isNotBlank()

    Column(modifier = Modifier.fillMaxSize()) {
        MagicTopBar(
            title = L(isHindi, "निकासी (INR)", "INR Withdrawal"),
            subtitle = L(isHindi, "न्यूनतम ₹$MIN_WITHDRAWAL_INR ($MIN_WITHDRAWAL_COINS कॉइन)", "Min ₹$MIN_WITHDRAWAL_INR ($MIN_WITHDRAWAL_COINS coins)"),
            onBack = onBack,
            trailing = { CoinPill(coins = available) },
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                ComplianceNoticeCard(
                    title = L(isHindi, "अनुपालन, आयु और अभिभावक सुरक्षा", "Compliance, Age & Guardian Oversight"),
                    message = L(
                        isHindi,
                        "हम कभी भी UPI PIN, बैंक पासवर्ड या OTP नहीं मांगते। नाबालिग उपयोगकर्ता वास्तविक भुगतान या वित्तीय खातों का संचालन न करें—यह व्यवस्था केवल अभिभावक की निगरानी और अधिकृत पेमेंट प्रोवाइडर स्वीकृति के बाद ही सक्रिय होती है।",
                        "We NEVER ask for UPI PINs, bank passwords, or OTPs. Minors must not manage real-money payouts or financial accounts—live payouts require guardian/adult oversight and confirmed authorization from an approved payment provider.",
                    ),
                )
            }

            item {
                Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(
                                selected = method == "upi",
                                onClick = { method = "upi"; accountInput = "" },
                                label = { Text("UPI") },
                                modifier = Modifier.testTag("withdraw_method_upi"),
                            )
                            FilterChip(
                                selected = method == "bank_transfer",
                                onClick = { method = "bank_transfer"; accountInput = "" },
                                label = { Text(L(isHindi, "बैंक खाता", "Bank Account")) },
                                modifier = Modifier.testTag("withdraw_method_bank"),
                            )
                        }

                        OutlinedTextField(
                            value = amountInput,
                            onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) amountInput = it },
                            label = { Text(L(isHindi, "राशि (₹100 – ₹5000)", "Amount (₹100 – ₹5000)")) },
                            supportingText = {
                                Text(L(isHindi, "आवश्यक कॉइन: $coinsNeeded • कोई छिपा शुल्क नहीं", "Coins required: $coinsNeeded • Zero hidden fees"))
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("withdraw_amount_input"),
                        )

                        OutlinedTextField(
                            value = accountInput,
                            onValueChange = { accountInput = it },
                            label = {
                                Text(
                                    if (method == "upi") L(isHindi, "UPI आईडी (name@upi)", "UPI ID (name@upi)")
                                    else L(isHindi, "बैंक खाता संख्या", "Bank Account Number"),
                                )
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("withdraw_account_input"),
                        )

                        if (method == "bank_transfer") {
                            OutlinedTextField(
                                value = ifscInput,
                                onValueChange = { ifscInput = it.uppercase().take(11) },
                                label = { Text("IFSC Code") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("withdraw_ifsc_input"),
                            )
                        }

                        if (!ageConfirmed) {
                            Text(
                                text = L(isHindi, "निकासी से पहले प्रोफ़ाइल में 18+ आयु पुष्टि आवश्यक है।", "Please confirm 18+ eligibility in Profile before withdrawing."),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        } else if (available < MIN_WITHDRAWAL_COINS) {
                            Text(
                                text = L(
                                    isHindi,
                                    "निकासी के लिए कम से कम $MIN_WITHDRAWAL_COINS सत्यापित कॉइन आवश्यक हैं (उपलब्ध: $available)।",
                                    "Minimum $MIN_WITHDRAWAL_COINS verified coins required (available: $available).",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Button(
                            onClick = {
                                onSubmitWithdrawal(method, parsedInr, accountInput, ifscInput) {
                                    accountInput = ""
                                    ifscInput = ""
                                }
                            },
                            enabled = canSubmit,
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("withdraw_submit_button"),
                        ) {
                            Text(L(isHindi, "निकासी अनुरोध भेजें", "Submit Withdrawal Request"))
                        }
                    }
                }
            }

            item {
                Text(
                    text = L(isHindi, "निकासी इतिहास (${withdrawals.size})", "Withdrawal History (${withdrawals.size})"),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            items(withdrawals) { req ->
                Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainer) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("₹${req.inrAmount} • ${req.method.uppercase()}", style = MaterialTheme.typography.titleMedium)
                            StatusBadge(
                                text = req.status,
                                containerColor = when (req.status) {
                                    "paid" -> MaterialTheme.colorScheme.tertiaryContainer
                                    "rejected", "cancelled" -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.secondaryContainer
                                },
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Text(
                            "${req.withdrawalCode} • ${req.accountLabel}" + if (req.utrReference.isNotBlank()) " • UTR: ${req.utrReference}" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (req.status == "pending_review") {
                            OutlinedButton(onClick = { onCancelWithdrawal(req.id) }) {
                                Text(L(isHindi, "अनुरोध रद्द करें", "Cancel Request"))
                            }
                        }
                    }
                }
            }
        }
    }
}
