# BRIGHT MINDS — Android demo app source

Light-blue and white Android Java prototype for BRIGHT MINDS Trading Academy.

## Included in this build
- Home dashboard and navigation
- Demo registration/login screens (local mock-up only)
- Forex lessons
- Trading dashboard with selectable 30m, 2H, 4H and 6H sample chart views
- Copy-trading information and risk notes
- KYC workflow preview (does not collect or upload identity documents)
- Member and admin preview screens
- App icon artwork

## Important: what is and is not live
This is a working UI/demo prototype, not a production financial service. It does **not** authenticate real users, send OTPs, verify identity, store KYC documents, show live quotes, connect to Exness/MT5, execute or copy trades, accept deposits, process withdrawals, or pay commissions. All market values are illustrative. Do not enter real passwords, identity details, or financial information.

A production release requires a secure backend, authentication and OTP provider, encrypted storage, KYC provider, authorized broker/market-data integration, payment provider, admin access controls, privacy/security testing, and legal/regulatory review in every country served.

## Build an APK
1. Open this folder in Android Studio.
2. Allow Gradle sync to finish.
3. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. Android Studio creates the debug APK under `app/build/outputs/apk/debug/`.

GitHub Actions workflow is included at `.github/workflows/android-apk.yml` to build a debug APK after the project is pushed to the `main` branch.
