const mongoose = require("mongoose");

const { Schema } = mongoose;

const referralSchema = new Schema(
  {
    referrerId: { type: Schema.Types.ObjectId, ref: "User", required: true, index: true },
    refereeId: { type: Schema.Types.ObjectId, ref: "User", required: true, unique: true },
    referralCodeUsed: { type: String, required: true, uppercase: true },
    qualifyingTasksCompleted: { type: Number, default: 0, min: 0 },
    qualifyingTasksRequired: { type: Number, required: true, min: 1 },
    status: {
      type: String,
      enum: ["pending_eligibility", "qualified_paid", "rejected_fraud"],
      default: "pending_eligibility",
      index: true,
    },
    bonusCoins: { type: Number, required: true, min: 0 },
    bonusTransactionId: { type: String, default: null },
    deviceCollisionDetected: { type: Boolean, default: false },
    qualifiedAt: { type: Date, default: null },
  },
  { timestamps: true, strict: "throw" }
);

const gameSessionSchema = new Schema(
  {
    sessionId: { type: String, required: true, unique: true, index: true },
    userId: { type: Schema.Types.ObjectId, ref: "User", required: true, index: true },
    gameType: {
      type: String,
      enum: ["number_guessing", "memory_match", "sliding_puzzle", "gk_quiz", "word_challenge", "daily_challenge"],
      required: true,
    },
    seedHash: { type: String, required: true }, // Server-generated challenge seed hash
    score: { type: Number, default: 0, min: 0 },
    won: { type: Boolean, default: false },
    startedAt: { type: Date, default: Date.now },
    completedAt: { type: Date, default: null },
    minDurationMs: { type: Number, required: true, default: 3000 }, // Anti-bot guard
    status: {
      type: String,
      enum: ["active", "completed_paid", "completed_no_reward", "expired", "flagged_invalid"],
      default: "active",
      index: true,
    },
    rewardCoinsIssued: { type: Number, default: 0, min: 0 },
    expiresAt: { type: Date, required: true, index: { expires: 0 } },
  },
  { timestamps: true, strict: "throw" }
);

const quizQuestionSchema = new Schema(
  {
    questionEn: { type: String, required: true, maxlength: 300 },
    questionHi: { type: String, required: true, maxlength: 350 },
    optionsEn: { type: [String], required: true, validate: (v) => v.length === 4 },
    optionsHi: { type: [String], required: true, validate: (v) => v.length === 4 },
    correctOptionIndex: { type: Number, required: true, min: 0, max: 3, select: false },
    category: { type: String, required: true, index: true },
    difficulty: { type: String, enum: ["easy", "medium", "hard"], default: "easy" },
    rewardCoins: { type: Number, required: true, min: 1, max: 500 },
    isActive: { type: Boolean, default: true, index: true },
  },
  { timestamps: true, strict: "throw" }
);

const rewardItemSchema = new Schema(
  {
    sku: { type: String, required: true, unique: true, uppercase: true },
    titleEn: { type: String, required: true, maxlength: 100 },
    titleHi: { type: String, required: true, maxlength: 120 },
    brand: { type: String, required: true, maxlength: 60 },
    denominationInr: { type: Number, required: true, min: 1 },
    coinCost: { type: Number, required: true, min: 1 },
    providerName: { type: String, required: true },
    availableStock: { type: Number, required: true, default: 0, min: 0 },
    isActive: { type: Boolean, default: true, index: true },
  },
  { timestamps: true, strict: "throw" }
);

const redeemRequestSchema = new Schema(
  {
    redeemId: { type: String, required: true, unique: true, index: true },
    userId: { type: Schema.Types.ObjectId, ref: "User", required: true, index: true },
    rewardItemId: { type: Schema.Types.ObjectId, ref: "RewardItem", required: true },
    sku: { type: String, required: true },
    coinsDebited: { type: Number, required: true, min: 1 },
    status: {
      type: String,
      enum: ["pending_provider", "fulfilled", "failed_refunded"],
      default: "pending_provider",
      index: true,
    },
    providerOrderId: { type: String, default: null },
    // Populated ONLY from an authorized reward provider response — NEVER auto-generated fake codes.
    voucherReferenceMasked: { type: String, default: null },
    transactionId: { type: String, required: true },
    idempotencyKey: { type: String, required: true, unique: true },
  },
  { timestamps: true, strict: "throw" }
);

const otpChallengeSchema = new Schema(
  {
    mobileE164: { type: String, required: true, index: true },
    otpHash: { type: String, required: true },
    attempts: { type: Number, default: 0, min: 0 },
    maxAttempts: { type: Number, default: 5 },
    consumedAt: { type: Date, default: null },
    expiresAt: { type: Date, required: true, index: { expires: 0 } },
  },
  { timestamps: true, strict: "throw" }
);

const fraudAlertSchema = new Schema(
  {
    userId: { type: Schema.Types.ObjectId, ref: "User", required: true, index: true },
    severity: { type: String, enum: ["low", "medium", "high", "critical"], required: true, index: true },
    signal: { type: String, required: true },
    details: { type: Schema.Types.Mixed, default: {} },
    resolved: { type: Boolean, default: false, index: true },
    resolvedBy: { type: Schema.Types.ObjectId, ref: "User", default: null },
    resolvedAt: { type: Date, default: null },
  },
  { timestamps: true, strict: "throw" }
);

const auditLogSchema = new Schema(
  {
    actorId: { type: Schema.Types.ObjectId, ref: "User", default: null, index: true },
    actorRole: { type: String, required: true },
    action: { type: String, required: true, index: true },
    targetType: { type: String, required: true },
    targetId: { type: String, required: true },
    ipHash: { type: String, default: null },
    metadata: { type: Schema.Types.Mixed, default: {} },
  },
  { timestamps: { createdAt: true, updatedAt: false }, strict: "throw" }
);

function rejectAuditMutation() {
  throw new Error("AuditLog records are append-only and cannot be modified or deleted.");
}
auditLogSchema.pre("findOneAndUpdate", rejectAuditMutation);
auditLogSchema.pre("updateOne", rejectAuditMutation);
auditLogSchema.pre("deleteOne", rejectAuditMutation);
auditLogSchema.pre("deleteMany", rejectAuditMutation);

module.exports = {
  Referral: mongoose.model("Referral", referralSchema),
  GameSession: mongoose.model("GameSession", gameSessionSchema),
  QuizQuestion: mongoose.model("QuizQuestion", quizQuestionSchema),
  RewardItem: mongoose.model("RewardItem", rewardItemSchema),
  RedeemRequest: mongoose.model("RedeemRequest", redeemRequestSchema),
  OtpChallenge: mongoose.model("OtpChallenge", otpChallengeSchema),
  FraudAlert: mongoose.model("FraudAlert", fraudAlertSchema),
  AuditLog: mongoose.model("AuditLog", auditLogSchema),
};
