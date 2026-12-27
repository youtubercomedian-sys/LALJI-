require("dotenv").config();
const express = require("express");
const helmet = require("helmet");
const cors = require("cors");
const { ZodError } = require("zod");
const { env } = require("./config/env");
const { connectDatabase, disconnectDatabase } = require("./config/database");
const { apiLimiter } = require("./middleware/auth");
const { LedgerError } = require("./services/ledgerService");

const authRoutes = require("./routes/authRoutes");
const walletRoutes = require("./routes/walletRoutes");
const payoutRoutes = require("./routes/payoutRoutes");
const adminRoutes = require("./routes/adminRoutes");

const app = express();
app.disable("x-powered-by");
app.use(helmet());

// Strict CORS allowlist (never wildcard on authenticated financial APIs).
const allowedOrigins = env.corsOrigin
  .split(",")
  .map((s) => s.trim())
  .filter(Boolean);

app.use(cors({
  origin(origin, callback) {
    if (!origin) return callback(null, true); // Native Android clients send no Origin header
    if (allowedOrigins.includes(origin)) return callback(null, true);
    return callback(new Error("Origin not allowed by CORS."));
  },
  credentials: false,
}));

// Keep raw body specifically for HMAC-verified payout webhook before JSON parsing.
app.use("/api/v1/webhooks/payout", express.raw({ type: "application/json", limit: "256kb" }));
app.use((req, res, next) => {
  if (req.path === "/api/v1/webhooks/payout") return next();
  return express.json({ limit: "256kb" })(req, res, next);
});
app.use(apiLimiter);

app.get("/health", (_req, res) => {
  res.json({ status: "ok", service: "magic-earn-backend", environment: env.nodeEnv });
});

app.use("/api/v1/auth", authRoutes);
app.use("/api/v1", walletRoutes);
app.use("/api/v1", payoutRoutes);
app.use("/api/v1/admin", adminRoutes);

app.use((err, _req, res, _next) => {
  if (err instanceof ZodError) {
    return res.status(400).json({
      error: "VALIDATION_ERROR",
      details: err.issues.map((i) => ({ path: i.path.join("."), message: i.message })),
    });
  }
  if (err instanceof LedgerError) {
    return res.status(err.status).json({ error: err.code, message: err.message });
  }
  if (err && err.code === 11000) {
    return res.status(409).json({ error: "DUPLICATE_RECORD", message: "Duplicate request or record." });
  }
  console.error("[server:error]", err?.message || err);
  return res.status(500).json({ error: "INTERNAL_ERROR", message: "Unexpected server error." });
});

async function start() {
  await connectDatabase();
  const server = app.listen(env.port, () => {
    console.log(`[server] MAGIC EARN API listening on port ${env.port}`);
  });

  const shutdown = async () => {
    server.close(async () => {
      await disconnectDatabase();
      process.exit(0);
    });
  };
  process.on("SIGINT", shutdown);
  process.on("SIGTERM", shutdown);
}

if (require.main === module) {
  start().catch((err) => {
    console.error("[server:fatal]", err);
    process.exit(1);
  });
}

module.exports = { app };
