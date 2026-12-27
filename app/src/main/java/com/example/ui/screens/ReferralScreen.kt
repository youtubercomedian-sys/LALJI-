package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.L
import com.example.data.ReferralRecord
import com.example.data.UserProfile
import com.example.ui.components.CoinPill
import com.example.ui.components.ComplianceNoticeCard
import com.example.ui.components.GoldSurfaceCard
import com.example.ui.components.MagicTopBar
import com.example.ui.components.StatusBadge

@Composable
fun ReferralScreen(
    isHindi: Boolean,
    profile: UserProfile?,
    referrals: List<ReferralRecord>,
    onBack: () -> Unit,
    onSubmitReferralCode: (String) -> Unit,
    onCopiedToast: (String) -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val code = profile?.referralCode.orEmpty().ifBlank { "—" }
    var friendCode by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        MagicTopBar(
            title = L(isHindi, "रेफर और कमाएं", "Referral Program"),
            subtitle = L(isHindi, "सत्यापित मित्र जुड़ने पर 50 कॉइन", "50 coins per qualified friend"),
            onBack = onBack,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                GoldSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = L(isHindi, "आपका रेफरल कोड", "YOUR REFERRAL CODE"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = code,
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Referral Code", code))
                                    onCopiedToast(L(isHindi, "कोड कॉपी हो गया", "Code copied"))
                                },
                                modifier = Modifier.weight(1f).testTag("referral_copy_button"),
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text(L(isHindi, "कॉपी", "Copy"))
                            }
                            Button(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            L(
                                                isHindi,
                                                "Magic Earn से जुड़ें और कौशल गेम्स व क्विज़ खेलें! मेरा रेफरल कोड: $code",
                                                "Join Magic Earn for skill games & GK quizzes! Use my referral code: $code",
                                            ),
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share Referral Code"))
                                },
                                modifier = Modifier.weight(1f).testTag("referral_share_button"),
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text(L(isHindi, "शेयर", "Share"))
                            }
                        }
                    }
                }
            }

            item {
                ComplianceNoticeCard(
                    title = L(isHindi, "धोखाधड़ी रोकथाम नियम", "Anti-Abuse Rules"),
                    message = L(
                        isHindi,
                        "नकली या डुप्लीकेट खातों पर कोई रेफरल बोनस नहीं मिलता। मित्र द्वारा 3 सत्यापित टास्क पूरे करने के बाद ही इनाम अनलॉक होता है।",
                        "No instant signup rewards. Duplicate/device-linked accounts are blocked. Referral bonus unlocks only after 3 verified tasks.",
                    ),
                )
            }

            item {
                Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = L(isHindi, "क्या आपके पास मित्र का कोड है?", "Have a Friend's Code?"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        OutlinedTextField(
                            value = friendCode,
                            onValueChange = { friendCode = it.uppercase().take(20) },
                            label = { Text(L(isHindi, "रेफरल कोड दर्ज करें", "Enter referral code")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("referral_code_input"),
                        )
                        Button(
                            onClick = {
                                onSubmitReferralCode(friendCode)
                                friendCode = ""
                            },
                            enabled = friendCode.length >= 4,
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("referral_submit_button"),
                        ) {
                            Text(L(isHindi, "सत्यापन के लिए भेजें", "Submit Code"))
                        }
                    }
                }
            }

            item {
                Text(
                    text = L(isHindi, "रेफरल इतिहास (${referrals.size})", "Referral History (${referrals.size})"),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            if (referrals.isEmpty()) {
                item {
                    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainer) {
                        Text(
                            text = L(isHindi, "अभी कोई रेफरल रिकॉर्ड नहीं है।", "No referral records yet."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                        )
                    }
                }
            } else {
                items(referrals) { rec ->
                    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainer) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(rec.referredCode, style = MaterialTheme.typography.titleMedium)
                                StatusBadge(
                                    text = when (rec.status) {
                                        "qualified" -> L(isHindi, "योग्य", "Qualified")
                                        "rejected" -> L(isHindi, "अस्वीकृत", "Rejected")
                                        else -> L(isHindi, "पात्रता लंबित", "Pending Eligibility")
                                    },
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                            CoinPill(coins = rec.bonusCoins)
                        }
                    }
                }
            }
        }
    }
}
