const mongoose = require("mongoose");
const { env } = require("../config/env");
const {
  User,
  Wallet,
  Transaction,
  Task,
  TaskCompletion,
  Withdrawal,
  Referral,
  RewardItem,
  RedeemRequest,
  FraudAlert,
  AuditLog,
} = require("../models");
const {
  generateCode,
  coinsToInrPaise,
  sha256,
  utcDateKey,
} = require("../utils/security");

class LedgerError extends Error {
  constructor(code, message, status = 400) {
    super(message);
    this.name = "LedgerError";
    this.code = code;
    this.status = status;
  }
}

const VALID_WITHDRAWAL_TRANSITIONS = Object.freeze({
  pending_review: new Set(["approved", "rejected", "cancelled"]),
  approved: new Set(["processing", "rejected"]),
  processing: new Set(["paid", "failed"]),
  paid: new Set([]),
  rejected: new Set([]),
  failed: new Set([]),
  cancelled: new Set([]),
});

async function runInTransaction(work) {
  const session = await mongoose.startSession();
  try {
    let result;
    await session.withTransaction(async () => {
      result = await work(session);
    }, {
      readConcern: { level: "snapshot" },
      writeConcern: { w: "majority" },
    });
    return result;
  } finally {
    await session.endSession();
  }
}

async function getDailyEarnedCoins(userId, session) {
  const startOfDay = new Date(`${utcDateKey()}T00:00:00.000Z`);
  const agg = await Transaction.aggregate([
    {
      $match: {
        userId: new mongoose.Types.ObjectId(userId),
        type: "credit",
        status: "completed",
        createdAt: { $gte: startOfDay },
      },
    },
    { $group: { _id: null, total: { $sum: "$coins" } } },
  ]).session(session);
  return agg[0]?.total || 0;
}

async function creditCoins({
  userId,
  coins,
  category,
  idempotencyKey,
  referenceType,
  referenceId,
  descriptionEn,
  descriptionHi,
  createdBy = "system",
  actorId = null,
  bypassDailyCap = false,
  existingSession = null,
}) {
  if (!Number.isInteger(coins) || coins <= 0) {
    throw new LedgerError("INVALID_COINS", "Coin reward must be a positive integer.");
  }
  if (!idempotencyKey || String(idempotencyKey).length < 8) {
    throw new LedgerError("INVALID_IDEMPOTENCY_KEY", "A valid idempotencyKey is required.");
  }

  const execute = async (session) => {
    const existingTx = await Transaction.findOne({ idempotencyKey }).session(session);
    if (existingTx) {
      return { duplicate: true, transaction: existingTx };
    }

    const wallet = await Wallet.findOne({ userId }).session(session);
    if (!wallet) throw new LedgerError("WALLET_NOT_FOUND", "User wallet not found.", 404);
    if (wallet.frozen) throw new LedgerError("WALLET_FROZEN", "Wallet is frozen pending review.", 403);

    if (!bypassDailyCap) {
      const dailyEarned = await getDailyEarnedCoins(userId, session);
      if (dailyEarned + coins > env.economy.maxDailyTaskCoins) {
        await FraudAlert.create([{
          userId,
          severity: "medium",
          signal: "DAILY_COIN_CAP_REACHED",
          details: { dailyEarned, attemptedCoins: coins, cap: env.economy.maxDailyTaskCoins },
        }], { session });
        throw new LedgerError("DAILY_CAP_EXCEEDED", "Daily coin earning limit reached.", 429);
      }
    }

    const transactionId = generateCode("TXN", 12);
    const balanceBefore = wallet.availableCoins;
    const balanceAfter = balanceBefore + coins;

    wallet.availableCoins = balanceAfter;
    wallet.totalEarnedCoins += coins;
    wallet.lastTransactionId = transactionId;
    await wallet.save({ session });

    const [tx] = await Transaction.create([{
      transactionId,
      userId,
      walletId: wallet._id,
      type: "credit",
      category,
      coins,
      inrEquivalentPaise: coinsToInrPaise(coins, env.economy.coinsPerInr),
      balanceBefore,
      balanceAfter,
      pendingBefore: wallet.pendingCoins,
      pendingAfter: wallet.pendingCoins,
      status: "completed",
      idempotencyKey,
      referenceType,
      referenceId,
      descriptionEn,
      descriptionHi,
      createdBy,
      actorId,
    }], { session });

    return { duplicate: false, wallet, transaction: tx };
  };

  return existingSession ? execute(existingSession) : runInTransaction(execute);
}

async function claimVerifiedTask({ userId, taskKey, proofReference, deviceFingerprintHash = null }) {
  return runInTransaction(async (session) => {
    const user = await User.findById(userId).session(session);
    if (!user || user.accountStatus !== "active") {
      throw new LedgerError("USER_INACTIVE", "Account is not eligible to claim rewards.", 403);
    }

    const task = await Task.findOne({ taskKey, isActive: true }).session(session);
    if (!task) throw new LedgerError("TASK_NOT_FOUND", "Task is unavailable.", 404);

    const now = new Date();
    if (task.startsAt && now < task.startsAt) throw new LedgerError("TASK_NOT_STARTED", "Task not started yet.");
    if (task.endsAt && now > task.endsAt) throw new LedgerError("TASK_ENDED", "Task has ended.");

    if (task.totalGlobalCap !== null && task.globalCompletionsCount >= task.totalGlobalCap) {
      throw new LedgerError("TASK_CAP_REACHED", "Global task limit reached.");
    }

    const accountAgeHours = (now.getTime() - user.createdAt.getTime()) / (1000 * 60 * 60);
    if (accountAgeHours < task.minAccountAgeHours) {
      throw new LedgerError("ACCOUNT_TOO_NEW", "Account does not yet meet minimum age for this task.", 403);
    }

    const dateKey = utcDateKey(now);
    const todayCount = await TaskCompletion.countDocuments({
      userId,
      taskId: task._id,
      completionDateKey: dateKey,
    }).session(session);

    if (todayCount >= task.maxCompletionsPerDay) {
      throw new LedgerError("TASK_DAILY_LIMIT", "Daily completion limit reached for this task.", 409);
    }

    const existingProof = await TaskCompletion.findOne({ taskId: task._id, proofReference }).session(session);
    if (existingProof) {
      throw new LedgerError("DUPLICATE_PROOF", "Reward already claimed for this completion.", 409);
    }

    const idempotencyKey = `task:${task._id}:${userId}:${dateKey}:${todayCount + 1}`;
    const creditResult = await creditCoins({
      userId,
      coins: task.rewardCoins,
      category: task.category === "daily_login"
        ? "daily_login"
        : task.category === "mini_game"
          ? "game_reward"
          : task.category === "quiz"
            ? "quiz_reward"
            : task.category === "puzzle"
              ? "puzzle_reward"
              : task.category === "offer"
                ? "offer_reward"
                : task.category === "daily_challenge"
                  ? "challenge_reward"
                  : task.category === "promo"
                    ? "promo_reward"
                    : "daily_task",
      idempotencyKey,
      referenceType: "task",
      referenceId: String(task._id),
      descriptionEn: `Completed: ${task.titleEn}`,
      descriptionHi: `पूर्ण: ${task.titleHi}`,
      existingSession: session,
    });

    const [completion] = await TaskCompletion.create([{
      userId,
      taskId: task._id,
      taskKey: task.taskKey,
      completionDateKey: dateKey,
      sequenceInDay: todayCount + 1,
      status: "verified_paid",
      coinsAwarded: task.rewardCoins,
      proofReference,
      transactionId: creditResult.transaction.transactionId,
      deviceFingerprintHash,
      verifiedAt: now,
    }], { session });

    await Task.updateOne({ _id: task._id }, { $inc: { globalCompletionsCount: 1 } }, { session });

    // Check referral qualification threshold (prevents fake instant-signup bonuses).
    if (user.referredBy) {
      const referral = await Referral.findOne({
        refereeId: user._id,
        status: "pending_eligibility",
      }).session(session);

      if (referral) {
        referral.qualifyingTasksCompleted += 1;
        if (referral.deviceCollisionDetected) {
          referral.status = "rejected_fraud";
        } else if (referral.qualifyingTasksCompleted >= referral.qualifyingTasksRequired) {
          const refCredit = await creditCoins({
            userId: referral.referrerId,
            coins: referral.bonusCoins,
            category: "referral_bonus",
            idempotencyKey: `referral:${referral._id}`,
            referenceType: "referral",
            referenceId: String(referral._id),
            descriptionEn: "Qualified referral reward",
            descriptionHi: "योग्य रेफरल इनाम",
            bypassDailyCap: true,
            existingSession: session,
          });
          referral.status = "qualified_paid";
          referral.bonusTransactionId = refCredit.transaction.transactionId;
          referral.qualifiedAt = now;
        }
        await referral.save({ session });
      }
    }

    return { completion, wallet: creditResult.wallet, transaction: creditResult.transaction };
  });
}

async function createWithdrawalRequest({ userId, coins, method, payoutInput, idempotencyKey }) {
  if (!Number.isInteger(coins) || coins <= 0) {
    throw new LedgerError("INVALID_COINS", "Withdrawal coins must be a positive integer.");
  }

  const minCoins = env.economy.minWithdrawalInr * env.economy.coinsPerInr;
  if (coins < minCoins) {
    throw new LedgerError(
      "BELOW_MINIMUM",
      `Minimum withdrawal is ${minCoins} Magic Coins (INR ${env.economy.minWithdrawalInr}).`
    );
  }

  const amountPaise = coinsToInrPaise(coins, env.economy.coinsPerInr);
  const feePaise = 0; // Transparent zero hidden fees
  const netAmountPaise = amountPaise - feePaise;

  if (netAmountPaise <= 0 || amountPaise > env.economy.maxDailyWithdrawalInr * 100) {
    throw new LedgerError("EXCEEDS_DAILY_WITHDRAWAL", "Withdrawal amount exceeds daily limit.");
  }

  return runInTransaction(async (session) => {
    const existing = await Withdrawal.findOne({ idempotencyKey }).session(session);
    if (existing) return { duplicate: true, withdrawal: existing };

    const user = await User.findById(userId).session(session);
    if (!user || user.accountStatus !== "active") {
      throw new LedgerError("USER_INACTIVE", "Account is not eligible for withdrawals.", 403);
    }
    if (!user.ageConfirmed18Plus) {
      throw new LedgerError("AGE_VERIFICATION_REQUIRED", "18+ eligibility confirmation is required.", 403);
    }

    // Check daily withdrawal cap across pending/approved/processing/paid requests.
    const startOfDay = new Date(`${utcDateKey()}T00:00:00.000Z`);
    const dayAgg = await Withdrawal.aggregate([
      {
        $match: {
          userId: new mongoose.Types.ObjectId(userId),
          status: { $in: ["pending_review", "approved", "processing", "paid"] },
          createdAt: { $gte: startOfDay },
        },
      },
      { $group: { _id: null, totalPaise: { $sum: "$amountPaise" } } },
    ]).session(session);

    if ((dayAgg[0]?.totalPaise || 0) + amountPaise > env.economy.maxDailyWithdrawalInr * 100) {
      throw new LedgerError("DAILY_WITHDRAWAL_CAP", "Daily INR withdrawal limit reached.", 429);
    }

    // Atomic conditional balance debit prevents double-spend under concurrent requests.
    const holdTxId = generateCode("TXN", 12);
    const updatedWallet = await Wallet.findOneAndUpdate(
      {
        userId,
        frozen: false,
        availableCoins: { $gte: coins },
      },
      {
        $inc: {
          availableCoins: -coins,
          lockedForWithdrawalCoins: coins,
        },
        $set: { lastTransactionId: holdTxId },
      },
      { new: true, session }
    );

    if (!updatedWallet) {
      throw new LedgerError("INSUFFICIENT_COINS", "Insufficient available Magic Coins or wallet frozen.", 409);
    }

    const withdrawalId = generateCode("WDR", 10);
    const payoutDetails = method === "upi"
      ? {
          upiIdMasked: payoutInput.upiId.replace(/^(.{2}).+(@.+)$/, "$1****$2"),
          upiIdHash: sha256(payoutInput.upiId.toLowerCase()),
          accountHolderName: payoutInput.accountHolderName,
        }
      : {
          accountHolderName: payoutInput.accountHolderName,
          bankAccountLast4: payoutInput.accountNumber.slice(-4),
          ifscCode: payoutInput.ifscCode.toUpperCase(),
        };

    const [tx] = await Transaction.create([{
      transactionId: holdTxId,
      userId,
      walletId: updatedWallet._id,
      type: "hold",
      category: "withdrawal_hold",
      coins,
      inrEquivalentPaise: amountPaise,
      balanceBefore: updatedWallet.availableCoins + coins,
      balanceAfter: updatedWallet.availableCoins,
      pendingBefore: updatedWallet.pendingCoins,
      pendingAfter: updatedWallet.pendingCoins,
      status: "pending",
      idempotencyKey: `hold:${idempotencyKey}`,
      referenceType: "withdrawal",
      referenceId: withdrawalId,
      descriptionEn: `Withdrawal hold (${method.toUpperCase()})`,
      descriptionHi: `निकासी होल्ड (${method.toUpperCase()})`,
    }], { session });

    const [withdrawal] = await Withdrawal.create([{
      withdrawalId,
      userId,
      walletId: updatedWallet._id,
      coinsDebited: coins,
      conversionRateCoinsPerInr: env.economy.coinsPerInr,
      amountPaise,
      feePaise,
      netAmountPaise,
      method,
      payoutDetails,
      status: "pending_review",
      idempotencyKey,
      holdTransactionId: tx.transactionId,
      auditTrail: [{
        fromStatus: null,
        toStatus: "pending_review",
        actorRole: "user",
        actorId: userId,
        note: "Withdrawal request created and coins locked server-side.",
      }],
    }], { session });

    return { duplicate: false, withdrawal, wallet: updatedWallet };
  });
}

async function transitionWithdrawalStatus({
  withdrawalId,
  targetStatus,
  actorRole,
  actorId = null,
  note = "",
  utrReference = null,
  providerPayoutId = null,
  providerName = null,
}) {
  return runInTransaction(async (session) => {
    const withdrawal = await Withdrawal.findOne({ withdrawalId }).session(session);
    if (!withdrawal) throw new LedgerError("NOT_FOUND", "Withdrawal request not found.", 404);

    if (!VALID_WITHDRAWAL_TRANSITIONS[withdrawal.status]?.has(targetStatus)) {
      throw new LedgerError(
        "INVALID_TRANSITION",
        `Cannot transition withdrawal from ${withdrawal.status} to ${targetStatus}.`,
        409
      );
    }

    // Never mark a payout as paid without verified provider confirmation & UTR.
    if (targetStatus === "paid") {
      if (actorRole !== "provider_webhook" || !utrReference || !providerPayoutId) {
        throw new LedgerError(
          "PROVIDER_CONFIRMATION_REQUIRED",
          "Payouts can only be marked paid after authorized provider webhook confirmation with UTR.",
          403
        );
      }
    }

    const fromStatus = withdrawal.status;
    withdrawal.status = targetStatus;
    if (utrReference) withdrawal.utrReference = utrReference;
    if (providerPayoutId) withdrawal.providerPayoutId = providerPayoutId;
    if (providerName) withdrawal.providerName = providerName;
    if (actorRole === "admin" || actorRole === "super_admin") {
      withdrawal.reviewedBy = actorId;
      withdrawal.reviewedAt = new Date();
    }
    if (targetStatus === "rejected" || targetStatus === "failed") {
      withdrawal.rejectionReason = note || targetStatus;
    }

    if (targetStatus === "paid") {
      const wallet = await Wallet.findById(withdrawal.walletId).session(session);
      const settleTxId = generateCode("TXN", 12);
      wallet.lockedForWithdrawalCoins -= withdrawal.coinsDebited;
      wallet.totalWithdrawnCoins += withdrawal.coinsDebited;
      wallet.lastTransactionId = settleTxId;
      await wallet.save({ session });

      await Transaction.create([{
        transactionId: settleTxId,
        userId: withdrawal.userId,
        walletId: wallet._id,
        type: "debit",
        category: "withdrawal_paid",
        coins: withdrawal.coinsDebited,
        inrEquivalentPaise: withdrawal.netAmountPaise,
        balanceBefore: wallet.availableCoins,
        balanceAfter: wallet.availableCoins,
        pendingBefore: wallet.pendingCoins,
        pendingAfter: wallet.pendingCoins,
        status: "completed",
        idempotencyKey: `settle:${withdrawalId}`,
        referenceType: "withdrawal",
        referenceId: withdrawalId,
        descriptionEn: `Withdrawal paid (UTR: ${utrReference})`,
        descriptionHi: `निकासी सफल (UTR: ${utrReference})`,
        createdBy: "provider_webhook",
      }], { session });

      withdrawal.settlementTransactionId = settleTxId;
      withdrawal.paidAt = new Date();
    } else if (targetStatus === "rejected" || targetStatus === "failed" || targetStatus === "cancelled") {
      const wallet = await Wallet.findById(withdrawal.walletId).session(session);
      const refundTxId = generateCode("TXN", 12);
      const before = wallet.availableCoins;
      wallet.lockedForWithdrawalCoins -= withdrawal.coinsDebited;
      wallet.availableCoins += withdrawal.coinsDebited;
      wallet.lastTransactionId = refundTxId;
      await wallet.save({ session });

      await Transaction.create([{
        transactionId: refundTxId,
        userId: withdrawal.userId,
        walletId: wallet._id,
        type: "refund",
        category: "withdrawal_refund",
        coins: withdrawal.coinsDebited,
        inrEquivalentPaise: withdrawal.amountPaise,
        balanceBefore: before,
        balanceAfter: wallet.availableCoins,
        pendingBefore: wallet.pendingCoins,
        pendingAfter: wallet.pendingCoins,
        status: "completed",
        idempotencyKey: `refund:${withdrawalId}`,
        referenceType: "withdrawal",
        referenceId: withdrawalId,
        descriptionEn: `Withdrawal refund (${targetStatus})`,
        descriptionHi: `निकासी रिफंड (${targetStatus})`,
        createdBy: actorRole === "provider_webhook" ? "provider_webhook" : "admin",
        actorId,
      }], { session });

      withdrawal.settlementTransactionId = refundTxId;
    }

    withdrawal.auditTrail.push({ fromStatus, toStatus: targetStatus, actorRole, actorId, note });
    await withdrawal.save({ session });

    await AuditLog.create([{
      actorId,
      actorRole,
      action: `WITHDRAWAL_${targetStatus.toUpperCase()}`,
      targetType: "Withdrawal",
      targetId: withdrawalId,
      metadata: { fromStatus, toStatus: targetStatus, utrReference: utrReference || undefined },
    }], { session });

    return withdrawal;
  });
}

async function redeemRewardAtomically({ userId, sku, idempotencyKey }) {
  return runInTransaction(async (session) => {
    const existing = await RedeemRequest.findOne({ idempotencyKey }).session(session);
    if (existing) return { duplicate: true, redeemRequest: existing };

    const reward = await RewardItem.findOneAndUpdate(
      { sku: String(sku).toUpperCase(), isActive: true, availableStock: { $gt: 0 } },
      { $inc: { availableStock: -1 } },
      { new: true, session }
    );
    if (!reward) {
      throw new LedgerError("OUT_OF_STOCK", "Reward is currently out of verified stock.", 409);
    }

    const txId = generateCode("TXN", 12);
    const wallet = await Wallet.findOneAndUpdate(
      { userId, frozen: false, availableCoins: { $gte: reward.coinCost } },
      {
        $inc: {
          availableCoins: -reward.coinCost,
          totalRedeemedCoins: reward.coinCost,
        },
        $set: { lastTransactionId: txId },
      },
      { new: true, session }
    );
    if (!wallet) {
      throw new LedgerError("INSUFFICIENT_COINS", "Insufficient Magic Coins to redeem this reward.", 409);
    }

    const redeemId = generateCode("RDM", 10);
    await Transaction.create([{
      transactionId: txId,
      userId,
      walletId: wallet._id,
      type: "debit",
      category: "redeem_store",
      coins: reward.coinCost,
      inrEquivalentPaise: reward.denominationInr * 100,
      balanceBefore: wallet.availableCoins + reward.coinCost,
      balanceAfter: wallet.availableCoins,
      pendingBefore: wallet.pendingCoins,
      pendingAfter: wallet.pendingCoins,
      status: "completed",
      idempotencyKey: `redeem:${idempotencyKey}`,
      referenceType: "redeem_request",
      referenceId: redeemId,
      descriptionEn: `Redeemed: ${reward.titleEn}`,
      descriptionHi: `रिडीम किया: ${reward.titleHi}`,
    }], { session });

    // Voucher codes are NEVER fabricated locally; fulfillment comes only from an authorized provider.
    const [redeemRequest] = await RedeemRequest.create([{
      redeemId,
      userId,
      rewardItemId: reward._id,
      sku: reward.sku,
      coinsDebited: reward.coinCost,
      status: "pending_provider",
      transactionId: txId,
      idempotencyKey,
    }], { session });

    return { duplicate: false, redeemRequest, wallet };
  });
}

module.exports = {
  LedgerError,
  creditCoins,
  claimVerifiedTask,
  createWithdrawalRequest,
  transitionWithdrawalStatus,
  redeemRewardAtomically,
};
