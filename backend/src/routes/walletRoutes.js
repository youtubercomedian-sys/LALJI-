const express = require("express");
const { z } = require("zod");
const { Wallet, Transaction, Task, TaskCompletion, Referral } = require("../models");
const { requireAuth, financialLimiter } = require("../middleware/auth");
const { claimVerifiedTask } = require("../services/ledgerService");
const { env } = require("../config/env");
const { coinsToInrPaise, utcDateKey } = require("../utils/security");

const router = express.Router();

const paginationSchema = z.object({
  limit: z.coerce.number().int().min(1).max(50).default(20),
  page: z.coerce.number().int().min(1).max(500).default(1),
});

const claimDailySchema = z.object({
  taskKey: z.string().min(2).max(60).regex(/^[a-z0-9_-]+$/),
});

router.get("/wallet", requireAuth, async (req, res, next) => {
  try {
    const wallet = await Wallet.findOne({ userId: req.user._id });
    if (!wallet) return res.status(404).json({ error: "WALLET_NOT_FOUND" });

    return res.json({
      wallet: wallet.toJSON(),
      conversion: {
        coinsPerInr: env.economy.coinsPerInr,
        availableInrPaise: coinsToInrPaise(wallet.availableCoins, env.economy.coinsPerInr),
        minWithdrawalInr: env.economy.minWithdrawalInr,
      },
    });
  } catch (err) {
    return next(err);
  }
});

router.get("/transactions", requireAuth, async (req, res, next) => {
  try {
    const { limit, page } = paginationSchema.parse(req.query);
    const items = await Transaction.find({ userId: req.user._id })
      .sort({ createdAt: -1 })
      .skip((page - 1) * limit)
      .limit(limit);
    const total = await Transaction.countDocuments({ userId: req.user._id });
    return res.json({ items, page, limit, total });
  } catch (err) {
    return next(err);
  }
});

router.get("/tasks", requireAuth, async (req, res, next) => {
  try {
    const dateKey = utcDateKey();
    const tasks = await Task.find({ isActive: true }).sort({ sortOrder: 1, createdAt: 1 });
    const completions = await TaskCompletion.find({
      userId: req.user._id,
      completionDateKey: dateKey,
    });
    const countMap = new Map();
    for (const c of completions) {
      countMap.set(String(c.taskId), (countMap.get(String(c.taskId)) || 0) + 1);
    }

    return res.json({
      tasks: tasks.map((t) => ({
        taskKey: t.taskKey,
        titleEn: t.titleEn,
        titleHi: t.titleHi,
        descriptionEn: t.descriptionEn,
        descriptionHi: t.descriptionHi,
        rulesEn: t.rulesEn,
        rulesHi: t.rulesHi,
        category: t.category,
        rewardCoins: t.rewardCoins,
        maxCompletionsPerDay: t.maxCompletionsPerDay,
        completedToday: countMap.get(String(t._id)) || 0,
      })),
    });
  } catch (err) {
    return next(err);
  }
});

router.post("/tasks/claim-daily", requireAuth, financialLimiter, async (req, res, next) => {
  try {
    const { taskKey } = claimDailySchema.parse(req.body);
    const task = await Task.findOne({ taskKey, isActive: true });
    if (!task || task.verificationMode !== "daily_checkin") {
      return res.status(400).json({
        error: "VERIFICATION_REQUIRED",
        message: "Only daily check-in tasks can be claimed directly; game/quiz/offer tasks require server proof.",
      });
    }

    const proofReference = `daily:${req.user._id}:${taskKey}:${utcDateKey()}`;
    const result = await claimVerifiedTask({ userId: req.user._id, taskKey, proofReference });
    return res.status(201).json({
      rewardCoins: result.completion.coinsAwarded,
      transactionId: result.transaction.transactionId,
      availableCoins: result.wallet.availableCoins,
    });
  } catch (err) {
    return next(err);
  }
});

router.get("/referrals", requireAuth, async (req, res, next) => {
  try {
    const referrals = await Referral.find({ referrerId: req.user._id })
      .sort({ createdAt: -1 })
      .limit(100)
      .select("status qualifyingTasksCompleted qualifyingTasksRequired bonusCoins qualifiedAt createdAt");

    return res.json({
      referralCode: req.user.referralCode,
      qualifyingTasksRequired: env.economy.referralQualifyingTaskCount,
      bonusCoinsPerQualifiedReferral: env.economy.referralBonusCoins,
      referrals,
    });
  } catch (err) {
    return next(err);
  }
});

module.exports = router;
