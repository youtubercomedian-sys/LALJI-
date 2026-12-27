const mongoose = require("mongoose");

const { Schema } = mongoose;

const transactionSchema = new Schema(
  {
    transactionId: {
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
      index: true,
    },
    type: {
      type: String,
      enum: ["credit", "debit", "hold", "release", "refund", "reversal"],
      required: true,
      immutable: true,
    },
    category: {
      type: String,
      enum: [
        "game_reward",
        "quiz_reward",
        "daily_login",
        "daily_task",
        "puzzle_reward",
        "offer_reward",
        "challenge_reward",
        "referral_bonus",
        "promo_reward",
        "redeem_store",
        "withdrawal_hold",
        "withdrawal_paid",
        "withdrawal_refund",
        "admin_adjustment",
      ],
      required: true,
      immutable: true,
      index: true,
    },
    coins: {
      type: Number,
      required: true,
      immutable: true,
      validate: {
        validator: (v) => Number.isInteger(v) && v > 0,
        message: "Transaction coins must be a positive integer.",
      },
    },
    inrEquivalentPaise: {
      type: Number,
      required: true,
      immutable: true,
      validate: {
        validator: (v) => Number.isInteger(v) && v >= 0,
        message: "INR equivalent paise must be a non-negative integer.",
      },
    },
    balanceBefore: {
      type: Number,
      required: true,
      immutable: true,
      min: 0,
    },
    balanceAfter: {
      type: Number,
      required: true,
      immutable: true,
      min: 0,
    },
    pendingBefore: {
      type: Number,
      required: true,
      immutable: true,
      min: 0,
    },
    pendingAfter: {
      type: Number,
      required: true,
      immutable: true,
      min: 0,
    },
    status: {
      type: String,
      enum: ["completed", "pending", "reversed", "failed"],
      required: true,
      default: "completed",
      immutable: true,
    },
    idempotencyKey: {
      type: String,
      required: true,
      unique: true,
      immutable: true,
    },
    referenceType: {
      type: String,
      enum: ["task", "game_session", "quiz", "referral", "redeem_request", "withdrawal", "admin", "promo"],
      required: true,
      immutable: true,
    },
    referenceId: {
      type: String,
      required: true,
      immutable: true,
      index: true,
    },
    descriptionEn: {
      type: String,
      required: true,
      immutable: true,
      maxlength: 200,
    },
    descriptionHi: {
      type: String,
      required: true,
      immutable: true,
      maxlength: 200,
    },
    createdBy: {
      type: String,
      enum: ["system", "admin", "provider_webhook"],
      default: "system",
      immutable: true,
    },
    actorId: {
      type: Schema.Types.ObjectId,
      ref: "User",
      default: null,
      immutable: true,
    },
  },
  {
    timestamps: { createdAt: true, updatedAt: false },
    strict: "throw",
    toJSON: {
      transform(_doc, ret) {
        delete ret.__v;
        return ret;
      },
    },
  }
);

// Enforce append-only immutable ledger semantics at Mongoose layer.
function rejectLedgerMutation() {
  throw new Error("Transaction ledger records are immutable. Insert a reversal entry instead.");
}
transactionSchema.pre("findOneAndUpdate", rejectLedgerMutation);
transactionSchema.pre("updateOne", rejectLedgerMutation);
transactionSchema.pre("updateMany", rejectLedgerMutation);
transactionSchema.pre("deleteOne", rejectLedgerMutation);
transactionSchema.pre("deleteMany", rejectLedgerMutation);
transactionSchema.pre("findOneAndDelete", rejectLedgerMutation);

transactionSchema.index({ userId: 1, createdAt: -1 });
transactionSchema.index({ category: 1, createdAt: -1 });

module.exports = mongoose.model("Transaction", transactionSchema);
