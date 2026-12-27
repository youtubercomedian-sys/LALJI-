const express = require("express");
const { z } = require("zod");
const { Withdrawal, RewardItem, RedeemRequest } = require("../models");
const { requireAuth, financialLimiter } = require("../middleware/auth");
const {
  createWithdrawalRequest,
  redeemRewardAtomically,
  transitionWithdrawalStatus,
} = require("../services/ledgerService");
const { verifyHmacSha256 } = require("../utils/security");
const { env } = require("../config/env");

const router = express.Router();

const withdrawalSchema = z.discriminatedUnion("method", [
  z.object({
    method: z.literal("upi"),
    coins: z.number().int().positive(),
    idempotencyKey: z.string().min(12).max(80),
    upiId: z.string().regex(/^[a-zA-Z0-9._-]{2,64}@[a-zA-Z]{2,32}$/, "Enter a valid UPI ID."),
    accountHolderName: z.string().trim().min(2).max(80),
  }),
  z.object({
    method: z.literal("bank_transfer"),
    coins: z.number().int().positive(),
    idempotencyKey: z.string().min(12).max(80),
    accountHolderName: z.string().trim().min(2).max(80),
    accountNumber: z.string().regex(/^\d{9,18}$/, "Enter a valid bank account number."),
    ifscCode: z.string().regex(/^[A-Za-z]{4}0[A-Za-z0-9]{6}$/, "Enter a valid IFSC code."),
  }),
]);

const redeemSchema = z.object({
  sku: z.string().trim().min(2).max(40),
  idempotencyKey: z.string().min(12).max(80),
});

router.get("/withdrawals", requireAuth, async (req, res, next) => {
  try {
    const items = await Withdrawal.find({ userId: req.user._id }).sort({ createdAt: -1 }).limit(50);
    return res.json({ items });
  } catch (err) {
    return next(err);
  }
});

router.post("/withdrawals", requireAuth, financialLimiter, async (req, res, next) => {
  try {
    const body = withdrawalSchema.parse(req.body);
    const result = await createWithdrawalRequest({
      userId: req.user._id,
      coins: body.coins,
      method: body.method,
      payoutInput: body,
      idempotencyKey: body.idempotencyKey,
    });
    return res.status(result.duplicate ? 200 : 201).json(result);
  } catch (err) {
    return next(err);
  }
});

router.get("/store/rewards", requireAuth, async (_req, res, next) => {
  try {
    const rewards = await RewardItem.find({ isActive: true }).sort({ coinCost: 1 });
    return res.json({ rewards });
  } catch (err) {
    return next(err);
  }
});

router.post("/store/redeem", requireAuth, financialLimiter, async (req, res, next) => {
  try {
    const body = redeemSchema.parse(req.body);
    const result = await redeemRewardAtomically({
      userId: req.user._id,
      sku: body.sku,
      idempotencyKey: body.idempotencyKey,
    });
    return res.status(result.duplicate ? 200 : 201).json(result);
  } catch (err) {
    return next(err);
  }
});

router.get("/store/redemptions", requireAuth, async (req, res, next) => {
  try {
    const items = await RedeemRequest.find({ userId: req.user._id }).sort({ createdAt: -1 }).limit(50);
    return res.json({ items });
  } catch (err) {
    return next(err);
  }
});

// Provider-signed payout webhook (ONLY path permitted to transition withdrawals to 'paid').
// Raw body middleware is mounted in server.js for /api/v1/webhooks/payout.
router.post("/webhooks/payout", async (req, res, next) => {
  try {
    if (!env.providers.payoutWebhookSecret) {
      return res.status(503).json({ error: "WEBHOOK_NOT_CONFIGURED" });
    }
    const rawBody = Buffer.isBuffer(req.body) ? req.body : null;
    if (!rawBody) {
      return res.status(400).json({ error: "INVALID_RAW_BODY" });
    }
    const sig = req.headers["x-payout-signature"];
    if (!verifyHmacSha256(rawBody, sig, env.providers.payoutWebhookSecret)) {
      return res.status(401).json({ error: "INVALID_SIGNATURE" });
    }

    const event = JSON.parse(rawBody.toString("utf8"));
    const payload = z.object({
      withdrawalId: z.string().min(6),
      eventType: z.enum(["payout.paid", "payout.failed"]),
      providerPayoutId: z.string().min(4),
      utrReference: z.string().min(4).optional(),
      providerName: z.string().min(2).max(40),
    }).parse(event);

    const updated = await transitionWithdrawalStatus({
      withdrawalId: payload.withdrawalId,
      targetStatus: payload.eventType === "payout.paid" ? "paid" : "failed",
      actorRole: "provider_webhook",
      utrReference: payload.utrReference || null,
      providerPayoutId: payload.providerPayoutId,
      providerName: payload.providerName,
      note: `Webhook event: ${payload.eventType}`,
    });

    return res.json({ received: true, withdrawalId: updated.withdrawalId, status: updated.status });
  } catch (err) {
    return next(err);
  }
});

module.exports = router;
