package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.L
import com.example.data.SupportTicket
import com.example.data.UserProfile
import com.example.ui.components.ComplianceNoticeCard
import com.example.ui.components.GoldSurfaceCard
import com.example.ui.components.MagicTopBar
import com.example.ui.components.StatusBadge

@Composable
fun ProfileScreen(
    isHindi: Boolean,
    isAdmin: Boolean,
    profile: UserProfile?,
    onToggleLanguage: (String) -> Unit,
    onUpdateAgeConfirmed: (Boolean) -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onSignOut: () -> Unit,
    onRequestDeleteAccount: () -> Unit,
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(L(isHindi, "खाता हटाने का अनुरोध?", "Request Account Deletion?")) },
            text = {
                Text(
                    L(
                        isHindi,
                        "आपका खाता 'pending_deletion' स्थिति में चिह्नित हो जाएगा और आप साइन आउट हो जाएंगे।",
                        "Your account will be marked pending deletion and you will be signed out immediately.",
                    ),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onRequestDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(L(isHindi, "पुष्टि करें", "Confirm"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(L(isHindi, "रद्द करें", "Cancel"))
                }
            },
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            GoldSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "User avatar",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.displayName?.ifBlank { "Magic Player" } ?: "Magic Player",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "ID: ${profile?.userCode.orEmpty().ifBlank { "—" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        if (!profile?.email.isNullOrBlank()) {
                            Text(
                                text = profile?.email ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(L(isHindi, "भाषा / Language", "Language / भाषा"), style = MaterialTheme.typography.titleMedium)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = isHindi,
                                onClick = { onToggleLanguage("hi") },
                                label = { Text("हिंदी") },
                                modifier = Modifier.testTag("profile_lang_hi"),
                            )
                            FilterChip(
                                selected = !isHindi,
                                onClick = { onToggleLanguage("en") },
                                label = { Text("EN") },
                                modifier = Modifier.testTag("profile_lang_en"),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = L(isHindi, "18+ पात्रता पुष्टि", "18+ Eligibility Confirmation"),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = L(isHindi, "निकासी सुविधाओं के लिए अनिवार्य", "Required before real-money withdrawals"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = profile?.ageConfirmed18Plus == true,
                            onCheckedChange = onUpdateAgeConfirmed,
                            modifier = Modifier.testTag("profile_age_switch"),
                        )
                    }
                }
            }
        }

        if (isAdmin) {
            item {
                ProfileRowItem(
                    icon = Icons.Filled.AdminPanelSettings,
                    title = L(isHindi, "एडमिन पैनल", "Admin Panel"),
                    subtitle = L(isHindi, "सिस्टम मेट्रिक्स और बैकएंड चेकलिस्ट", "Role-protected dashboard"),
                    onClick = { onNavigate(AppDestination.Admin) },
                    modifier = Modifier.testTag("profile_admin_button"),
                )
            }
        }

        item {
            ProfileRowItem(
                icon = Icons.AutoMirrored.Filled.Help,
                title = L(isHindi, "सहायता और समर्थन", "Help & Support"),
                subtitle = L(isHindi, "टिकट दर्ज करें या स्थिति देखें", "Raise a ticket or track status"),
                onClick = { onNavigate(AppDestination.Support) },
                modifier = Modifier.testTag("profile_support_button"),
            )
        }
        item {
            ProfileRowItem(
                icon = Icons.Filled.Description,
                title = L(isHindi, "गोपनीयता नीति", "Privacy Policy"),
                subtitle = L(isHindi, "डेटा सुरक्षा व खाता हटाने के नियम", "Data safety & retention"),
                onClick = { onNavigate(AppDestination.Privacy) },
            )
        }
        item {
            ProfileRowItem(
                icon = Icons.Filled.Gavel,
                title = L(isHindi, "नियम और शर्तें", "Terms & Conditions"),
                subtitle = L(isHindi, "कोई सट्टा नहीं • पारदर्शी नियम", "No gambling • transparent rules"),
                onClick = { onNavigate(AppDestination.Terms) },
            )
        }
        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("profile_sign_out_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Text(L(isHindi, " साइन आउट करें", " Sign Out"))
            }
        }
        item {
            TextButton(
                onClick = { showDeleteDialog = true },
                modifier = Modifier.fillMaxWidth().testTag("profile_delete_account_button"),
            ) {
                Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Text(
                    L(isHindi, " खाता हटाने का अनुरोध करें", " Request Account Deletion"),
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ProfileRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun SupportScreen(
    isHindi: Boolean,
    tickets: List<SupportTicket>,
    onBack: () -> Unit,
    onSubmitTicket: (subject: String, message: String, category: String, onDone: () -> Unit) -> Unit,
) {
    BackHandler(onBack = onBack)
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("wallet") }

    Column(modifier = Modifier.fillMaxSize()) {
        MagicTopBar(
            title = L(isHindi, "सहायता और समर्थन", "Help & Support"),
            onBack = onBack,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("wallet", "withdrawal", "game", "account").forEach { cat ->
                                FilterChip(
                                    selected = category == cat,
                                    onClick = { category = cat },
                                    label = { Text(cat.replaceFirstChar { it.uppercase() }) },
                                )
                            }
                        }
                        OutlinedTextField(
                            value = subject,
                            onValueChange = { subject = it.take(100) },
                            label = { Text(L(isHindi, "विषय", "Subject")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("support_subject_input"),
                        )
                        OutlinedTextField(
                            value = message,
                            onValueChange = { message = it.take(1000) },
                            label = { Text(L(isHindi, "अपनी समस्या लिखें", "Describe your issue")) },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth().testTag("support_message_input"),
                        )
                        Button(
                            onClick = {
                                onSubmitTicket(subject, message, category) {
                                    subject = ""
                                    message = ""
                                }
                            },
                            enabled = subject.length >= 3 && message.length >= 5,
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("support_submit_button"),
                        ) {
                            Text(L(isHindi, "टिकट भेजें", "Submit Ticket"))
                        }
                    }
                }
            }
            items(tickets) { t ->
                Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainer) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(t.subject, style = MaterialTheme.typography.titleMedium)
                            Text(t.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                        }
                        StatusBadge(t.status, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
            }
        }
    }
}

@Composable
fun LegalDocumentScreen(
    title: String,
    sections: List<Pair<String, String>>,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    Column(modifier = Modifier.fillMaxSize()) {
        MagicTopBar(title = title, onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(sections) { (heading, body) ->
                Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainer) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(heading, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminPanelScreen(
    isHindi: Boolean,
    isAdmin: Boolean,
    totalUsers: Int?,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    LaunchedEffect(isAdmin) {
        if (isAdmin) onRefresh()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MagicTopBar(
            title = L(isHindi, "एडमिन डैशबोर्ड", "Admin Dashboard"),
            subtitle = L(isHindi, "केवल अधिकृत व्यवस्थापक", "Protected administrator console"),
            onBack = onBack,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!isAdmin) {
                item {
                    ComplianceNoticeCard(
                        title = L(isHindi, "पहुँच अस्वीकृत", "Access Restricted"),
                        message = L(isHindi, "यह अनुभाग केवल अधिकृत एडमिन खाते के लिए है।", "This section is restricted to verified administrators."),
                    )
                }
            } else {
                item {
                    GoldSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(L(isHindi, "कुल पंजीकृत उपयोगकर्ता (Firestore)", "Registered Users (Firestore)"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Text(totalUsers?.toString() ?: "—", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                }
                item {
                    ComplianceNoticeCard(
                        title = L(isHindi, "Node.js + MongoDB बैकएंड स्थिति", "Node.js + MongoDB Backend Architecture"),
                        message = L(
                            isHindi,
                            "पूर्ण Mongoose स्कीमा (Users, Wallets, Transactions, Tasks, Withdrawals, Referrals, AuditLogs) और HMAC-वेरिफाइड पेआउट वेबहुक `/backend/` में तैयार हैं। लाइव पेआउट से पहले MongoDB Atlas, SMS OTP और अधिकृत पेमेंट प्रदाता कुंजियाँ जोड़ें।",
                            "Complete Mongoose schemas (Users, Wallets, Transactions, Tasks, Withdrawals, Referrals, AuditLogs) and HMAC-verified payout webhooks are ready in `/backend/`. Connect MongoDB Atlas, SMS OTP, and approved payout keys before enabling live payouts.",
                        ),
                    )
                }
            }
        }
    }
}
