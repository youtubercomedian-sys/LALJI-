# MAGIC EARN — Node.js + MongoDB Backend Architecture

Production-oriented REST backend and atomic MongoDB ledger for the **MAGIC EARN** Android rewards application.

## Architecture Overview

- **Runtime**: Node.js >= 20, Express 4, Zod validation, Helmet, CORS allowlist, express-rate-limit
- **Database**: MongoDB (Atlas / replica set required for multi-document ACID transactions via Mongoose `startSession()`)
- **Security**:
  - Integer-only coin math and integer paise (`1 INR = 100 paise`) to prevent floating-point rounding drift.
  - Append-only immutable `Transaction` and `AuditLog` collections (update/delete blocked at schema middleware layer).
  - Atomic conditional balance debits (`availableCoins >= coins`) + idempotency keys to stop double-spends.
  - Strict withdrawal state machine: admins can only `approve` or `reject` (auto-refund); only an HMAC-SHA256 verified authorized payment-provider webhook can mark a withdrawal `paid` with a `utrReference`.
  - Zero storage of UPI PINs, bank passwords, CVVs, or raw OTPs.
  - Strict role separation (`user`, `admin`, `super_admin`) and `strictQuery` + `sanitizeFilter`.

## Database Schemas (`src/models/`)

1. **User** (`User.js`): Unique `userCode`, unique `referralCode`, masked mobile, `referredBy`, `role`, `accountStatus`, `ageConfirmed18Plus`, `kycStatus`, `fraudScore`, device fingerprint hash (`select: false`).
2. **Wallet** (`Wallet.js`): `availableCoins`, `pendingCoins`, `lockedForWithdrawalCoins`, `totalEarnedCoins`, `totalRedeemedCoins`, `totalWithdrawnCoins`, `frozen`, optimistic concurrency enabled.
3. **Transaction** (`Transaction.js`): Immutable double-entry ledger with `type`, `category`, `coins`, `inrEquivalentPaise`, `balanceBefore/After`, `pendingBefore/After`, unique `idempotencyKey`, bilingual En/Hi descriptions.
4. **Task & TaskCompletion** (`Task.js`): Bilingual task rules, reward amount, daily caps, global caps, verification mode (`daily_checkin`, `server_game_session`, `server_quiz`, `offer_postback`, `referral_qualified`), and unique per-day deduplication index.
5. **Withdrawal** (`Withdrawal.js`): Masked UPI/bank details, server-calculated paise & net amount, strict state machine, `auditTrail`, `providerPayoutId`, `utrReference`.
6. **Auxiliary** (`Auxiliary.js`): `Referral`, `GameSession`, `QuizQuestion` (`correctOptionIndex` hidden via `select: false`), `RewardItem` (real provider stock), `RedeemRequest`, `OtpChallenge` (hashed + TTL), `FraudAlert`, `AuditLog`.

## Key API Routes (`/api/v1`)

- `POST /auth/otp/request`, `POST /auth/otp/verify`, `GET /auth/me`, `DELETE /auth/account`
- `GET /wallet`, `GET /transactions`, `GET /tasks`, `POST /tasks/claim-daily`, `GET /referrals`
- `GET /withdrawals`, `POST /withdrawals`, `GET /store/rewards`, `POST /store/redeem`, `GET /store/redemptions`
- `POST /webhooks/payout` (HMAC-SHA256 verified raw body)
- `GET /admin/dashboard`, `GET /admin/withdrawals`, `POST /admin/withdrawals/:id/review`, `POST /admin/tasks`, `GET /admin/fraud-alerts`, `GET /admin/rewards`, `GET /admin/audit-logs`, `GET /admin/transactions/report`

## Setup & Deployment

1. Provision a MongoDB replica set (e.g., MongoDB Atlas M10+ or local `rs.initiate()`).
2. Copy `.env.example` to `.env` and configure `MONGODB_URI`, `JWT_SECRET` (>= 32 chars), `CORS_ORIGIN`, and authorized provider keys (`OTP_PROVIDER_*`, `PAYOUT_*`, `REWARD_PROVIDER_API_KEY`).
3. Run `npm install` and `npm start` inside `backend/`.
4. Keep `PAYOUT_PROVIDER_ENABLED=false` until legal, age-gating (18+), KYC, and authorized payout provider approval are complete.
5. Note on Android package ID: This AI Studio workspace uses `com.aistudio.magicearn.vrmkqp` as `applicationId` (with `namespace = "com.example"`) to avoid device conflicts. When preparing a standalone Play Store release, you can update `applicationId` to `com.magic.earn` in `app/build.gradle.kts` and register your release upload keystore SHA-1/SHA-256.
