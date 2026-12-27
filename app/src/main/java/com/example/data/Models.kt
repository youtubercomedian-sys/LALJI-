package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userCode: String = "",
    val displayName: String = "",
    val email: String = "",
    val referralCode: String = "",
    val language: String = "hi",
    val ageConfirmed18Plus: Boolean = false,
    val accountStatus: String = "active",
    val dailyStreak: Long = 0L,
    val lastDailyLoginDateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WalletState(
    @DocumentId val id: String = "",
    val userId: String = "",
    val availableCoins: Long = 0L,
    val pendingCoins: Long = 0L,
    val lockedForWithdrawalCoins: Long = 0L,
    val totalEarnedCoins: Long = 0L,
    val totalRedeemedCoins: Long = 0L,
    val totalWithdrawnCoins: Long = 0L,
    val frozen: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CoinTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val transactionCode: String = "",
    val type: String = "credit",
    val category: String = "daily_task",
    val coins: Long = 0L,
    val status: String = "pending",
    val titleEn: String = "",
    val titleHi: String = "",
    val referenceKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class TaskCompletion(
    @DocumentId val id: String = "",
    val userId: String = "",
    val taskKey: String = "",
    val dateKey: String = "",
    val titleEn: String = "",
    val titleHi: String = "",
    val rewardCoins: Long = 0L,
    val status: String = "pending_verification",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ReferralRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val referredCode: String = "",
    val status: String = "pending_eligibility",
    val bonusCoins: Long = 50L,
    val qualifyingTasksCompleted: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WithdrawalRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val withdrawalCode: String = "",
    val coinsRequested: Long = 0L,
    val inrAmount: Long = 0L,
    val method: String = "upi",
    val accountLabel: String = "",
    val ifscCode: String = "",
    val status: String = "pending_review",
    val utrReference: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RedeemRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val redeemCode: String = "",
    val rewardSku: String = "",
    val titleEn: String = "",
    val titleHi: String = "",
    val coinCost: Long = 0L,
    val status: String = "pending_provider",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "",
    val message: String = "",
    val category: String = "wallet",
    val status: String = "open",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
