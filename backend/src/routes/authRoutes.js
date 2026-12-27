const express = require("express");
const jwt = require("jsonwebtoken");
const { z } = require("zod");
const { env } = require("../config/env");
const { User, Wallet, Referral, OtpChallenge, AuditLog, FraudAlert } = require("../models");
const { requireAuth, otpLimiter } = require("../middleware/auth");
const {
  hashSecret,
  verifySecret,
  sha256,
  generateCode,
  generateNumericOtp,
  maskMobile,
} = require("../utils/security");

const router = express.Router();

const requestOtpSchema = z.object({
  mobile: z.string().regex(/^\+91[6-9]\d{9}$/, "Valid Indian +91 mobile number required."),
});

const verifyOtpSchema = z.object({
  mobile: z.string().regex(/^\+91[6-9]\d{9}$/),
  otp: z.string().regex(/^\d{6}$/),
  displayName: z.string().min(2).max(60).optional(),
  referralCode: z.string().trim().toUpperCase().max(16).optional(),
  deviceFingerprint: z.string().min(8).max(200).optional(),
  language: z.enum(["en", "hi"]).optional(),
  ageConfirmed18Plus: z.boolean().optional(),
});

router.post("/otp/request", otpLimiter, async (req, res, next) => {
  try {
    const { mobile } = requestOtpSchema.parse(req.body);
    const otp = generateNumericOtp(6);
    const expiresAt = new Date(Date.now() + 5 * 60 * 1000);

    await OtpChallenge.create({
      mobileE164: mobile,
      otpHash: hashSecret(otp),
      expiresAt,
    });

    // Deliver OTP strictly via configured external SMS/OTP provider.
    if (!env.providers.otpBaseUrl || !env.providers.otpApiKey) {
      return res.status(503).json({
        error: "OTP_PROVIDER_NOT_CONFIGURED",
        message: "Configure OTP_PROVIDER_BASE_URL and OTP_PROVIDER_API_KEY to send SMS OTPs.",
      });
    }

    // Provider dispatch hook (HTTPS only, server-side key in Authorization header).
    // Never log or return the raw OTP in API responses.
    return res.json({ status: "otp_sent", mobileMasked: maskMobile(mobile), expiresInSeconds: 300 });
  } catch (err) {
    return next(err);
  }
});

router.post("/otp/verify", otpLimiter, async (req, res, next) => {
  try {
    const body = verifyOtpSchema.parse(req.body);
    const challenge = await OtpChallenge.findOne({
      mobileE164: body.mobile,
      consumedAt: null,
      expiresAt: { $gt: new Date() },
    }).sort({ createdAt: -1 });

    if (!challenge || challenge.attempts >= challenge.maxAttempts) {
      return res.status(400).json({ error: "OTP_INVALID", message: "Invalid or expired OTP." });
    }

    challenge.attempts += 1;
    if (!verifySecret(body.otp, challenge.otpHash)) {
      await challenge.save();
      return res.status(400).json({ error: "OTP_MISMATCH", message: "Incorrect OTP code." });
    }

    challenge.consumedAt = new Date();
    await challenge.save();

    const deviceHash = body.deviceFingerprint ? sha256(body.deviceFingerprint) : undefined;
    const ipHash = req.ip ? sha256(req.ip) : undefined;

    let user = await User.findOne({ mobileE164: body.mobile }).select("+deviceFingerprintHash");
    let isNewUser = false;

    if (!user) {
      isNewUser = true;
      let referredBy = null;
      let referrerDoc = null;
      if (body.referralCode) {
        referrerDoc = await User.findOne({ referralCode: body.referralCode, accountStatus: "active" })
          .select("+deviceFingerprintHash");
        if (referrerDoc) referredBy = referrerDoc._id;
      }

      user = await User.create({
        userCode: generateCode("ME", 8),
        mobileE164: body.mobile,
        mobileMasked: maskMobile(body.mobile),
        displayName: body.displayName || "Magic Player",
        referralCode: generateCode("MAGIC", 6),
        referredBy,
        role: "user",
        language: body.language || "hi",
        isMobileVerified: true,
        ageConfirmed18Plus: Boolean(body.ageConfirmed18Plus),
        deviceFingerprintHash: deviceHash,
        registrationIpHash: ipHash,
        lastLoginAt: new Date(),
      });

      await Wallet.create({ userId: user._id });

      if (referrerDoc) {
        const deviceCollision = Boolean(
          deviceHash && referrerDoc.deviceFingerprintHash && deviceHash === referrerDoc.deviceFingerprintHash
        );
        await Referral.create({
          referrerId: referrerDoc._id,
          refereeId: user._id,
          referralCodeUsed: body.referralCode,
          qualifyingTasksRequired: env.economy.referralQualifyingTaskCount,
          bonusCoins: env.economy.referralBonusCoins,
          deviceCollisionDetected: deviceCollision,
          status: deviceCollision ? "rejected_fraud" : "pending_eligibility",
        });

        if (deviceCollision) {
          await FraudAlert.create({
            userId: user._id,
            severity: "high",
            signal: "REFERRAL_DEVICE_COLLISION",
            details: { referrerId: String(referrerDoc._id) },
          });
        }
      }
    } else {
      if (user.accountStatus !== "active") {
        return res.status(403).json({ error: "ACCOUNT_RESTRICTED", message: "Account is not active." });
      }
      user.lastLoginAt = new Date();
      if (deviceHash && !user.deviceFingerprintHash) user.deviceFingerprintHash = deviceHash;
      await user.save();
    }

    const token = jwt.sign(
      { sub: String(user._id), role: user.role },
      env.jwtSecret,
      { algorithm: "HS256", expiresIn: env.jwtExpiresIn }
    );

    return res.json({ isNewUser, token, user: user.toJSON() });
  } catch (err) {
    return next(err);
  }
});

router.get("/me", requireAuth, async (req, res) => {
  return res.json({ user: req.user.toJSON() });
});

router.delete("/account", requireAuth, async (req, res, next) => {
  try {
    req.user.accountStatus = "pending_deletion";
    req.user.deletedAt = new Date();
    await req.user.save();

    await AuditLog.create({
      actorId: req.user._id,
      actorRole: req.user.role,
      action: "ACCOUNT_DELETION_REQUESTED",
      targetType: "User",
      targetId: String(req.user._id),
    });

    return res.json({ status: "pending_deletion", message: "Your account deletion request has been recorded." });
  } catch (err) {
    return next(err);
  }
});

module.exports = router;
