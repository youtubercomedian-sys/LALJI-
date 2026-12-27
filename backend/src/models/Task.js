const mongoose = require("mongoose");

const { Schema } = mongoose;

const taskSchema = new Schema(
  {
    taskKey: {
      type: String,
      required: true,
      unique: true,
      lowercase: true,
      trim: true,
      index: true,
    },
    titleEn: { type: String, required: true, trim: true, maxlength: 100 },
    titleHi: { type: String, required: true, trim: true, maxlength: 120 },
    descriptionEn: { type: String, required: true, maxlength: 300 },
    descriptionHi: { type: String, required: true, maxlength: 350 },
    rulesEn: { type: String, required: true, maxlength: 500 },
    rulesHi: { type: String, required: true, maxlength: 550 },
    category: {
      type: String,
      enum: [
        "daily_login",
        "daily_task",
        "mini_game",
        "quiz",
        "puzzle",
        "offer",
        "daily_challenge",
        "referral",
        "promo",
      ],
      required: true,
      index: true,
    },
    rewardCoins: {
      type: Number,
      required: true,
      validate: {
        validator: (v) => Number.isInteger(v) && v > 0 && v <= 10000,
        message: "rewardCoins must be a positive integer <= 10000.",
      },
    },
    verificationMode: {
      type: String,
      enum: ["daily_checkin", "server_game_session", "server_quiz", "offer_postback", "referral_qualified", "manual_admin"],
      required: true,
    },
    maxCompletionsPerDay: {
      type: Number,
      required: true,
      default: 1,
      min: 1,
      max: 100,
    },
    cooldownSeconds: {
      type: Number,
      default: 0,
      min: 0,
    },
    totalGlobalCap: {
      type: Number,
      default: null, // null = unlimited
    },
    globalCompletionsCount: {
      type: Number,
      default: 0,
      min: 0,
    },
    minAccountAgeHours: {
      type: Number,
      default: 0,
      min: 0,
    },
    isActive: {
      type: Boolean,
      default: true,
      index: true,
    },
    startsAt: { type: Date, default: null },
    endsAt: { type: Date, default: null },
    sortOrder: { type: Number, default: 0 },
  },
  { timestamps: true, strict: "throw" }
);

const taskCompletionSchema = new Schema(
  {
    userId: { type: Schema.Types.ObjectId, ref: "User", required: true, index: true },
    taskId: { type: Schema.Types.ObjectId, ref: "Task", required: true, index: true },
    taskKey: { type: String, required: true, index: true },
    completionDateKey: { type: String, required: true, index: true }, // YYYY-MM-DD (UTC)
    sequenceInDay: { type: Number, required: true, min: 1 },
    status: {
      type: String,
      enum: ["pending_verification", "verified_paid", "rejected"],
      required: true,
      default: "pending_verification",
    },
    coinsAwarded: {
      type: Number,
      required: true,
      default: 0,
      min: 0,
    },
    proofReference: { type: String, required: true },
    transactionId: { type: String, default: null },
    deviceFingerprintHash: { type: String, select: false },
    verifiedAt: { type: Date, default: null },
  },
  { timestamps: true, strict: "throw" }
);

// Guarantees server-side deduplication per user, task, day, and attempt number.
taskCompletionSchema.index(
  { userId: 1, taskId: 1, completionDateKey: 1, sequenceInDay: 1 },
  { unique: true }
);
taskCompletionSchema.index({ proofReference: 1, taskId: 1 }, { unique: true });

const Task = mongoose.model("Task", taskSchema);
const TaskCompletion = mongoose.model("TaskCompletion", taskCompletionSchema);

module.exports = { Task, TaskCompletion };
