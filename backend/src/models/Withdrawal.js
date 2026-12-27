const mongoose = require("mongoose");

const { Schema } = mongoose;

const auditEntrySchema = new Schema(
  {
    fromStatus: { type: String, default: null },
    toStatus: { type: String, required: true },
    actorRole: { type: String, enum: ["user", "admin", "super_admin", "provider_webhook", "system"], required: true },
    actorId: { type: Schema.Types.ObjectId, ref: "User", default: null },
    note: { type: String, maxlength: 300, default: "" },
    at: { type: Date, default: Date.now },
  },
  { _id: false }
);

const withdrawalSchema = new Schema(
  {
    withdrawalId: {
      type: String,
      required: true,
      unique: true,
      immutable: true,
      index: true,
    },
    userId: {
      type: Schema.Types.ObjectId,
      ref: "User",
      required: true,
      immutable: true,
      index: true,
    },
    walletId: {
      type: Schema.Types.ObjectId,
      ref: "Wallet",
      required: true,
      immutable: true,
    },
    coinsDebited: {
      type: Number,
      required: true,
      immutable: true,
      validate: {
        validator: (v) => Number.isInteger(v) && v > 0,
        message: "coinsDebited must be a positive integer.",
      },
    },
    conversionRateCoinsPerInr: {
      type: Number,
      required: true,
      immutable: true,
    },
    amountPaise: {
      type: Number,
      required: true,
      immutable: true,
      validate: {
        validator: (v) => Number.isInteger(v) && v > 0,
        message: "amountPaise must be a positive integer.",
      },
    },
    feePaise: {
      type: Number,
      required: true,
      default: 0,
      immutable: true,
      min: 0,
    },
    netAmountPaise: {
      type: Number,
      required: true,
      immutable: true,
      min: 1,
    },
    method: {
      type: String,
      enum: ["upi", "bank_transfer"],
      required: true,
      immutable: true,
    },
    // STRICT COMPLIANCE: Never store UPI PINs, bank passwords, CVVs, or OTPs.
    payoutDetails: {
      upiIdMasked: { type: String, default: null },
      upiIdHash: { type: String, default: null, select: false },
      accountHolderName: { type: String, default: null, maxlength: 80 },
      bankAccountLast4: { type: String, default: null },
      ifscCode: { type: String, default: null, uppercase: true },
      providerFundAccountId: { type: String, default: null, select: false },
    },
    status: {
      type: String,
      enum: ["pending_review", "approved", "processing", "paid", "rejected", "failed", "cancelled"],
      required: true,
      default: "pending_review",
      index: true,
    },
    providerName: {
      type: String,
      default: null, // Populated only when an authorized payout provider is integrated.
    },
    providerPayoutId: {
      type: String,
      default: null,
      sparse: true,
      unique: true,
    },
    utrReference: {
      type: String,
      default: null, // Verified UTR/bank ref from provider webhook ONLY.
    },
    rejectionReason: {
      type: String,
      default: null,
      maxlength: 300,
    },
    idempotencyKey: {
      type: String,
      required: true,
      unique: true,
      immutable: true,
    },
    holdTransactionId: {
      type: String,
      required: true,
      immutable: true,
    },
    settlementTransactionId: {
      type: String,
      default: null,
    },
    reviewedBy: {
      type: Schema.Types.ObjectId,
      ref: "User",
      default: null,
    },
    reviewedAt: { type: Date, default: null },
    paidAt: { type: Date, default: null },
    auditTrail: {
      type: [auditEntrySchema],
      default: [],
    },
  },
  {
    timestamps: true,
    strict: "throw",
    toJSON: {
      transform(_doc, ret) {
        if (ret.payoutDetails) {
          delete ret.payoutDetails.upiIdHash;
          delete ret.payoutDetails.providerFundAccountId;
        }
        delete ret.__v;
        return ret;
      },
    },
  }
);

withdrawalSchema.index({ userId: 1, createdAt: -1 });
withdrawalSchema.index({ status: 1, createdAt: 1 });

module.exports = mongoose.model("Withdrawal", withdrawalSchema);
