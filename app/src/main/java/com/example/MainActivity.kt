package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ADMIN_EMAIL
import com.example.data.L
import com.example.data.MagicEarnRepository
import com.example.data.UiState
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.performSignOut
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AppDestination
import com.example.ui.screens.DailyTasksScreen
import com.example.ui.screens.GamesHubScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LegalDocumentScreen
import com.example.ui.screens.PlayableMiniGameScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.RedeemStoreScreen
import com.example.ui.screens.ReferralScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.screens.WithdrawScreen
import com.example.ui.theme.MagicEarnTheme
import com.example.ui.viewmodel.MagicEarnViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MagicEarnRoot()
        }
    }
}

@Composable
private fun MagicEarnRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var guestLangHindi by remember { mutableStateOf(true) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (currentUser == null) {
        MagicEarnTheme(isHindi = guestLangHindi) {
            AuthScreen(
                isHindi = guestLangHindi,
                onToggleLanguage = { guestLangHindi = it },
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            )
        }
    } else {
        val uid = currentUser!!.uid
        val displayFallback = currentUser?.displayName ?: "Magic Player"
        val isAdmin = currentUser?.email == ADMIN_EMAIL && currentUser?.isEmailVerified == true
        key(uid) {
            val context = LocalContext.current
            val vm: MagicEarnViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        MagicEarnViewModel(
                            uid = uid,
                            repository = MagicEarnRepository(context.applicationContext),
                            displayNameFallback = displayFallback,
                        )
                    }
                },
            )
            MagicEarnAppShell(viewModel = vm, isAdmin = isAdmin)
        }
    }
}

@Composable
private fun MagicEarnAppShell(
    viewModel: MagicEarnViewModel,
    isAdmin: Boolean,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val walletState by viewModel.walletState.collectAsStateWithLifecycle()
    val txState by viewModel.transactionsState.collectAsStateWithLifecycle()
    val completionsState by viewModel.taskCompletionsState.collectAsStateWithLifecycle()
    val referralsState by viewModel.referralsState.collectAsStateWithLifecycle()
    val withdrawalsState by viewModel.withdrawalsState.collectAsStateWithLifecycle()
    val redemptionsState by viewModel.redemptionsState.collectAsStateWithLifecycle()
    val ticketsState by viewModel.ticketsState.collectAsStateWithLifecycle()
    val adminTotalUsers by viewModel.adminTotalUsers.collectAsStateWithLifecycle()
    val toast by viewModel.toastMessage.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val wallet = (walletState as? UiState.Success)?.data
    val transactions = (txState as? UiState.Success)?.data.orEmpty()
    val completions = (completionsState as? UiState.Success)?.data.orEmpty()
    val referrals = (referralsState as? UiState.Success)?.data.orEmpty()
    val withdrawals = (withdrawalsState as? UiState.Success)?.data.orEmpty()
    val redemptions = (redemptionsState as? UiState.Success)?.data.orEmpty()
    val tickets = (ticketsState as? UiState.Success)?.data.orEmpty()

    val isHindi = (profile?.language ?: "hi") == "hi"
    var currentDest by remember { mutableStateOf<AppDestination>(AppDestination.Home) }
    val isTopLevel = currentDest in listOf(
        AppDestination.Home,
        AppDestination.Games,
        AppDestination.Wallet,
        AppDestination.Profile,
    )

    LaunchedEffect(toast) {
        if (!toast.isNullOrBlank()) {
            snackbarHostState.showSnackbar(toast!!)
            viewModel.clearToast()
        }
    }

    val navItems = listOf(
        Triple(AppDestination.Home, L(isHindi, "होम", "Home"), Icons.Filled.Home to Icons.Outlined.Home),
        Triple(AppDestination.Games, L(isHindi, "गेम्स", "Games"), Icons.Filled.SportsEsports to Icons.Outlined.SportsEsports),
        Triple(AppDestination.Wallet, L(isHindi, "वॉलेट", "Wallet"), Icons.Filled.AccountBalanceWallet to Icons.Outlined.AccountBalanceWallet),
        Triple(AppDestination.Profile, L(isHindi, "प्रोफ़ाइल", "Profile"), Icons.Filled.Person to Icons.Outlined.Person),
    )

    MagicEarnTheme(isHindi = isHindi) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (isTopLevel && !useRail) {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                            navItems.forEach { (dest, label, icons) ->
                                val selected = currentDest == dest
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentDest = dest },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) icons.first else icons.second,
                                            contentDescription = label,
                                        )
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("nav_tab_${dest.name}"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (isTopLevel && useRail) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            Spacer(Modifier.height(12.dp))
                            navItems.forEach { (dest, label, icons) ->
                                val selected = currentDest == dest
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentDest = dest },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) icons.first else icons.second,
                                            contentDescription = label,
                                        )
                                    },
                                    label = { Text(label) },
                                )
                            }
                        }
                    }

                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(max = 720.dp),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        when (val dest = currentDest) {
                            AppDestination.Home -> HomeScreen(
                                isHindi = isHindi,
                                profile = profile,
                                wallet = wallet,
                                completions = completions,
                                transactions = transactions,
                                todayKey = viewModel.todayKey(),
                                onClaimDaily = { viewModel.claimTask(it, isHindi) },
                                onNavigate = { currentDest = it },
                                onToggleLanguage = { viewModel.setLanguage(if (isHindi) "en" else "hi") },
                            )
                            AppDestination.Games -> GamesHubScreen(
                                isHindi = isHindi,
                                onOpenMiniGame = { currentDest = AppDestination.MiniGame(it) },
                                onOpenQuiz = { currentDest = AppDestination.Quiz },
                            )
                            AppDestination.Wallet -> WalletScreen(
                                isHindi = isHindi,
                                wallet = wallet,
                                transactions = transactions,
                                onNavigate = { currentDest = it },
                            )
                            AppDestination.Profile -> ProfileScreen(
                                isHindi = isHindi,
                                isAdmin = isAdmin,
                                profile = profile,
                                onToggleLanguage = { viewModel.setLanguage(it) },
                                onUpdateAgeConfirmed = { viewModel.setAgeConfirmed(it) },
                                onNavigate = { currentDest = it },
                                onSignOut = { performSignOut(credentialManager, scope) },
                                onRequestDeleteAccount = {
                                    viewModel.requestAccountDeletion(isHindi) {
                                        performSignOut(credentialManager, scope)
                                    }
                                },
                            )
                            is AppDestination.MiniGame -> PlayableMiniGameScreen(
                                gameType = dest.gameType,
                                isHindi = isHindi,
                                onBack = { currentDest = AppDestination.Games },
                                onClaimWin = { viewModel.claimTask(it, isHindi) },
                            )
                            AppDestination.Quiz -> QuizScreen(
                                isHindi = isHindi,
                                onBack = { currentDest = AppDestination.Games },
                                onClaimQuizReward = { viewModel.claimTask(it, isHindi) },
                            )
                            AppDestination.Tasks -> DailyTasksScreen(
                                isHindi = isHindi,
                                completions = completions,
                                todayKey = viewModel.todayKey(),
                                onBack = { currentDest = AppDestination.Home },
                                onClaimCheckIn = { viewModel.claimTask(it, isHindi) },
                                onOpenGame = { currentDest = AppDestination.MiniGame(it) },
                                onOpenQuiz = { currentDest = AppDestination.Quiz },
                                onOpenReferral = { currentDest = AppDestination.Referral },
                            )
                            AppDestination.Referral -> ReferralScreen(
                                isHindi = isHindi,
                                profile = profile,
                                referrals = referrals,
                                onBack = { currentDest = AppDestination.Home },
                                onSubmitReferralCode = { viewModel.submitReferralCode(it, isHindi) },
                                onCopiedToast = { viewModel.showMessage(it) },
                            )
                            AppDestination.Redeem -> RedeemStoreScreen(
                                isHindi = isHindi,
                                wallet = wallet,
                                redemptions = redemptions,
                                onBack = { currentDest = AppDestination.Wallet },
                                onRequestRedeem = { viewModel.requestRedeem(it, isHindi) },
                            )
                            AppDestination.Withdraw -> WithdrawScreen(
                                isHindi = isHindi,
                                wallet = wallet,
                                ageConfirmed = profile?.ageConfirmed18Plus == true,
                                withdrawals = withdrawals,
                                onBack = { currentDest = AppDestination.Wallet },
                                onSubmitWithdrawal = { method, inr, acc, ifsc, done ->
                                    viewModel.submitWithdrawal(method, inr, acc, ifsc, isHindi, done)
                                },
                                onCancelWithdrawal = { viewModel.cancelWithdrawal(it, isHindi) },
                            )
                            AppDestination.Transactions -> TransactionsScreen(
                                isHindi = isHindi,
                                transactions = transactions,
                                onBack = { currentDest = AppDestination.Wallet },
                            )
                            AppDestination.Support -> SupportScreen(
                                isHindi = isHindi,
                                tickets = tickets,
                                onBack = { currentDest = AppDestination.Profile },
                                onSubmitTicket = { sub, msg, cat, done ->
                                    viewModel.submitSupportTicket(sub, msg, cat, isHindi, done)
                                },
                            )
                            AppDestination.Privacy -> LegalDocumentScreen(
                                title = L(isHindi, "गोपनीयता नीति", "Privacy Policy"),
                                sections = listOf(
                                    L(isHindi, "1. एकत्रित जानकारी", "1. Data We Collect") to L(
                                        isHindi,
                                        "हम केवल आपके खाते की पहचान (Google/OTP), भाषा प्राथमिकता, गेम/टास्क रिकॉर्ड और सुरक्षित लेन-देन लॉग रखते हैं।",
                                        "We collect only account identity, language preference, task/game verification records, and immutable ledger history.",
                                    ),
                                    L(isHindi, "2. बैंकिंग सुरक्षा", "2. Banking Safety") to L(
                                        isHindi,
                                        "Magic Earn कभी भी UPI PIN, बैंक पासवर्ड, CVV या OTP एकत्र या संग्रहीत नहीं करता।",
                                        "Magic Earn never requests or stores UPI PINs, bank passwords, CVVs, or OTPs.",
                                    ),
                                    L(isHindi, "3. खाता हटाना", "3. Account Deletion") to L(
                                        isHindi,
                                        "आप प्रोफ़ाइल स्क्रीन से कभी भी खाता हटाने का अनुरोध दर्ज कर सकते हैं।",
                                        "You can submit an account deletion request at any time directly from your Profile screen.",
                                    ),
                                ),
                                onBack = { currentDest = AppDestination.Profile },
                            )
                            AppDestination.Terms -> LegalDocumentScreen(
                                title = L(isHindi, "नियम और शर्तें", "Terms & Conditions"),
                                sections = listOf(
                                    L(isHindi, "1. कोई सट्टा या जुआ नहीं", "1. No Gambling or Betting") to L(
                                        isHindi,
                                        "सभी गेम्स और क्विज़ पूरी तरह निःशुल्क और कौशल आधारित हैं। कोई डिपॉज़िट या पेड चांस नहीं है।",
                                        "All games and quizzes are free-to-play and skill-based. There are no deposits, wagers, or paid chances.",
                                    ),
                                    L(isHindi, "2. सर्वर-सत्यापित इनाम", "2. Server-Verified Rewards") to L(
                                        isHindi,
                                        "उपलब्ध मैजिक कॉइन केवल सर्वर सत्यापन के बाद ही अपडेट होते हैं। नकली खाते या रेफरल दुरुपयोग से खाता निलंबित हो सकता है।",
                                        "Available Magic Coins update strictly after server-side validation. Duplicate accounts or referral abuse void eligibility.",
                                    ),
                                    L(isHindi, "3. भुगतान और आयु सीमा", "3. Payouts & Age Eligibility") to L(
                                        isHindi,
                                        "वास्तविक धन निकासी 18+ पात्रता, कानूनी अनुपालन और अधिकृत पेमेंट प्रोवाइडर स्वीकृति के बाद ही सक्रिय होती है।",
                                        "Real-money payouts require 18+ eligibility, compliance clearance, and authorized payment provider confirmation.",
                                    ),
                                    L(isHindi, "4. अभिभावक की निगरानी", "4. Guardian Supervision") to L(
                                        isHindi,
                                        "नाबालिगों के लिए किसी भी वित्तीय खाते, KYC या भुगतान प्रदाता की व्यवस्था वयस्क अभिभावक की निगरानी में ही की जानी चाहिए।",
                                        "Any financial accounts, KYC, reward funding, or payout provider setup involving a minor must be owned and supervised by a parent or legal guardian.",
                                    ),
                                ),
                                onBack = { currentDest = AppDestination.Profile },
                            )
                            AppDestination.Admin -> AdminPanelScreen(
                                isHindi = isHindi,
                                isAdmin = isAdmin,
                                totalUsers = adminTotalUsers,
                                onRefresh = { viewModel.refreshAdminMetrics() },
                                onBack = { currentDest = AppDestination.Profile },
                            )
                        }
                    }
                }
            }
        }
    }
}
