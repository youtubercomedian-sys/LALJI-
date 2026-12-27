const mongoose = require("mongoose");

const { Schema } = mongoose;

const integerNonNegative = {
  validator: (v) => Number.isInteger(v) && v >= 0,
  message: "Coin balances must be non-negative integers.",
};

const walletSchema = new Schema(
  {
    userId: {
      type: Schema.Types.ObjectId,
      ref: "User",
      required: true,
      unique: true,
      immutable: true,
      index: true,
    },
    currency: {
      type: String,
      enum: ["INR"],
      default: "INR",
      immutable: true,
    },
    availableCoins: {
      type: Number,
      required: true,
      default: 0,
      min: 0,
      validate: integerNonNegative,
    },
    pendingCoins: {
      type: Number,
      required: true,
      default: 0,
      min: 0,
      validate: integerNonNegative,
    },
    lockedForWithdrawalCoins: {
      type: Number,
      required: true,
      default: 0,
      min: 0,
      validate: integerNonNegative,
    },
    totalEarnedCoins: {
      type: Number,
      required: true,
      default: 0,
      min: 0,
      validate: integerNonNegative,
    },
    totalRedeemedCoins: {
      type: Number,
      required: true,
      default: 0,
      min: 0,
      validate: integerNonNegative,
    },
    totalWithdrawnCoins: {
      type: Number,
      required: true,
      default: 0,
      min: 0,
      validate: integerNonNegative,
    },
    frozen: {
      type: Boolean,
      default: false,
      index: true,
    },
    frozenReason: {
      type: String,
      default: null,
      maxlength: 250,
    },
    lastTransactionId: {
      type: String,
      default: null,
    },
  },
  {
    timestamps: true,
    strict: "throw",
    optimisticConcurrency: true,
    toJSON: {
      transform(_doc, ret) {
        delete ret.__v;
        return ret;
      },
    },
  }
);

module.exports = mongoose.model("Wallet", walletSchema);
