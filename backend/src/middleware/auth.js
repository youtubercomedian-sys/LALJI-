const jwt = require("jsonwebtoken");
const rateLimit = require("express-rate-limit");
const { env } = require("../config/env");
const { User } = require("../models");

async function requireAuth(req, res, next) {
  try {
    const header = req.headers.authorization || "";
    if (!header.startsWith("Bearer ")) {
      return res.status(401).json({ error: "AUTH_REQUIRED", message: "Bearer token required." });
    }
    const token = header.slice(7).trim();
    const payload = jwt.verify(token, env.jwtSecret, { algorithms: ["HS256"] });

    const user = await User.findById(payload.sub).select("+accountStatus +role");
    if (!user || user.accountStatus !== "active") {
      return res.status(401).json({ error: "SESSION_INVALID", message: "Account is inactive or invalid." });
    }

    req.user = user;
    return next();
  } catch (_err) {
    return res.status(401).json({ error: "TOKEN_INVALID", message: "Invalid or expired session token." });
  }
}

function requireRole(...allowedRoles) {
  return (req, res, next) => {
    if (!req.user || !allowedRoles.includes(req.user.role)) {
      return res.status(403).json({ error: "FORBIDDEN", message: "Insufficient permissions." });
    }
    return next();
  };
}

function makeLimiter(windowMs, max, message) {
  return rateLimit({
    windowMs,
    max,
    standardHeaders: true,
    legacyHeaders: false,
    message: { error: "RATE_LIMITED", message },
  });
}

module.exports = {
  requireAuth,
  requireRole,
  otpLimiter: makeLimiter(15 * 60 * 1000, 5, "Too many OTP requests. Please try later."),
  apiLimiter: makeLimiter(60 * 1000, 120, "Too many requests."),
  financialLimiter: makeLimiter(60 * 1000, 10, "Too many wallet or payout actions."),
};
