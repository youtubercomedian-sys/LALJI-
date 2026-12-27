const mongoose = require("mongoose");

const { Schema } = mongoose;

const userSchema = new Schema(
  {
    userCode: {
      type: String,
      required: true,
      unique: true,
      uppercase: true,
      trim: true,
      index: true,
    },
    mobileE164: {
      type: String,
      required: false,
      unique: true,
      sparse: true,
      trim: true,
      match: /^\+91[6-9]\d{9}$/,
    },
    mobileMasked: {
      type: String,
      default: "",
    },
    email: {
      type: String,
      required: false,
      unique: true,
      sparse: true,
      lowercase: true,
      trim: true,
    },
    displayName: {
      type: String,
      required: true,
      trim: true,
      minlength: 2,
      maxlength: 60,
    },
    passwordHash: {
      // Used strictly for admin panel authentication (scrypt salt:hash).
      type: String,
      select: false,
    },
    referralCode: {
      type: String,
      required: true,
      unique: true,
      uppercase: true,
      trim: true,
      index: true,
    },
    referredBy: {
      type: Schema.Types.ObjectId,
      ref: "User",
      default: null,
      index: true,
    },
    role: {
      type: String,
      enum: ["user", "admin", "super_admin"],
      default: "user",
      index: true,
    },
    language: {
      type: String,
      enum: ["en", "hi"],
      default: "hi",
    },
    accountStatus: {
      type: String,
      enum: ["active", "suspended", "pending_deletion", "deleted"],
      default: "active",
      index: true,
    },
    isMobileVerified: {
      type: Boolean,
      default: false,
    },
    ageConfirmed18Plus: {
      type: Boolean,
      default: false,
    },
    kycStatus: {
      type: String,
      enum: ["not_started", "pending", "verified", "rejected"],
      default: "not_started",
    },
    deviceFingerprintHash: {
      type: String,
      index: true,
      select: false,
    },
    registrationIpHash: {
      type: String,
      select: false,
    },
    fraudScore: {
      type: Number,
      default: 0,
      min: 0,
      max: 100,
    },
    dailyStreak: {
      type: Number,
      default: 0,
      min: 0,
    },
    lastDailyLoginDateKey: {
      type: String,
      default: null,
    },
    lastLoginAt: {
      type: Date,
      default: null,
    },
    deletedAt: {
      type: Date,
      default: null,
    },
  },
  {
    timestamps: true,
    strict: "throw",
    toJSON: {
      transform(_doc, ret) {
        delete ret.passwordHash;
        delete ret.deviceFingerprintHash;
        delete ret.registrationIpHash;
        delete ret.mobileE164; // Expose masked mobile only in standard responses
        delete ret.__v;
        return ret;
      },
    },
  }
);

userSchema.index({ accountStatus: 1, role: 1 });
userSchema.index({ createdAt: -1 });

module.exports = mongoose.model("User", userSchema);
