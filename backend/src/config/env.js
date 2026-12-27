const crypto = require("crypto");

// In production, JWT_SECRET MUST be supplied via environment variable.
// In local development, fall back to a process-local random secret (never hardcoded).
const EPHEMERAL_DEV_JWT_SECRET = crypto.randomBytes(32).toString("hex");

function readInt(name, fallback, min = 1) {
  const raw = process.env[name];
  if (raw === undefined || raw === "") return fallback;
  const parsed = Number.parseInt(raw, 10);
  if (!Number.isInteger(parsed) || parsed < min) {
    throw new Error(`Invalid integer environment variable: ${name}`);
  }
  return parsed;
}

const isProduction = process.env.NODE_ENV === "production";
const jwtSecret = process.env.JWT_SECRET && process.env.JWT_SECRET.trim().length >= 32
  ? process.env.JWT_SECRET.trim()
  : isProduction
    ? (() => { throw new Error("JWT_SECRET (>=32 chars) must be set in production."); })()
    : EPHEMERAL_DEV_JWT_SECRET;

const mongoUri = process.env.MONGODB_URI || (isProduction ? "" : "mongodb://127.0.0.1:27017/magic_earn");
if (isProduction && !mongoUri) {
  throw new Error("MONGODB_URI must be set in production.");
}

const env = Object.freeze({
  nodeEnv: process.env.NODE_ENV || "development",
  isProduction,
  port: readInt("PORT", 4000, 1),
  corsOrigin: process.env.CORS_ORIGIN || "",
  mongoUri,
  jwtSecret,
  jwtExpiresIn: process.env.JWT_EXPIRES_IN || "15m",
  refreshTokenDays: readInt("REFRESH_TOKEN_DAYS", 30, 1),
  economy: Object.freeze({
    coinsPerInr: readInt("COINS_PER_INR", 100, 1),
    minWithdrawalInr: readInt("MIN_WITHDRAWAL_INR", 100, 1),
    maxDailyTaskCoins: readInt("MAX_DAILY_TASK_COINS", 500, 1),
    maxDailyWithdrawalInr: readInt("MAX_DAILY_WITHDRAWAL_INR", 5000, 1),
    referralBonusCoins: readInt("REFERRAL_BONUS_COINS", 50, 0),
    referralQualifyingTaskCount: readInt("REFERRAL_QUALIFYING_TASK_COUNT", 3, 1),
  }),
  providers: Object.freeze({
    otpBaseUrl: process.env.OTP_PROVIDER_BASE_URL || "",
    otpApiKey: process.env.OTP_PROVIDER_API_KEY || "",
    payoutEnabled: process.env.PAYOUT_PROVIDER_ENABLED === "true",
    payoutKeyId: process.env.PAYOUT_PROVIDER_KEY_ID || "",
    payoutKeySecret: process.env.PAYOUT_PROVIDER_KEY_SECRET || "",
    payoutWebhookSecret: process.env.PAYOUT_WEBHOOK_SECRET || "",
    rewardApiKey: process.env.REWARD_PROVIDER_API_KEY || "",
    adminBootstrapToken: process.env.ADMIN_BOOTSTRAP_TOKEN || "",
  }),
});

module.exports = { env };
