package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CoinTransaction
import com.example.data.MagicEarnRepository
import com.example.data.RedeemRequest
import com.example.data.ReferralRecord
import com.example.data.RewardCatalogItem
import com.example.data.SupportTicket
import com.example.data.TaskCatalogItem
import com.example.data.TaskCompletion
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WalletState
import com.example.data.WithdrawalRequest
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MagicEarnViewModel(
    private val uid: String,
    private val repository: MagicEarnRepository,
    displayNameFallback: String,
) : ViewModel() {

    private fun <T> Flow<T>.toUiState(fallbackMsg: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                emit(UiState.Error(root.message ?: fallbackMsg))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading,
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile(uid).toUiState("Unable to load profile")

    val walletState: StateFlow<UiState<WalletState?>> =
        repository.observeWallet(uid).toUiState("Unable to load wallet")

    val transactionsState: StateFlow<UiState<List<CoinTransaction>>> =
        repository.observeTransactions(uid).toUiState("Unable to load transactions")

    val taskCompletionsState: StateFlow<UiState<List<TaskCompletion>>> =
        repository.observeTaskCompletions(uid).toUiState("Unable to load tasks")

    val referralsState: StateFlow<UiState<List<ReferralRecord>>> =
        repository.observeReferrals(uid).toUiState("Unable to load referrals")

    val withdrawalsState: StateFlow<UiState<List<WithdrawalRequest>>> =
        repository.observeWithdrawals(uid).toUiState("Unable to load withdrawals")

    val redemptionsState: StateFlow<UiState<List<RedeemRequest>>> =
        repository.observeRedemptions(uid).toUiState("Unable to load redemptions")

    val ticketsState: StateFlow<UiState<List<SupportTicket>>> =
        repository.observeMyTickets(uid).toUiState("Unable to load support tickets")

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _adminTotalUsers = MutableStateFlow<Int?>(null)
    val adminTotalUsers: StateFlow<Int?> = _adminTotalUsers.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserInitialized(displayNameFallback)
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    fun todayKey(): String = repository.getTodayKey()

    fun setLanguage(lang: String) {
        viewModelScope.launch {
            repository.updateLanguage(lang).onFailure {
                _toastMessage.value = it.localizedMessage ?: "Failed to update language"
            }
        }
    }

    fun updateDisplayName(name: String, isHindi: Boolean) {
        viewModelScope.launch {
            repository.updateDisplayName(name)
                .onSuccess { _toastMessage.value = if (isHindi) "नाम अपडेट हो गया" else "Profile name updated" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Update failed" }
        }
    }

    fun setAgeConfirmed(confirmed: Boolean) {
        viewModelScope.launch {
            repository.updateAgeConfirmation(confirmed)
        }
    }

    fun claimTask(task: TaskCatalogItem, isHindi: Boolean) {
        viewModelScope.launch {
            repository.submitPendingTaskReward(task)
                .onSuccess { code ->
                    _toastMessage.value = if (isHindi) {
                        "+${task.rewardCoins} कॉइन सत्यापन हेतु जोड़े गए ($code)"
                    } else {
                        "+${task.rewardCoins} coins queued for server verification ($code)"
                    }
                }
                .onFailure { err ->
                    _toastMessage.value = if (err.message == "ALREADY_CLAIMED_TODAY") {
                        if (isHindi) "आज यह टास्क पहले ही दर्ज किया जा चुका है।" else "Already recorded for today."
                    } else {
                        err.localizedMessage ?: "Unable to submit task"
                    }
                }
        }
    }

    fun submitReferralCode(code: String, isHindi: Boolean) {
        viewModelScope.launch {
            repository.logReferralCodeUsed(code)
                .onSuccess {
                    _toastMessage.value = if (isHindi) {
                        "रेफरल कोड सत्यापन हेतु दर्ज हुआ।"
                    } else {
                        "Referral code logged for eligibility verification."
                    }
                }
                .onFailure {
                    _toastMessage.value = it.localizedMessage ?: "Invalid referral code"
                }
        }
    }

    fun submitWithdrawal(
        method: String,
        inrAmount: Long,
        accountInput: String,
        ifscCode: String,
        isHindi: Boolean,
        onDone: () -> Unit,
    ) {
        viewModelScope.launch {
            repository.submitWithdrawalRequest(method, inrAmount, accountInput, ifscCode)
                .onSuccess { code ->
                    _toastMessage.value = if (isHindi) {
                        "निकासी अनुरोध दर्ज ($code) — प्रदाता सत्यापन लंबित"
                    } else {
                        "Withdrawal request submitted ($code) — pending provider review"
                    }
                    onDone()
                }
                .onFailure {
                    _toastMessage.value = it.localizedMessage ?: "Withdrawal request failed"
                }
        }
    }

    fun cancelWithdrawal(id: String, isHindi: Boolean) {
        viewModelScope.launch {
            repository.cancelWithdrawal(id)
                .onSuccess { _toastMessage.value = if (isHindi) "अनुरोध रद्द किया गया" else "Request cancelled" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Unable to cancel" }
        }
    }

    fun requestRedeem(item: RewardCatalogItem, isHindi: Boolean) {
        viewModelScope.launch {
            repository.submitRedeemRequest(item)
                .onSuccess { code ->
                    _toastMessage.value = if (isHindi) {
                        "रिडीम अनुरोध दर्ज ($code) — अधिकृत प्रदाता स्टॉक लंबित"
                    } else {
                        "Redeem request logged ($code) — awaiting authorized provider stock"
                    }
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Redeem request failed" }
        }
    }

    fun submitSupportTicket(subject: String, message: String, category: String, isHindi: Boolean, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.submitSupportTicket(subject, message, category)
                .onSuccess {
                    _toastMessage.value = if (isHindi) "सहायता टिकट सफलतापूर्वक भेजा गया।" else "Support ticket submitted."
                    onDone()
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not submit ticket" }
        }
    }

    fun requestAccountDeletion(isHindi: Boolean, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.requestAccountDeletion()
                .onSuccess {
                    _toastMessage.value = if (isHindi) "खाता हटाने का अनुरोध दर्ज हुआ।" else "Account deletion request recorded."
                    onDone()
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to request deletion" }
        }
    }

    fun refreshAdminMetrics() {
        viewModelScope.launch {
            repository.fetchAdminPendingUsersCount().onSuccess { count ->
                _adminTotalUsers.value = count
            }
        }
    }
}
