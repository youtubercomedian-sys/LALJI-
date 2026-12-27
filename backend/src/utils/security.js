const crypto = require("crypto");

function hashSecret(plainText) {
  const salt = crypto.randomBytes(16).toString("hex");
  const derived = crypto.scryptSync(String(plainText), salt, 64).toString("hex");
  return `${salt}:${derived}`;
}

function verifySecret(plainText, storedHash) {
  if (!plainText || !storedHash || !storedHash.includes(":")) return false;
  const [salt, expectedHex] = storedHash.split(":");
  const actualBuf = crypto.scryptSync(String(plainText), salt, 64);
  const expectedBuf = Buffer.from(expectedHex, "hex");
  if (actualBuf.length !== expectedBuf.length) return false;
  return crypto.timingSafeEqual(actualBuf, expectedBuf);
}

function sha256(value) {
  return crypto.createHash("sha256").update(String(value)).digest("hex");
}

function verifyHmacSha256(rawBody, signatureHex, secret) {
  if (!rawBody || !signatureHex || !secret) return false;
  const expected = crypto.createHmac("sha256", secret).update(rawBody).digest("hex");
  const sigBuf = Buffer.from(String(signatureHex), "hex");
  const expBuf = Buffer.from(expected, "hex");
  if (sigBuf.length !== expBuf.length) return false;
  return crypto.timingSafeEqual(sigBuf, expBuf);
}

function generateCode(prefix, length = 6) {
  const alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // Ambiguity-free
  const bytes = crypto.randomBytes(length);
  let out = "";
  for (let i = 0; i < length; i += 1) {
    out += alphabet[bytes[i] % alphabet.length];
  }
  return `${prefix}${out}`;
}

function generateNumericOtp(digits = 6) {
  const min = 10 ** (digits - 1);
  const max = 10 ** digits - 1;
  return String(crypto.randomInt(min, max + 1));
}

function maskMobile(mobile) {
  const digits = String(mobile || "").replace(/\D/g, "");
  if (digits.length < 4) return "****";
  return `${"*".repeat(Math.max(0, digits.length - 4))}${digits.slice(-4)}`;
}

function coinsToInrPaise(coins, coinsPerInr) {
  if (!Number.isInteger(coins) || coins < 0) {
    throw new Error("Coins must be a non-negative integer.");
  }
  if (!Number.isInteger(coinsPerInr) || coinsPerInr <= 0) {
    throw new Error("coinsPerInr must be a positive integer.");
  }
  // 1 INR = 100 paise. Floor ensures server never overpays fractional paise.
  return Math.floor((coins * 100) / coinsPerInr);
}

function utcDateKey(date = new Date()) {
  return date.toISOString().slice(0, 10); // YYYY-MM-DD
}

module.exports = {
  hashSecret,
  verifySecret,
  sha256,
  verifyHmacSha256,
  generateCode,
  generateNumericOtp,
  maskMobile,
  coinsToInrPaise,
  utcDateKey,
};
