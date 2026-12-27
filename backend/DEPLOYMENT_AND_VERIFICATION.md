# MAGIC EARN — Build, Verification & Guardian Compliance Checklist

## 1. वास्तव में क्या तैयार और सत्यापित है (Built & Verified)
- **Android App (Kotlin + Jetpack Compose)**: Complete source code for all core screens (Welcome/Sign-In, Home, Games Hub, 5 playable skill games, GK Quiz, Daily Tasks, Referral, Wallet, Transaction History, Redeem Store, Withdrawal, Profile, Help & Support, Privacy Policy, Terms & Conditions, Role-Protected Admin Panel).
- **Debug APK Compiled**: Built cleanly to `app/build/outputs/apk/debug/app-debug.apk`.
- **Cloud Database & Security**: Firebase Firestore provisioned with zero-trust rules tested (5/5 passed on local emulator) and deployed. Users cannot directly edit coin balances; task claims are queued strictly as `pending_verification`.
- **Node.js + MongoDB Backend Architecture (`backend/`)**: Complete Mongoose schemas (`User`, `Wallet`, `Transaction`, `Task`, `TaskCompletion`, `Withdrawal`, `Referral`, `GameSession`, `QuizQuestion`, `RewardItem`, `RedeemRequest`, `OtpChallenge`, `FraudAlert`, `AuditLog`), ACID session ledger service, and REST API routes. All JS modules verified with `node --check`.

## 2. लाइव असली पैसे से पहले अनिवार्य कदम (Guardian / Adult Oversight Required)
चूँकि भुगतान, KYC और वित्तीय खाते केवल 18+ वयस्क/पंजीकृत संस्था के नाम से ही संचालित हो सकते हैं, किसी नाबालिग के लिए निम्नलिखित कदम **अभिभावक (Parent/Legal Guardian)** की निगरानी में पूरे होने चाहिए:

1. **MongoDB Atlas Deployment**: Create a replica-set cluster (needed for ACID transactions) and set `MONGODB_URI` in `backend/.env`.
2. **SMS OTP Provider**: Configure an approved Indian DLT-compliant SMS/OTP provider (`OTP_PROVIDER_BASE_URL`, `OTP_PROVIDER_API_KEY`).
3. **Authorized Payout & Reward Funding**: Only after legal review, business/guardian KYC, and approved merchant onboarding, fund real gift-card inventory (`REWARD_PROVIDER_API_KEY`) and enable `PAYOUT_PROVIDER_ENABLED=true` with signed webhook verification (`PAYOUT_WEBHOOK_SECRET`).
4. **Release Signing & Play Store Bundle (AAB)**: Keep your release upload keystore secure (never commit it to Git). For standalone Play Store release, update `applicationId` to `com.magic.earn` in `app/build.gradle.kts`, register your release SHA-1/SHA-256 in Firebase Console, and run `./gradlew :app:bundleRelease`.

## 3. महत्वपूर्ण सुरक्षा सिद्धांत
- Never collect UPI PINs, bank passwords, or OTPs for payout setup.
- Never fabricate gift card codes, balances, or "paid" transaction confirmations.
- Export the project or installable APK directly from AI Studio's menu when testing on an Android device.
