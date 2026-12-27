package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

class MagicEarnRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google first.")
    }

    private fun utcDateKey(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        fmt.timeZone = TimeZone.getTimeZone("UTC")
        return fmt.format(Date())
    }

    private fun randomCode(prefix: String, length: Int = 8): String {
        val clean = UUID.randomUUID().toString().replace("-", "").uppercase(Locale.US)
        return "$prefix${clean.take(length)}"
    }

    private fun <T> Flow<T>.logAndRethrow(uid: String, op: OperationType, path: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    fun observeProfile(uid: String): Flow<UserProfile?> = flow {
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.GET, path)
        )
    }

    fun observeWallet(uid: String): Flow<WalletState?> = flow {
        val path = "users/$uid/wallets/primary"
        emitAll(
            db.collection("users").document(uid).collection("wallets").document("primary")
                .snapshots()
                .map { snap -> snap.toObject(WalletState::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.GET, path)
        )
    }

    fun observeTransactions(uid: String): Flow<List<CoinTransaction>> = flow {
        val path = "users/$uid/transactions"
        emitAll(
            db.collection("users").document(uid).collection("transactions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snap -> snap.toObjects(CoinTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeTaskCompletions(uid: String): Flow<List<TaskCompletion>> = flow {
        val path = "users/$uid/taskCompletions"
        emitAll(
            db.collection("users").document(uid).collection("taskCompletions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snap -> snap.toObjects(TaskCompletion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeReferrals(uid: String): Flow<List<ReferralRecord>> = flow {
        val path = "users/$uid/referrals"
        emitAll(
            db.collection("users").document(uid).collection("referrals")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snap -> snap.toObjects(ReferralRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeWithdrawals(uid: String): Flow<List<WithdrawalRequest>> = flow {
        val path = "users/$uid/withdrawals"
        emitAll(
            db.collection("users").document(uid).collection("withdrawals")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snap -> snap.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeRedemptions(uid: String): Flow<List<RedeemRequest>> = flow {
        val path = "users/$uid/redemptions"
        emitAll(
            db.collection("users").document(uid).collection("redemptions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snap -> snap.toObjects(RedeemRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeMyTickets(uid: String): Flow<List<SupportTicket>> = flow {
        val path = "supportTickets"
        emitAll(
            db.collection("supportTickets")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap -> snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun ensureUserInitialized(displayNameFallback: String): Result<Unit> {
        var docPath = "users"
        return try {
            val user = auth.currentUser ?: throw IllegalStateException("Not signed in")
            val uid = user.uid
            val userRef = db.collection("users").document(uid)
            val walletRef = userRef.collection("wallets").document("primary")
            docPath = userRef.path

            val existingUser = userRef.get().await()
            if (!existingUser.exists()) {
                val safeName = (user.displayName?.takeIf { it.isNotBlank() } ?: displayNameFallback)
                    .trim()
                    .take(60)
                    .ifBlank { "Magic Player" }
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("userCode", randomCode("ME", 8))
                    put("displayName", safeName)
                    user.email?.takeIf { it.isNotBlank() }?.let { put("email", it.take(120)) }
                    put("referralCode", randomCode("MAGIC", 6))
                    put("language", "hi")
                    put("ageConfirmed18Plus", false)
                    put("accountStatus", "active")
                    put("dailyStreak", 0L)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                userRef.set(payload).await()
            }

            val existingWallet = walletRef.get().await()
            if (!existingWallet.exists()) {
                docPath = walletRef.path
                val walletPayload = mapOf(
                    "userId" to uid,
                    "availableCoins" to 0L,
                    "pendingCoins" to 0L,
                    "lockedForWithdrawalCoins" to 0L,
                    "totalEarnedCoins" to 0L,
                    "totalRedeemedCoins" to 0L,
                    "totalWithdrawnCoins" to 0L,
                    "frozen" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                walletRef.set(walletPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateLanguage(language: String): Result<Unit> = updateProfileField(
        mapOf("language" to if (language == "en") "en" else "hi", "updatedAt" to FieldValue.serverTimestamp())
    )

    suspend fun updateDisplayName(name: String): Result<Unit> {
        val clean = name.trim().take(60)
        if (clean.length < 2) return Result.failure(IllegalArgumentException("Name must be at least 2 characters."))
        return updateProfileField(mapOf("displayName" to clean, "updatedAt" to FieldValue.serverTimestamp()))
    }

    suspend fun updateAgeConfirmation(confirmed: Boolean): Result<Unit> = updateProfileField(
        mapOf("ageConfirmed18Plus" to confirmed, "updatedAt" to FieldValue.serverTimestamp())
    )

    suspend fun requestAccountDeletion(): Result<Unit> = updateProfileField(
        mapOf("accountStatus" to "pending_deletion", "updatedAt" to FieldValue.serverTimestamp())
    )

    private suspend fun updateProfileField(fields: Map<String, Any>): Result<Unit> {
        var docPath = "users"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            ref.update(fields).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitPendingTaskReward(task: TaskCatalogItem): Result<String> {
        var docPath = "users/taskCompletions"
        return try {
            val uid = requireUserId()
            val today = utcDateKey()
            val completionId = "${task.key}_$today"
            val userRef = db.collection("users").document(uid)
            val completionRef = userRef.collection("taskCompletions").document(completionId)
            docPath = completionRef.path

            val already = completionRef.get().await()
            if (already.exists()) {
                return Result.failure(IllegalStateException("ALREADY_CLAIMED_TODAY"))
            }

            val txCode = randomCode("TXN", 9)
            val txCategory = when (task.category) {
                "daily_login" -> "daily_login"
                "quiz" -> "quiz_reward"
                "puzzle_reward" -> "puzzle_reward"
                "word_challenge" -> "word_challenge"
                "daily_challenge" -> "daily_challenge"
                "game_reward" -> "game_reward"
                else -> "daily_task"
            }

            val batch = db.batch()
            batch.set(
                completionRef,
                mapOf(
                    "userId" to uid,
                    "taskKey" to task.key,
                    "dateKey" to today,
                    "titleEn" to task.titleEn.take(100),
                    "titleHi" to task.titleHi.take(120),
                    "rewardCoins" to task.rewardCoins.coerceIn(1L, 100L),
                    "status" to "pending_verification",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            val txRef = userRef.collection("transactions").document(completionId)
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "transactionCode" to txCode,
                    "type" to "credit",
                    "category" to txCategory,
                    "coins" to task.rewardCoins.coerceIn(1L, 100L),
                    "status" to "pending",
                    "titleEn" to task.titleEn.take(100),
                    "titleHi" to task.titleHi.take(120),
                    "referenceKey" to "${task.key}_$today",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()

            if (task.key == "daily_checkin") {
                val profileSnap = userRef.get().await()
                val lastKey = profileSnap.getString("lastDailyLoginDateKey") ?: ""
                val currentStreak = profileSnap.getLong("dailyStreak") ?: 0L
                if (lastKey != today) {
                    userRef.update(
                        mapOf(
                            "dailyStreak" to (currentStreak + 1L).coerceAtMost(3650L),
                            "lastDailyLoginDateKey" to today,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                }
            }
            Result.success(txCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun logReferralCodeUsed(code: String): Result<Unit> {
        var docPath = "users/referrals"
        return try {
            val uid = requireUserId()
            val cleanCode = code.trim().uppercase(Locale.US)
            if (cleanCode.length !in 4..24) {
                return Result.failure(IllegalArgumentException("INVALID_REFERRAL_CODE"))
            }
            val ref = db.collection("users").document(uid).collection("referrals").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "referredCode" to cleanCode,
                    "status" to "pending_eligibility",
                    "bonusCoins" to 50L,
                    "qualifyingTasksCompleted" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitWithdrawalRequest(
        method: String,
        inrAmount: Long,
        accountInput: String,
        ifscCode: String,
    ): Result<String> {
        var docPath = "users/withdrawals"
        return try {
            val uid = requireUserId()
            val coinsRequested = inrAmount * COINS_PER_INR
            if (inrAmount !in MIN_WITHDRAWAL_INR..5000L) {
                return Result.failure(IllegalArgumentException("Withdrawal must be between ₹100 and ₹5,000."))
            }
            val maskedLabel = if (method == "upi") {
                val upi = accountInput.trim()
                if (!upi.contains("@") || upi.length < 5) {
                    return Result.failure(IllegalArgumentException("Enter a valid UPI ID (example@upi)."))
                }
                upi.take(2) + "****" + upi.substringAfter("@").let { "@$it" }
            } else {
                val digits = accountInput.filter { it.isDigit() }
                if (digits.length !in 9..18) {
                    return Result.failure(IllegalArgumentException("Enter a valid bank account number."))
                }
                "A/C ****${digits.takeLast(4)}"
            }

            val code = randomCode("WDR", 8)
            val ref = db.collection("users").document(uid).collection("withdrawals").document()
            docPath = ref.path
            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("withdrawalCode", code)
                put("coinsRequested", coinsRequested)
                put("inrAmount", inrAmount)
                put("method", method)
                put("accountLabel", maskedLabel.take(80))
                if (method == "bank_transfer" && ifscCode.isNotBlank()) {
                    put("ifscCode", ifscCode.trim().uppercase(Locale.US).take(20))
                }
                put("status", "pending_review")
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            ref.set(payload).await()
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun cancelWithdrawal(withdrawalId: String): Result<Unit> {
        var docPath = "users/withdrawals/$withdrawalId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("withdrawals").document(withdrawalId)
            docPath = ref.path
            ref.update(mapOf("status" to "cancelled", "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitRedeemRequest(item: RewardCatalogItem): Result<String> {
        var docPath = "users/redemptions"
        return try {
            val uid = requireUserId()
            val code = randomCode("RDM", 8)
            val ref = db.collection("users").document(uid).collection("redemptions").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "redeemCode" to code,
                    "rewardSku" to item.sku,
                    "titleEn" to item.titleEn.take(100),
                    "titleHi" to item.titleHi.take(120),
                    "coinCost" to item.coinCost,
                    "status" to "pending_provider",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitSupportTicket(subject: String, message: String, category: String): Result<Unit> {
        val docPath = "supportTickets"
        return try {
            val uid = requireUserId()
            val cleanSub = subject.trim().take(100)
            val cleanMsg = message.trim().take(1000)
            if (cleanSub.length < 3 || cleanMsg.length < 5) {
                return Result.failure(IllegalArgumentException("Please enter a subject and message."))
            }
            val safeCat = if (category in listOf("wallet", "withdrawal", "game", "referral", "account", "other")) category else "other"
            db.collection(docPath).document().set(
                mapOf(
                    "userId" to uid,
                    "subject" to cleanSub,
                    "message" to cleanMsg,
                    "category" to safeCat,
                    "status" to "open",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // Admin-only read helpers (enforced server-side by firestore.rules isAdmin())
    suspend fun fetchAdminPendingUsersCount(): Result<Int> = try {
        val snap = db.collection("users").limit(200).get().await()
        Result.success(snap.size())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.LIST, "users")
        Result.failure(e)
    }

    fun getTodayKey(): String = utcDateKey()
}
