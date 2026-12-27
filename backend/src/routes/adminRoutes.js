const express = require("express");
const { z } = require("zod");
const {
  User,
  Wallet,
  Transaction,
  Task,
  Withdrawal,
  FraudAlert,
  AuditLog,
  RewardItem,
} = require("../models");
const { requireAuth, requireRole } = require("../middleware/auth");
const { transitionWithdrawalStatus } = require("../services/ledgerService");

const router = express.Router();

// Every admin route enforces both authentication and strict role separation.
router.use(requireAuth, requireRole("admin", "super_admin"));

router.get("/dashboard", async (_req, res, next) => {
  try {
    const [totalUsers, activeUsers, issuedAgg, redeemedAgg, pendingWithdrawals, openAlerts] =
      await Promise.all([
        User.countDocuments({ role: "user" }),
        User.countDocuments({ role: "user", accountStatus: "active" }),
        Wallet.aggregate([{ $group: { _id: null, total: { $sum: "$totalEarnedCoins" } } }]),
        Wallet.aggregate([{ $group: { _id: null, total: { $sum: "$totalRedeemedCoins" } } }]),
        Withdrawal.countDocuments({ status: "pending_review" }),
        FraudAlert.countDocuments({ resolved: false }),
      ]);

    return res.json({
      metrics: {
        totalUsers,
        activeUsers,
        totalCoinsIssued: issuedAgg[0]?.total || 0,
        totalCoinsRedeemed: redeemedAgg[0]?.total || 0,
        pendingWithdrawals,
        openFraudAlerts: openAlerts,
      },
    });
  } catch (err) {
    return next(err);
  }
});

router.get("/withdrawals", async (req, res, next) => {
  try {
    const statusFilter = typeof req.query.status === "string" ? req.query.status : "pending_review";
    const allowed = ["pending_review", "approved", "processing", "paid", "rejected", "failed", "cancelled"];
    const query = allowed.includes(statusFilter) ? { status: statusFilter } : {};
    const items = await Withdrawal.find(query).sort({ createdAt: 1 }).limit(100);
    return res.json({ items });
  } catch (err) {
    return next(err);
  }
});

router.post("/withdrawals/:withdrawalId/review", async (req, res, next) => {
  try {
    const body = z.object({
      action: z.enum(["approve", "reject"]),
      note: z.string().trim().min(3).max(300),
    }).parse(req.body);

    // Admin can only approve (to queue for authorized provider) or reject (refunds coins).
    // Marking a payout 'paid' is restricted solely to the signed provider webhook.
    const updated = await transitionWithdrawalStatus({
      withdrawalId: req.params.withdrawalId,
      targetStatus: body.action === "approve" ? "approved" : "rejected",
      actorRole: req.user.role,
      actorId: req.user._id,
      note: body.note,
    });
    return res.json({ withdrawal: updated });
  } catch (err) {
    return next(err);
  }
});

router.post("/tasks", async (req, res, next) => {
  try {
    const data = z.object({
      taskKey: z.string().regex(/^[a-z0-9_-]{3,50}$/),
      titleEn: z.string().min(2).max(100),
      titleHi: z.string().min(2).max(120),
      descriptionEn: z.string().min(2).max(300),
      descriptionHi: z.string().min(2).max(350),
      rulesEn: z.string().min(2).max(500),
      rulesHi: z.string().min(2).max(550),
      category: z.enum(["daily_login", "daily_task", "mini_game", "quiz", "puzzle", "offer", "daily_challenge", "referral", "promo"]),
      rewardCoins: z.number().int().min(1).max(10000),
      verificationMode: z.enum(["daily_checkin", "server_game_session", "server_quiz", "offer_postback", "referral_qualified", "manual_admin"]),
      maxCompletionsPerDay: z.number().int().min(1).max(100).default(1),
    }).parse(req.body);

    const task = await Task.create(data);
    await AuditLog.create({
      actorId: req.user._id,
      actorRole: req.user.role,
      action: "TASK_CREATED",
      targetType: "Task",
      targetId: String(task._id),
      metadata: { taskKey: task.taskKey, rewardCoins: task.rewardCoins },
    });
    return res.status(201).json({ task });
  } catch (err) {
    return next(err);
  }
});

router.get("/fraud-alerts", async (_req, res, next) => {
  try {
    const alerts = await FraudAlert.find({ resolved: false }).sort({ createdAt: -1 }).limit(100);
    return res.json({ alerts });
  } catch (err) {
    return next(err);
  }
});

router.get("/rewards", async (_req, res, next) => {
  try {
    const items = await RewardItem.find().sort({ createdAt: -1 });
    return res.json({ items });
  } catch (err) {
    return next(err);
  }
});

router.get("/audit-logs", requireRole("super_admin"), async (_req, res, next) => {
  try {
    const logs = await AuditLog.find().sort({ createdAt: -1 }).limit(200);
    return res.json({ logs });
  } catch (err) {
    return next(err);
  }
});

router.get("/transactions/report", async (_req, res, next) => {
  try {
    const recent = await Transaction.find().sort({ createdAt: -1 }).limit(200);
    return res.json({ items: recent });
  } catch (err) {
    return next(err);
  }
});

module.exports = router;
